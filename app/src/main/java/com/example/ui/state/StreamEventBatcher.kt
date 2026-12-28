package com.example.ui.state

import com.example.core.config.AppConfig
import com.example.core.model.ConsoleLogEntry
import com.example.core.model.DebuggerUiState
import com.example.core.model.NetworkRequestEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Coalesces high-frequency console log and network bursts into a single StateFlow update
 * per ~60ms window, eliminating per-event ArrayList copies and full-screen recomposition storms.
 * Zero idle overhead: no coroutine runs while no new events arrive.
 */
internal class StreamEventBatcher(
  private val scope: CoroutineScope,
  private val uiState: MutableStateFlow<DebuggerUiState>,
  private val flushWindowMs: Long = 60L,
) {
  private val lock = Any()
  private val pendingLogs = ArrayList<ConsoleLogEntry>()
  private val pausedLogs = ArrayList<ConsoleLogEntry>()
  private val pendingNetwork = ArrayList<NetworkRequestEntry>()
  private var flushJob: Job? = null

  fun enqueueLog(entry: ConsoleLogEntry) {
    synchronized(lock) {
      if (uiState.value.isConsolePaused) {
        val maxEntries = uiState.value.settings.maxLogEntries
        pausedLogs.add(entry)
        if (pausedLogs.size > maxEntries) {
          pausedLogs.subList(0, pausedLogs.size - maxEntries).clear()
        }
      } else {
        pendingLogs.add(entry)
      }
      scheduleFlushLocked()
    }
  }

  fun enqueueNetwork(entry: NetworkRequestEntry) {
    synchronized(lock) {
      if (uiState.value.isNetworkPaused) return
      pendingNetwork.add(entry)
      scheduleFlushLocked()
    }
  }

  fun clearLogs() {
    synchronized(lock) {
      pendingLogs.clear()
      pausedLogs.clear()
    }
  }

  fun clearNetwork() {
    synchronized(lock) {
      pendingNetwork.clear()
    }
  }

  fun clearAll() {
    synchronized(lock) {
      pendingLogs.clear()
      pausedLogs.clear()
      pendingNetwork.clear()
      flushJob?.cancel()
      flushJob = null
    }
  }

  fun toggleConsolePause() {
    // Flush any live logs queued before toggling so ordering stays exact.
    flushNow()
    val toResume: List<ConsoleLogEntry>
    synchronized(lock) {
      val currentlyPaused = uiState.value.isConsolePaused
      if (currentlyPaused) {
        toResume = ArrayList(pausedLogs)
        pausedLogs.clear()
      } else {
        toResume = emptyList()
      }
    }
    uiState.update { current ->
      if (current.isConsolePaused) {
        val merged = mergeLogs(current.logs, toResume, current.settings.maxLogEntries)
        current.copy(isConsolePaused = false, logs = merged, bufferedWhilePaused = 0)
      } else {
        current.copy(isConsolePaused = true)
      }
    }
  }

  fun cancel() {
    synchronized(lock) {
      flushJob?.cancel()
      flushJob = null
      pendingLogs.clear()
      pausedLogs.clear()
      pendingNetwork.clear()
    }
  }

  private fun scheduleFlushLocked() {
    if (flushJob?.isActive == true) return
    flushJob = scope.launch {
      delay(flushWindowMs)
      flushNow()
    }
  }

  fun flushNow() {
    val logsBatch: List<ConsoleLogEntry>
    val networkBatch: List<NetworkRequestEntry>
    val pausedCount: Int
    synchronized(lock) {
      flushJob?.cancel()
      flushJob = null
      logsBatch = if (pendingLogs.isEmpty()) emptyList() else ArrayList(pendingLogs).also { pendingLogs.clear() }
      networkBatch =
        if (pendingNetwork.isEmpty()) emptyList() else ArrayList(pendingNetwork).also { pendingNetwork.clear() }
      pausedCount = pausedLogs.size
    }
    if (logsBatch.isEmpty() && networkBatch.isEmpty() && uiState.value.bufferedWhilePaused == pausedCount) {
      return
    }
    uiState.update { current ->
      val nextLogs =
        if (logsBatch.isEmpty() || current.isConsolePaused) current.logs
        else mergeLogs(current.logs, logsBatch, current.settings.maxLogEntries)
      val nextNetwork =
        if (networkBatch.isEmpty() || current.isNetworkPaused) current.networkRequests
        else mergeNetworkNewestFirst(current.networkRequests, networkBatch, AppConfig.DEFAULT_MAX_NETWORK_ENTRIES)
      val nextPausedCount = if (current.isConsolePaused) pausedCount else 0
      current.copy(
        logs = nextLogs,
        networkRequests = nextNetwork,
        bufferedWhilePaused = nextPausedCount,
      )
    }
  }

  private fun mergeLogs(
    existing: List<ConsoleLogEntry>,
    incoming: List<ConsoleLogEntry>,
    maxEntries: Int,
  ): List<ConsoleLogEntry> {
    val total = existing.size + incoming.size
    if (total <= maxEntries) {
      return ArrayList<ConsoleLogEntry>(total).apply {
        addAll(existing)
        addAll(incoming)
      }
    }
    val skip = total - maxEntries
    return ArrayList<ConsoleLogEntry>(maxEntries).apply {
      if (skip < existing.size) {
        addAll(existing.subList(skip, existing.size))
        addAll(incoming)
      } else {
        addAll(incoming.subList(skip - existing.size, incoming.size))
      }
    }
  }

  private fun mergeNetworkNewestFirst(
    existing: List<NetworkRequestEntry>,
    incoming: List<NetworkRequestEntry>,
    maxEntries: Int,
  ): List<NetworkRequestEntry> {
    val result = ArrayList<NetworkRequestEntry>(minOf(existing.size + incoming.size, maxEntries))
    for (i in incoming.lastIndex downTo 0) {
      if (result.size >= maxEntries) return result
      result.add(incoming[i])
    }
    val remaining = maxEntries - result.size
    if (remaining > 0) {
      result.addAll(existing.subList(0, minOf(existing.size, remaining)))
    }
    return result
  }
}
