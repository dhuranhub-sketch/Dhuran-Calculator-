package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.focusable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.AppTab
import com.example.calculator.CalcError
import com.example.calculator.CalcKey
import com.example.calculator.CalculatorUiState
import com.example.calculator.CalculatorViewModel
import com.example.data.AppDatabase
import com.example.data.HistoryEntity
import com.example.data.HistoryRepository
import com.example.data.SharedPrefsAppSettingsStore
import com.example.data.SharedPrefsToolPreferencesStore
import com.example.tools.AssetBhumiNaapRepository
import com.example.tools.ToolsUiState
import com.example.tools.ToolsViewModel
import com.example.ui.LocalizedStrings
import com.example.ui.rememberLocalizedStrings
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.tabLabel
import com.example.ui.theme.DhuranCalculatorTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val historyRepository = HistoryRepository(AppDatabase.getInstance(applicationContext).historyDao())
    val settingsStore = SharedPrefsAppSettingsStore(applicationContext)
    val calcFactory = CalculatorViewModel.Factory(historyRepository, settingsStore)
    val toolsPrefsStore = SharedPrefsToolPreferencesStore(applicationContext)
    val bhumiRepository = AssetBhumiNaapRepository(applicationContext)
    val toolsFactory = ToolsViewModel.Factory(toolsPrefsStore, bhumiRepository)

    setContent {
      val viewModel: CalculatorViewModel = viewModel(factory = calcFactory)
      val toolsViewModel: ToolsViewModel = viewModel(factory = toolsFactory)
      val systemDark = isSystemInDarkTheme()
      LaunchedEffect(systemDark) { viewModel.initializeTheme(systemDark) }

      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      LaunchedEffect(uiState.isDarkTheme) {
        enableEdgeToEdge(
          statusBarStyle =
            if (uiState.isDarkTheme) {
              SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              )
            },
          navigationBarStyle =
            if (uiState.isDarkTheme) {
              SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            } else {
              SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
              )
            },
        )
      }

      DhuranCalculatorTheme(darkTheme = uiState.isDarkTheme) {
        DhuranCalculatorApp(viewModel = viewModel, toolsViewModel = toolsViewModel)
      }
    }
  }
}

private data class NavTabSpec(
  val tab: AppTab,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
)

private val navTabs =
  listOf(
    NavTabSpec(
      tab = AppTab.CALCULATOR,
      selectedIcon = Icons.Filled.Calculate,
      unselectedIcon = Icons.Outlined.Calculate,
      tag = "nav_calculator",
    ),
    NavTabSpec(
      tab = AppTab.TOOLS,
      selectedIcon = Icons.Filled.Build,
      unselectedIcon = Icons.Outlined.Build,
      tag = "nav_tools",
    ),
    NavTabSpec(
      tab = AppTab.HISTORY,
      selectedIcon = Icons.Filled.History,
      unselectedIcon = Icons.Outlined.History,
      tag = "nav_history",
    ),
    NavTabSpec(
      tab = AppTab.SETTINGS,
      selectedIcon = Icons.Filled.Settings,
      unselectedIcon = Icons.Outlined.Settings,
      tag = "nav_settings",
    ),
  )

