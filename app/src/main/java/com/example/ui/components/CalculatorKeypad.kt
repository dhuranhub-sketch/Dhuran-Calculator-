package com.example.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.calculator.CalcKey
import com.example.ui.theme.LocalCalculatorPalette
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily

private enum class KeyRole {
  DIGIT,
  UTILITY,
  OPERATOR,
  EQUALS,
  SCIENTIFIC,
  SCI_ACTIVE,
}

private data class KeypadItem(
  val label: String,
  val key: CalcKey?,
  val role: KeyRole,
  val tag: String,
  val icon: ImageVector? = null,
  val contentDescRes: Int? = null,
  val isToggleAction: Boolean = false,
)

@Composable
fun CalculatorKeypad(
  onKeyPress: (CalcKey) -> Unit,
  modifier: Modifier = Modifier,
  vibrationEnabled: Boolean = true,
  soundEnabled: Boolean = false,
) {
  val rows = remember { basicRows() }
  KeypadGrid(
    rows = rows,
    onItemClick = { item -> item.key?.let(onKeyPress) },
    spacing = 10.dp,
    minKeyHeight = 52.dp,
    compactText = false,
    vibrationEnabled = vibrationEnabled,
    soundEnabled = soundEnabled,
    modifier = modifier,
  )
}

@Composable
fun ScientificKeypadSection(
  isInverseActive: Boolean,
  hasMemory: Boolean,
  onToggleInverse: () -> Unit,
  onKeyPress: (CalcKey) -> Unit,
  modifier: Modifier = Modifier,
  vibrationEnabled: Boolean = true,
  soundEnabled: Boolean = false,
) {
  val rows =
    remember(isInverseActive, hasMemory) {
      listOf(
        listOf(
          KeypadItem("MC", CalcKey.MemoryClear, if (hasMemory) KeyRole.OPERATOR else KeyRole.SCIENTIFIC, "key_mc"),
          KeypadItem("MR", CalcKey.MemoryRecall, if (hasMemory) KeyRole.OPERATOR else KeyRole.SCIENTIFIC, "key_mr"),
          KeypadItem("M+", CalcKey.MemoryAdd, KeyRole.SCIENTIFIC, "key_m_plus"),
          KeypadItem("M−", CalcKey.MemorySubtract, KeyRole.SCIENTIFIC, "key_m_minus"),
          KeypadItem("Ans", CalcKey.Ans, KeyRole.SCIENTIFIC, "key_ans"),
          KeypadItem(
            "Inv",
            null,
            if (isInverseActive) KeyRole.SCI_ACTIVE else KeyRole.UTILITY,
            "key_inv",
            contentDescRes = R.string.cd_key_inv,
            isToggleAction = true,
          ),
        ),
        listOf(
          if (isInverseActive) {
            KeypadItem("sin⁻¹", CalcKey.Function("sin⁻¹"), KeyRole.SCIENTIFIC, "key_asin")
          } else {
            KeypadItem("sin", CalcKey.Function("sin"), KeyRole.SCIENTIFIC, "key_sin")
          },
          if (isInverseActive) {
            KeypadItem("cos⁻¹", CalcKey.Function("cos⁻¹"), KeyRole.SCIENTIFIC, "key_acos")
          } else {
            KeypadItem("cos", CalcKey.Function("cos"), KeyRole.SCIENTIFIC, "key_cos")
          },
          if (isInverseActive) {
            KeypadItem("tan⁻¹", CalcKey.Function("tan⁻¹"), KeyRole.SCIENTIFIC, "key_atan")
          } else {
            KeypadItem("tan", CalcKey.Function("tan"), KeyRole.SCIENTIFIC, "key_tan")
          },
          KeypadItem("log", CalcKey.Function("log"), KeyRole.SCIENTIFIC, "key_log"),
          KeypadItem("ln", CalcKey.Function("ln"), KeyRole.SCIENTIFIC, "key_ln"),
          KeypadItem("mod", CalcKey.Mod, KeyRole.SCIENTIFIC, "key_mod"),
        ),
        listOf(
          if (isInverseActive) {
            KeypadItem("x³", CalcKey.Cube, KeyRole.SCIENTIFIC, "key_cube")
          } else {
            KeypadItem("x²", CalcKey.Square, KeyRole.SCIENTIFIC, "key_square")
          },
          KeypadItem("xʸ", CalcKey.Power, KeyRole.SCIENTIFIC, "key_power"),
          if (isInverseActive) {
            KeypadItem("∛", CalcKey.Function("∛"), KeyRole.SCIENTIFIC, "key_cbrt")
          } else {
            KeypadItem("√", CalcKey.Function("√"), KeyRole.SCIENTIFIC, "key_sqrt")
          },
          KeypadItem("ʸ√x", CalcKey.NthRoot, KeyRole.SCIENTIFIC, "key_nroot"),
          if (isInverseActive) {
            KeypadItem("eˣ", CalcKey.EPowerX, KeyRole.SCIENTIFIC, "key_exp")
          } else {
            KeypadItem("10ˣ", CalcKey.TenPowerX, KeyRole.SCIENTIFIC, "key_10pow")
          },
          KeypadItem("1/x", CalcKey.Reciprocal, KeyRole.SCIENTIFIC, "key_reciprocal"),
        ),
        listOf(
          KeypadItem("x!", CalcKey.Factorial, KeyRole.SCIENTIFIC, "key_factorial"),
          KeypadItem("|x|", CalcKey.Abs, KeyRole.SCIENTIFIC, "key_abs"),
          KeypadItem("π", CalcKey.Pi, KeyRole.SCIENTIFIC, "key_pi"),
          KeypadItem("e", CalcKey.Euler, KeyRole.SCIENTIFIC, "key_e"),
          KeypadItem("(", CalcKey.LeftParen, KeyRole.SCIENTIFIC, "key_lparen", contentDescRes = R.string.cd_key_open_paren),
          KeypadItem(")", CalcKey.RightParen, KeyRole.SCIENTIFIC, "key_rparen", contentDescRes = R.string.cd_key_close_paren),
        ),
      )
    }

  KeypadGrid(
    rows = rows,
    onItemClick = { item ->
      if (item.isToggleAction) onToggleInverse() else item.key?.let(onKeyPress)
    },
    spacing = 6.dp,
    minKeyHeight = 48.dp,
    compactText = true,
    vibrationEnabled = vibrationEnabled,
    soundEnabled = soundEnabled,
    modifier = modifier,
  )
}

