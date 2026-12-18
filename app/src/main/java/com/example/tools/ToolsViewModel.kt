package com.example.tools

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ToolPreferencesStore
import java.math.BigDecimal
import java.math.RoundingMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ConverterEditSide {
  FROM,
  TO,
}

data class TipCalculation(
  val billAmount: BigDecimal = BigDecimal.ZERO,
  val tipPercent: BigDecimal = BigDecimal.ZERO,
  val peopleCount: Int = 1,
  val tipAmountFormatted: String = "0",
  val totalAmountFormatted: String = "0",
  val perPersonFormatted: String = "0",
  val perPersonPlain: String = "0",
  val formulaText: String = "",
)

data class BhumiNaapUiState(
  val units: List<BhumiUnitMeta> = emptyList(),
  val states: List<BhumiStateConfig> = emptyList(),
  val selectedStateId: String = "",
  val selectedDistrictId: String? = null,
  val fromUnitId: String = "bigha",
  val toUnitId: String = "sq_ft",
  val fromInput: String = "1",
  val toInput: String = "",
  val lastEditedSide: ConverterEditSide = ConverterEditSide.FROM,
  val liveResultText: String = "",
  val copyableResult: String = "",
  val formulaText: String = "",
  val activeSource: String = "",
  val basedOnEn: String = "",
  val basedOnHi: String = "",
  val offlineReportCount: Int = 0,
)

data class BusinessUiState(
  val activeTool: BusinessToolId? = null,
  // GST
  val gstAmount: String = "1000",
  val gstRate: String = "18",
  val gstMode: GstMode = GstMode.ADD,
  val gstResult: BusinessEval<GstResult> = BusinessEngine.calculateGst("1000", "18", GstMode.ADD),
  // Profit / Loss / Margin / Markup
  val costPrice: String = "800",
  val sellingPrice: String = "1000",
  val profitLossResult: BusinessEval<ProfitLossResult> =
    BusinessEngine.calculateProfitLoss("800", "1000"),
  // Discount
  val discountPrice: String = "1500",
  val discountPercent: String = "20",
  val discountResult: BusinessEval<DiscountResult> =
    BusinessEngine.calculateDiscount("1500", "20"),
  // Percentage
  val percentageSubMode: PercentageSubMode = PercentageSubMode.X_PERCENT_OF_Y,
  val percentFirst: String = "15",
  val percentSecond: String = "200",
  val percentageResult: BusinessEval<PercentageResult> =
    BusinessEngine.calculatePercentage("15", "200", PercentageSubMode.X_PERCENT_OF_Y),
  // EMI
  val emiPrincipal: String = "500000",
  val emiRate: String = "9",
  val emiTenure: String = "12",
  val emiTenureUnit: TenureUnit = TenureUnit.MONTHS,
  val emiResult: BusinessEval<EmiResult> =
    BusinessEngine.calculateEmi("500000", "9", "12", TenureUnit.MONTHS),
  // Interest
  val interestPrincipal: String = "10000",
  val interestRate: String = "8",
  val interestYears: String = "3",
  val interestMode: InterestMode = InterestMode.SIMPLE,
  val compoundFrequency: CompoundFrequency = CompoundFrequency.YEARLY,
  val interestResult: BusinessEval<InterestResult> =
    BusinessEngine.calculateInterest(
      "10000",
      "8",
      "3",
      InterestMode.SIMPLE,
      CompoundFrequency.YEARLY,
    ),
)

data class ToolsUiState(
  val searchQuery: String = "",
  val recentToolIds: List<ToolCategoryId> = emptyList(),
  val favoriteToolIds: Set<ToolCategoryId> = emptySet(),
  val activeCategory: ToolCategoryId? = null,
  // Unit converter state
  val fromUnitId: String = "m",
  val toUnitId: String = "cm",
  val fromInput: String = "1",
  val toInput: String = "100",
  val lastEditedSide: ConverterEditSide = ConverterEditSide.FROM,
  val liveResultText: String = "100 cm",
  val copyableResult: String = "100",
  val formulaText: String = "1 m = 100 cm",
  // Tip calculator state
  val tipBillInput: String = "100",
  val tipPercentInput: String = "15",
  val tipPeopleCount: Int = 2,
  val tipCalculation: TipCalculation = TipCalculation(),
  // Bhumi Naap state
  val bhumiNaap: BhumiNaapUiState = BhumiNaapUiState(),
  val defaultBhumiStateId: String = "",
  val defaultBhumiDistrictId: String? = null,
  // Business tools state
  val business: BusinessUiState = BusinessUiState(),
)

