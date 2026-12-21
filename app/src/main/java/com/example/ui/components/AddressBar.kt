package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.PageLoadState
import com.example.core.model.UrlSecurityType
import com.example.core.util.UrlValidator
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Reusable monospace URL address bar with soft focus ring, tinted security tile,
 * clear/submit actions, validation feedback, and embedded load progress indicator.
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
  elevated: Boolean = false,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  val focusManager = LocalFocusManager.current
  var isFocused by remember { mutableStateOf(false) }
  val security = UrlValidator.securityType(activeUrl ?: value.ifBlank { null })

  val (securityIcon, securityTint, securityDesc) =
    when (security) {
      UrlSecurityType.SECURE_HTTPS ->
        Triple(AppIcons.Lock, logColors.securitySecure, R.string.cd_security_secure)
      UrlSecurityType.SANDBOX ->
        Triple(AppIcons.Flask, MaterialTheme.colorScheme.primary, R.string.badge_sandbox)
      UrlSecurityType.LOCAL_DEV ->
        Triple(AppIcons.Code, logColors.securityLocal, R.string.cd_security_local)
      UrlSecurityType.INSECURE_HTTP ->
        Triple(AppIcons.Global, logColors.securityHttp, R.string.cd_security_http)
    }

  val targetBorderColor =
    when {
      isError -> MaterialTheme.colorScheme.error
      isFocused -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.outlineVariant
    }
  val targetGlowColor =
    when {
      isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
      isFocused -> MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
      else -> Color.Transparent
    }
  val borderColor by animateColorAsState(targetValue = targetBorderColor, label = "address_border")
  val glowColor by animateColorAsState(targetValue = targetGlowColor, label = "address_glow")
  val hasInput = value.isNotBlank()
  val barShape = RoundedCornerShape(dimens.radiusXL)
  val outerShape = RoundedCornerShape(dimens.radiusXL + 4.dp)
  val shadowTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)

  Column(modifier = modifier.fillMaxWidth()) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(color = glowColor, shape = outerShape)
        .padding(4.dp),
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .then(
            if (elevated) {
              Modifier.shadow(
                elevation = 10.dp,
                shape = barShape,
                ambientColor = shadowTint,
                spotColor = shadowTint,
              )
            } else {
              Modifier
            },
          ),
        shape = barShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isFocused || isError) 1.5.dp else dimens.borderThin, borderColor),
        tonalElevation = 0.dp,
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = dimens.addressBarHeight)
              .padding(start = dimens.spaceSM, end = dimens.spaceXXS),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .background(
                  color = securityTint.copy(alpha = 0.13f),
                  shape = RoundedCornerShape(dimens.radiusMD),
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = securityIcon,
                contentDescription = stringResource(securityDesc),
                tint = securityTint,
                modifier = Modifier.size(dimens.iconSM),
              )
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .padding(horizontal = dimens.spaceSM),
              contentAlignment = Alignment.CenterStart,
            ) {
              if (value.isEmpty()) {
                Text(
                  text = stringResource(R.string.url_placeholder),
                  style = LogMonoStyles.urlInput,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = LogMonoStyles.urlInput.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                    autoCorrectEnabled = false,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onGo = {
                      focusManager.clearFocus()
                      onSubmit()
                    },
                  ),
                modifier = Modifier
                  .fillMaxWidth()
                  .onFocusChanged { isFocused = it.isFocused }
                  .testTag("url_input"),
              )
            }
            if (value.isNotEmpty()) {
              IconButton(
                onClick = { onValueChange("") },
                modifier = Modifier.testTag("url_clear_button"),
              ) {
                Icon(
                  imageVector = AppIcons.Close,
                  contentDescription = stringResource(R.string.cd_clear_url),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
                )
              }
            }
            IconButton(
              onClick = {
                focusManager.clearFocus()
                onSubmit()
              },
              modifier = Modifier.testTag("url_go_button"),
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .background(
                    color =
                      if (hasInput || elevated) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = CircleShape,
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = AppIcons.ArrowRight,
                  contentDescription = stringResource(R.string.cd_go),
                  tint =
                    if (hasInput || elevated) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(dimens.iconSM),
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
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            )
          }
        }
      }
    }

    AnimatedVisibility(visible = isError) {
      Text(
        text = stringResource(R.string.error_invalid_url),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(start = dimens.spaceMD, top = dimens.spaceXXS),
      )
    }
  }
}