@Composable
fun LandscapeFullKeypad(
  hasMemory: Boolean,
  onKeyPress: (CalcKey) -> Unit,
  modifier: Modifier = Modifier,
  vibrationEnabled: Boolean = true,
  soundEnabled: Boolean = false,
) {
  val sciRows =
    remember(hasMemory) {
      listOf(
        listOf(
          KeypadItem("MC", CalcKey.MemoryClear, if (hasMemory) KeyRole.OPERATOR else KeyRole.SCIENTIFIC, "key_mc"),
          KeypadItem("MR", CalcKey.MemoryRecall, if (hasMemory) KeyRole.OPERATOR else KeyRole.SCIENTIFIC, "key_mr"),
          KeypadItem("M+", CalcKey.MemoryAdd, KeyRole.SCIENTIFIC, "key_m_plus"),
          KeypadItem("M−", CalcKey.MemorySubtract, KeyRole.SCIENTIFIC, "key_m_minus"),
          KeypadItem("Ans", CalcKey.Ans, KeyRole.SCIENTIFIC, "key_ans"),
          KeypadItem("mod", CalcKey.Mod, KeyRole.SCIENTIFIC, "key_mod"),
        ),
        listOf(
          KeypadItem("sin", CalcKey.Function("sin"), KeyRole.SCIENTIFIC, "key_sin"),
          KeypadItem("cos", CalcKey.Function("cos"), KeyRole.SCIENTIFIC, "key_cos"),
          KeypadItem("tan", CalcKey.Function("tan"), KeyRole.SCIENTIFIC, "key_tan"),
          KeypadItem("sin⁻¹", CalcKey.Function("sin⁻¹"), KeyRole.SCIENTIFIC, "key_asin"),
          KeypadItem("cos⁻¹", CalcKey.Function("cos⁻¹"), KeyRole.SCIENTIFIC, "key_acos"),
          KeypadItem("tan⁻¹", CalcKey.Function("tan⁻¹"), KeyRole.SCIENTIFIC, "key_atan"),
        ),
        listOf(
          KeypadItem("x²", CalcKey.Square, KeyRole.SCIENTIFIC, "key_square"),
          KeypadItem("x³", CalcKey.Cube, KeyRole.SCIENTIFIC, "key_cube"),
          KeypadItem("xʸ", CalcKey.Power, KeyRole.SCIENTIFIC, "key_power"),
          KeypadItem("√", CalcKey.Function("√"), KeyRole.SCIENTIFIC, "key_sqrt"),
          KeypadItem("∛", CalcKey.Function("∛"), KeyRole.SCIENTIFIC, "key_cbrt"),
          KeypadItem("ʸ√x", CalcKey.NthRoot, KeyRole.SCIENTIFIC, "key_nroot"),
        ),
        listOf(
          KeypadItem("log", CalcKey.Function("log"), KeyRole.SCIENTIFIC, "key_log"),
          KeypadItem("ln", CalcKey.Function("ln"), KeyRole.SCIENTIFIC, "key_ln"),
          KeypadItem("10ˣ", CalcKey.TenPowerX, KeyRole.SCIENTIFIC, "key_10pow"),
          KeypadItem("eˣ", CalcKey.EPowerX, KeyRole.SCIENTIFIC, "key_exp"),
          KeypadItem("1/x", CalcKey.Reciprocal, KeyRole.SCIENTIFIC, "key_reciprocal"),
          KeypadItem("|x|", CalcKey.Abs, KeyRole.SCIENTIFIC, "key_abs"),
        ),
        listOf(
          KeypadItem("x!", CalcKey.Factorial, KeyRole.SCIENTIFIC, "key_factorial"),
          KeypadItem("π", CalcKey.Pi, KeyRole.SCIENTIFIC, "key_pi"),
          KeypadItem("e", CalcKey.Euler, KeyRole.SCIENTIFIC, "key_e"),
          KeypadItem("(", CalcKey.LeftParen, KeyRole.SCIENTIFIC, "key_lparen", contentDescRes = R.string.cd_key_open_paren),
          KeypadItem(")", CalcKey.RightParen, KeyRole.SCIENTIFIC, "key_rparen", contentDescRes = R.string.cd_key_close_paren),
          KeypadItem("%", CalcKey.Percent, KeyRole.UTILITY, "key_percent_sci", contentDescRes = R.string.cd_key_percent),
        ),
      )
    }

  val basic = remember { basicRows() }

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    KeypadGrid(
      rows = sciRows,
      onItemClick = { item -> item.key?.let(onKeyPress) },
      spacing = 6.dp,
      minKeyHeight = 48.dp,
      compactText = true,
      vibrationEnabled = vibrationEnabled,
      soundEnabled = soundEnabled,
      modifier = Modifier.weight(0.58f).fillMaxHeight(),
    )
    KeypadGrid(
      rows = basic,
      onItemClick = { item -> item.key?.let(onKeyPress) },
      spacing = 6.dp,
      minKeyHeight = 48.dp,
      compactText = true,
      vibrationEnabled = vibrationEnabled,
      soundEnabled = soundEnabled,
      modifier = Modifier.weight(0.42f).fillMaxHeight(),
    )
  }
}

