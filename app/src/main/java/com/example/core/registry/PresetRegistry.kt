package com.example.core.registry

import com.example.core.config.AppConfig
import com.example.core.model.UrlPreset

/**
 * Central registry for built-in launcher presets.
 */
object PresetRegistry {
  val sandboxPreset =
    UrlPreset(
      id = "sandbox",
      title = "Console Sandbox",
      url = AppConfig.SANDBOX_URL,
      subtitle = "Built-in HTML/JS console tester",
      isLocal = true,
      isSandbox = true,
    )
}
