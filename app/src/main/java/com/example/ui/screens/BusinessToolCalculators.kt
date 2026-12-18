package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tools.BusinessEval
import com.example.tools.BusinessUiState
import com.example.tools.CompoundFrequency
import com.example.tools.GstMode
import com.example.tools.InterestMode
import com.example.tools.PercentageSubMode
import com.example.tools.TenureUnit
import com.example.tools.ToolsViewModel
import com.example.ui.BusinessStrings
import com.example.ui.LocalizedStrings
import com.example.ui.theme.SpaceGroteskFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GstCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  val presetRates = listOf("5", "12", "18", "28")

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessModeToggleRow(
        leftLabel = biz.gstAdd,
        rightLabel = biz.gstRemove,
        leftSelected = state.gstMode == GstMode.ADD,
        onSelectLeft = { vm.setGstMode(GstMode.ADD) },
        onSelectRight = { vm.setGstMode(GstMode.REMOVE) },
        leftTag = "gst_mode_add",
        rightTag = "gst_mode_remove",
      )

      BusinessNumberField(
        label = biz.gstAmount,
        value = state.gstAmount,
        onValueChange = vm::onGstAmountChange,
        tag = "gst_amount_input",
      )

      BusinessNumberField(
        label = biz.gstRate,
        value = state.gstRate,
        onValueChange = vm::onGstRateChange,
        tag = "gst_rate_input",
        suffixText = "%",
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presetRates.forEach { preset ->
          PresetChip(
            text = "$preset%",
            selected = state.gstRate == preset,
            tag = "gst_preset_$preset",
            onClick = { vm.onGstRateChange(preset) },
          )
        }
      }
    }
  }

  when (val eval = state.gstResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      BusinessResultCard(
        primaryLabel = if (state.gstMode == GstMode.ADD) biz.gstTotalAmount else biz.gstNet,
        primaryValue = if (state.gstMode == GstMode.ADD) res.totalAmount else res.netAmount,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "gst_result_text",
        copyTag = "gst_copy_button",
        metrics =
          listOf(
            biz.gstNet to res.netAmount,
            biz.gstTotalGst to res.gstAmount,
            biz.gstCgst to res.cgstAmount,
            biz.gstSgst to res.sgstAmount,
          ),
      )
    }
  }
}

@Composable
fun ProfitLossCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessNumberField(
        label = biz.plCp,
        value = state.costPrice,
        onValueChange = vm::onCostPriceChange,
        tag = "pl_cp_input",
      )
      BusinessNumberField(
        label = biz.plSp,
        value = state.sellingPrice,
        onValueChange = vm::onSellingPriceChange,
        tag = "pl_sp_input",
      )
    }
  }

  when (val eval = state.profitLossResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      val statusLabel =
        when {
          res.isBreakEven -> biz.plBreakEven
          res.isProfit -> biz.plProfit
          else -> biz.plLoss
        }
      BusinessResultCard(
        primaryLabel = statusLabel,
        primaryValue = res.diffAmount,
        badgeText = res.profitLossPercent,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "pl_result_text",
        copyTag = "pl_copy_button",
        metrics =
          listOf(
            biz.plMargin to res.marginPercent,
            biz.plMarkup to res.markupPercent,
          ),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscountCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  val presets = listOf("10", "20", "30", "50")

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessNumberField(
        label = biz.discountPrice,
        value = state.discountPrice,
        onValueChange = vm::onDiscountPriceChange,
        tag = "discount_price_input",
      )
      BusinessNumberField(
        label = biz.discountRate,
        value = state.discountPercent,
        onValueChange = vm::onDiscountPercentChange,
        tag = "discount_percent_input",
        suffixText = "%",
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.forEach { preset ->
          PresetChip(
            text = "$preset%",
            selected = state.discountPercent == preset,
            tag = "discount_preset_$preset",
            onClick = { vm.onDiscountPercentChange(preset) },
          )
        }
      }
    }
  }

  when (val eval = state.discountResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      BusinessResultCard(
        primaryLabel = biz.discountFinal,
        primaryValue = res.finalPrice,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "discount_result_text",
        copyTag = "discount_copy_button",
        metrics = listOf(biz.discountSaved to res.savedAmount),
      )
    }
  }
}

