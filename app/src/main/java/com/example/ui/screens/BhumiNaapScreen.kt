package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.R
import com.example.calculator.AppLanguage
import com.example.tools.BhumiNaapUiState
import com.example.tools.BhumiUnitMeta
import com.example.tools.ToolCategoryDef
import com.example.ui.LocalizedStrings
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay

@Composable
fun BhumiNaapDetailScreen(
  category: ToolCategoryDef,
  language: AppLanguage,
  bhumiState: BhumiNaapUiState,
  isFavorite: Boolean,
  strings: LocalizedStrings,
  onBack: () -> Unit,
  onToggleFavorite: () -> Unit,
  onSelectState: (String) -> Unit,
  onSelectDistrict: (String?) -> Unit,
  onSelectFromUnit: (String) -> Unit,
  onSelectToUnit: (String) -> Unit,
  onSwapUnits: () -> Unit,
  onFromInputChange: (String) -> Unit,
  onToInputChange: (String) -> Unit,
  onCopyResult: (String) -> Unit,
  onSubmitWrongValueReport: (String) -> String,
  modifier: Modifier = Modifier,
) {
  val title = if (language == AppLanguage.HINDI) category.titleHi else category.titleEn
  val selectedState =
    bhumiState.states.firstOrNull { it.id == bhumiState.selectedStateId }
      ?: bhumiState.states.firstOrNull()
  val selectedDistrict =
    selectedState?.districts?.firstOrNull { it.id == bhumiState.selectedDistrictId }

  val fromUnit =
    bhumiState.units.firstOrNull { it.id == bhumiState.fromUnitId } ?: bhumiState.units.first()
  val toUnit =
    bhumiState.units.firstOrNull { it.id == bhumiState.toUnitId } ?: bhumiState.units.last()

  var copiedRecently by remember { mutableStateOf(false) }
  var showReportDialog by remember { mutableStateOf(false) }
  var reportInput by remember { mutableStateOf("") }
  var reportSavedBanner by remember { mutableStateOf(false) }

  LaunchedEffect(copiedRecently) {
    if (copiedRecently) {
      delay(1600L)
      copiedRecently = false
    }
  }
  LaunchedEffect(reportSavedBanner) {
    if (reportSavedBanner) {
      delay(2400L)
      reportSavedBanner = false
    }
  }

  if (showReportDialog) {
    AlertDialog(
      onDismissRequest = { showReportDialog = false },
      title = {
        Text(text = strings.bhumiReportDialogTitle, style = MaterialTheme.typography.titleLarge)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          val locLabel =
            if (language == AppLanguage.HINDI) bhumiState.basedOnHi else bhumiState.basedOnEn
          Text(
            text = "$locLabel • ${bhumiState.formulaText}",
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SpaceGroteskFamily),
            color = MaterialTheme.colorScheme.primary,
          )
          OutlinedTextField(
            value = reportInput,
            onValueChange = { reportInput = it },
            placeholder = { Text(strings.bhumiReportHint) },
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("bhumi_report_input"),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onSubmitWrongValueReport(reportInput)
            reportInput = ""
            showReportDialog = false
            reportSavedBanner = true
          },
          modifier = Modifier.testTag("bhumi_report_confirm_btn"),
        ) {
          Text(strings.bhumiReportSave, style = MaterialTheme.typography.labelLarge)
        }
      },
      dismissButton = {
        TextButton(onClick = { showReportDialog = false }) {
          Text(strings.cancel, style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top bar: Back, Title, Favorite Star
    Row(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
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

    Spacer(modifier = Modifier.height(10.dp))

    Column(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // State & Optional District selection card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (selectedState != null) {
            SelectorDropdownRow(
              label = strings.bhumiStateLabel,
              selectedText =
                if (language == AppLanguage.HINDI) selectedState.nameHi else selectedState.nameEn,
              dropdownTag = "bhumi_state_dropdown",
              items =
                bhumiState.states.map { s ->
                  s.id to (if (language == AppLanguage.HINDI) s.nameHi else s.nameEn)
                },
              onSelect = { id -> onSelectState(id) },
            )

            val districtOptions =
              listOf<Pair<String?, String>>(null to strings.bhumiDistrictDefault) +
                selectedState.districts.map { d ->
                  d.id to (if (language == AppLanguage.HINDI) d.nameHi else d.nameEn)
                }

            val selectedDistrictLabel =
              if (selectedDistrict == null) {
                strings.bhumiDistrictDefault
              } else if (language == AppLanguage.HINDI) {
                selectedDistrict.nameHi
              } else {
                selectedDistrict.nameEn
              }

            SelectorDropdownRow(
              label = strings.bhumiDistrictLabel,
              selectedText = selectedDistrictLabel,
              dropdownTag = "bhumi_district_dropdown",
              items = districtOptions,
              onSelect = onSelectDistrict,
            )
          }

          // Note: "This measurement is based on [state/district]" + Source field
          val basedOnLocation =
            if (language == AppLanguage.HINDI) bhumiState.basedOnHi else bhumiState.basedOnEn
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp).padding(top = 2.dp),
              )
              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "${strings.bhumiBasedOnPrefix} $basedOnLocation",
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.testTag("bhumi_based_on_note"),
                )
                val displaySource =
                  bhumiState.activeSource.ifBlank { strings.bhumiSourceMissing }
                Text(
                  text = "${strings.bhumiSourceLabel}: $displaySource",
                  style = MaterialTheme.typography.bodyMedium,
                  color =
                    if (bhumiState.activeSource.isBlank()) {
                      MaterialTheme.colorScheme.error
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant
                    },
                  modifier = Modifier.testTag("bhumi_source_text"),
                )
              }
            }
          }
        }
      }

      // From card
      BhumiUnitCard(
        label = strings.toolsFrom,
        value = bhumiState.fromInput,
        selectedUnit = fromUnit,
        units = bhumiState.units,
        language = language,
        inputTag = "bhumi_from_input",
        dropdownTag = "bhumi_from_unit_dropdown",
        onValueChange = onFromInputChange,
        onSelectUnit = onSelectFromUnit,
      )

      // Swap button
      FilledTonalIconButton(
        onClick = onSwapUnits,
        shape = CircleShape,
        colors =
          IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
          ),
        modifier = Modifier.testTag("bhumi_swap_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.SwapVert,
          contentDescription = stringResource(R.string.cd_swap_units),
        )
      }

      // To card
      BhumiUnitCard(
        label = strings.toolsTo,
        value = bhumiState.toInput,
        selectedUnit = toUnit,
        units = bhumiState.units,
        language = language,
        inputTag = "bhumi_to_input",
        dropdownTag = "bhumi_to_unit_dropdown",
        onValueChange = onToInputChange,
        onSelectUnit = onSelectToUnit,
      )

      // Live Result + Formula + Copy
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = strings.toolsLiveResult,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )

            FilledTonalButton(
              onClick = {
                if (bhumiState.copyableResult.isNotEmpty()) {
                  onCopyResult(bhumiState.copyableResult)
                  copiedRecently = true
                }
              },
              enabled = bhumiState.copyableResult.isNotEmpty(),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("bhumi_copy_button"),
            ) {
              AnimatedContent(targetState = copiedRecently, label = "bhumi_copy") { copied ->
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
            text = bhumiState.liveResultText,
            style =
              MaterialTheme.typography.displayMedium.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("bhumi_live_result"),
          )

          Spacer(modifier = Modifier.height(10.dp))

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "${strings.toolsFormula}: ${bhumiState.formulaText}",
              style =
                MaterialTheme.typography.bodyMedium.copy(
                  fontFamily = SpaceGroteskFamily,
                  fontWeight = FontWeight.Medium,
                ),
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            )
          }
        }
      }

      // Legal disclaimer card
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.WarningAmber,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = strings.bhumiDisclaimerTitle,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.bhumiDisclaimerBody,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.testTag("bhumi_disclaimer_text"),
            )
          }
        }
      }

      if (reportSavedBanner) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = strings.bhumiReportSaved,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Report wrong value button (offline)
      OutlinedButton(
        onClick = { showReportDialog = true },
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bhumi_report_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.Flag,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (bhumiState.offlineReportCount > 0) {
              "${strings.bhumiReportBtn} (${bhumiState.offlineReportCount})"
            } else {
              strings.bhumiReportBtn
            },
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))
    }
  }
}

