package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.calculator.AngleMode
import com.example.calculator.AppLanguage
import com.example.calculator.AppTab
import com.example.calculator.CalcKey
import com.example.calculator.CalculatorEngine
import com.example.calculator.CalculatorViewModel
import com.example.calculator.EvalResult
import com.example.data.AppDatabase
import com.example.data.AppSettings
import com.example.data.DecimalPlacesOption
import com.example.data.HistoryEntity
import com.example.data.HistoryRepository
import com.example.data.HistoryStore
import com.example.data.InMemoryAppSettingsStore
import com.example.data.SharedPrefsAppSettingsStore
import com.example.data.SharedPrefsToolPreferencesStore
import com.example.data.ThemeMode
import com.example.tools.AssetBhumiNaapRepository
import com.example.tools.ToolsViewModel
import com.example.ui.theme.DhuranCalculatorTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private class FakeHistoryStore : HistoryStore {
  private val list = MutableStateFlow<List<HistoryEntity>>(emptyList())
  private var nextId = 1L
  override val entries: Flow<List<HistoryEntity>> = list.asStateFlow()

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
    list.value = listOf(item) + list.value
  }

  override suspend fun deleteEntry(id: Long) {
    list.value = list.value.filterNot { it.id == id }
  }

  override suspend fun clearAll() {
    list.value = emptyList()
  }

  fun currentCount(): Int = list.value.size
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SettingsAndAppRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun sharedPrefsSettingsStoreAndDecimalPlacesWorkCorrectly() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = SharedPrefsAppSettingsStore(context)

    val custom =
      AppSettings(
        themeMode = ThemeMode.DARK,
        language = AppLanguage.HINDI,
        decimalPlaces = DecimalPlacesOption.FOUR,
        angleMode = AngleMode.RAD,
        vibrationEnabled = false,
        soundEnabled = true,
        saveHistoryEnabled = false,
      )
    store.saveSettings(custom)
    assertEquals(custom, store.loadSettings())

    store.saveFeedback("Great offline land tool!")
    assertEquals(1, store.getFeedbackCount())

    // Verify decimal places formatting in CalculatorEngine
    val res2 =
      CalculatorEngine.evaluate("1÷3", decimalPlaces = DecimalPlacesOption.TWO) as EvalResult.Success
    assertEquals("0.33", res2.formatted)
    val res4 =
      CalculatorEngine.evaluate("1÷3", decimalPlaces = DecimalPlacesOption.FOUR) as EvalResult.Success
    assertEquals("0.3333", res4.formatted)
    val res6 =
      CalculatorEngine.evaluate("1÷3", decimalPlaces = DecimalPlacesOption.SIX) as EvalResult.Success
    assertEquals("0.333333", res6.formatted)
  }

  @Test
  fun viewModelRespectsSaveHistoryToggleThemeSyncAndDefaultBhumiRegion() {
    val historyStore = FakeHistoryStore()
    val settingsStore = InMemoryAppSettingsStore()
    val vm = CalculatorViewModel(historyStore, settingsStore)

    // System theme tracks systemDark dynamically
    vm.initializeTheme(systemDark = true)
    assertTrue(vm.uiState.value.isDarkTheme)
    vm.setThemeMode(ThemeMode.LIGHT)
    assertFalse(vm.uiState.value.isDarkTheme)
    vm.setThemeMode(ThemeMode.SYSTEM)
    assertTrue(vm.uiState.value.isDarkTheme)

    // Save history OFF skips saving '=' to history
    vm.setSaveHistoryEnabled(false)
    vm.onKey(CalcKey.Digit('9'))
    vm.onKey(CalcKey.Operator('+'))
    vm.onKey(CalcKey.Digit('1'))
    vm.onKey(CalcKey.Equals)
    assertEquals("10", vm.uiState.value.resultText)
    assertEquals(0, historyStore.currentCount())

    // Default Bhumi Naap region persists in ToolPreferencesStore
    val context = ApplicationProvider.getApplicationContext<Context>()
    val toolsPrefs = SharedPrefsToolPreferencesStore(context)
    val bhumiRepo = AssetBhumiNaapRepository(context)
    val toolsVm1 = ToolsViewModel(toolsPrefs, bhumiRepo)
    toolsVm1.setDefaultBhumiRegion("uttar_pradesh", "varanasi")
    assertEquals("uttar_pradesh", toolsVm1.uiState.value.defaultBhumiStateId)
    assertEquals("varanasi", toolsVm1.uiState.value.defaultBhumiDistrictId)

    // Recreate ToolsViewModel and confirm defaults loaded
    val toolsVm2 = ToolsViewModel(toolsPrefs, bhumiRepo)
    assertEquals("uttar_pradesh", toolsVm2.uiState.value.bhumiNaap.selectedStateId)
    assertEquals("varanasi", toolsVm2.uiState.value.bhumiNaap.selectedDistrictId)
  }

  @Test
  fun settingsScreenNavigatesTranslatesAndOperatesAllGroupedControls() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val historyStore = FakeHistoryStore()
    val settingsStore = InMemoryAppSettingsStore()
    val calcVm = CalculatorViewModel(historyStore, settingsStore)
    val toolsVm =
      ToolsViewModel(SharedPrefsToolPreferencesStore(context), AssetBhumiNaapRepository(context))

    composeRule.setContent {
      DhuranCalculatorTheme {
        DhuranCalculatorApp(viewModel = calcVm, toolsViewModel = toolsVm)
      }
    }
    composeRule.waitForIdle()

    // Navigate to Tools and confirm back button returns to Calculator
    composeRule.onNodeWithTag("nav_tools").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("tools_back_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(AppTab.CALCULATOR, calcVm.uiState.value.selectedTab)

    // Navigate to History and confirm top back button returns to Calculator
    composeRule.onNodeWithTag("nav_history").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("history_top_back_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(AppTab.CALCULATOR, calcVm.uiState.value.selectedTab)

    // Navigate to Settings
    composeRule.onNodeWithTag("nav_settings").performClick()
    composeRule.waitForIdle()
    assertEquals(AppTab.SETTINGS, calcVm.uiState.value.selectedTab)

    // Verify grouped sections exist
    composeRule.onNodeWithText("Look").assertIsDisplayed()
    composeRule.onNodeWithText("Land (Bhumi Naap)").performScrollTo().assertIsDisplayed()

    // Switch Language to Hindi inside Settings and verify full Hindi translation
    composeRule.onNodeWithTag("settings_lang_hi").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals(AppLanguage.HINDI, calcVm.uiState.value.language)
    composeRule.onNodeWithText("दिखावट").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("भूमि नाप").performScrollTo().assertIsDisplayed()

    // Switch back to English and verify Decimal Places & Theme Mode
    composeRule.onNodeWithTag("settings_lang_en").performScrollTo().performClick()
    composeRule.onNodeWithTag("theme_mode_dark").performScrollTo().performClick()
    composeRule.onNodeWithTag("decimal_2").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals(ThemeMode.DARK, calcVm.uiState.value.themeMode)
    assertEquals(DecimalPlacesOption.TWO, calcVm.uiState.value.decimalPlaces)

    // Scroll to About section and test Feedback & Privacy Policy dialogs
    composeRule.onNodeWithTag("settings_feedback_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_feedback_input").performTextInput("Love the offline tools")
    composeRule.onNodeWithTag("settings_feedback_save_btn").performClick()
    composeRule.waitForIdle()
    assertEquals(1, calcVm.uiState.value.feedbackCount)

    composeRule.onNodeWithTag("settings_privacy_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_privacy_body_text").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_privacy_close_btn").performClick()
    composeRule.waitForIdle()

    // Settings back button returns to Calculator
    composeRule.onNodeWithTag("settings_back_button").performClick()
    composeRule.waitForIdle()
    assertEquals(AppTab.CALCULATOR, calcVm.uiState.value.selectedTab)
  }

  @Test
  @Config(qualifiers = "w360dp-h640dp", sdk = [36])
  fun smallPhone360dpHindiScientificAndKeyboardWorkWithoutOverflowOrCrash() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val historyStore = FakeHistoryStore()
    val settingsStore = SharedPrefsAppSettingsStore(context)
    val calcVm = CalculatorViewModel(historyStore, settingsStore)
    val toolsVm =
      ToolsViewModel(SharedPrefsToolPreferencesStore(context), AssetBhumiNaapRepository(context))

    calcVm.setLanguage(AppLanguage.HINDI)
    calcVm.setCalcMode(com.example.calculator.CalcMode.SCIENTIFIC)
    calcVm.onKey(CalcKey.Digit('5'))
    calcVm.onKey(CalcKey.Equals)
    calcVm.onKey(CalcKey.MemoryAdd)

    composeRule.setContent {
      DhuranCalculatorTheme(darkTheme = true) {
        DhuranCalculatorApp(viewModel = calcVm, toolsViewModel = toolsVm)
      }
    }
    composeRule.waitForIdle()

    // Copy pill + angle badge + equals key remain visible & accessible on 360dp Hindi Scientific screen
    composeRule.onNodeWithTag("copy_status_pill").assertIsDisplayed()
    composeRule.onNodeWithTag("angle_mode_toggle").assertIsDisplayed()
    composeRule.onNodeWithTag("key_equals").performScrollTo().assertIsDisplayed()

    // Hardware keyboard mapping test
    val keys = mutableListOf<CalcKey>()
    var copied = false
    val down2 =
      androidx.compose.ui.input.key.KeyEvent(
        android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_2)
      )
    val downEq =
      androidx.compose.ui.input.key.KeyEvent(
        android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER)
      )
    assertTrue(handleCalculatorKeyEvent(down2, { keys.add(it) }, { copied = true }))
    assertTrue(handleCalculatorKeyEvent(downEq, { keys.add(it) }, { copied = true }))
    assertEquals(listOf(CalcKey.Digit('2'), CalcKey.Equals), keys)
    assertFalse(copied)
  }

  @Test
  fun roomHistoryPersistsAcrossReopenDeleteSingleAndClearAll() {
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val dbName = "test_history_persist.db"
      context.deleteDatabase(dbName)

      val db1 =
        Room.databaseBuilder(context, AppDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()
      val repo1 = HistoryRepository(db1.historyDao())
      repo1.saveCalculation("25×4", "25×4 =", "100", "100")
      repo1.saveCalculation("sin(30)", "sin(30) =", "0.5", "0.5")
      val initial = repo1.entries.first()
      assertEquals(2, initial.size)
      assertTrue(initial.all { it.timestampMillis > 0L })
      db1.close()

      // Reopen database to verify disk persistence across restart/refresh
      val db2 =
        Room.databaseBuilder(context, AppDatabase::class.java, dbName)
          .allowMainThreadQueries()
          .build()
      val repo2 = HistoryRepository(db2.historyDao())
      val reopened = repo2.entries.first()
      assertEquals(2, reopened.size)

      // Delete single entry
      repo2.deleteEntry(reopened.first().id)
      assertEquals(1, repo2.entries.first().size)

      // Clear all entries
      repo2.clearAll()
      assertTrue(repo2.entries.first().isEmpty())
      db2.close()
      context.deleteDatabase(dbName)
    }
  }
}
