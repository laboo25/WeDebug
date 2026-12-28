package com.example.modules.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AppConfig
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle
import com.example.ui.theme.bottomSafeWindowInsets
import com.example.ui.theme.horizontalSafeWindowInsets

/**
 * Clean Play Store–ready Privacy & Data summary bottom sheet using centralized theme tokens.
 * Displays an external link button only when [AppConfig.PRIVACY_POLICY_URL] is set to a valid HTTPS URL.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyInfoSheet(
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val colorScheme = MaterialTheme.colorScheme
  val dimens = WeDebugStyle.dimens
  val context = LocalContext.current
  val policyUrl = AppConfig.PRIVACY_POLICY_URL.trim()
  val hasValidPolicyUrl = policyUrl.startsWith("https://")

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
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = stringResource(R.string.privacy_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.privacy_sheet_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("privacy_sheet_close_button"),
        ) {
          Icon(
            imageVector = AppIcons.Close,
            contentDescription = stringResource(R.string.cd_close_sheet),
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }

      HorizontalDivider(thickness = dimens.borderThin, color = colorScheme.outlineVariant)

      PrivacyPointRow(
        icon = AppIcons.Database,
        title = stringResource(R.string.privacy_point_local_title),
        body = stringResource(R.string.privacy_point_local_desc),
      )
      PrivacyPointRow(
        icon = AppIcons.Lock,
        title = stringResource(R.string.privacy_point_perms_title),
        body = stringResource(R.string.privacy_point_perms_desc),
      )
      PrivacyPointRow(
        icon = AppIcons.Bug,
        title = stringResource(R.string.privacy_point_debug_title),
        body = stringResource(R.string.privacy_point_debug_desc),
      )
      PrivacyPointRow(
        icon = AppIcons.CheckCircle,
        title = stringResource(R.string.privacy_point_ssl_title),
        body = stringResource(R.string.privacy_point_ssl_desc),
      )

      if (hasValidPolicyUrl) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
          onClick = {
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse(policyUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
              }
              context.startActivity(intent)
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("privacy_open_full_policy_button"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(text = stringResource(R.string.privacy_open_full_policy))
        }
      }
    }
  }
}

@Composable
private fun PrivacyPointRow(
  icon: ImageVector,
  title: String,
  body: String,
) {
  val colorScheme = MaterialTheme.colorScheme
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .background(colorScheme.surfaceVariant.copy(alpha = 0.45f))
      .padding(horizontal = 12.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = colorScheme.primary,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(18.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = colorScheme.onSurface,
      )
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.onSurfaceVariant,
      )
    }
  }
}