@Composable
private fun <T> SelectorDropdownRow(
  label: String,
  selectedText: String,
  dropdownTag: String,
  items: List<Pair<T, String>>,
  onSelect: (T) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Box(modifier = Modifier.fillMaxWidth()) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) { expanded = true }
            .testTag(dropdownTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = selectedText,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        items.forEach { (id, itemLabel) ->
          DropdownMenuItem(
            text = { Text(text = itemLabel, style = MaterialTheme.typography.bodyMedium) },
            onClick = {
              expanded = false
              onSelect(id)
            },
          )
        }
      }
    }
  }
}

@Composable
private fun BhumiUnitCard(
  label: String,
  value: String,
  selectedUnit: BhumiUnitMeta,
  units: List<BhumiUnitMeta>,
  language: AppLanguage,
  inputTag: String,
  dropdownTag: String,
  onValueChange: (String) -> Unit,
  onSelectUnit: (String) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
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
                .clickable(role = Role.Button) { expanded = true }
                .testTag(dropdownTag),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = unitName,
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

          DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.forEach { unit ->
              val itemLabel =
                if (language == AppLanguage.HINDI) {
                  "${unit.nameHi} (${unit.symbol})"
                } else {
                  unit.nameEn
                }
              DropdownMenuItem(
                text = { Text(text = itemLabel, style = MaterialTheme.typography.bodyMedium) },
                onClick = {
                  expanded = false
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
