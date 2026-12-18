package com.example.calculator

import com.example.data.HistoryEntity
import com.example.data.HistoryStore
import java.math.BigDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private class FakeHistoryStore : HistoryStore {
  private val state = MutableStateFlow<List<HistoryEntity>>(emptyList())
  private var nextId = 1L
  override val entries: Flow<List<HistoryEntity>> = state

  override suspend fun saveCalculation(
    expression: String,
    displayExpression: String,
    resultText: String,
    rawResult: String,
  ) {
    val item =
      HistoryEntity(
        id = nextId++,
        expression = expression,
        displayExpression = displayExpression,
        resultText = resultText,
        rawResult = rawResult,
        timestampMillis = System.currentTimeMillis(),
      )
    state.value = listOf(item) + state.value
  }

  override suspend fun deleteEntry(id: Long) {
    state.value = state.value.filterNot { it.id == id }
  }

  override suspend fun clearAll() {
    state.value = emptyList()
  }

  fun currentList(): List<HistoryEntity> = state.value
}

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorEngineTest {
  private val testDispatcher = StandardTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun evaluatesPrecedenceAndDecimalPrecision() {
    val r1 = CalculatorEngine.evaluate("2+3×4") as EvalResult.Success
    assertEquals("14", r1.rawPlain)

    val r2 = CalculatorEngine.evaluate("0.1+0.2") as EvalResult.Success
    assertEquals("0.3", r2.rawPlain)
  }

  @Test
  fun evaluatesTrigAndInverseTrigInDegAndRad() {
    val sinDeg = CalculatorEngine.evaluate("sin(30)", AngleMode.DEG) as EvalResult.Success
    assertEquals("0.5", sinDeg.rawPlain)

    val asinDeg = CalculatorEngine.evaluate("sin⁻¹(0.5)", AngleMode.DEG) as EvalResult.Success
    assertEquals("30", asinDeg.rawPlain)

    val cosRad = CalculatorEngine.evaluate("cos(0)", AngleMode.RAD) as EvalResult.Success
    assertEquals("1", cosRad.rawPlain)

    val tan90 = CalculatorEngine.evaluate("tan(90)", AngleMode.DEG)
    assertEquals(EvalResult.DomainError, tan90)
  }

  @Test
  fun evaluatesPowersRootsLogsFactorialModAbsAndBrackets() {
    assertEquals("25", (CalculatorEngine.evaluate("5²") as EvalResult.Success).rawPlain)
    assertEquals("27", (CalculatorEngine.evaluate("3³") as EvalResult.Success).rawPlain)
    assertEquals("32", (CalculatorEngine.evaluate("2^5") as EvalResult.Success).rawPlain)
    assertEquals("3", (CalculatorEngine.evaluate("√(9)") as EvalResult.Success).rawPlain)
    assertEquals("−3", (CalculatorEngine.evaluate("∛(−27)") as EvalResult.Success).formatted)
    assertEquals("2", (CalculatorEngine.evaluate("16ʸ√4") as EvalResult.Success).rawPlain)
    assertEquals("3", (CalculatorEngine.evaluate("log(1000)") as EvalResult.Success).rawPlain)
    assertEquals("1", (CalculatorEngine.evaluate("ln(e)") as EvalResult.Success).rawPlain)
    assertEquals("100", (CalculatorEngine.evaluate("10^(2)") as EvalResult.Success).rawPlain)
    assertEquals("120", (CalculatorEngine.evaluate("5!") as EvalResult.Success).rawPlain)
    assertEquals("7", (CalculatorEngine.evaluate("abs(−7)") as EvalResult.Success).rawPlain)
    assertEquals("2", (CalculatorEngine.evaluate("17mod5") as EvalResult.Success).rawPlain)
    assertEquals("14", (CalculatorEngine.evaluate("2(3+4)") as EvalResult.Success).rawPlain)
  }

  @Test
  fun evaluatesPercentAndAns() {
    val pct = CalculatorEngine.evaluate("200+10%") as EvalResult.Success
    assertEquals("220", pct.rawPlain)

    val ansExpr =
      CalculatorEngine.evaluate("Ans×2", AngleMode.DEG, ansValue = BigDecimal("15"))
        as EvalResult.Success
    assertEquals("30", ansExpr.rawPlain)
  }

  @Test
  fun viewModelHandlesMemoryHistorySaveReuseDeleteAndClear() = runTest {
    val store = FakeHistoryStore()
    val vm = CalculatorViewModel(store)

    // Mode & angle toggles
    vm.setCalcMode(CalcMode.SCIENTIFIC)
    assertEquals(CalcMode.SCIENTIFIC, vm.uiState.value.calcMode)
    vm.toggleAngleMode()
    assertEquals(AngleMode.RAD, vm.uiState.value.angleMode)

    // Calculate 10 + 5 = 15, add to memory
    vm.onKey(CalcKey.Digit('1'))
    vm.onKey(CalcKey.Digit('0'))
    vm.onKey(CalcKey.Operator('+'))
    vm.onKey(CalcKey.Digit('5'))
    vm.onKey(CalcKey.Equals)
    advanceUntilIdle()

    assertEquals("15", vm.uiState.value.copyableResult)
    assertEquals(1, store.currentList().size)

    vm.onKey(CalcKey.MemoryAdd)
    assertTrue(vm.uiState.value.hasMemory)
    assertEquals(0, BigDecimal("15").compareTo(vm.uiState.value.memoryValue))

    vm.onKey(CalcKey.Clear)
    vm.onKey(CalcKey.MemoryRecall)
    assertEquals("15", vm.uiState.value.resultText)

    vm.onKey(CalcKey.MemoryClear)
    assertFalse(vm.uiState.value.hasMemory)

    // Reuse saved entry
    val saved = store.currentList().first()
    vm.selectTab(AppTab.HISTORY)
    vm.reuseHistoryEntry(saved)
    assertEquals(AppTab.CALCULATOR, vm.uiState.value.selectedTab)
    assertEquals("15", vm.uiState.value.resultText)

    // Delete & clear
    vm.deleteHistoryEntry(saved.id)
    advanceUntilIdle()
    assertTrue(store.currentList().isEmpty())
  }

  @Test
  fun handlesLongNumbersOverflowDivideByZeroEmptyAndLargeNegativeMemory() = runTest {
    val store = FakeHistoryStore()
    val vm = CalculatorViewModel(store)

    // 25 × 4 = 100 and 0.1 + 0.2 = 0.3
    assertEquals("100", (CalculatorEngine.evaluate("25×4") as EvalResult.Success).rawPlain)
    assertEquals("0.3", (CalculatorEngine.evaluate("0.1+0.2") as EvalResult.Success).rawPlain)

    // Empty input & divide by zero
    assertEquals(EvalResult.Empty, CalculatorEngine.evaluate(""))
    assertEquals(EvalResult.DivideByZero, CalculatorEngine.evaluate("15÷0"))

    // Very long 25-digit multiplication & extreme exponent overflow do not crash
    val longMul = CalculatorEngine.evaluate("1234567890123456789012345×2")
    assertTrue(longMul is EvalResult.Success)
    val overflowPow = CalculatorEngine.evaluate("10^(500)")
    assertEquals(EvalResult.DomainError, overflowPow)

    // Large memory (>= 1e12) recalled via MR must evaluate cleanly without 'E' tokenization error
    "1000000000000".forEach { vm.onKey(CalcKey.Digit(it)) }
    vm.onKey(CalcKey.Equals)
    vm.onKey(CalcKey.MemoryAdd)
    vm.onKey(CalcKey.Clear)
    vm.onKey(CalcKey.MemoryRecall)
    assertEquals(CalcError.NONE, vm.uiState.value.error)
    assertEquals("1000000000000", vm.uiState.value.copyableResult)

    // Negative memory recall after a value wraps cleanly for implicit multiplication: 2 × (−5) = −10
    vm.onKey(CalcKey.MemoryClear)
    vm.onKey(CalcKey.Clear)
    vm.onKey(CalcKey.Operator('−'))
    vm.onKey(CalcKey.Digit('5'))
    vm.onKey(CalcKey.Equals)
    vm.onKey(CalcKey.MemoryAdd)
    vm.onKey(CalcKey.Clear)
    vm.onKey(CalcKey.Digit('2'))
    vm.onKey(CalcKey.MemoryRecall)
    vm.onKey(CalcKey.Equals)
    assertEquals("-10", vm.uiState.value.copyableResult)

    // Abs wraps unary negative: abs(−5) = 5
    vm.onKey(CalcKey.Clear)
    vm.onKey(CalcKey.Operator('−'))
    vm.onKey(CalcKey.Digit('5'))
    vm.onKey(CalcKey.Abs)
    vm.onKey(CalcKey.Equals)
    assertEquals("5", vm.uiState.value.copyableResult)

    // Verify Radian mode sin(pi/2) = 1 & Deg cos(60) = 0.5 & tan(45) = 1
    assertEquals("1", (CalculatorEngine.evaluate("sin(π÷2)", AngleMode.RAD) as EvalResult.Success).rawPlain)
    assertEquals("0.5", (CalculatorEngine.evaluate("cos(60)", AngleMode.DEG) as EvalResult.Success).rawPlain)
    assertEquals("1", (CalculatorEngine.evaluate("tan(45)", AngleMode.DEG) as EvalResult.Success).rawPlain)
  }
}
