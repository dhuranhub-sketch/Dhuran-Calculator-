package com.example.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.AppSettingsStore
import com.example.data.DecimalPlacesOption
import com.example.data.HistoryEntity
import com.example.data.HistoryStore
import com.example.data.InMemoryAppSettingsStore
import com.example.data.ThemeMode
import java.math.BigDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
  CALCULATOR,
  TOOLS,
  HISTORY,
  SETTINGS,
}

enum class AppLanguage {
  ENGLISH,
  HINDI,
}

enum class CalcMode {
  BASIC,
  SCIENTIFIC,
}

enum class CalcError {
  NONE,
  DIVIDE_BY_ZERO,
  DOMAIN_ERROR,
  INVALID_EXPRESSION,
}

sealed interface CalcKey {
  data class Digit(val char: Char) : CalcKey

  data object DoubleZero : CalcKey

  data object Decimal : CalcKey

  data class Operator(val symbol: Char) : CalcKey

  data object Mod : CalcKey

  data object Power : CalcKey

  data object NthRoot : CalcKey

  data object Square : CalcKey

  data object Cube : CalcKey

  data object Factorial : CalcKey

  data object Reciprocal : CalcKey

  data object Abs : CalcKey

  data object TenPowerX : CalcKey

  data object EPowerX : CalcKey

  data class Function(val name: String) : CalcKey

  data object Pi : CalcKey

  data object Euler : CalcKey

  data object LeftParen : CalcKey

  data object RightParen : CalcKey

  data object Percent : CalcKey

  data object Clear : CalcKey

  data object Backspace : CalcKey

  data object Equals : CalcKey

  // Memory & Ans keys
  data object MemoryClear : CalcKey

  data object MemoryRecall : CalcKey

  data object MemoryAdd : CalcKey

  data object MemorySubtract : CalcKey

  data object Ans : CalcKey
}

data class CalculatorUiState(
  val selectedTab: AppTab = AppTab.CALCULATOR,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val systemDark: Boolean = false,
  val isDarkTheme: Boolean = false,
  val calcMode: CalcMode = CalcMode.BASIC,
  val angleMode: AngleMode = AngleMode.DEG,
  val decimalPlaces: DecimalPlacesOption = DecimalPlacesOption.AUTO,
  val vibrationEnabled: Boolean = true,
  val soundEnabled: Boolean = false,
  val saveHistoryEnabled: Boolean = true,
  val feedbackCount: Int = 0,
  val isInverseActive: Boolean = false,
  val expression: String = "",
  val displayExpression: String = "",
  val resultText: String = "0",
  val copyableResult: String = "0",
  val error: CalcError = CalcError.NONE,
  val justEvaluated: Boolean = false,
  val memoryValue: BigDecimal = BigDecimal.ZERO,
  val hasMemory: Boolean = false,
  val ansValue: BigDecimal = BigDecimal.ZERO,
  val hasAns: Boolean = false,
)