class ToolsViewModel(
  private val prefsStore: ToolPreferencesStore,
  private val bhumiDataSource: BhumiNaapDataSource,
) : ViewModel() {

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<ToolsUiState> = _uiState.asStateFlow()

  private fun createInitialState(): ToolsUiState {
    val dataset = bhumiDataSource.loadDataset()
    val savedStateId = prefsStore.loadDefaultBhumiStateId()
    val defaultState =
      dataset.states.firstOrNull { it.id == savedStateId } ?: dataset.states.first()
    val savedDistrictId = prefsStore.loadDefaultBhumiDistrictId()
    val defaultDistrict =
      defaultState.districts.firstOrNull { it.id == savedDistrictId }?.id

    val initialBhumi =
      recomputeBhumi(
        BhumiNaapUiState(
          units = dataset.units,
          states = dataset.states,
          selectedStateId = defaultState.id,
          selectedDistrictId = defaultDistrict,
          fromUnitId = defaultState.defaultFrom,
          toUnitId = defaultState.defaultTo,
          fromInput = "1",
          offlineReportCount = bhumiDataSource.getOfflineReportCount(),
        )
      )
    return recomputeTip(
      ToolsUiState(
        recentToolIds = prefsStore.loadRecentToolIds(),
        favoriteToolIds = prefsStore.loadFavoriteToolIds(),
        bhumiNaap = initialBhumi,
        defaultBhumiStateId = defaultState.id,
        defaultBhumiDistrictId = defaultDistrict,
      )
    )
  }

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun openTool(categoryId: ToolCategoryId) {
    _uiState.update { state ->
      val updatedRecent =
        (listOf(categoryId) + state.recentToolIds.filterNot { it == categoryId }).take(6)
      prefsStore.saveRecentToolIds(updatedRecent)

      val category = ConversionData.findCategory(categoryId)
      when {
        category.isBhumiNaap ->
          state.copy(
            activeCategory = categoryId,
            recentToolIds = updatedRecent,
            bhumiNaap = recomputeBhumi(state.bhumiNaap),
          )
        category.isBusiness ->
          state.copy(
            activeCategory = categoryId,
            recentToolIds = updatedRecent,
            business = state.business.copy(activeTool = null),
          )
        category.isTip || category.isPlaceholder ->
          recomputeTip(state.copy(activeCategory = categoryId, recentToolIds = updatedRecent))
        else ->
          recomputeConverter(
            state.copy(
              activeCategory = categoryId,
              recentToolIds = updatedRecent,
              fromUnitId = category.defaultFromId,
              toUnitId = category.defaultToId,
              fromInput = "1",
              lastEditedSide = ConverterEditSide.FROM,
            )
          )
      }
    }
  }

  fun openBusinessTool(toolId: BusinessToolId) {
    _uiState.update { state ->
      val updatedRecent =
        (listOf(ToolCategoryId.BUSINESS) +
            state.recentToolIds.filterNot { it == ToolCategoryId.BUSINESS })
          .take(6)
      prefsStore.saveRecentToolIds(updatedRecent)
      state.copy(
        activeCategory = ToolCategoryId.BUSINESS,
        recentToolIds = updatedRecent,
        business = state.business.copy(activeTool = toolId),
      )
    }
  }

  fun closeBusinessTool() {
    _uiState.update { state ->
      if (state.business.activeTool != null) {
        state.copy(business = state.business.copy(activeTool = null))
      } else {
        state.copy(activeCategory = null)
      }
    }
  }

  fun closeTool() {
    _uiState.update {
      it.copy(activeCategory = null, business = it.business.copy(activeTool = null))
    }
  }

  fun toggleFavorite(categoryId: ToolCategoryId) {
    _uiState.update { state ->
      val nextFavorites =
        if (categoryId in state.favoriteToolIds) {
          state.favoriteToolIds - categoryId
        } else {
          state.favoriteToolIds + categoryId
        }
      prefsStore.saveFavoriteToolIds(nextFavorites)
      state.copy(favoriteToolIds = nextFavorites)
    }
  }

  // Business tool actions
  fun onGstAmountChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(gstAmount = clean, gstResult = BusinessEngine.calculateGst(clean, it.gstRate, it.gstMode))
  }

  fun onGstRateChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(gstRate = clean, gstResult = BusinessEngine.calculateGst(it.gstAmount, clean, it.gstMode))
  }

  fun setGstMode(mode: GstMode) = updateBusiness {
    it.copy(gstMode = mode, gstResult = BusinessEngine.calculateGst(it.gstAmount, it.gstRate, mode))
  }

  fun onCostPriceChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(costPrice = clean, profitLossResult = BusinessEngine.calculateProfitLoss(clean, it.sellingPrice))
  }

  fun onSellingPriceChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(sellingPrice = clean, profitLossResult = BusinessEngine.calculateProfitLoss(it.costPrice, clean))
  }

  fun onDiscountPriceChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(discountPrice = clean, discountResult = BusinessEngine.calculateDiscount(clean, it.discountPercent))
  }

  fun onDiscountPercentChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(discountPercent = clean, discountResult = BusinessEngine.calculateDiscount(it.discountPrice, clean))
  }

  fun setPercentageSubMode(mode: PercentageSubMode) = updateBusiness {
    it.copy(
      percentageSubMode = mode,
      percentageResult = BusinessEngine.calculatePercentage(it.percentFirst, it.percentSecond, mode),
    )
  }

  fun onPercentFirstChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      percentFirst = clean,
      percentageResult = BusinessEngine.calculatePercentage(clean, it.percentSecond, it.percentageSubMode),
    )
  }

  fun onPercentSecondChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      percentSecond = clean,
      percentageResult = BusinessEngine.calculatePercentage(it.percentFirst, clean, it.percentageSubMode),
    )
  }

  fun onEmiPrincipalChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      emiPrincipal = clean,
      emiResult = BusinessEngine.calculateEmi(clean, it.emiRate, it.emiTenure, it.emiTenureUnit),
    )
  }

  fun onEmiRateChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      emiRate = clean,
      emiResult = BusinessEngine.calculateEmi(it.emiPrincipal, clean, it.emiTenure, it.emiTenureUnit),
    )
  }

  fun onEmiTenureChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      emiTenure = clean,
      emiResult = BusinessEngine.calculateEmi(it.emiPrincipal, it.emiRate, clean, it.emiTenureUnit),
    )
  }

  fun setEmiTenureUnit(unit: TenureUnit) = updateBusiness {
    it.copy(
      emiTenureUnit = unit,
      emiResult = BusinessEngine.calculateEmi(it.emiPrincipal, it.emiRate, it.emiTenure, unit),
    )
  }

  fun onInterestPrincipalChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      interestPrincipal = clean,
      interestResult =
        BusinessEngine.calculateInterest(
          clean,
          it.interestRate,
          it.interestYears,
          it.interestMode,
          it.compoundFrequency,
        ),
    )
  }

  fun onInterestRateChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      interestRate = clean,
      interestResult =
        BusinessEngine.calculateInterest(
          it.interestPrincipal,
          clean,
          it.interestYears,
          it.interestMode,
          it.compoundFrequency,
        ),
    )
  }

  fun onInterestYearsChange(raw: String) = updateBusiness {
    val clean = sanitizeBusinessInput(raw)
    it.copy(
      interestYears = clean,
      interestResult =
        BusinessEngine.calculateInterest(
          it.interestPrincipal,
          it.interestRate,
          clean,
          it.interestMode,
          it.compoundFrequency,
        ),
    )
  }

  fun setInterestMode(mode: InterestMode) = updateBusiness {
    it.copy(
      interestMode = mode,
      interestResult =
        BusinessEngine.calculateInterest(
          it.interestPrincipal,
          it.interestRate,
          it.interestYears,
          mode,
          it.compoundFrequency,
        ),
    )
  }

  fun setCompoundFrequency(freq: CompoundFrequency) = updateBusiness {
    it.copy(
      compoundFrequency = freq,
      interestResult =
        BusinessEngine.calculateInterest(
          it.interestPrincipal,
          it.interestRate,
          it.interestYears,
          it.interestMode,
          freq,
        ),
    )
  }

  private inline fun updateBusiness(transform: (BusinessUiState) -> BusinessUiState) {
    _uiState.update { it.copy(business = transform(it.business)) }
  }

  // Standard Unit Converter actions
  fun onFromInputChange(raw: String) {
    val sanitized =
      sanitizeNumericInput(
        raw,
        allowNegative = _uiState.value.activeCategory == ToolCategoryId.TEMPERATURE,
      )
    _uiState.update { state ->
      recomputeConverter(
        state.copy(fromInput = sanitized, lastEditedSide = ConverterEditSide.FROM)
      )
    }
  }

  fun onToInputChange(raw: String) {
    val sanitized =
      sanitizeNumericInput(
        raw,
        allowNegative = _uiState.value.activeCategory == ToolCategoryId.TEMPERATURE,
      )
    _uiState.update { state ->
      recomputeConverter(state.copy(toInput = sanitized, lastEditedSide = ConverterEditSide.TO))
    }
  }

  fun selectFromUnit(unitId: String) {
    _uiState.update { state ->
      recomputeConverter(state.copy(fromUnitId = unitId, lastEditedSide = ConverterEditSide.FROM))
    }
  }

  fun selectToUnit(unitId: String) {
    _uiState.update { state ->
      recomputeConverter(state.copy(toUnitId = unitId, lastEditedSide = ConverterEditSide.FROM))
    }
  }

  fun swapUnits() {
    _uiState.update { state ->
      recomputeConverter(
        state.copy(
          fromUnitId = state.toUnitId,
          toUnitId = state.fromUnitId,
          lastEditedSide = ConverterEditSide.FROM,
        )
      )
    }
  }

  // Tip Calculator actions
  fun onTipBillChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowNegative = false)
    _uiState.update { state -> recomputeTip(state.copy(tipBillInput = sanitized)) }
  }

  fun onTipPercentChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowNegative = false)
    _uiState.update { state -> recomputeTip(state.copy(tipPercentInput = sanitized)) }
  }

  fun setTipPeople(count: Int) {
    val clamped = count.coerceIn(1, 999)
    _uiState.update { state -> recomputeTip(state.copy(tipPeopleCount = clamped)) }
  }

  // Bhumi Naap actions
  fun selectBhumiState(stateId: String) {
    _uiState.update { state ->
      val selected = state.bhumiNaap.states.firstOrNull { it.id == stateId } ?: return@update state
      val nextBhumi =
        recomputeBhumi(
          state.bhumiNaap.copy(
            selectedStateId = selected.id,
            selectedDistrictId = null,
            fromUnitId = selected.defaultFrom,
            toUnitId = selected.defaultTo,
            lastEditedSide = ConverterEditSide.FROM,
          )
        )
      state.copy(bhumiNaap = nextBhumi)
    }
  }

  fun setDefaultBhumiRegion(stateId: String, districtId: String?) {
    _uiState.update { state ->
      val selected = state.bhumiNaap.states.firstOrNull { it.id == stateId } ?: return@update state
      val validDistrictId = selected.districts.firstOrNull { it.id == districtId }?.id
      prefsStore.saveDefaultBhumiRegion(selected.id, validDistrictId)
      val nextBhumi =
        recomputeBhumi(
          state.bhumiNaap.copy(
            selectedStateId = selected.id,
            selectedDistrictId = validDistrictId,
            fromUnitId = selected.defaultFrom,
            toUnitId = selected.defaultTo,
            lastEditedSide = ConverterEditSide.FROM,
          )
        )
      state.copy(
        defaultBhumiStateId = selected.id,
        defaultBhumiDistrictId = validDistrictId,
        bhumiNaap = nextBhumi,
      )
    }
  }

  fun selectBhumiDistrict(districtId: String?) {
    _uiState.update { state ->
      val nextBhumi =
        recomputeBhumi(
          state.bhumiNaap.copy(
            selectedDistrictId = districtId,
            lastEditedSide = ConverterEditSide.FROM,
          )
        )
      state.copy(bhumiNaap = nextBhumi)
    }
  }

  fun selectBhumiFromUnit(unitId: String) {
    _uiState.update { state ->
      state.copy(
        bhumiNaap =
          recomputeBhumi(
            state.bhumiNaap.copy(fromUnitId = unitId, lastEditedSide = ConverterEditSide.FROM)
          )
      )
    }
  }

  fun selectBhumiToUnit(unitId: String) {
    _uiState.update { state ->
      state.copy(
        bhumiNaap =
          recomputeBhumi(
            state.bhumiNaap.copy(toUnitId = unitId, lastEditedSide = ConverterEditSide.FROM)
          )
      )
    }
  }

  fun swapBhumiUnits() {
    _uiState.update { state ->
      val b = state.bhumiNaap
      state.copy(
        bhumiNaap =
          recomputeBhumi(
            b.copy(
              fromUnitId = b.toUnitId,
              toUnitId = b.fromUnitId,
              lastEditedSide = ConverterEditSide.FROM,
            )
          )
      )
    }
  }

  fun onBhumiFromInputChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowNegative = false)
    _uiState.update { state ->
      state.copy(
        bhumiNaap =
          recomputeBhumi(
            state.bhumiNaap.copy(
              fromInput = sanitized,
              lastEditedSide = ConverterEditSide.FROM,
            )
          )
      )
    }
  }

  fun onBhumiToInputChange(raw: String) {
    val sanitized = sanitizeNumericInput(raw, allowNegative = false)
    _uiState.update { state ->
      state.copy(
        bhumiNaap =
          recomputeBhumi(
            state.bhumiNaap.copy(
              toInput = sanitized,
              lastEditedSide = ConverterEditSide.TO,
            )
          )
      )
    }
  }

  fun submitBhumiWrongValueReport(expectedNote: String): String {
    val b = _uiState.value.bhumiNaap
    val selectedState = b.states.firstOrNull { it.id == b.selectedStateId }
    val selectedDistrict =
      selectedState?.districts?.firstOrNull { it.id == b.selectedDistrictId }
    val report =
      BhumiWrongValueReport(
        stateName = selectedState?.nameEn ?: b.selectedStateId,
        districtName = selectedDistrict?.nameEn,
        fromUnit = b.fromUnitId,
        toUnit = b.toUnitId,
        currentFormula = b.formulaText,
        expectedNote = expectedNote.trim(),
        timestampMillis = System.currentTimeMillis(),
      )
    bhumiDataSource.saveOfflineReport(report)
    val newCount = bhumiDataSource.getOfflineReportCount()
    _uiState.update { it.copy(bhumiNaap = it.bhumiNaap.copy(offlineReportCount = newCount)) }

    return buildString {
      append("Bhumi Naap Report\n")
      append("Location: ${b.basedOnEn}\n")
      append("Formula: ${b.formulaText}\n")
      append("Source: ${b.activeSource}\n")
      if (expectedNote.isNotBlank()) {
        append("Note: ${expectedNote.trim()}")
      }
    }
  }

  private fun recomputeBhumi(bhumi: BhumiNaapUiState): BhumiNaapUiState {
    val stateCfg = bhumi.states.firstOrNull { it.id == bhumi.selectedStateId } ?: return bhumi
    val districtCfg = stateCfg.districts.firstOrNull { it.id == bhumi.selectedDistrictId }
    val fromUnit = bhumi.units.firstOrNull { it.id == bhumi.fromUnitId } ?: bhumi.units.first()
    val toUnit = bhumi.units.firstOrNull { it.id == bhumi.toUnitId } ?: bhumi.units.last()

    return if (bhumi.lastEditedSide == ConverterEditSide.FROM) {
      val inputVal = bhumi.fromInput.toBigDecimalOrNull()
      if (inputVal == null) {
        val sample = BhumiNaapEngine.convert(stateCfg, districtCfg, fromUnit, toUnit, BigDecimal.ONE)
        bhumi.copy(
          toInput = "",
          liveResultText = "—",
          copyableResult = "",
          formulaText = sample.formulaText,
          activeSource = sample.activeSource,
          basedOnEn = sample.basedOnEn,
          basedOnHi = sample.basedOnHi,
        )
      } else {
        val out = BhumiNaapEngine.convert(stateCfg, districtCfg, fromUnit, toUnit, inputVal)
        bhumi.copy(
          toInput = out.plainValue,
          liveResultText = "${out.formattedValue} ${toUnit.symbol}",
          copyableResult = out.plainValue,
          formulaText = out.formulaText,
          activeSource = out.activeSource,
          basedOnEn = out.basedOnEn,
          basedOnHi = out.basedOnHi,
        )
      }
    } else {
      val reverseVal = bhumi.toInput.toBigDecimalOrNull()
      val forwardSample =
        BhumiNaapEngine.convert(stateCfg, districtCfg, fromUnit, toUnit, BigDecimal.ONE)
      if (reverseVal == null) {
        bhumi.copy(
          fromInput = "",
          liveResultText = "—",
          copyableResult = "",
          formulaText = forwardSample.formulaText,
          activeSource = forwardSample.activeSource,
          basedOnEn = forwardSample.basedOnEn,
          basedOnHi = forwardSample.basedOnHi,
        )
      } else {
        val backOut = BhumiNaapEngine.convert(stateCfg, districtCfg, toUnit, fromUnit, reverseVal)
        bhumi.copy(
          fromInput = backOut.plainValue,
          liveResultText = "${backOut.formattedValue} ${fromUnit.symbol}",
          copyableResult = bhumi.toInput,
          formulaText = forwardSample.formulaText,
          activeSource = forwardSample.activeSource,
          basedOnEn = forwardSample.basedOnEn,
          basedOnHi = forwardSample.basedOnHi,
        )
      }
    }
  }

  private fun recomputeConverter(state: ToolsUiState): ToolsUiState {
    val catId = state.activeCategory ?: return state
    val category = ConversionData.findCategory(catId)
    if (category.units.isEmpty()) return state

    val fromUnit = category.units.firstOrNull { it.id == state.fromUnitId } ?: category.units.first()
    val toUnit = category.units.firstOrNull { it.id == state.toUnitId } ?: category.units.last()

    return if (state.lastEditedSide == ConverterEditSide.FROM) {
      val inputVal = state.fromInput.toBigDecimalOrNull()
      if (inputVal == null) {
        val sampleFormula =
          UnitConverterEngine.convert(catId, fromUnit, toUnit, BigDecimal.ONE).formulaText
        state.copy(
          toInput = "",
          liveResultText = "—",
          copyableResult = "",
          formulaText = sampleFormula,
        )
      } else {
        val out = UnitConverterEngine.convert(catId, fromUnit, toUnit, inputVal)
        state.copy(
          toInput = out.plainValue,
          liveResultText = "${out.formattedValue} ${toUnit.symbol}",
          copyableResult = out.plainValue,
          formulaText = out.formulaText,
        )
      }
    } else {
      val reverseVal = state.toInput.toBigDecimalOrNull()
      val forwardFormula =
        UnitConverterEngine.convert(catId, fromUnit, toUnit, BigDecimal.ONE).formulaText
      if (reverseVal == null) {
        state.copy(
          fromInput = "",
          liveResultText = "—",
          copyableResult = "",
          formulaText = forwardFormula,
        )
      } else {
        val backOut = UnitConverterEngine.convert(catId, toUnit, fromUnit, reverseVal)
        state.copy(
          fromInput = backOut.plainValue,
          liveResultText = "${backOut.formattedValue} ${fromUnit.symbol}",
          copyableResult = state.toInput,
          formulaText = forwardFormula,
        )
      }
    }
  }

  private fun recomputeTip(state: ToolsUiState): ToolsUiState {
    val bill = state.tipBillInput.toBigDecimalOrNull()?.max(BigDecimal.ZERO) ?: BigDecimal.ZERO
    val pct = state.tipPercentInput.toBigDecimalOrNull()?.max(BigDecimal.ZERO) ?: BigDecimal.ZERO
    val people = state.tipPeopleCount.coerceAtLeast(1)

    val mc = ConversionData.mathContext
    val tipAmount = bill.multiply(pct, mc).divide(BigDecimal(100), mc)
    val totalAmount = bill.add(tipAmount, mc)
    val perPerson = totalAmount.divide(BigDecimal(people), mc)

    val tipScaled = tipAmount.setScale(2, RoundingMode.HALF_UP)
    val totalScaled = totalAmount.setScale(2, RoundingMode.HALF_UP)
    val perPersonScaled = perPerson.setScale(2, RoundingMode.HALF_UP)

    val formula =
      "(${UnitConverterEngine.formatNumber(bill)} + ${UnitConverterEngine.formatNumber(pct)}%) ÷ $people"

    return state.copy(
      tipCalculation =
        TipCalculation(
          billAmount = bill,
          tipPercent = pct,
          peopleCount = people,
          tipAmountFormatted = formatCurrencyNumber(tipScaled),
          totalAmountFormatted = formatCurrencyNumber(totalScaled),
          perPersonFormatted = formatCurrencyNumber(perPersonScaled),
          perPersonPlain =
            perPersonScaled
              .stripTrailingZeros()
              .let { if (it.scale() < 0) it.setScale(0, RoundingMode.UNNECESSARY) else it }
              .toPlainString(),
          formulaText = formula,
        )
    )
  }

  private fun formatCurrencyNumber(value: BigDecimal): String {
    val stripped =
      if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value.stripTrailingZeros()
    return if (stripped.scale() <= 0) {
      UnitConverterEngine.formatNumber(stripped)
    } else {
      val s = value.setScale(2, RoundingMode.HALF_UP).toPlainString()
      val parts = s.split('.')
      val intFormatted = UnitConverterEngine.formatNumber(parts[0].toBigDecimal())
      "$intFormatted.${parts[1]}"
    }
  }

  private fun sanitizeNumericInput(raw: String, allowNegative: Boolean): String {
    val sb = StringBuilder()
    var hasDot = false
    for (i in raw.indices) {
      val ch = raw[i]
      when {
        ch.isDigit() -> sb.append(ch)
        ch == '.' && !hasDot -> {
          hasDot = true
          if (sb.isEmpty() || sb.toString() == "-") sb.append('0')
          sb.append('.')
        }
        ch == '-' && allowNegative && i == 0 -> sb.append('-')
      }
    }
    return sb.toString()
  }

  private fun sanitizeBusinessInput(raw: String): String {
    // Allow digits, single decimal, and leading minus so negative input shows clear validation error
    val sb = StringBuilder()
    var hasDot = false
    for (i in raw.indices) {
      val ch = raw[i]
      when {
        ch.isDigit() -> sb.append(ch)
        ch == '.' && !hasDot -> {
          hasDot = true
          sb.append('.')
        }
        ch == '-' && i == 0 -> sb.append('-')
      }
    }
    return sb.toString()
  }

  class Factory(
    private val prefsStore: ToolPreferencesStore,
    private val bhumiDataSource: BhumiNaapDataSource,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return ToolsViewModel(prefsStore, bhumiDataSource) as T
    }
  }
}
