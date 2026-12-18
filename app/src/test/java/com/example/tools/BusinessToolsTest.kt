package com.example.tools

import com.example.data.ToolPreferencesStore
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class BusinessTestPrefsStore : ToolPreferencesStore {
  var recent = emptyList<ToolCategoryId>()
  var favorites = emptySet<ToolCategoryId>()

  override fun loadRecentToolIds(): List<ToolCategoryId> = recent

  override fun saveRecentToolIds(ids: List<ToolCategoryId>) {
    recent = ids
  }

  override fun loadFavoriteToolIds(): Set<ToolCategoryId> = favorites

  override fun saveFavoriteToolIds(ids: Set<ToolCategoryId>) {
    favorites = ids
  }
}

private class BusinessTestBhumiDataSource : BhumiNaapDataSource {
  override fun loadDataset(): BhumiNaapDataset =
    BhumiNaapDataset(
      units = listOf(BhumiUnitMeta("bigha", "Bigha", "Bigha", "बीघा")),
      states =
        listOf(
          BhumiStateConfig(
            id = "bihar",
            nameEn = "Bihar",
            nameHi = "बिहार",
            defaultFrom = "bigha",
            defaultTo = "bigha",
            source = "Test",
            factorsSqFt = mapOf("bigha" to BigDecimal("27225")),
            districts = emptyList(),
          )
        ),
    )

  override fun saveOfflineReport(report: BhumiWrongValueReport) {}

  override fun getOfflineReportCount(): Int = 0
}

class BusinessToolsTest {

