package com.example.core.registry

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.core.model.InspectorModuleId
import com.example.ui.theme.AppIcons

@Immutable
data class InspectorModuleDescriptor(
  val id: InspectorModuleId,
  val label: String,
  val icon: ImageVector,
  val enabled: Boolean,
)

/**
 * Registry of inspector modules available in WeDebug.
 */
object InspectorRegistry {
  val allModules: List<InspectorModuleDescriptor> =
    listOf(
      InspectorModuleDescriptor(
        id = InspectorModuleId.CONSOLE,
        label = "Console",
        icon = AppIcons.TerminalBox,
        enabled = true,
      ),
      InspectorModuleDescriptor(
        id = InspectorModuleId.NETWORK,
        label = "Network",
        icon = AppIcons.Swap,
        enabled = true,
      ),
      InspectorModuleDescriptor(
        id = InspectorModuleId.STORAGE,
        label = "Storage",
        icon = AppIcons.Database,
        enabled = true,
      ),
      InspectorModuleDescriptor(
        id = InspectorModuleId.ELEMENTS,
        label = "Elements",
        icon = AppIcons.Stack,
        enabled = true,
      ),
    )

  val activeModules: List<InspectorModuleDescriptor>
    get() = allModules.filter { it.enabled }

  fun findById(id: InspectorModuleId): InspectorModuleDescriptor =
    allModules.first { it.id == id }
}
