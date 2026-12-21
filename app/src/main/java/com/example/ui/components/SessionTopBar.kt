package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.focus.onFocusChanged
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
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Minimal single-row browser bar for Session view matching the clean reference layout:
 * `[ ← ]  [ https://site.app ]  [ ↻ ]  [ ⋮ ]`.
 */
@Composable
fun SessionTopBar(
  addressInput: String,
  loadState: PageLoadState,
  urlInputError: Boolean,
  canGoBack: Boolean,
  canGoForward: Boolean,
  desktopMode: Boolean,
  disableCache: Boolean,
  onAddressChange: (String) -> Unit,
  onAddressSubmit: () -> Unit,
  onBack: () -> Unit,
  onForward: () -> Unit,
  onReloadOrStop: () -> Unit,
  onHardReload: () -> Unit,
  onHome: () -> Unit,
  onToggleDesktop: () -> Unit,
  onToggleDisableCache: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val focusManager = LocalFocusManager.current
  var isFocused by remember { mutableStateOf(false) }
  var menuOpen by remember { mutableStateOf(false) }
  val isLoading = loadState is PageLoadState.Loading

  val borderColor by animateColorAsState(
    targetValue =
      when {
        urlInputError -> MaterialTheme.colorScheme.error
        isFocused -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
      },
    label = "session_url_border",
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      IconButton(
        onClick = { if (canGoBack) onBack() else onHome() },
        modifier = Modifier.testTag("toolbar_back_button"),
      ) {
        Icon(
          imageVector = AppIcons.ArrowLeft,
          contentDescription = stringResource(if (canGoBack) R.string.cd_back else R.string.cd_home),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
        )
      }

      Surface(
        modifier = Modifier.weight(1f),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        border = BorderStroke(if (isFocused || urlInputError) 1.5.dp else dimens.borderThin, borderColor),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .padding(start = 14.dp, end = if (addressInput.isNotEmpty() && isFocused) 0.dp else 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
          ) {
            if (addressInput.isEmpty()) {
              Text(
                text = stringResource(R.string.url_placeholder),
                style = LogMonoStyles.urlInput,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            BasicTextField(
              value = addressInput,
              onValueChange = onAddressChange,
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
                    onAddressSubmit()
                  },
                ),
              modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .testTag("url_input"),
            )
          }
          if (addressInput.isNotEmpty() && isFocused) {
            IconButton(
              onClick = { onAddressChange("") },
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
        }
      }

      IconButton(
        onClick = onReloadOrStop,
        modifier = Modifier.testTag("toolbar_reload_button"),
      ) {
        Icon(
          imageVector = if (isLoading) AppIcons.Close else AppIcons.Refresh,
          contentDescription = stringResource(if (isLoading) R.string.cd_stop else R.string.cd_reload),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconMD),
        )
      }

      Box {
        IconButton(
          onClick = { menuOpen = true },
          modifier = Modifier.testTag("toolbar_more_button"),
        ) {
          Icon(
            imageVector = AppIcons.More2,
            contentDescription = stringResource(R.string.cd_more_options),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
        DropdownMenu(
          expanded = menuOpen,
          onDismissRequest = { menuOpen = false },
        ) {
          if (canGoForward) {
            DropdownMenuItem(
              text = { Text(stringResource(R.string.cd_forward)) },
              leadingIcon = { Icon(AppIcons.ArrowRight, null, Modifier.size(dimens.iconSM)) },
              onClick = {
                menuOpen = false
                onForward()
              },
              modifier = Modifier.testTag("toolbar_forward_button"),
            )
          }
          DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_hard_reload)) },
            leadingIcon = { Icon(AppIcons.Restart, null, Modifier.size(dimens.iconSM)) },
            onClick = {
              menuOpen = false
              onHardReload()
            },
            modifier = Modifier.testTag("menu_hard_reload_item"),
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_desktop_site)) },
            leadingIcon = {
              Icon(
                if (desktopMode) AppIcons.Computer else AppIcons.Smartphone,
                null,
                tint = if (desktopMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            trailingIcon =
              if (desktopMode) {
                { Icon(AppIcons.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimens.iconSM)) }
              } else null,
            onClick = {
              menuOpen = false
              onToggleDesktop()
            },
            modifier = Modifier.testTag("menu_desktop_site_item"),
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_disable_cache)) },
            leadingIcon = {
              Icon(
                AppIcons.NoCache,
                null,
                tint = if (disableCache) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimens.iconSM),
              )
            },
            trailingIcon =
              if (disableCache) {
                { Icon(AppIcons.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(dimens.iconSM)) }
              } else null,
            onClick = {
              menuOpen = false
              onToggleDisableCache()
            },
            modifier = Modifier.testTag("menu_disable_cache_item"),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          DropdownMenuItem(
            text = { Text(stringResource(R.string.cd_home)) },
            leadingIcon = { Icon(AppIcons.Home, null, Modifier.size(dimens.iconSM)) },
            onClick = {
              menuOpen = false
              onHome()
            },
            modifier = Modifier.testTag("toolbar_home_button"),
          )
          DropdownMenuItem(
            text = { Text(stringResource(R.string.menu_settings)) },
            leadingIcon = { Icon(AppIcons.Equalizer, null, Modifier.size(dimens.iconSM)) },
            onClick = {
              menuOpen = false
              onOpenSettings()
            },
            modifier = Modifier.testTag("menu_settings_item"),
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