private fun basicRows(): List<List<KeypadItem>> =
  listOf(
    listOf(
      KeypadItem("AC", CalcKey.Clear, KeyRole.UTILITY, "key_ac", contentDescRes = R.string.cd_key_clear),
      KeypadItem(
        "⌫",
        CalcKey.Backspace,
        KeyRole.UTILITY,
        "key_backspace",
        icon = Icons.AutoMirrored.Rounded.Backspace,
        contentDescRes = R.string.cd_key_backspace,
      ),
      KeypadItem("%", CalcKey.Percent, KeyRole.UTILITY, "key_percent", contentDescRes = R.string.cd_key_percent),
      KeypadItem("÷", CalcKey.Operator('÷'), KeyRole.OPERATOR, "key_divide", contentDescRes = R.string.cd_key_divide),
    ),
    listOf(
      KeypadItem("7", CalcKey.Digit('7'), KeyRole.DIGIT, "key_7"),
      KeypadItem("8", CalcKey.Digit('8'), KeyRole.DIGIT, "key_8"),
      KeypadItem("9", CalcKey.Digit('9'), KeyRole.DIGIT, "key_9"),
      KeypadItem("×", CalcKey.Operator('×'), KeyRole.OPERATOR, "key_multiply", contentDescRes = R.string.cd_key_multiply),
    ),
    listOf(
      KeypadItem("4", CalcKey.Digit('4'), KeyRole.DIGIT, "key_4"),
      KeypadItem("5", CalcKey.Digit('5'), KeyRole.DIGIT, "key_5"),
      KeypadItem("6", CalcKey.Digit('6'), KeyRole.DIGIT, "key_6"),
      KeypadItem("−", CalcKey.Operator('−'), KeyRole.OPERATOR, "key_subtract", contentDescRes = R.string.cd_key_subtract),
    ),
    listOf(
      KeypadItem("1", CalcKey.Digit('1'), KeyRole.DIGIT, "key_1"),
      KeypadItem("2", CalcKey.Digit('2'), KeyRole.DIGIT, "key_2"),
      KeypadItem("3", CalcKey.Digit('3'), KeyRole.DIGIT, "key_3"),
      KeypadItem("+", CalcKey.Operator('+'), KeyRole.OPERATOR, "key_add", contentDescRes = R.string.cd_key_add),
    ),
    listOf(
      KeypadItem("00", CalcKey.DoubleZero, KeyRole.DIGIT, "key_00", contentDescRes = R.string.cd_key_double_zero),
      KeypadItem("0", CalcKey.Digit('0'), KeyRole.DIGIT, "key_0"),
      KeypadItem(".", CalcKey.Decimal, KeyRole.DIGIT, "key_decimal", contentDescRes = R.string.cd_key_decimal),
      KeypadItem("=", CalcKey.Equals, KeyRole.EQUALS, "key_equals", contentDescRes = R.string.cd_key_equals),
    ),
  )