@Composable
fun PercentageCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessModeToggleRow(
        leftLabel = biz.pctXOfY,
        rightLabel = biz.pctChange,
        leftSelected = state.percentageSubMode == PercentageSubMode.X_PERCENT_OF_Y,
        onSelectLeft = { vm.setPercentageSubMode(PercentageSubMode.X_PERCENT_OF_Y) },
        onSelectRight = { vm.setPercentageSubMode(PercentageSubMode.PERCENT_CHANGE) },
        leftTag = "pct_mode_x_of_y",
        rightTag = "pct_mode_change",
      )

      BusinessNumberField(
        label =
          if (state.percentageSubMode == PercentageSubMode.X_PERCENT_OF_Y) biz.pctX else biz.pctOld,
        value = state.percentFirst,
        onValueChange = vm::onPercentFirstChange,
        tag = "pct_first_input",
        suffixText =
          if (state.percentageSubMode == PercentageSubMode.X_PERCENT_OF_Y) "%" else null,
      )
      BusinessNumberField(
        label =
          if (state.percentageSubMode == PercentageSubMode.X_PERCENT_OF_Y) biz.pctY else biz.pctNew,
        value = state.percentSecond,
        onValueChange = vm::onPercentSecondChange,
        tag = "pct_second_input",
      )
    }
  }

  when (val eval = state.percentageResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      val badge =
        when (res.isIncrease) {
          true -> biz.pctIncrease
          false -> biz.pctDecrease
          null -> null
        }
      BusinessResultCard(
        primaryLabel =
          if (state.percentageSubMode == PercentageSubMode.X_PERCENT_OF_Y) biz.pctXOfY
          else biz.pctChange,
        primaryValue = res.primaryResult,
        badgeText = badge,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "pct_result_text",
        copyTag = "pct_copy_button",
      )
    }
  }
}

