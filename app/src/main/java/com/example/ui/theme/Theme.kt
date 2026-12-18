package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CalculatorPalette(
  val digitKeyBg: Color,
  val digitKeyText: Color,
  val utilityKeyBg: Color,
  val utilityKeyText: Color,
  val operatorKeyBg: Color,
  val operatorKeyText: Color,
  val equalsKeyBg: Color,
  val equalsKeyText: Color,
  val displayCardBg: Color,
  val displayCardBorder: Color,
)

private val LightCalculatorPalette =
  CalculatorPalette(
    digitKeyBg = LightSurface,
    digitKeyText = LightTextPrimary,
    utilityKeyBg = LightSurfaceVariant,
    utilityKeyText = LightTextPrimary,
    operatorKeyBg = BlueTintLight,
    operatorKeyText = BlueOnTintLight,
    equalsKeyBg = BlueAccentLight,
    equalsKeyText = Color.White,
    displayCardBg = LightSurface,
    displayCardBorder = LightBorder,
  )

private val DarkCalculatorPalette =
  CalculatorPalette(
    digitKeyBg = DarkSurfaceVariant,
    digitKeyText = DarkTextPrimary,
    utilityKeyBg = DarkUtilitySurface,
    utilityKeyText = DarkTextPrimary,
    operatorKeyBg = BlueTintDark,
    operatorKeyText = BlueOnTintDark,
    equalsKeyBg = BlueAccentDark,
    equalsKeyText = Color.White,
    displayCardBg = DarkSurface,
    displayCardBorder = DarkBorder,
  )

val LocalCalculatorPalette = staticCompositionLocalOf { LightCalculatorPalette }

private val DarkColorScheme =
  darkColorScheme(
    primary = BlueAccentDark,
    onPrimary = Color.White,
    primaryContainer = BlueTintDark,
    onPrimaryContainer = BlueOnTintDark,
    secondary = BlueAccentDark,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = ErrorDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BlueAccentLight,
    onPrimary = Color.White,
    primaryContainer = BlueTintLight,
    onPrimaryContainer = BlueOnTintLight,
    secondary = BlueAccentLight,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = ErrorLight,
  )

private val DhuranShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
  )

@Composable
fun DhuranCalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val calculatorPalette = if (darkTheme) DarkCalculatorPalette else LightCalculatorPalette

  androidx.compose.runtime.CompositionLocalProvider(
    LocalCalculatorPalette provides calculatorPalette
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = DhuranTypography,
      shapes = DhuranShapes,
      content = content,
    )
  }
}
