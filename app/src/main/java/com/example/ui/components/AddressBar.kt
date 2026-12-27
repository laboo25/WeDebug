package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.PageLoadState
import com.example.core.model.UrlSecurityType
import com.example.core.util.UrlValidator
import com.example.ui.theme.AppIcons
import com.example.ui.theme.WeDebugStyle

/**
 * Session URL field strictly matching WeDebug Design Spec §6.1:
 * `--soft` fill, 14dp radius, plain colored security icon (no tinted tile), mono URL, clear ✕, and blue go arrow.
 */
@Composable
fun AddressBar(
  value: String,
  activeUrl: String?,
  loadState: PageLoadState,
  isError: Boolean,
  onValueChange: (String) -> Unit,
  onSubmit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val colorScheme = MaterialTheme.colorScheme
  val focusManager = LocalFocusManager.current
  var isFocused by remember { mutableStateOf(false) }
  val security = UrlValidator.securityType(activeUrl ?: value.ifBlank { null })

  val (securityIcon, securityTint, securityDesc) =
    when (security) {
      UrlSecurityType.SECURE_HTTPS ->
        Triple(AppIcons.Lock, logColors.securitySecure, R.string.cd_security_secure)
      UrlSecurityType.SANDBOX ->
        Triple(AppIcons.Code, colorScheme.primary, R.string.badge_sandbox)
      UrlSecurityType.LOCAL_DEV ->
        Triple(AppIcons.Code, logColors.securityLocal, R.string.cd_security_local)
      UrlSecurityType.INSECURE_HTTP ->
        Triple(AppIcons.Global, logColors.securityHttp, R.string.cd_security_http)
    }

  val borderColor by animateColorAsState(
    targetValue =
      when {
        isError -> colorScheme.error
        isFocused -> colorScheme.primary
        else -> Color.Transparent
      },
    label = "session_url_border",
  )
  val barShape = RoundedCornerShape(dimens.radiusMD)

  Column(modifier = modifier.fillMaxWidth()) {
    Surface(
      shape = barShape,
      color = colorScheme.surfaceVariant,
      border = BorderStroke(if (isFocused || isError) 1.5.dp else 0.dp, borderColor),
    ) {
      Column {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(start = 12.dp, end = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = securityIcon,
            contentDescription = stringResource(securityDesc),
            tint = securityTint,
            modifier = Modifier.size(dimens.iconSM + 1.dp),
          )
          ScrollableUrlInput(
            value = value,
            placeholder = stringResource(R.string.url_placeholder),
            containerColor = colorScheme.surfaceVariant,
            isFocused = isFocused,
            onFocusChange = { isFocused = it },
            onValueChange = onValueChange,
            onSubmit = {
              focusManager.clearFocus()
              onSubmit()
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
            testTag = "url_input",
          )
          if (value.isNotEmpty()) {
            IconButton(
              onClick = { onValueChange("") },
              modifier = Modifier.testTag("url_clear_button"),
            ) {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = stringResource(R.string.cd_clear_url),
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            }
          }
          val goCd = stringResource(R.string.cd_go)
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable(role = Role.Button) {
                focusManager.clearFocus()
                onSubmit()
              }
              .semantics { contentDescription = goCd }
              .testTag("url_go_button"),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .background(colorScheme.primary, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = AppIcons.ArrowRightSlim,
                contentDescription = null,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
        if (loadState is PageLoadState.Loading) {
          LinearProgressIndicator(
            progress = { (loadState.progress.coerceIn(0, 100)) / 100f },
            modifier = Modifier
              .fillMaxWidth()
              .height(dimens.progressBarHeight),
            color = colorScheme.primary,
            trackColor = Color.Transparent,
          )
        }
      }
    }

    AnimatedVisibility(visible = isError) {
      Text(
        text = stringResource(R.string.error_invalid_url),
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.error,
        modifier = Modifier.padding(start = dimens.spaceSM, top = dimens.spaceXXS),
      )
    }
  }
}