@Composable
fun EmiCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessNumberField(
        label = biz.emiPrincipal,
        value = state.emiPrincipal,
        onValueChange = vm::onEmiPrincipalChange,
        tag = "emi_principal_input",
      )
      BusinessNumberField(
        label = biz.emiRate,
        value = state.emiRate,
        onValueChange = vm::onEmiRateChange,
        tag = "emi_rate_input",
        suffixText = "%",
      )
      BusinessNumberField(
        label = biz.emiTenure,
        value = state.emiTenure,
        onValueChange = vm::onEmiTenureChange,
        tag = "emi_tenure_input",
      )
      BusinessModeToggleRow(
        leftLabel = biz.emiMonths,
        rightLabel = biz.emiYears,
        leftSelected = state.emiTenureUnit == TenureUnit.MONTHS,
        onSelectLeft = { vm.setEmiTenureUnit(TenureUnit.MONTHS) },
        onSelectRight = { vm.setEmiTenureUnit(TenureUnit.YEARS) },
        leftTag = "emi_unit_months",
        rightTag = "emi_unit_years",
      )
    }
  }

  when (val eval = state.emiResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      BusinessResultCard(
        primaryLabel = biz.emiMonthly,
        primaryValue = res.monthlyEmi,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "emi_result_text",
        copyTag = "emi_copy_button",
        metrics =
          listOf(
            biz.emiTotalInterest to res.totalInterest,
            biz.emiTotalPayment to res.totalPayment,
          ),
      )

      // Monthly Amortization Table
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp,
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Text(
            text = biz.emiScheduleTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(10.dp))

          // Table header
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                .padding(horizontal = 8.dp, vertical = 8.dp),
          ) {
            Text(
              text = biz.emiColMo,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(0.14f),
            )
            Text(
              text = biz.emiColPrin,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(0.28f),
            )
            Text(
              text = biz.emiColInt,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(0.26f),
            )
            Text(
              text = biz.emiColBal,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(0.32f),
            )
          }

          LazyColumn(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 120.dp, max = 300.dp)
                .testTag("emi_amortization_table"),
          ) {
            itemsIndexed(items = res.schedule, key = { _, row -> row.month }) { idx, row ->
              if (idx > 0) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
              }
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = row.month.toString(),
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontFamily = SpaceGroteskFamily,
                      fontWeight = FontWeight.Medium,
                    ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  modifier = Modifier.weight(0.14f),
                )
                Text(
                  text = row.principal,
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFamily),
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.End,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(0.28f),
                )
                Text(
                  text = row.interest,
                  style = MaterialTheme.typography.labelLarge.copy(fontFamily = SpaceGroteskFamily),
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.End,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(0.26f),
                )
                Text(
                  text = row.balance,
                  style =
                    MaterialTheme.typography.labelLarge.copy(
                      fontFamily = SpaceGroteskFamily,
                      fontWeight = FontWeight.SemiBold,
                    ),
                  color = MaterialTheme.colorScheme.onSurface,
                  textAlign = TextAlign.End,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(0.32f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun InterestCalculatorView(
  state: BusinessUiState,
  strings: LocalizedStrings,
  biz: BusinessStrings,
  vm: ToolsViewModel,
  onCopy: (String) -> Unit,
) {
  var freqExpanded by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      BusinessModeToggleRow(
        leftLabel = biz.intSimple,
        rightLabel = biz.intCompound,
        leftSelected = state.interestMode == InterestMode.SIMPLE,
        onSelectLeft = { vm.setInterestMode(InterestMode.SIMPLE) },
        onSelectRight = { vm.setInterestMode(InterestMode.COMPOUND) },
        leftTag = "interest_mode_simple",
        rightTag = "interest_mode_compound",
      )

      BusinessNumberField(
        label = biz.emiPrincipal,
        value = state.interestPrincipal,
        onValueChange = vm::onInterestPrincipalChange,
        tag = "interest_principal_input",
      )
      BusinessNumberField(
        label = biz.emiRate,
        value = state.interestRate,
        onValueChange = vm::onInterestRateChange,
        tag = "interest_rate_input",
        suffixText = "%",
      )
      BusinessNumberField(
        label = biz.intYears,
        value = state.interestYears,
        onValueChange = vm::onInterestYearsChange,
        tag = "interest_years_input",
      )

      if (state.interestMode == InterestMode.COMPOUND) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = biz.intFreq,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Box {
            Surface(
              modifier =
                Modifier.heightIn(min = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable(role = Role.Button) { freqExpanded = true }
                  .testTag("interest_freq_dropdown"),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = biz.freqLabel(state.compoundFrequency),
                  style = MaterialTheme.typography.labelLarge,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Icon(
                  imageVector = Icons.Rounded.ArrowDropDown,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
            DropdownMenu(expanded = freqExpanded, onDismissRequest = { freqExpanded = false }) {
              CompoundFrequency.entries.forEach { freq ->
                DropdownMenuItem(
                  text = { Text(biz.freqLabel(freq)) },
                  onClick = {
                    freqExpanded = false
                    vm.setCompoundFrequency(freq)
                  },
                )
              }
            }
          }
        }
      }
    }
  }

  when (val eval = state.interestResult) {
    is BusinessEval.Invalid -> BusinessValidationErrorCard(eval.error, biz)
    is BusinessEval.Valid -> {
      val res = eval.data
      BusinessResultCard(
        primaryLabel = biz.intEarned,
        primaryValue = res.interestAmount,
        copyableValue = res.copyableValue,
        formulaText = res.formulaText,
        strings = strings,
        onCopy = onCopy,
        resultTag = "interest_result_text",
        copyTag = "interest_copy_button",
        metrics = listOf(biz.gstTotalAmount to res.totalAmount),
      )
    }
  }
}

@Composable
private fun PresetChip(
  text: String,
  selected: Boolean,
  tag: String,
  onClick: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(role = Role.Button, onClick = onClick)
        .testTag(tag),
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
        text = text,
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
