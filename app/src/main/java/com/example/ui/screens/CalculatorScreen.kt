package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.AngleMode
import com.example.calculator.AppLanguage
import com.example.calculator.CalcKey
import com.example.calculator.CalcMode
import com.example.calculator.CalculatorUiState
import com.example.ui.LocalizedStrings
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.LandscapeFullKeypad
import com.example.ui.components.ScientificKeypadSection

@Composable
fun CalculatorScreen(
  uiState: CalculatorUiState,
  strings: LocalizedStrings,
  copiedRecently: Boolean,
  onKeyPress: (CalcKey) -> Unit,
  onSelectMode: (CalcMode) -> Unit,
  onToggleAngleMode: () -> Unit,
  onToggleInverse: () -> Unit,
  onToggleLanguage: () -> Unit,
  onToggleTheme: () -> Unit,
  onResultTap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isLandscape = maxWidth > maxHeight

    if (isLandscape) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 960.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CalculatorTopBar(
          title = strings.appTitle,
          language = uiState.language,
          isDarkTheme = uiState.isDarkTheme,
          showAngleToggle = true,
          angleMode = uiState.angleMode,
          strings = strings,
          onToggleAngleMode = onToggleAngleMode,
          onToggleLanguage = onToggleLanguage,
          onToggleTheme = onToggleTheme,
        )

        CalculatorDisplay(
          expressionText = uiState.displayExpression,
          resultText = uiState.resultText,
          error = uiState.error,
          copiedRecently = copiedRecently,
          showAngleBadge = true,
          angleMode = uiState.angleMode,
          hasMemory = uiState.hasMemory,
          strings = strings,
          onResultTap = onResultTap,
          compact = true,
        )

        // Full keypad automatically shown in landscape
        LandscapeFullKeypad(
          hasMemory = uiState.hasMemory,
          onKeyPress = onKeyPress,
          vibrationEnabled = uiState.vibrationEnabled,
          soundEnabled = uiState.soundEnabled,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        )
      }
    } else {
      val needsScroll =
        maxHeight < 580.dp || (maxHeight < 780.dp && uiState.calcMode == CalcMode.SCIENTIFIC)
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 600.dp)
            .let { if (needsScroll) it.verticalScroll(rememberScrollState()) else it },
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        CalculatorTopBar(
          title = strings.appTitle,
          language = uiState.language,
          isDarkTheme = uiState.isDarkTheme,
          showAngleToggle = false,
          angleMode = uiState.angleMode,
          strings = strings,
          onToggleAngleMode = onToggleAngleMode,
          onToggleLanguage = onToggleLanguage,
          onToggleTheme = onToggleTheme,
        )

        ModeControlRow(
          calcMode = uiState.calcMode,
          angleMode = uiState.angleMode,
          strings = strings,
          onSelectMode = onSelectMode,
          onToggleAngleMode = onToggleAngleMode,
        )

        Spacer(modifier = Modifier.height(6.dp))

        CalculatorDisplay(
          expressionText = uiState.displayExpression,
          resultText = uiState.resultText,
          error = uiState.error,
          copiedRecently = copiedRecently,
          showAngleBadge = uiState.calcMode == CalcMode.SCIENTIFIC,
          angleMode = uiState.angleMode,
          hasMemory = uiState.hasMemory,
          strings = strings,
          onResultTap = onResultTap,
          compact = false,
        )

        Spacer(modifier = Modifier.height(10.dp))

        AnimatedVisibility(
          visible = uiState.calcMode == CalcMode.SCIENTIFIC,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
          modifier =
            if (needsScroll) {
              Modifier.fillMaxWidth().height(220.dp)
            } else {
              Modifier.fillMaxWidth().weight(0.42f)
            },
        ) {
          ScientificKeypadSection(
            isInverseActive = uiState.isInverseActive,
            hasMemory = uiState.hasMemory,
            onToggleInverse = onToggleInverse,
            onKeyPress = onKeyPress,
            vibrationEnabled = uiState.vibrationEnabled,
            soundEnabled = uiState.soundEnabled,
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp),
          )
        }

        CalculatorKeypad(
          onKeyPress = onKeyPress,
          vibrationEnabled = uiState.vibrationEnabled,
          soundEnabled = uiState.soundEnabled,
          modifier =
            if (needsScroll) {
              Modifier.fillMaxWidth().height(300.dp)
            } else {
              Modifier.fillMaxWidth()
                .weight(if (uiState.calcMode == CalcMode.SCIENTIFIC) 0.58f else 1f)
            },
        )
      }
    }
  }
}

