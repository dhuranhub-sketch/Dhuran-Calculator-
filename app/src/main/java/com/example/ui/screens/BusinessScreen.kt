package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.AppLanguage
import com.example.tools.BusinessToolId
import com.example.tools.BusinessUiState
import com.example.tools.BusinessValidationError
import com.example.tools.ToolCategoryDef
import com.example.tools.ToolsViewModel
import com.example.ui.BusinessStrings
import com.example.ui.LocalizedStrings
import com.example.ui.rememberBusinessStrings
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
fun BusinessScreen(
  category: ToolCategoryDef,
  language: AppLanguage,
  businessState: BusinessUiState,
  isFavorite: Boolean,
  strings: LocalizedStrings,
  toolsViewModel: ToolsViewModel,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val bizStrings = rememberBusinessStrings(language)
  val activeSubTool = businessState.activeTool

  BackHandler(enabled = activeSubTool != null) { toolsViewModel.closeBusinessTool() }

  val headerTitle =
    if (activeSubTool != null) {
      bizStrings.titleFor(activeSubTool)
    } else if (language == AppLanguage.HINDI) {
      category.titleHi
    } else {
      category.titleEn
    }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        IconButton(
          onClick = { toolsViewModel.closeBusinessTool() },
          modifier = Modifier.testTag("converter_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back),
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = headerTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      IconButton(
        onClick = { toolsViewModel.toggleFavorite(category.id) },
        modifier = Modifier.testTag("converter_favorite_button"),
      ) {
        Icon(
          imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
          contentDescription = stringResource(R.string.cd_favorite_tool),
          tint =
            if (isFavorite) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (activeSubTool == null) {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier =
          Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth().testTag("business_grid"),
        contentPadding = PaddingValues(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(items = BusinessToolId.entries, key = { it.name }) { toolId ->
          BusinessToolCard(
            toolId = toolId,
            title = bizStrings.titleFor(toolId),
            subtitle = bizStrings.subtitleFor(toolId),
            onClick = { toolsViewModel.openBusinessTool(toolId) },
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier.weight(1f)
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        when (activeSubTool) {
          BusinessToolId.GST ->
            GstCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
          BusinessToolId.PROFIT_LOSS ->
            ProfitLossCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
          BusinessToolId.DISCOUNT ->
            DiscountCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
          BusinessToolId.PERCENTAGE ->
            PercentageCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
          BusinessToolId.EMI ->
            EmiCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
          BusinessToolId.INTEREST ->
            InterestCalculatorView(
              state = businessState,
              strings = strings,
              biz = bizStrings,
              vm = toolsViewModel,
              onCopy = onCopyResult,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
      }
    }
  }
}

@Composable
private fun BusinessToolCard(
  toolId: BusinessToolId,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 108.dp)
        .clip(RoundedCornerShape(20.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag("biz_card_${toolId.name}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier =
          Modifier.size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = businessIconFor(toolId),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun BusinessModeToggleRow(
  leftLabel: String,
  rightLabel: String,
  leftSelected: Boolean,
  onSelectLeft: () -> Unit,
  onSelectRight: () -> Unit,
  leftTag: String,
  rightTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    ModeTabButton(
      text = leftLabel,
      selected = leftSelected,
      onClick = onSelectLeft,
      modifier = Modifier.weight(1f).testTag(leftTag),
    )
    ModeTabButton(
      text = rightLabel,
      selected = !leftSelected,
      onClick = onSelectRight,
      modifier = Modifier.weight(1f).testTag(rightTag),
    )
  }
}

@Composable
private fun ModeTabButton(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier =
      modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).clickable(
        role = Role.Button,
        onClick = onClick,
      ),
    shape = RoundedCornerShape(10.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0f),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color =
          if (selected) {
            MaterialTheme.colorScheme.onPrimary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun BusinessNumberField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  tag: String,
  suffixText: String? = null,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    textStyle =
      MaterialTheme.typography.titleLarge.copy(
        fontFamily = SpaceGroteskFamily,
        fontWeight = FontWeight.SemiBold,
      ),
    suffix = suffixText?.let { { Text(it) } },
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    shape = RoundedCornerShape(14.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      ),
    modifier = modifier.fillMaxWidth().testTag(tag),
  )
}

@Composable
fun BusinessValidationErrorCard(
  error: BusinessValidationError,
  biz: BusinessStrings,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().testTag("biz_validation_error"),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.ErrorOutline,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(20.dp),
      )
      Text(
        text = biz.errorMessage(error),
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = MaterialTheme.colorScheme.error,
      )
    }
  }
}

@Composable
fun BusinessResultCard(
  primaryLabel: String,
  primaryValue: String,
  copyableValue: String,
  formulaText: String,
  strings: LocalizedStrings,
  onCopy: (String) -> Unit,
  resultTag: String,
  copyTag: String,
  metrics: List<Pair<String, String>> = emptyList(),
  badgeText: String? = null,
) {
  var copiedRecently by remember { mutableStateOf(false) }
  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1600L)
      copiedRecently = false
    }
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = primaryLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          if (badgeText != null) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
        }

        FilledTonalButton(
          onClick = {
            if (copyableValue.isNotEmpty()) {
              onCopy(copyableValue)
              copiedRecently = true
            }
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag(copyTag),
        ) {
          AnimatedContent(targetState = copiedRecently, label = "biz_copy") { copied ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (copied) strings.copied else strings.copy,
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = primaryValue,
        style =
          MaterialTheme.typography.displayMedium.copy(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 36.sp,
          ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.testTag(resultTag),
      )

      if (metrics.isNotEmpty()) {
        Spacer(modifier = Modifier.height(12.dp))
        metrics.chunked(2).forEachIndexed { idx, rowMetrics ->
          if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowMetrics.forEach { (mLabel, mVal) ->
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                  Text(
                    text = mLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(
                    text = mVal,
                    style =
                      MaterialTheme.typography.titleMedium.copy(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.SemiBold,
                      ),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "${strings.toolsFormula}: $formulaText",
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SpaceGroteskFamily),
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        )
      }
    }
  }
}

fun businessIconFor(id: BusinessToolId): ImageVector =
  when (id) {
    BusinessToolId.GST -> Icons.Outlined.Receipt
    BusinessToolId.PROFIT_LOSS -> Icons.AutoMirrored.Outlined.TrendingUp
    BusinessToolId.DISCOUNT -> Icons.Outlined.LocalOffer
    BusinessToolId.PERCENTAGE -> Icons.Outlined.Percent
    BusinessToolId.EMI -> Icons.Outlined.AccountBalance
    BusinessToolId.INTEREST -> Icons.Outlined.Savings
  }
