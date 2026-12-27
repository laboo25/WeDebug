package com.example.modules.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets
import kotlinx.coroutines.delay

private enum class RemoteDebugTab { USB, WIRELESS }

private data class GuideStep(
  val number: Int,
  val title: String,
  val body: String,
  val copySnippet: String? = null,
)

private val USB_STEPS = listOf(
  GuideStep(
    1,
    "Enable Developer options",
    "Open Android Settings → About phone → tap Build number 7 times.",
  ),
  GuideStep(
    2,
    "Turn on USB debugging",
    "Settings → Developer options → enable USB debugging.",
  ),
  GuideStep(
    3,
    "Connect phone to PC",
    "Use a data USB cable and tap Allow on the phone's authorization popup.",
  ),
  GuideStep(
    4,
    "Open Chromium inspect page",
    "Open this URL in Chrome, Edge, Brave, or another Chromium browser on PC and click inspect under WeDebug.",
    copySnippet = "chrome://inspect/#devices",
  ),
)

private val WIRELESS_STEPS = listOf(
  GuideStep(
    1,
    "Join the same Wi-Fi",
    "Connect both your Android phone and PC to the same Wi-Fi network.",
  ),
  GuideStep(
    2,
    "Enable Wireless debugging",
    "Settings → Developer options → turn on Wireless debugging (Android 11+).",
  ),
  GuideStep(
    3,
    "Pair with PC terminal",
    "Tap Pair device with pairing code, then run this command on PC with the shown IP and port.",
    copySnippet = "adb pair <IP>:<PAIR_PORT>",
  ),
  GuideStep(
    4,
    "Connect wirelessly",
    "Run with the main IP and port displayed on the Wireless debugging screen.",
    copySnippet = "adb connect <IP>:<PORT>",
  ),
  GuideStep(
    5,
    "Open Chromium inspect page",
    "Keep WeDebug open with a page loaded, open the URL below on PC, and click inspect.",
    copySnippet = "chrome://inspect/#devices",
  ),
)