@Composable
fun DhuranCalculatorApp(
  viewModel: CalculatorViewModel,
  toolsViewModel: ToolsViewModel,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val toolsState by toolsViewModel.uiState.collectAsStateWithLifecycle()
  val historyEntries by viewModel.historyEntries.collectAsStateWithLifecycle()
  val strings = rememberLocalizedStrings(uiState.language)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var copiedRecently by remember { mutableStateOf(false) }
  var copyResetJob by remember { mutableStateOf<Job?>(null) }
  val focusRequester = remember { FocusRequester() }

  fun copyPlainText(text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("Result", text))
  }

  fun copyResult() {
    if (uiState.error != CalcError.NONE) return
    copyPlainText(uiState.copyableResult)
    copiedRecently = true
    copyResetJob?.cancel()
    copyResetJob =
      scope.launch {
        delay(1600L)
        copiedRecently = false
      }
  }

  BackHandler(enabled = uiState.selectedTab != AppTab.CALCULATOR) {
    viewModel.selectTab(AppTab.CALCULATOR)
  }

  LaunchedEffect(uiState.selectedTab, uiState.calcMode) {
    if (uiState.selectedTab == AppTab.CALCULATOR) {
      focusRequester.requestFocus()
    }
  }

  val keyboardModifier =
    Modifier.focusRequester(focusRequester).focusable().onPreviewKeyEvent { event ->
      if (uiState.selectedTab != AppTab.CALCULATOR) return@onPreviewKeyEvent false
      handleCalculatorKeyEvent(
        event = event,
        onKey = viewModel::onKey,
        onCopy = ::copyResult,
      )
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize().then(keyboardModifier)) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          DhuranNavigationRail(
            selectedTab = uiState.selectedTab,
            strings = strings,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier.fillMaxHeight(),
          )
          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            TabContent(
              uiState = uiState,
              toolsState = toolsState,
              historyEntries = historyEntries,
              strings = strings,
              copiedRecently = copiedRecently,
              viewModel = viewModel,
              toolsViewModel = toolsViewModel,
              onCopyCalcResult = ::copyResult,
              onCopyToolResult = ::copyPlainText,
            )
          }
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          DhuranBottomNavBar(
            selectedTab = uiState.selectedTab,
            strings = strings,
            onSelectTab = viewModel::selectTab,
          )
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          TabContent(
            uiState = uiState,
            toolsState = toolsState,
            historyEntries = historyEntries,
            strings = strings,
            copiedRecently = copiedRecently,
            viewModel = viewModel,
            toolsViewModel = toolsViewModel,
            onCopyCalcResult = ::copyResult,
            onCopyToolResult = ::copyPlainText,
          )
        }
      }
    }
  }
}

@Composable
private fun TabContent(
  uiState: CalculatorUiState,
  toolsState: ToolsUiState,
  historyEntries: List<HistoryEntity>,
  strings: LocalizedStrings,
  copiedRecently: Boolean,
  viewModel: CalculatorViewModel,
  toolsViewModel: ToolsViewModel,
  onCopyCalcResult: () -> Unit,
  onCopyToolResult: (String) -> Unit,
) {
  Crossfade(targetState = uiState.selectedTab, label = "tab_crossfade") { tab ->
    when (tab) {
      AppTab.CALCULATOR ->
        CalculatorScreen(
          uiState = uiState,
          strings = strings,
          copiedRecently = copiedRecently,
          onKeyPress = viewModel::onKey,
          onSelectMode = viewModel::setCalcMode,
          onToggleAngleMode = viewModel::toggleAngleMode,
          onToggleInverse = viewModel::toggleInverse,
          onToggleLanguage = viewModel::toggleLanguage,
          onToggleTheme = viewModel::toggleTheme,
          onResultTap = onCopyCalcResult,
        )
      AppTab.TOOLS ->
        ToolsScreen(
          appUiState = uiState,
          toolsState = toolsState,
          strings = strings,
          toolsViewModel = toolsViewModel,
          onToggleLanguage = viewModel::toggleLanguage,
          onToggleTheme = viewModel::toggleTheme,
          onCopyText = onCopyToolResult,
          onBackToCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
        )
      AppTab.HISTORY ->
        HistoryScreen(
          uiState = uiState,
          entries = historyEntries,
          strings = strings,
          onToggleLanguage = viewModel::toggleLanguage,
          onToggleTheme = viewModel::toggleTheme,
          onReuseEntry = viewModel::reuseHistoryEntry,
          onDeleteEntry = viewModel::deleteHistoryEntry,
          onClearAll = viewModel::clearHistory,
          onBackToCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
        )
      AppTab.SETTINGS ->
        SettingsScreen(
          uiState = uiState,
          toolsState = toolsState,
          historyCount = historyEntries.size,
          strings = strings,
          onSelectThemeMode = viewModel::setThemeMode,
          onSelectLanguage = viewModel::setLanguage,
          onSelectDecimalPlaces = viewModel::setDecimalPlaces,
          onSelectAngleMode = viewModel::setAngleMode,
          onToggleVibration = viewModel::setVibrationEnabled,
          onToggleSound = viewModel::setSoundEnabled,
          onSelectDefaultBhumiRegion = toolsViewModel::setDefaultBhumiRegion,
          onToggleSaveHistory = viewModel::setSaveHistoryEnabled,
          onClearHistory = viewModel::clearHistory,
          onSubmitFeedback = viewModel::submitFeedback,
          onBackToCalculator = { viewModel.selectTab(AppTab.CALCULATOR) },
        )
    }
  }
}