class CalculatorViewModel(
  private val historyStore: HistoryStore,
  private val settingsStore: AppSettingsStore = InMemoryAppSettingsStore(),
) : ViewModel() {
  private val _uiState = MutableStateFlow(loadInitialUiState())
  val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

  val historyEntries: StateFlow<List<HistoryEntity>> =
    historyStore.entries.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  private fun loadInitialUiState(): CalculatorUiState {
    val saved = settingsStore.loadSettings()
    return CalculatorUiState(
      language = saved.language,
      themeMode = saved.themeMode,
      isDarkTheme = resolveIsDark(saved.themeMode, systemDark = false),
      angleMode = saved.angleMode,
      decimalPlaces = saved.decimalPlaces,
      vibrationEnabled = saved.vibrationEnabled,
      soundEnabled = saved.soundEnabled,
      saveHistoryEnabled = saved.saveHistoryEnabled,
      feedbackCount = settingsStore.getFeedbackCount(),
    )
  }

  private fun resolveIsDark(mode: ThemeMode, systemDark: Boolean): Boolean =
    when (mode) {
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
      ThemeMode.SYSTEM -> systemDark
    }

  private fun persistSettings(state: CalculatorUiState) {
    settingsStore.saveSettings(
      AppSettings(
        themeMode = state.themeMode,
        language = state.language,
        decimalPlaces = state.decimalPlaces,
        angleMode = state.angleMode,
        vibrationEnabled = state.vibrationEnabled,
        soundEnabled = state.soundEnabled,
        saveHistoryEnabled = state.saveHistoryEnabled,
      )
    )
  }

  fun initializeTheme(systemDark: Boolean) {
    _uiState.update { state ->
      state.copy(
        systemDark = systemDark,
        isDarkTheme = resolveIsDark(state.themeMode, systemDark),
      )
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun setLanguage(language: AppLanguage) {
    _uiState.update { state ->
      state.copy(language = language).also(::persistSettings)
    }
  }

  fun toggleLanguage() {
    _uiState.update { state ->
      val next =
        if (state.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
      state.copy(language = next).also(::persistSettings)
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    _uiState.update { state ->
      state
        .copy(
          themeMode = mode,
          isDarkTheme = resolveIsDark(mode, state.systemDark),
        )
        .also(::persistSettings)
    }
  }

  fun toggleTheme() {
    _uiState.update { state ->
      val nextMode = if (state.isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
      state
        .copy(
          themeMode = nextMode,
          isDarkTheme = resolveIsDark(nextMode, state.systemDark),
        )
        .also(::persistSettings)
    }
  }

  fun setCalcMode(mode: CalcMode) {
    _uiState.update { it.copy(calcMode = mode) }
  }

  fun setDecimalPlaces(option: DecimalPlacesOption) {
    _uiState.update { state ->
      val updated = state.copy(decimalPlaces = option).also(::persistSettings)
      if (updated.expression.isNotEmpty()) recomputePreview(updated) else updated
    }
  }

  fun setAngleMode(mode: AngleMode) {
    _uiState.update { state ->
      val updated = state.copy(angleMode = mode).also(::persistSettings)
      recomputePreview(updated)
    }
  }

  fun toggleAngleMode() {
    _uiState.update { state ->
      val nextAngle = if (state.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
      val updated = state.copy(angleMode = nextAngle).also(::persistSettings)
      recomputePreview(updated)
    }
  }

  fun setVibrationEnabled(enabled: Boolean) {
    _uiState.update { state ->
      state.copy(vibrationEnabled = enabled).also(::persistSettings)
    }
  }

  fun setSoundEnabled(enabled: Boolean) {
    _uiState.update { state ->
      state.copy(soundEnabled = enabled).also(::persistSettings)
    }
  }

  fun setSaveHistoryEnabled(enabled: Boolean) {
    _uiState.update { state ->
      state.copy(saveHistoryEnabled = enabled).also(::persistSettings)
    }
  }

  fun submitFeedback(message: String) {
    val trimmed = message.trim()
    if (trimmed.isEmpty()) return
    settingsStore.saveFeedback(trimmed)
    _uiState.update { it.copy(feedbackCount = settingsStore.getFeedbackCount()) }
  }

  fun toggleInverse() {
    _uiState.update { it.copy(isInverseActive = !it.isInverseActive) }
  }

  fun reuseHistoryEntry(entry: HistoryEntity) {
    _uiState.update { state ->
      val reusedExpr = entry.expression.ifBlank { entry.rawResult.replace('-', '−') }
      val ans = entry.rawResult.toBigDecimalOrNull() ?: state.ansValue
      recomputePreview(
        state.copy(
          selectedTab = AppTab.CALCULATOR,
          expression = reusedExpr,
          justEvaluated = false,
          error = CalcError.NONE,
          ansValue = ans,
          hasAns = true,
        )
      )
    }
  }

  fun deleteHistoryEntry(id: Long) {
    viewModelScope.launch { historyStore.deleteEntry(id) }
  }

  fun clearHistory() {
    viewModelScope.launch { historyStore.clearAll() }
  }

  fun onKey(key: CalcKey) {
    var entryToSave: Pair<String, EvalResult.Success>? = null

    _uiState.update { state ->
      when (key) {
        CalcKey.Clear ->
          state.copy(
            expression = "",
            displayExpression = "",
            resultText = "0",
            copyableResult = "0",
            error = CalcError.NONE,
            justEvaluated = false,
          )

        CalcKey.Backspace -> handleBackspace(state)
        CalcKey.Equals -> {
          val (nextState, saved) = handleEquals(state)
          entryToSave = saved
          nextState
        }
        is CalcKey.Digit -> handleDigit(state, key.char)
        CalcKey.DoubleZero -> handleDoubleZero(state)
        CalcKey.Decimal -> handleDecimal(state)
        is CalcKey.Operator -> handleBinaryOperator(state, key.symbol.toString())
        CalcKey.Mod -> handleBinaryOperator(state, "mod")
        CalcKey.Power -> handleBinaryOperator(state, "^")
        CalcKey.NthRoot -> handleBinaryOperator(state, "ʸ√")
        CalcKey.Square -> handlePostfix(state, '²')
        CalcKey.Cube -> handlePostfix(state, '³')
        CalcKey.Factorial -> handlePostfix(state, '!')
        CalcKey.Percent -> handlePostfix(state, '%')
        CalcKey.Reciprocal -> handleReciprocal(state)
        CalcKey.Abs -> handlePrefixOrWrap(state, "abs(")
        CalcKey.TenPowerX -> handleValueInsertion(state, "10^(")
        CalcKey.EPowerX -> handleValueInsertion(state, "e^(")
        is CalcKey.Function -> handleValueInsertion(state, "${key.name}(")
        CalcKey.Pi -> handleValueInsertion(state, "π")
        CalcKey.Euler -> handleValueInsertion(state, "e")
        CalcKey.Ans -> handleValueInsertion(state, "Ans")
        CalcKey.LeftParen -> handleValueInsertion(state, "(")
        CalcKey.RightParen -> handleRightParen(state)
        CalcKey.MemoryClear -> state.copy(memoryValue = BigDecimal.ZERO, hasMemory = false)
        CalcKey.MemoryRecall -> {
          val baseExpr = if (state.justEvaluated) "" else state.expression
          val rawPlain = state.memoryValue.toPlainString().replace('-', '−')
          val memToken =
            if (state.memoryValue < BigDecimal.ZERO && CalculatorEngine.endsWithValue(baseExpr)) {
              "($rawPlain)"
            } else {
              rawPlain
            }
          handleValueInsertion(state, memToken)
        }
        CalcKey.MemoryAdd -> applyMemoryDelta(state, add = true)
        CalcKey.MemorySubtract -> applyMemoryDelta(state, add = false)
      }
    }

    if (_uiState.value.saveHistoryEnabled) {
      entryToSave?.let { (rawExpr, success) ->
        val formattedExpr = CalculatorEngine.formatExpressionForDisplay(rawExpr)
        viewModelScope.launch {
          historyStore.saveCalculation(
            expression = rawExpr,
            displayExpression = "$formattedExpr =",
            resultText = success.formatted,
            rawResult = success.rawPlain,
          )
        }
      }
    }
  }

  private fun applyMemoryDelta(state: CalculatorUiState, add: Boolean): CalculatorUiState {
    if (state.error != CalcError.NONE) return state
    val currentVal = state.copyableResult.toBigDecimalOrNull() ?: return state
    val updated =
      if (add) state.memoryValue.add(currentVal) else state.memoryValue.subtract(currentVal)
    val normalized =
      if (updated.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else updated.stripTrailingZeros()
    return state.copy(
      memoryValue = normalized,
      hasMemory = normalized.compareTo(BigDecimal.ZERO) != 0,
    )
  }

  private fun handleBackspace(state: CalculatorUiState): CalculatorUiState {
    if (state.justEvaluated) {
      return state.copy(
        expression = "",
        displayExpression = "",
        resultText = "0",
        copyableResult = "0",
        error = CalcError.NONE,
        justEvaluated = false,
      )
    }
    if (state.expression.isEmpty()) return state
    val nextExpr = CalculatorEngine.dropLastToken(state.expression)
    return recomputePreview(state.copy(expression = nextExpr, error = CalcError.NONE))
  }

  private fun handleDigit(state: CalculatorUiState, digit: Char): CalculatorUiState {
    val baseExpr = if (state.justEvaluated) "" else state.expression
    val currentToken = currentNumberToken(baseExpr)
    val nextExpr =
      when {
        currentToken == "0" || currentToken == "−0" -> baseExpr.dropLast(1) + digit
        else -> baseExpr + digit
      }
    return recomputePreview(
      state.copy(expression = nextExpr, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handleDoubleZero(state: CalculatorUiState): CalculatorUiState {
    val baseExpr = if (state.justEvaluated) "" else state.expression
    val currentToken = currentNumberToken(baseExpr)
    val nextExpr =
      when {
        currentToken.isEmpty() || currentToken == "−" -> "${baseExpr}0"
        currentToken == "0" || currentToken == "−0" -> baseExpr
        else -> "${baseExpr}00"
      }
    return recomputePreview(
      state.copy(expression = nextExpr, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handleDecimal(state: CalculatorUiState): CalculatorUiState {
    val baseExpr = if (state.justEvaluated) "" else state.expression
    val currentToken = currentNumberToken(baseExpr)
    if (currentToken.contains('.')) return state
    val nextExpr =
      if (currentToken.isEmpty() || currentToken == "−") "${baseExpr}0." else "$baseExpr."
    return recomputePreview(
      state.copy(expression = nextExpr, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handleValueInsertion(state: CalculatorUiState, token: String): CalculatorUiState {
    val baseExpr = if (state.justEvaluated) "" else state.expression
    return recomputePreview(
      state.copy(expression = baseExpr + token, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handleRightParen(state: CalculatorUiState): CalculatorUiState {
    if (state.justEvaluated) return state
    val openCount = state.expression.count { it == '(' }
    val closeCount = state.expression.count { it == ')' }
    if (openCount <= closeCount) return state
    if (!CalculatorEngine.endsWithValue(state.expression)) return state
    return recomputePreview(
      state.copy(expression = state.expression + ")", error = CalcError.NONE)
    )
  }

  private fun handleBinaryOperator(state: CalculatorUiState, opToken: String): CalculatorUiState {
    if (state.error != CalcError.NONE) return state
    val baseExpr =
      if (state.justEvaluated) {
        state.copyableResult.replace('-', '−')
      } else {
        state.expression
      }

    if (baseExpr.isEmpty()) {
      return if (opToken == "−") {
        recomputePreview(
          state.copy(expression = "−", justEvaluated = false, error = CalcError.NONE)
        )
      } else {
        state
      }
    }

    if (baseExpr == "−") {
      return if (opToken != "−") {
        state.copy(expression = "", displayExpression = "")
      } else {
        state
      }
    }

    if (baseExpr.endsWith("(")) {
      return if (opToken == "−") {
        recomputePreview(
          state.copy(expression = baseExpr + "−", justEvaluated = false, error = CalcError.NONE)
        )
      } else {
        state
      }
    }

    val nextExpr =
      when {
        baseExpr.endsWith("mod") -> baseExpr.dropLast(3) + opToken
        baseExpr.endsWith("ʸ√") -> baseExpr.dropLast(2) + opToken
        CalculatorEngine.isBinaryOperatorChar(baseExpr.last()) -> baseExpr.dropLast(1) + opToken
        else -> baseExpr + opToken
      }

    return recomputePreview(
      state.copy(expression = nextExpr, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handlePostfix(state: CalculatorUiState, suffix: Char): CalculatorUiState {
    if (state.error != CalcError.NONE) return state
    val baseExpr =
      if (state.justEvaluated) {
        state.copyableResult.replace('-', '−')
      } else {
        state.expression
      }
    if (!CalculatorEngine.endsWithValue(baseExpr)) return state
    return recomputePreview(
      state.copy(expression = baseExpr + suffix, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun handleReciprocal(state: CalculatorUiState): CalculatorUiState {
    return handlePrefixOrWrap(state, "1÷(")
  }

  private fun handlePrefixOrWrap(state: CalculatorUiState, prefix: String): CalculatorUiState {
    val baseExpr =
      if (state.justEvaluated) {
        state.copyableResult.replace('-', '−')
      } else {
        state.expression
      }

    if (baseExpr.isEmpty() || baseExpr.endsWith("(") || CalculatorEngine.endsWithBinaryOperator(baseExpr)) {
      return recomputePreview(
        state.copy(expression = baseExpr + prefix, justEvaluated = false, error = CalcError.NONE)
      )
    }

    // Wrap the trailing number/constant/parenthesized group
    val splitIdx = findTrailingOperandStart(baseExpr)
    val head = baseExpr.substring(0, splitIdx)
    val operand = baseExpr.substring(splitIdx)
    val nextExpr = "$head$prefix$operand)"
    return recomputePreview(
      state.copy(expression = nextExpr, justEvaluated = false, error = CalcError.NONE)
    )
  }

  private fun findTrailingOperandStart(expr: String): Int {
    if (expr.isEmpty()) return 0
    if (expr.endsWith(")")) {
      var depth = 0
      var i = expr.length - 1
      while (i >= 0) {
        if (expr[i] == ')') depth++
        else if (expr[i] == '(') {
          depth--
          if (depth == 0) {
            // Include preceding function name if any (e.g. sin(...))
            var fnStart = i
            while (fnStart > 0 && (expr[fnStart - 1].isLetter() || expr[fnStart - 1] in setOf('√', '∛', '⁻', '¹'))) {
              fnStart--
            }
            return fnStart
          }
        }
        i--
      }
      return 0
    }
    if (expr.endsWith("Ans")) return expr.length - 3
    if (expr.endsWith("π") || expr.endsWith("e")) return expr.length - 1

    var i = expr.length - 1
    while (i >= 0 && (expr[i].isDigit() || expr[i] == '.' || expr[i] in setOf('%', '!', '²', '³'))) {
      i--
    }
    if (
      i >= 0 &&
        expr[i] == '−' &&
        (i == 0 || expr[i - 1] == '(' || CalculatorEngine.isBinaryOperatorChar(expr[i - 1]))
    ) {
      return i
    }
    return i + 1
  }

  private fun handleEquals(state: CalculatorUiState): Pair<CalculatorUiState, Pair<String, EvalResult.Success>?> {
    if (state.expression.isEmpty()) return state to null

    return when (
      val eval =
        CalculatorEngine.evaluate(
          state.expression,
          state.angleMode,
          state.ansValue,
          state.decimalPlaces,
        )
    ) {
      is EvalResult.Success -> {
        val rawExpr = state.expression
        val formattedExpr = CalculatorEngine.formatExpressionForDisplay(rawExpr)
        val nextState =
          state.copy(
            expression = eval.rawPlain.replace('-', '−'),
            displayExpression = "$formattedExpr =",
            resultText = eval.formatted,
            copyableResult = eval.rawPlain,
            error = CalcError.NONE,
            justEvaluated = true,
            ansValue = eval.value,
            hasAns = true,
          )
        nextState to (rawExpr to eval)
      }
      EvalResult.DivideByZero ->
        state.copy(
          displayExpression = CalculatorEngine.formatExpressionForDisplay(state.expression),
          error = CalcError.DIVIDE_BY_ZERO,
          justEvaluated = false,
        ) to null
      EvalResult.DomainError ->
        state.copy(
          displayExpression = CalculatorEngine.formatExpressionForDisplay(state.expression),
          error = CalcError.DOMAIN_ERROR,
          justEvaluated = false,
        ) to null
      EvalResult.Invalid ->
        state.copy(
          displayExpression = CalculatorEngine.formatExpressionForDisplay(state.expression),
          error = CalcError.INVALID_EXPRESSION,
          justEvaluated = false,
        ) to null
      EvalResult.Empty -> state to null
    }
  }

  private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
    if (state.expression.isEmpty()) {
      return state.copy(
        displayExpression = "",
        resultText = "0",
        copyableResult = "0",
        error = CalcError.NONE,
      )
    }

    val displayExpr = CalculatorEngine.formatExpressionForDisplay(state.expression)
    return when (
      val eval =
        CalculatorEngine.evaluate(
          state.expression,
          state.angleMode,
          state.ansValue,
          state.decimalPlaces,
        )
    ) {
      is EvalResult.Success ->
        state.copy(
          displayExpression = displayExpr,
          resultText = eval.formatted,
          copyableResult = eval.rawPlain,
          error = CalcError.NONE,
        )
      EvalResult.DivideByZero ->
        state.copy(displayExpression = displayExpr, error = CalcError.DIVIDE_BY_ZERO)
      EvalResult.DomainError ->
        state.copy(displayExpression = displayExpr, error = CalcError.DOMAIN_ERROR)
      EvalResult.Invalid ->
        state.copy(displayExpression = displayExpr, error = CalcError.INVALID_EXPRESSION)
      EvalResult.Empty ->
        state.copy(
          displayExpression = displayExpr,
          resultText = "0",
          copyableResult = "0",
          error = CalcError.NONE,
        )
    }
  }

  private fun currentNumberToken(expr: String): String {
    if (expr.isEmpty()) return ""
    var idx = expr.length - 1
    while (idx >= 0) {
      val ch = expr[idx]
      if (ch.isDigit() || ch == '.') {
        idx--
      } else if (
        ch == '−' &&
          (idx == 0 || expr[idx - 1] == '(' || CalculatorEngine.isBinaryOperatorChar(expr[idx - 1]))
      ) {
        idx--
        break
      } else {
        break
      }
    }
    return expr.substring(idx + 1)
  }

  class Factory(
    private val historyStore: HistoryStore,
    private val settingsStore: AppSettingsStore = InMemoryAppSettingsStore(),
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CalculatorViewModel(historyStore, settingsStore) as T
    }
  }
}
