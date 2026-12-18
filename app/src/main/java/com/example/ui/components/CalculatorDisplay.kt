package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.AngleMode
import com.example.calculator.CalcError
import com.example.ui.LocalizedStrings
import com.example.ui.theme.LocalCalculatorPalette

@Composable
fun CalculatorDisplay(
  expressionText: String,
  resultText: String,
  error: CalcError,
  copiedRecently: Boolean,
  showAngleBadge: Boolean,
  angleMode: AngleMode,
  hasMemory: Boolean,
  strings: LocalizedStrings,
  onResultTap: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val palette = LocalCalculatorPalette.current
  val exprScrollState = rememberScrollState()
  val resultScrollState = rememberScrollState()

  LaunchedEffect(expressionText) { exprScrollState.animateScrollTo(exprScrollState.maxValue) }
  LaunchedEffect(resultText) { resultScrollState.animateScrollTo(resultScrollState.maxValue) }

  val displayedMainText =
    when (error) {
      CalcError.DIVIDE_BY_ZERO -> strings.errorDivideZero
      CalcError.DOMAIN_ERROR -> strings.errorDomain
      CalcError.INVALID_EXPRESSION -> strings.errorInvalid
      CalcError.NONE -> resultText
    }

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(if (compact) 18.dp else 24.dp),
    color = palette.displayCardBg,
    border = BorderStroke(1.dp, palette.displayCardBorder),
    tonalElevation = 1.dp,
  ) {
    if (compact) {
      // Sleek horizontal strip for landscape mode so full keypad has maximum room
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          CopyStatusPill(
            copiedRecently = copiedRecently,
            enabled = error == CalcError.NONE,
            strings = strings,
            onClick = onResultTap,
          )
          StatusMiniTag(text = if (angleMode == AngleMode.DEG) strings.angleDeg else strings.angleRad)
          if (hasMemory) {
            StatusMiniTag(text = "M", highlighted = true)
          }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
          modifier =
            Modifier.weight(1f)
              .clip(RoundedCornerShape(12.dp))
              .clickable(enabled = error == CalcError.NONE, role = Role.Button, onClick = onResultTap)
              .padding(horizontal = 6.dp, vertical = 2.dp)
              .testTag("result_display"),
          horizontalAlignment = Alignment.End,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(exprScrollState),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = expressionText.ifEmpty { " " },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              modifier = Modifier.testTag("expression_display"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(resultScrollState),
            horizontalArrangement = Arrangement.End,
          ) {
            Text(
              text = displayedMainText,
              style =
                MaterialTheme.typography.headlineSmall.copy(
                  fontSize = if (error != CalcError.NONE) 18.sp else 28.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
              color =
                if (error != CalcError.NONE) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.onSurface
                },
              maxLines = 1,
            )
          }
        }
      }
    } else {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          CopyStatusPill(
            copiedRecently = copiedRecently,
            enabled = error == CalcError.NONE,
            strings = strings,
            onClick = onResultTap,
            modifier = Modifier.weight(1f, fill = false),
          )

          Spacer(modifier = Modifier.width(8.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (showAngleBadge) {
              StatusMiniTag(
                text = if (angleMode == AngleMode.DEG) strings.angleDeg else strings.angleRad
              )
            }
            if (hasMemory) {
              StatusMiniTag(text = "M", highlighted = true)
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(exprScrollState),
          horizontalArrangement = Arrangement.End,
        ) {
          Text(
            text = expressionText.ifEmpty { " " },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.testTag("expression_display"),
          )
        }

        Spacer(modifier = Modifier.height(4.dp))

        val dynamicFontSize =
          when {
            error != CalcError.NONE -> 21.sp
            resultText.length <= 9 -> 44.sp
            resultText.length <= 13 -> 34.sp
            else -> 26.sp
          }

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(
                enabled = error == CalcError.NONE,
                role = Role.Button,
                onClick = onResultTap,
              )
              .padding(vertical = 4.dp, horizontal = 4.dp)
              .horizontalScroll(resultScrollState)
              .testTag("result_display"),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayedMainText,
            style =
              MaterialTheme.typography.displayLarge.copy(
                fontSize = dynamicFontSize,
                lineHeight = dynamicFontSize * 1.15f,
                fontWeight =
                  if (error != CalcError.NONE) FontWeight.Medium else FontWeight.SemiBold,
              ),
            color =
              if (error != CalcError.NONE) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.onSurface
              },
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Visible,
          )
        }
      }
    }
  }
}

@Composable
private fun CopyStatusPill(
  copiedRecently: Boolean,
  enabled: Boolean,
  strings: LocalizedStrings,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(50))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .testTag("copy_status_pill"),
    contentAlignment = Alignment.CenterStart,
  ) {
    Surface(
      shape = RoundedCornerShape(50),
      color =
        if (copiedRecently) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
    ) {
      AnimatedContent(
        targetState = copiedRecently,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "copy_badge",
      ) { isCopied ->
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint =
              if (isCopied) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            modifier = Modifier.size(13.dp),
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = if (isCopied) strings.copied else strings.tapToCopy,
            style = MaterialTheme.typography.labelMedium,
            color =
              if (isCopied) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun StatusMiniTag(text: String, highlighted: Boolean = false) {
  Surface(
    shape = RoundedCornerShape(50),
    color =
      if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
      },
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
      color =
        if (highlighted) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant
        },
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}