@Composable
private fun ModeControlRow(
  calcMode: CalcMode,
  angleMode: AngleMode,
  strings: LocalizedStrings,
  onSelectMode: (CalcMode) -> Unit,
  onToggleAngleMode: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Basic / Scientific segmented toggle
    Box(
      modifier =
        Modifier.weight(1f, fill = false)
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(50))
          .clickable(role = Role.Button) {
            onSelectMode(
              if (calcMode == CalcMode.BASIC) CalcMode.SCIENTIFIC else CalcMode.BASIC
            )
          }
          .testTag("mode_toggle_button"),
      contentAlignment = Alignment.Center,
    ) {
      Row(
        modifier =
          Modifier.clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SegmentedPillItem(text = strings.modeBasic, selected = calcMode == CalcMode.BASIC)
        SegmentedPillItem(
          text = strings.modeScientific,
          selected = calcMode == CalcMode.SCIENTIFIC,
        )
      }
    }

    if (calcMode == CalcMode.SCIENTIFIC) {
      Spacer(modifier = Modifier.weight(1f))
      AngleSwitchPill(
        angleMode = angleMode,
        strings = strings,
        onToggleAngleMode = onToggleAngleMode,
      )
    }
  }
}

@Composable
private fun AngleSwitchPill(
  angleMode: AngleMode,
  strings: LocalizedStrings,
  onToggleAngleMode: () -> Unit,
) {
  Box(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(role = Role.Button, onClick = onToggleAngleMode)
        .testTag("angle_mode_toggle"),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.clip(RoundedCornerShape(50))
          .background(MaterialTheme.colorScheme.surface)
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
          .padding(3.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SegmentedPillItem(text = strings.angleDeg, selected = angleMode == AngleMode.DEG)
      SegmentedPillItem(text = strings.angleRad, selected = angleMode == AngleMode.RAD)
    }
  }
}

@Composable
fun CalculatorTopBar(
  title: String,
  language: AppLanguage,
  isDarkTheme: Boolean,
  onToggleLanguage: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
  showAngleToggle: Boolean = false,
  angleMode: AngleMode = AngleMode.DEG,
  strings: LocalizedStrings? = null,
  onToggleAngleMode: (() -> Unit)? = null,
  onBack: (() -> Unit)? = null,
  backTag: String = "top_back_button",
  backContentDescription: String? = null,
) {
  val langCd = stringResource(R.string.cd_toggle_language)
  val themeCd = stringResource(R.string.cd_toggle_theme)
  val enLabel = stringResource(R.string.toggle_lang_en)
  val hiLabel = stringResource(R.string.toggle_lang_hi)
  val fallbackBackCd = stringResource(R.string.cd_back)

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (onBack != null) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag(backTag),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = backContentDescription ?: fallbackBackCd,
          )
        }
        Spacer(modifier = Modifier.width(2.dp))
      } else {
        Box(
          modifier =
            Modifier.size(32.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Calculate,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(19.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (showAngleToggle && strings != null && onToggleAngleMode != null) {
        AngleSwitchPill(
          angleMode = angleMode,
          strings = strings,
          onToggleAngleMode = onToggleAngleMode,
        )
        Spacer(modifier = Modifier.width(6.dp))
      }

      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Button, onClick = onToggleLanguage)
            .semantics { contentDescription = langCd }
            .testTag("language_toggle_button"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(50))
              .background(MaterialTheme.colorScheme.surface)
              .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
              .padding(3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SegmentedPillItem(text = enLabel, selected = language == AppLanguage.ENGLISH)
          SegmentedPillItem(text = hiLabel, selected = language == AppLanguage.HINDI)
        }
      }

      Spacer(modifier = Modifier.width(2.dp))

      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier.testTag("theme_toggle_button"),
      ) {
        Icon(
          imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
          contentDescription = themeCd,
          tint = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun SegmentedPillItem(text: String, selected: Boolean) {
  Surface(
    shape = RoundedCornerShape(50),
    color =
      if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.surface
      },
  ) {
    Text(
      text = text,
      style =
        MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
      color =
        if (selected) {
          MaterialTheme.colorScheme.onPrimary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}
