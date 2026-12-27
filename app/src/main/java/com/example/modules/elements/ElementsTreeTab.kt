package com.example.modules.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.DomTreeNode
import com.example.core.model.SelectorQueryState
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AppIcons
import com.example.ui.theme.LogMonoStyles
import com.example.ui.theme.WeDebugStyle

/**
 * Interactive DOM Tree viewer with Expand All / Collapse All controls, hairline indent guides,
 * 2.dp left accent bar on selected node, subtle hidden dot, and live CSS selector query bar.
 */
@Composable
fun ElementsTreeTab(
  nodes: List<DomTreeNode>,
  selectedPath: String?,
  selectorQuery: String,
  queryState: SelectorQueryState,
  onSelectorQueryChange: (String) -> Unit,
  onRunSelectorQuery: () -> Unit,
  onClearSelectorQuery: () -> Unit,
  onSelectNode: (String) -> Unit,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val dimens = WeDebugStyle.dimens
  val logColors = WeDebugStyle.logColors
  var collapsedPaths by remember(nodes) { mutableStateOf(emptySet<String>()) }

  val collapsiblePaths =
    remember(nodes) {
      nodes.filter { node ->
        node.childCount > 0 && node.tag != "script" && node.tag != "style" && node.tag != "svg"
      }.map { it.path }.toSet()
    }

  val visibleNodes =
    remember(nodes, collapsedPaths) {
      if (collapsedPaths.isEmpty()) {
        nodes
      } else {
        nodes.filter { node ->
          collapsedPaths.none { collapsed ->
            node.path != collapsed && node.path.startsWith("$collapsed.")
          }
        }
      }
    }

  val showingQueryResults = queryState.executed && selectorQuery.isNotBlank()
  val guideColor = logColors.dividerSubtle
  val selectedBarColor = MaterialTheme.colorScheme.primary

  Column(modifier = modifier.fillMaxSize()) {
    // Soft CSS selector query bar + Expand/Collapse controls
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = dimens.spaceMD, end = 4.dp, top = dimens.spaceXS, bottom = dimens.spaceXS),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(
        modifier = Modifier
          .weight(1f)
          .heightIn(min = dimens.minTouchTarget)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
          .padding(start = dimens.spaceSM, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = AppIcons.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(dimens.iconSM),
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = dimens.spaceXS),
          contentAlignment = Alignment.CenterStart,
        ) {
          if (selectorQuery.isEmpty()) {
            Text(
              text = stringResource(R.string.elements_selector_hint),
              style = LogMonoStyles.logMessage,
              color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          BasicTextField(
            value = selectorQuery,
            onValueChange = onSelectorQueryChange,
            singleLine = true,
            textStyle = LogMonoStyles.logMessage.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onRunSelectorQuery() }),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("elements_selector_input"),
          )
        }
        if (selectorQuery.isNotEmpty()) {
          IconButton(onClick = onClearSelectorQuery) {
            Icon(
              imageVector = AppIcons.Close,
              contentDescription = stringResource(R.string.cd_clear_search),
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(dimens.iconSM),
            )
          }
        }
        IconButton(
          onClick = onRunSelectorQuery,
          enabled = selectorQuery.isNotBlank(),
          modifier = Modifier.testTag("elements_selector_run"),
        ) {
          Icon(
            imageVector = AppIcons.Send,
            contentDescription = stringResource(R.string.elements_selector_run),
            tint =
              if (selectorQuery.isNotBlank()) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.size(dimens.iconSM),
          )
        }
      }

      if (!showingQueryResults && collapsiblePaths.isNotEmpty()) {
        val allCollapsed = collapsedPaths.size >= collapsiblePaths.size
        IconButton(
          onClick = {
            collapsedPaths = if (allCollapsed) emptySet() else collapsiblePaths
          },
          modifier = Modifier.testTag("elements_tree_toggle_all"),
        ) {
          Icon(
            imageVector = if (allCollapsed) AppIcons.ArrowDownS else AppIcons.ArrowUpS,
            contentDescription =
              stringResource(
                if (allCollapsed) R.string.elements_expand_all else R.string.elements_collapse_all,
              ),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimens.iconMD),
          )
        }
      }
    }

    if (showingQueryResults) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = dimens.spaceMD, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(
              if (queryState.error != null) MaterialTheme.colorScheme.error
              else MaterialTheme.colorScheme.primary,
            ),
        )
        Text(
          text =
            queryState.error
              ?: "${stringResource(R.string.elements_selector_matches, queryState.matchCount)} · ${queryState.query}",
          style = LogMonoStyles.logMeta,
          color =
            if (queryState.error != null) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
      }
    }

    HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)

    val displayList = if (showingQueryResults) queryState.results else visibleNodes
    when {
      showingQueryResults && queryState.error != null -> {
        EmptyStateView(
          icon = AppIcons.ErrorWarning,
          title = stringResource(R.string.elements_selector_invalid),
          description = queryState.error,
          modifier = Modifier.weight(1f),
        )
      }
      showingQueryResults && queryState.results.isEmpty() -> {
        EmptyStateView(
          icon = AppIcons.Search,
          title = stringResource(R.string.elements_selector_empty),
          description = stringResource(R.string.elements_selector_empty_desc),
          modifier = Modifier.weight(1f),
        )
      }
      !showingQueryResults && nodes.isEmpty() -> {
        EmptyStateView(
          icon = AppIcons.NodeTree,
          title = stringResource(R.string.elements_tree_empty_title),
          description = stringResource(R.string.elements_tree_empty_desc),
          actionLabel = stringResource(R.string.elements_refresh),
          actionTestTag = "elements_tree_refresh_empty",
          onAction = onRefresh,
          modifier = Modifier.weight(1f),
        )
      }
      else -> {
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
          items(
            items = displayList,
            key = { node -> "${if (showingQueryResults) "q" else "t"}_${node.path}" },
          ) { node ->
            val isSelected = node.path == selectedPath
            val isCollapsed = node.path in collapsedPaths
            val canToggle = !showingQueryResults && node.childCount > 0 &&
              node.tag != "script" && node.tag != "style" && node.tag != "svg"
            val clampedDepth = if (showingQueryResults) 0 else node.depth.coerceAtMost(10)
            val indentDp = clampedDepth * 14

            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = dimens.minTouchTarget)
                  .background(
                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                  )
                  .drawBehind {
                    if (isSelected) {
                      drawRect(
                        color = selectedBarColor,
                        topLeft = Offset.Zero,
                        size = androidx.compose.ui.geometry.Size(2.dp.toPx(), size.height),
                      )
                    }
                    if (!showingQueryResults && clampedDepth > 0) {
                      val baseOffset = 18.dp.toPx()
                      val step = 14.dp.toPx()
                      val stroke = 1.dp.toPx()
                      for (lvl in 1..clampedDepth) {
                        val x = baseOffset + (lvl - 1) * step
                        drawLine(
                          color = guideColor,
                          start = Offset(x, 0f),
                          end = Offset(x, size.height),
                          strokeWidth = stroke,
                        )
                      }
                    }
                  }
                  .clickable { onSelectNode(node.path) }
                  .padding(start = dimens.spaceXS + indentDp.dp, end = dimens.spaceMD),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                if (canToggle) {
                  IconButton(
                    onClick = {
                      collapsedPaths =
                        if (isCollapsed) collapsedPaths - node.path
                        else collapsedPaths + node.path
                    },
                    modifier = Modifier.testTag("dom_toggle_${node.path}"),
                  ) {
                    Icon(
                      imageVector = if (isCollapsed) AppIcons.ArrowRightS else AppIcons.ArrowDownS,
                      contentDescription = stringResource(R.string.cd_toggle_dom_node),
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(dimens.iconSM),
                    )
                  }
                } else {
                  Box(modifier = Modifier.width(12.dp))
                }

                Column(
                  modifier = Modifier
                    .weight(1f)
                    .padding(vertical = dimens.spaceXS),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text(
                      text = "<${node.shortSignature}>",
                      style = LogMonoStyles.badge,
                      color =
                        if (node.isHidden) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.58f)
                        else MaterialTheme.colorScheme.primary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (node.isHidden) {
                      Box(
                        modifier = Modifier
                          .size(7.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.error.copy(alpha = 0.72f)),
                      )
                    } else if (node.childCount > 0 && isCollapsed) {
                      Text(
                        text = "${node.childCount}",
                        style = LogMonoStyles.logMeta,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  if (node.textPreview.isNotBlank()) {
                    Text(
                      text = node.textPreview,
                      style = LogMonoStyles.logMeta,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
              HorizontalDivider(thickness = dimens.borderThin, color = logColors.dividerSubtle)
            }
          }
        }
      }
    }
  }
}