/**
 * Modern hairline ModalBottomSheet explaining USB and Wireless remote debugging
 * using any PC Chromium-based browser DevTools (`chrome://inspect/#devices`, etc.).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteDebugGuideSheet(
  remoteDebuggingEnabled: Boolean,
  onEnableRemoteDebug: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme
  val logColors = WeDebugStyle.logColors
  val dimens = WeDebugStyle.dimens
  val context = LocalContext.current

  var activeTab by remember { mutableStateOf(RemoteDebugTab.USB) }
  var copiedSnippet by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(copiedSnippet) {
    if (copiedSnippet != null) {
      delay(1600)
      copiedSnippet = null
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    containerColor = colorScheme.surface,
    contentColor = colorScheme.onSurface,
    contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .windowInsetsPadding(horizontalSafeWindowInsets())
        .windowInsetsPadding(bottomSafeWindowInsets())
        .padding(horizontal = 20.dp)
        .padding(bottom = 16.dp),
    ) {
      // Title & close row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.remote_guide_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.remote_guide_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("remote_guide_close_button"),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_close_sheet),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Live status indicator with 1-tap Turn on if disabled
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(colorScheme.surfaceVariant.copy(alpha = 0.55f))
          .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(
              if (remoteDebuggingEnabled) logColors.securitySecure
              else colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            ),
        )
        Text(
          text = stringResource(
            if (remoteDebuggingEnabled) R.string.remote_guide_status_on
            else R.string.remote_guide_status_off,
          ),
          style = MaterialTheme.typography.labelLarge,
          color = if (remoteDebuggingEnabled) colorScheme.onSurface else colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )
        if (!remoteDebuggingEnabled) {
          TextButton(
            onClick = onEnableRemoteDebug,
            modifier = Modifier.testTag("remote_guide_enable_button"),
          ) {
            Text(stringResource(R.string.remote_guide_turn_on))
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Underline tab selector: USB | Wireless
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        GuideTabOption(
          label = stringResource(R.string.remote_guide_tab_usb),
          selected = activeTab == RemoteDebugTab.USB,
          testTag = "remote_guide_tab_usb",
          onClick = { activeTab = RemoteDebugTab.USB },
        )
        GuideTabOption(
          label = stringResource(R.string.remote_guide_tab_wireless),
          selected = activeTab == RemoteDebugTab.WIRELESS,
          testTag = "remote_guide_tab_wireless",
          onClick = { activeTab = RemoteDebugTab.WIRELESS },
        )
      }
      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      // Smooth animated steps content
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f, fill = false)
          .verticalScroll(rememberScrollState())
          .padding(top = 12.dp),
      ) {
        AnimatedContent(
          targetState = activeTab,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "remote_debug_tab_content",
        ) { tab ->
          val steps = if (tab == RemoteDebugTab.USB) USB_STEPS else WIRELESS_STEPS
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            steps.forEach { step ->
              GuideStepRow(
                step = step,
                isCopied = copiedSnippet == step.copySnippet && step.copySnippet != null,
                onCopy = { snippet ->
                  val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  clipboard?.setPrimaryClip(ClipData.newPlainText("WeDebug Command", snippet))
                  copiedSnippet = snippet
                },
              )
            }

            if (tab == RemoteDebugTab.WIRELESS) {
              Text(
                text = "Android 10 or older: connect once by USB and run \"adb tcpip 5555\", then \"adb connect <PHONE_IP>:5555\".",
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(10.dp))
                  .background(colorScheme.surfaceVariant.copy(alpha = 0.4f))
                  .padding(10.dp),
              )
            }

            Text(
              text = stringResource(R.string.remote_guide_browsers_note),
              style = MaterialTheme.typography.bodySmall,
              color = colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 2.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      Button(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("remote_guide_done_button"),
      ) {
        Text(stringResource(R.string.remote_guide_done))
      }
    }
  }
}

@Composable
private fun GuideTabOption(
  label: String,
  selected: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  Column(
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .width(IntrinsicSize.Max)
      .clickable(role = Role.Tab, onClick = onClick)
      .semantics { this.selected = selected }
      .testTag(testTag),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.titleMedium.copy(
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
      ),
      color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(vertical = 10.dp),
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(2.dp)
        .background(if (selected) colorScheme.primary else Color.Transparent),
    )
  }
}

@Composable
private fun GuideStepRow(
  step: GuideStep,
  isCopied: Boolean,
  onCopy: (String) -> Unit,
) {
  val colorScheme = MaterialTheme.colorScheme
  val logColors = WeDebugStyle.logColors

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .padding(top = 2.dp)
        .size(24.dp)
        .clip(CircleShape)
        .background(colorScheme.primary.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = step.number.toString(),
        style = LogMonoStyles.logMeta.copy(fontWeight = FontWeight.SemiBold),
        color = colorScheme.primary,
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = step.title,
        style = MaterialTheme.typography.titleSmall,
        color = colorScheme.onSurface,
      )
      Text(
        text = step.body,
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.onSurfaceVariant,
      )
      if (step.copySnippet != null) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .clickable { onCopy(step.copySnippet) }
            .padding(start = 12.dp, end = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = step.copySnippet,
            style = LogMonoStyles.logMeta,
            color = colorScheme.onSurface,
            modifier = Modifier
              .weight(1f)
              .padding(vertical = 10.dp),
          )
          IconButton(onClick = { onCopy(step.copySnippet) }) {
            Icon(
              imageVector = if (isCopied) AppIcons.CheckCircle else AppIcons.FileCopy,
              contentDescription = stringResource(
                if (isCopied) R.string.remote_guide_copied else R.string.elements_copy,
              ),
              tint = if (isCopied) logColors.securitySecure else colorScheme.primary,
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }
}
