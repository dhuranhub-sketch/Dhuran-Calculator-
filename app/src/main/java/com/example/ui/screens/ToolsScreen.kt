package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AspectRatio
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.AppLanguage
import com.example.calculator.CalculatorUiState
import com.example.tools.BusinessToolId
import com.example.tools.ConversionData
import com.example.tools.ToolCategoryDef
import com.example.tools.ToolCategoryId
import com.example.tools.ToolsUiState
import com.example.tools.ToolsViewModel
import com.example.ui.LocalizedStrings
import com.example.ui.rememberBusinessStrings

@Composable
fun ToolsScreen(
  appUiState: CalculatorUiState,
  toolsState: ToolsUiState,
  strings: LocalizedStrings,
  toolsViewModel: ToolsViewModel,
  onToggleLanguage: () -> Unit,
  onToggleTheme: () -> Unit,
  onCopyText: (String) -> Unit,
  onBackToCalculator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeId = toolsState.activeCategory
  BackHandler(enabled = activeId != null) { toolsViewModel.closeTool() }

  if (activeId != null) {
    val category = remember(activeId) { ConversionData.findCategory(activeId) }
    val isFavorite = activeId in toolsState.favoriteToolIds

    when {
      category.isBhumiNaap ->
        BhumiNaapDetailScreen(
          category = category,
          language = appUiState.language,
          bhumiState = toolsState.bhumiNaap,
          isFavorite = isFavorite,
          strings = strings,
          onBack = toolsViewModel::closeTool,
          onToggleFavorite = { toolsViewModel.toggleFavorite(activeId) },
          onSelectState = toolsViewModel::selectBhumiState,
          onSelectDistrict = toolsViewModel::selectBhumiDistrict,
          onSelectFromUnit = toolsViewModel::selectBhumiFromUnit,
          onSelectToUnit = toolsViewModel::selectBhumiToUnit,
          onSwapUnits = toolsViewModel::swapBhumiUnits,
          onFromInputChange = toolsViewModel::onBhumiFromInputChange,
          onToInputChange = toolsViewModel::onBhumiToInputChange,
          onCopyResult = onCopyText,
          onSubmitWrongValueReport = toolsViewModel::submitBhumiWrongValueReport,
          modifier = modifier,
        )
      category.isBusiness ->
        BusinessScreen(
          category = category,
          language = appUiState.language,
          businessState = toolsState.business,
          isFavorite = isFavorite,
          strings = strings,
          toolsViewModel = toolsViewModel,
          onCopyResult = onCopyText,
          modifier = modifier,
        )
      category.isTip ->
        TipCalculatorDetailScreen(
          category = category,
          language = appUiState.language,
          toolsState = toolsState,
          isFavorite = isFavorite,
          strings = strings,
          onBack = toolsViewModel::closeTool,
          onToggleFavorite = { toolsViewModel.toggleFavorite(activeId) },
          onBillChange = toolsViewModel::onTipBillChange,
          onPercentChange = toolsViewModel::onTipPercentChange,
          onPeopleChange = toolsViewModel::setTipPeople,
          onCopyResult = onCopyText,
          modifier = modifier,
        )
      else ->
        UnitConverterDetailScreen(
          category = category,
          language = appUiState.language,
          toolsState = toolsState,
          isFavorite = isFavorite,
          strings = strings,
          onBack = toolsViewModel::closeTool,
          onToggleFavorite = { toolsViewModel.toggleFavorite(activeId) },
          onFromInputChange = toolsViewModel::onFromInputChange,
          onToInputChange = toolsViewModel::onToInputChange,
          onSelectFromUnit = toolsViewModel::selectFromUnit,
          onSelectToUnit = toolsViewModel::selectToUnit,
          onSwapUnits = toolsViewModel::swapUnits,
          onCopyResult = onCopyText,
          modifier = modifier,
        )
    }
    return
  }

  val filteredCategories =
    remember(toolsState.searchQuery) {
      val q = toolsState.searchQuery.trim().lowercase()
      if (q.isEmpty()) {
        ConversionData.categories
      } else {
        val businessKeywords =
          listOf(
            "gst",
            "cgst",
            "sgst",
            "profit",
            "loss",
            "margin",
            "markup",
            "discount",
            "percent",
            "percentage",
            "emi",
            "loan",
            "amortization",
            "interest",
            "simple",
            "compound",
            "जीएसटी",
            "लाभ",
            "हानि",
            "मार्जिन",
            "मार्कअप",
            "छूट",
            "प्रतिशत",
            "ईएमआई",
            "ब्याज",
          )
        ConversionData.categories.filter { cat ->
          cat.titleEn.lowercase().contains(q) ||
            cat.titleHi.lowercase().contains(q) ||
            cat.subtitleEn.lowercase().contains(q) ||
            cat.subtitleHi.lowercase().contains(q) ||
            (cat.isBusiness && businessKeywords.any { it.contains(q) || q.contains(it) }) ||
            cat.units.any { u ->
              u.symbol.lowercase().contains(q) ||
                u.nameEn.lowercase().contains(q) ||
                u.nameHi.lowercase().contains(q)
            }
        }
      }
    }

  val recentCategories =
    remember(toolsState.recentToolIds) {
      toolsState.recentToolIds.map { ConversionData.findCategory(it) }
    }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    CalculatorTopBar(
      title = strings.appTitle,
      language = appUiState.language,
      isDarkTheme = appUiState.isDarkTheme,
      onToggleLanguage = onToggleLanguage,
      onToggleTheme = onToggleTheme,
      onBack = onBackToCalculator,
      backTag = "tools_back_button",
      backContentDescription = strings.backToCalculator,
      modifier = Modifier.widthIn(max = 680.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Search bar
    OutlinedTextField(
      value = toolsState.searchQuery,
      onValueChange = toolsViewModel::updateSearchQuery,
      singleLine = true,
      placeholder = {
        Text(
          text = strings.toolsSearchHint,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Outlined.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingIcon = {
        if (toolsState.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { toolsViewModel.updateSearchQuery("") },
            modifier = Modifier.testTag("tools_search_clear"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Close,
              contentDescription = stringResource(R.string.cd_clear_search),
            )
          }
        }
      },
      shape = RoundedCornerShape(16.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth().testTag("tools_search_input"),
    )

    Spacer(modifier = Modifier.height(10.dp))

    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth().testTag("tools_grid"),
      contentPadding = PaddingValues(bottom = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      if (toolsState.searchQuery.isBlank()) {
        item(span = { GridItemSpan(2) }, key = "recent_and_business_quick_access") {
          val bizStrings = rememberBusinessStrings(appUiState.language)
          Column(modifier = Modifier.fillMaxWidth()) {
            if (recentCategories.isNotEmpty()) {
              Text(
                text = strings.toolsRecent,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
              )
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().testTag("recent_tools_row"),
              ) {
                items(items = recentCategories, key = { "recent_${it.id.name}" }) { cat ->
                  RecentToolChip(
                    category = cat,
                    language = appUiState.language,
                    onClick = { toolsViewModel.openTool(cat.id) },
                  )
                }
              }
              Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
              text = bizStrings.quickAccessTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 2.dp, bottom = 6.dp),
            )
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().testTag("business_quick_access_row"),
            ) {
              items(items = BusinessToolId.entries, key = { "biz_quick_${it.name}" }) { bizId ->
                BusinessQuickChip(
                  toolId = bizId,
                  label = bizStrings.titleFor(bizId),
                  onClick = { toolsViewModel.openBusinessTool(bizId) },
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = strings.toolsCategories,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(start = 2.dp),
            )
          }
        }
      }

      if (filteredCategories.isEmpty()) {
        item(span = { GridItemSpan(2) }, key = "empty_search") {
          Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.toolsNoResults,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(items = filteredCategories, key = { it.id.name }) { category ->
          ToolCategoryCard(
            category = category,
            language = appUiState.language,
            isFavorite = category.id in toolsState.favoriteToolIds,
            comingSoonBadge = strings.placeholderBadge,
            onClick = { toolsViewModel.openTool(category.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun BusinessQuickChip(
  toolId: BusinessToolId,
  label: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag("biz_quick_${toolId.name}"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = businessIconFor(toolId),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun RecentToolChip(
  category: ToolCategoryDef,
  language: AppLanguage,
  onClick: () -> Unit,
) {
  val label = if (language == AppLanguage.HINDI) category.titleHi else category.titleEn
  Surface(
    modifier =
      Modifier.heightIn(min = 48.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag("recent_tool_${category.id.name}"),
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = toolIconFor(category.id),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ToolCategoryCard(
  category: ToolCategoryDef,
  language: AppLanguage,
  isFavorite: Boolean,
  comingSoonBadge: String,
  onClick: () -> Unit,
) {
  val title = if (language == AppLanguage.HINDI) category.titleHi else category.titleEn
  val subtitle = if (language == AppLanguage.HINDI) category.subtitleHi else category.subtitleEn

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 108.dp)
        .clip(RoundedCornerShape(20.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag("tool_card_${category.id.name}"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = toolIconFor(category.id),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (category.isPlaceholder) {
            Surface(
              shape = RoundedCornerShape(50),
              color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
              Text(
                text = comingSoonBadge,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          if (isFavorite) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Rounded.Star,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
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

fun toolIconFor(id: ToolCategoryId): ImageVector =
  when (id) {
    ToolCategoryId.BHUMI_NAAP -> Icons.Outlined.Landscape
    ToolCategoryId.BUSINESS -> Icons.Outlined.BusinessCenter
    ToolCategoryId.LENGTH -> Icons.Outlined.Straighten
    ToolCategoryId.AREA -> Icons.Outlined.AspectRatio
    ToolCategoryId.MASS -> Icons.Outlined.Scale
    ToolCategoryId.VOLUME -> Icons.Outlined.LocalDrink
    ToolCategoryId.TEMPERATURE -> Icons.Outlined.Thermostat
    ToolCategoryId.SPEED -> Icons.Outlined.Speed
    ToolCategoryId.TIME -> Icons.Outlined.AccessTime
    ToolCategoryId.DATA -> Icons.Outlined.Storage
    ToolCategoryId.TIP -> Icons.AutoMirrored.Outlined.ReceiptLong
  }