@Composable
private fun DhuranBottomNavBar(
  selectedTab: AppTab,
  strings: LocalizedStrings,
  onSelectTab: (AppTab) -> Unit,
) {
  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    navTabs.forEach { spec ->
      val selected = selectedTab == spec.tab
      val label = strings.tabLabel(spec.tab)
      NavigationBarItem(
        selected = selected,
        onClick = { onSelectTab(spec.tab) },
        icon = {
          Icon(
            imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
            contentDescription = label,
          )
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors =
          NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
        modifier = Modifier.testTag(spec.tag),
      )
    }
  }
}

@Composable
private fun DhuranNavigationRail(
  selectedTab: AppTab,
  strings: LocalizedStrings,
  onSelectTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  NavigationRail(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    navTabs.forEach { spec ->
      val selected = selectedTab == spec.tab
      val label = strings.tabLabel(spec.tab)
      NavigationRailItem(
        selected = selected,
        onClick = { onSelectTab(spec.tab) },
        icon = {
          Icon(
            imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
            contentDescription = label,
          )
        },
        label = {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        colors =
          NavigationRailItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
          ),
        modifier = Modifier.testTag(spec.tag),
      )
    }
  }
}

internal fun handleCalculatorKeyEvent(
  event: KeyEvent,
  onKey: (CalcKey) -> Unit,
  onCopy: () -> Unit,
): Boolean {
  if (event.type != KeyEventType.KeyDown) return false

  if (event.isCtrlPressed && event.key == Key.C) {
    onCopy()
    return true
  }

  val mapped: CalcKey? =
    when (event.key) {
      Key.Zero -> if (event.isShiftPressed) CalcKey.RightParen else CalcKey.Digit('0')
      Key.NumPad0 -> CalcKey.Digit('0')
      Key.One, Key.NumPad1 -> CalcKey.Digit('1')
      Key.Two, Key.NumPad2 -> CalcKey.Digit('2')
      Key.Three, Key.NumPad3 -> CalcKey.Digit('3')
      Key.Four, Key.NumPad4 -> CalcKey.Digit('4')
      Key.Five -> if (event.isShiftPressed) CalcKey.Percent else CalcKey.Digit('5')
      Key.NumPad5 -> CalcKey.Digit('5')
      Key.Six -> if (event.isShiftPressed) CalcKey.Power else CalcKey.Digit('6')
      Key.NumPad6 -> CalcKey.Digit('6')
      Key.Seven, Key.NumPad7 -> CalcKey.Digit('7')
      Key.Eight -> if (event.isShiftPressed) CalcKey.Operator('×') else CalcKey.Digit('8')
      Key.NumPad8 -> CalcKey.Digit('8')
      Key.Nine -> if (event.isShiftPressed) CalcKey.LeftParen else CalcKey.Digit('9')
      Key.NumPad9 -> CalcKey.Digit('9')
      Key.Period, Key.NumPadDot -> CalcKey.Decimal
      Key.Plus, Key.NumPadAdd -> CalcKey.Operator('+')
      Key.Equals -> if (event.isShiftPressed) CalcKey.Operator('+') else CalcKey.Equals
      Key.NumPadEquals -> CalcKey.Equals
      Key.Minus, Key.NumPadSubtract -> CalcKey.Operator('−')
      Key.Multiply, Key.NumPadMultiply -> CalcKey.Operator('×')
      Key.Slash, Key.NumPadDivide -> CalcKey.Operator('÷')
      Key.Enter, Key.NumPadEnter -> CalcKey.Equals
      Key.Backspace -> CalcKey.Backspace
      Key.Escape, Key.Delete, Key.C -> CalcKey.Clear
      else -> null
    }

  if (mapped != null) {
    onKey(mapped)
    return true
  }
  return false
}