  @Test
  fun gstAddAndRemoveComputeCgstSgstSplitAndValidation() {
    val add = BusinessEngine.calculateGst("1000", "18", GstMode.ADD)
    assertTrue(add is BusinessEval.Valid)
    val addData = (add as BusinessEval.Valid).data
    assertEquals("1,180", addData.totalAmount)
    assertEquals("180", addData.gstAmount)
    assertEquals("90", addData.cgstAmount)
    assertEquals("90", addData.sgstAmount)
    assertEquals("1180", addData.copyableValue)

    val remove = BusinessEngine.calculateGst("1180", "18", GstMode.REMOVE)
    assertTrue(remove is BusinessEval.Valid)
    val removeData = (remove as BusinessEval.Valid).data
    assertEquals("1,000", removeData.netAmount)
    assertEquals("180", removeData.gstAmount)
    assertEquals("90", removeData.cgstAmount)
    assertEquals("90", removeData.sgstAmount)

    val emptyErr = BusinessEngine.calculateGst("", "18", GstMode.ADD)
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.EMPTY_FIELD, "amount"),
      emptyErr,
    )
    val negErr = BusinessEngine.calculateGst("-500", "18", GstMode.ADD)
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.NEGATIVE_VALUE, "amount"),
      negErr,
    )
    val zeroErr = BusinessEngine.calculateGst("0", "18", GstMode.ADD)
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.MUST_BE_POSITIVE, "amount"),
      zeroErr,
    )
  }

  @Test
  fun profitLossMarginMarkupHandlesProfitLossBreakEvenAndDivideByZero() {
    val profit = BusinessEngine.calculateProfitLoss("800", "1000")
    assertTrue(profit is BusinessEval.Valid)
    val pData = (profit as BusinessEval.Valid).data
    assertTrue(pData.isProfit)
    assertFalse(pData.isBreakEven)
    assertEquals("200", pData.diffAmount)
    assertEquals("20%", pData.marginPercent)
    assertEquals("25%", pData.markupPercent)

    val loss = BusinessEngine.calculateProfitLoss("1000", "800")
    assertTrue(loss is BusinessEval.Valid)
    val lData = (loss as BusinessEval.Valid).data
    assertFalse(lData.isProfit)
    assertEquals("200", lData.diffAmount)
    assertEquals("-25%", lData.marginPercent)
    assertEquals("-20%", lData.markupPercent)

    val even = BusinessEngine.calculateProfitLoss("500", "500")
    assertTrue(even is BusinessEval.Valid)
    assertTrue((even as BusinessEval.Valid).data.isBreakEven)

    val cpZero = BusinessEngine.calculateProfitLoss("0", "100")
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.DIVIDE_BY_ZERO, "cp"),
      cpZero,
    )
    val spZero = BusinessEngine.calculateProfitLoss("100", "0")
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.DIVIDE_BY_ZERO, "sp"),
      spZero,
    )
  }

  @Test
  fun discountRejectsOver100AndComputesSavings() {
    val valid = BusinessEngine.calculateDiscount("2500", "20")
    assertTrue(valid is BusinessEval.Valid)
    val data = (valid as BusinessEval.Valid).data
    assertEquals("2,000", data.finalPrice)
    assertEquals("500", data.savedAmount)

    val over100 = BusinessEngine.calculateDiscount("1000", "120")
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.DISCOUNT_OVER_100, "discount"),
      over100,
    )
  }

  @Test
  fun percentageBothModesAndZeroValidation() {
    val xOfY = BusinessEngine.calculatePercentage("15", "200", PercentageSubMode.X_PERCENT_OF_Y)
    assertTrue(xOfY is BusinessEval.Valid)
    assertEquals("30", (xOfY as BusinessEval.Valid).data.primaryResult)

    val pctInc = BusinessEngine.calculatePercentage("100", "125", PercentageSubMode.PERCENT_CHANGE)
    assertTrue(pctInc is BusinessEval.Valid)
    val incData = (pctInc as BusinessEval.Valid).data
    assertEquals("+25%", incData.primaryResult)
    assertEquals(true, incData.isIncrease)

    val pctDec = BusinessEngine.calculatePercentage("200", "150", PercentageSubMode.PERCENT_CHANGE)
    assertTrue(pctDec is BusinessEval.Valid)
    val decData = (pctDec as BusinessEval.Valid).data
    assertEquals("-25%", decData.primaryResult)
    assertEquals(false, decData.isIncrease)

    val oldZero = BusinessEngine.calculatePercentage("0", "100", PercentageSubMode.PERCENT_CHANGE)
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.DIVIDE_BY_ZERO, "old"),
      oldZero,
    )
  }

  @Test
  fun emiGeneratesMonthlyAmortizationScheduleEndingAtZeroBalance() {
    val res = BusinessEngine.calculateEmi("120000", "12", "1", TenureUnit.YEARS)
    assertTrue(res is BusinessEval.Valid)
    val emi = (res as BusinessEval.Valid).data
    assertEquals(12, emi.schedule.size)
    assertEquals(1, emi.schedule.first().month)
    assertEquals(12, emi.schedule.last().month)
    assertEquals("0", emi.schedule.last().balance)

    val zeroInterest = BusinessEngine.calculateEmi("12000", "0", "12", TenureUnit.MONTHS)
    assertTrue(zeroInterest is BusinessEval.Valid)
    val zData = (zeroInterest as BusinessEval.Valid).data
    assertEquals("1,000", zData.monthlyEmi)
    assertEquals("0", zData.totalInterest)
    assertEquals("0", zData.schedule.last().balance)
  }

  @Test
  fun simpleAndCompoundInterestComputeAccurately() {
    val simple =
      BusinessEngine.calculateInterest(
        "10000",
        "10",
        "2",
        InterestMode.SIMPLE,
        CompoundFrequency.YEARLY,
      )
    assertTrue(simple is BusinessEval.Valid)
    val sData = (simple as BusinessEval.Valid).data
    assertEquals("2,000", sData.interestAmount)
    assertEquals("12,000", sData.totalAmount)

    val compound =
      BusinessEngine.calculateInterest(
        "10000",
        "10",
        "2",
        InterestMode.COMPOUND,
        CompoundFrequency.YEARLY,
      )
    assertTrue(compound is BusinessEval.Valid)
    val cData = (compound as BusinessEval.Valid).data
    assertEquals("2,100", cData.interestAmount)
    assertEquals("12,100", cData.totalAmount)
  }

  @Test
  fun viewModelQuickAccessAndBackNavigationWorkCleanly() {
    val vm = ToolsViewModel(BusinessTestPrefsStore(), BusinessTestBhumiDataSource())

    // Open directly from Tools quick-access row
    vm.openBusinessTool(BusinessToolId.EMI)
    assertEquals(ToolCategoryId.BUSINESS, vm.uiState.value.activeCategory)
    assertEquals(BusinessToolId.EMI, vm.uiState.value.business.activeTool)

    // Back from sub-tool returns to Business hub (keeps activeCategory = BUSINESS)
    vm.closeBusinessTool()
    assertEquals(ToolCategoryId.BUSINESS, vm.uiState.value.activeCategory)
    assertNull(vm.uiState.value.business.activeTool)

    // Back from Business hub returns to Tools grid
    vm.closeBusinessTool()
    assertNull(vm.uiState.value.activeCategory)

    // Negative input shows validation error cleanly instead of stripping minus sign
    vm.openBusinessTool(BusinessToolId.GST)
    vm.onGstAmountChange("-200")
    assertEquals(
      BusinessEval.Invalid(BusinessValidationError.NEGATIVE_VALUE, "amount"),
      vm.uiState.value.business.gstResult,
    )
  }

  @Test
  fun emiAmortizationTableTotalsMatchSummaryPrincipalPlusInterestExactly() {
    val scenarios =
      listOf(
        Triple("500000", "9", 12),
        Triple("100000", "10.5", 17),
        Triple("1000", "0", 3),
        Triple("250000", "13.25", 36),
      )
    for ((principalStr, rateStr, months) in scenarios) {
      val eval = BusinessEngine.calculateEmi(principalStr, rateStr, months.toString(), TenureUnit.MONTHS)
      assertTrue(eval is BusinessEval.Valid)
      val data = (eval as BusinessEval.Valid).data
      assertEquals(months, data.schedule.size)
      assertEquals("0", data.schedule.last().balance)

      val sumPrincipal =
        data.schedule.fold(BigDecimal.ZERO) { acc, row -> acc + row.principal.replace(",", "").toBigDecimal() }
      val sumInterest =
        data.schedule.fold(BigDecimal.ZERO) { acc, row -> acc + row.interest.replace(",", "").toBigDecimal() }
      val sumEmi =
        data.schedule.fold(BigDecimal.ZERO) { acc, row -> acc + row.emi.replace(",", "").toBigDecimal() }

      val expectedPrincipal = principalStr.toBigDecimal()
      val summaryInterest = data.totalInterest.replace(",", "").toBigDecimal()
      val summaryTotal = data.totalPayment.replace(",", "").toBigDecimal()

      assertEquals(0, expectedPrincipal.compareTo(sumPrincipal))
      assertEquals(0, summaryInterest.compareTo(sumInterest))
      assertEquals(0, summaryTotal.compareTo(sumEmi))
      assertEquals(0, (expectedPrincipal + summaryInterest).compareTo(summaryTotal))
    }

    // Overflowing principal/rate returns Invalid instead of Infinity/NaN crash
    val hugeEmi = BusinessEngine.calculateEmi("100000", "99999", "600", TenureUnit.MONTHS)
    assertTrue(hugeEmi is BusinessEval.Invalid)
  }
}
