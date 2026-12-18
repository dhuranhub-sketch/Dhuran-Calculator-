package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import com.example.tools.ToolCategoryDef
import com.example.tools.ToolsUiState
import com.example.tools.UnitDef
import com.example.ui.LocalizedStrings
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
private fun ToolDetailTopBar(
  title: String,
  isFavorite: Boolean,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      IconButton(
        onClick = onBack,
        modifier = Modifier.testTag("converter_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(
      onClick = onToggleFavorite,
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
}

@Composable
fun UnitConverterDetailScreen(
  category: ToolCategoryDef,
  language: AppLanguage,
  toolsState: ToolsUiState,
  isFavorite: Boolean,
  strings: LocalizedStrings,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onFromInputChange: (String) -> Unit,
  onToInputChange: (String) -> Unit,
  onSelectFromUnit: (String) -> Unit,
  onSelectToUnit: (String) -> Unit,
  onSwapUnits: () -> Unit,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val title = if (language == AppLanguage.HINDI) category.titleHi else category.titleEn
  val fromUnit =
    category.units.firstOrNull { it.id == toolsState.fromUnitId } ?: category.units.first()
  val toUnit = category.units.firstOrNull { it.id == toolsState.toUnitId } ?: category.units.last()

  var copiedRecently by remember { mutableStateOf(false) }
  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1600L)
      copiedRecently = false
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    ToolDetailTopBar(
      title = title,
      isFavorite = isFavorite,
      onBack = onBack,
      onToggleFavorite = onToggleFavorite,
      modifier = Modifier.widthIn(max = 600.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    Column(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // From card
      ConverterValueCard(
        label = strings.toolsFrom,
        value = toolsState.fromInput,
        selectedUnit = fromUnit,
        units = category.units,
        language = language,
        inputTag = "from_value_input",
        dropdownTag = "from_unit_dropdown",
        onValueChange = onFromInputChange,
        onSelectUnit = onSelectFromUnit,
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Swap button
      FilledTonalIconButton(
        onClick = onSwapUnits,
        shape = CircleShape,
        colors =
          IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
          ),
        modifier = Modifier.testTag("swap_units_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.SwapVert,
          contentDescription = stringResource(R.string.cd_swap_units),
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      // To card
      ConverterValueCard(
        label = strings.toolsTo,
        value = toolsState.toInput,
        selectedUnit = toUnit,
        units = category.units,
        language = language,
        inputTag = "to_value_input",
        dropdownTag = "to_unit_dropdown",
        onValueChange = onToInputChange,
        onSelectUnit = onSelectToUnit,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Live Result, Formula & Copy card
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
            Text(
              text = strings.toolsLiveResult,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )

            FilledTonalButton(
              onClick = {
                if (toolsState.copyableResult.isNotEmpty()) {
                  onCopyResult(toolsState.copyableResult)
                  copiedRecently = true
                }
              },
              enabled = toolsState.copyableResult.isNotEmpty(),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("converter_copy_button"),
            ) {
              AnimatedContent(targetState = copiedRecently, label = "converter_copy") { copied ->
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

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = toolsState.liveResultText,
            style =
              MaterialTheme.typography.displayMedium.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("converter_live_result"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${strings.toolsFormula}: ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = toolsState.formulaText,
                style =
                  MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Medium,
                  ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("converter_formula_text"),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ConverterValueCard(
  label: String,
  value: String,
  selectedUnit: UnitDef,
  units: List<UnitDef>,
  language: AppLanguage,
  inputTag: String,
  dropdownTag: String,
  onValueChange: (String) -> Unit,
  onSelectUnit: (String) -> Unit,
) {
  var dropdownExpanded by remember { mutableStateOf(false) }
  val unitName = if (language == AppLanguage.HINDI) selectedUnit.nameHi else selectedUnit.nameEn

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )

        Box {
          Surface(
            modifier =
              Modifier.heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(role = Role.Button) { dropdownExpanded = true }
                .testTag(dropdownTag),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${selectedUnit.symbol} · $unitName",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }
          }

          DropdownMenu(
            expanded = dropdownExpanded,
            onDismissRequest = { dropdownExpanded = false },
          ) {
            units.forEach { unit ->
              val itemName = if (language == AppLanguage.HINDI) unit.nameHi else unit.nameEn
              DropdownMenuItem(
                text = {
                  Text(
                    text = "${unit.symbol} — $itemName",
                    style = MaterialTheme.typography.bodyMedium,
                  )
                },
                onClick = {
                  dropdownExpanded = false
                  onSelectUnit(unit.id)
                },
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle =
          MaterialTheme.typography.headlineSmall.copy(
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.SemiBold,
          ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        suffix = {
          Text(
            text = selectedUnit.symbol,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
          ),
        modifier = Modifier.fillMaxWidth().testTag(inputTag),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TipCalculatorDetailScreen(
  category: ToolCategoryDef,
  language: AppLanguage,
  toolsState: ToolsUiState,
  isFavorite: Boolean,
  strings: LocalizedStrings,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onBillChange: (String) -> Unit,
  onPercentChange: (String) -> Unit,
  onPeopleChange: (Int) -> Unit,
  onCopyResult: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val title = if (language == AppLanguage.HINDI) category.titleHi else category.titleEn
  val tipCalc = toolsState.tipCalculation
  val presetTips = listOf("10", "12", "15", "18", "20")

  var copiedRecently by remember { mutableStateOf(false) }
  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1600L)
      copiedRecently = false
    }
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    ToolDetailTopBar(
      title = title,
      isFavorite = isFavorite,
      onBack = onBack,
      onToggleFavorite = onToggleFavorite,
      modifier = Modifier.widthIn(max = 600.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    Column(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          OutlinedTextField(
            value = toolsState.tipBillInput,
            onValueChange = onBillChange,
            label = { Text(strings.tipBillLabel) },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.headlineSmall.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("tip_bill_input"),
          )

          OutlinedTextField(
            value = toolsState.tipPercentInput,
            onValueChange = onPercentChange,
            label = { Text(strings.tipPercentLabel) },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            suffix = { Text("%") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("tip_percent_input"),
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            presetTips.forEach { preset ->
              val selected = toolsState.tipPercentInput == preset
              Surface(
                modifier =
                  Modifier.heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button) { onPercentChange(preset) }
                    .testTag("tip_preset_$preset"),
                shape = RoundedCornerShape(12.dp),
                color =
                  if (selected) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.surfaceVariant
                  },
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = "$preset%",
                    style = MaterialTheme.typography.labelLarge,
                    color =
                      if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                      } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                      },
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.tipPeopleLabel,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
              FilledTonalIconButton(
                onClick = { onPeopleChange(toolsState.tipPeopleCount - 1) },
                enabled = toolsState.tipPeopleCount > 1,
                modifier = Modifier.testTag("tip_people_minus"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Remove,
                  contentDescription = stringResource(R.string.cd_decrease_people),
                )
              }

              Text(
                text = toolsState.tipPeopleCount.toString(),
                style =
                  MaterialTheme.typography.titleLarge.copy(
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp).testTag("tip_people_count"),
              )

              FilledTonalIconButton(
                onClick = { onPeopleChange(toolsState.tipPeopleCount + 1) },
                modifier = Modifier.testTag("tip_people_plus"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = stringResource(R.string.cd_increase_people),
                )
              }
            }
          }
        }
      }

      // Live result card
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.tipPerPerson,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )

            FilledTonalButton(
              onClick = {
                onCopyResult(tipCalc.perPersonPlain)
                copiedRecently = true
              },
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("tip_copy_button"),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector =
                    if (copiedRecently) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (copiedRecently) strings.copied else strings.copy,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Text(
            text = tipCalc.perPersonFormatted,
            style =
              MaterialTheme.typography.displayMedium.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 38.sp,
              ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("tip_per_person_result"),
          )

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SummaryMetricBox(
              label = strings.tipTotalTip,
              value = tipCalc.tipAmountFormatted,
              modifier = Modifier.weight(1f),
            )
            SummaryMetricBox(
              label = strings.tipTotalBill,
              value = tipCalc.totalAmountFormatted,
              modifier = Modifier.weight(1f),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "${strings.toolsFormula}: ${tipCalc.formulaText}",
              style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SpaceGroteskFamily),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SummaryMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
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