@Composable
private fun KeypadGrid(
  rows: List<List<KeypadItem>>,
  onItemClick: (KeypadItem) -> Unit,
  spacing: Dp,
  minKeyHeight: Dp,
  compactText: Boolean,
  vibrationEnabled: Boolean,
  soundEnabled: Boolean,
  modifier: Modifier = Modifier,
) {
  val palette = LocalCalculatorPalette.current

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(spacing),
  ) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalArrangement = Arrangement.spacedBy(spacing),
      ) {
        rowItems.forEach { item ->
          val containerColor: Color
          val contentColor: Color
          val border: BorderStroke?
          when (item.role) {
            KeyRole.DIGIT -> {
              containerColor = palette.digitKeyBg
              contentColor = palette.digitKeyText
              border = BorderStroke(1.dp, palette.displayCardBorder)
            }
            KeyRole.UTILITY -> {
              containerColor = palette.utilityKeyBg
              contentColor = palette.utilityKeyText
              border = null
            }
            KeyRole.SCIENTIFIC -> {
              containerColor = palette.utilityKeyBg.copy(alpha = 0.72f)
              contentColor = palette.digitKeyText
              border = BorderStroke(1.dp, palette.displayCardBorder.copy(alpha = 0.6f))
            }
            KeyRole.SCI_ACTIVE -> {
              containerColor = palette.equalsKeyBg
              contentColor = palette.equalsKeyText
              border = null
            }
            KeyRole.OPERATOR -> {
              containerColor = palette.operatorKeyBg
              contentColor = palette.operatorKeyText
              border = null
            }
            KeyRole.EQUALS -> {
              containerColor = palette.equalsKeyBg
              contentColor = palette.equalsKeyText
              border = null
            }
          }

          val contentDesc = item.contentDescRes?.let { stringResource(it) } ?: item.label
          CalculatorKeyButton(
            label = item.label,
            icon = item.icon,
            contentDescription = contentDesc,
            containerColor = containerColor,
            contentColor = contentColor,
            border = border,
            role = item.role,
            compactText = compactText,
            vibrationEnabled = vibrationEnabled,
            soundEnabled = soundEnabled,
            onClick = { onItemClick(item) },
            modifier = Modifier.weight(1f).fillMaxHeight().heightIn(min = minKeyHeight).testTag(item.tag),
          )
        }
      }
    }
  }
}

@Composable
private fun CalculatorKeyButton(
  label: String,
  icon: ImageVector?,
  contentDescription: String,
  containerColor: Color,
  contentColor: Color,
  border: BorderStroke?,
  role: KeyRole,
  compactText: Boolean,
  vibrationEnabled: Boolean,
  soundEnabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.95f else 1f,
      animationSpec = spring(stiffness = 700f),
      label = "key_scale",
    )
  val haptics = LocalHapticFeedback.current
  val view = LocalView.current

  val fontFamily =
    if (role == KeyRole.SCIENTIFIC || role == KeyRole.SCI_ACTIVE) {
      PlusJakartaSansFamily
    } else {
      SpaceGroteskFamily
    }

  val fontSize =
    when {
      role == KeyRole.SCIENTIFIC || role == KeyRole.SCI_ACTIVE ->
        if (label.length >= 4) 12.sp else 14.sp
      compactText -> if (label == "AC" || label == "00") 16.sp else 20.sp
      else -> if (label == "AC" || label == "00") 19.sp else 25.sp
    }

  Surface(
    onClick = {
      if (vibrationEnabled) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      }
      if (soundEnabled) {
        view.playSoundEffect(SoundEffectConstants.CLICK)
      }
      onClick()
    },
    modifier =
      modifier.scale(scale).semantics { this.contentDescription = contentDescription },
    shape = RoundedCornerShape(if (compactText) 14.dp else 18.dp),
    color = containerColor,
    contentColor = contentColor,
    border = border,
    interactionSource = interactionSource,
    tonalElevation = if (role == KeyRole.DIGIT) 1.dp else 0.dp,
  ) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(if (compactText) 20.dp else 23.dp),
        )
      } else {
        Text(
          text = label,
          fontFamily = fontFamily,
          fontWeight =
            when (role) {
              KeyRole.OPERATOR,
              KeyRole.EQUALS,
              KeyRole.SCI_ACTIVE -> FontWeight.SemiBold
              else -> FontWeight.Medium
            },
          fontSize = fontSize,
          color = contentColor,
          maxLines = 1,
          overflow = TextOverflow.Clip,
        )
      }
    }
  }
}
