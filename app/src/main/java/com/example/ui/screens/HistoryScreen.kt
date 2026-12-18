package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calculator.AppLanguage
import com.example.calculator.CalculatorUiState
import com.example.data.HistoryEntity
import com.example.ui.LocalizedStrings
import com.example.ui.theme.SpaceGroteskFamily
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class HistoryDateGroup(
  val dateKey: String,
  val headerLabel: String,
  val entries: List<HistoryEntity>,
)

@Composable
fun HistoryScreen(
  uiState: CalculatorUiState,
  entries: List<HistoryEntity>,
  strings: LocalizedStrings,
  onToggleLanguage: () -> Unit,
  onToggleTheme: () -> Unit,
  onReuseEntry: (HistoryEntity) -> Unit,
  onDeleteEntry: (Long) -> Unit,
  onClearAll: () -> Unit,
  onBackToCalculator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showClearDialog by remember { mutableStateOf(false) }

  val grouped =
    remember(entries, uiState.language) {
      groupHistoryByDate(
        entries = entries,
        language = uiState.language,
        todayLabel = strings.historyToday,
        yesterdayLabel = strings.historyYesterday,
      )
    }

  val locale =
    remember(uiState.language) {
      if (uiState.language == AppLanguage.HINDI) Locale.forLanguageTag("hi-IN") else Locale.US
    }
  val timeFormatter = remember(locale) { DateFormat.getTimeInstance(DateFormat.SHORT, locale) }

  if (showClearDialog) {
    AlertDialog(
      onDismissRequest = { showClearDialog = false },
      title = {
        Text(
          text = strings.historyClearConfirmTitle,
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Text(
          text = strings.historyClearConfirmMsg,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showClearDialog = false
            onClearAll()
          },
          modifier = Modifier.testTag("history_confirm_clear_button"),
        ) {
          Text(
            text = strings.historyClearAll,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDialog = false }) {
          Text(text = strings.cancel, style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    CalculatorTopBar(
      title = strings.appTitle,
      language = uiState.language,
      isDarkTheme = uiState.isDarkTheme,
      onToggleLanguage = onToggleLanguage,
      onToggleTheme = onToggleTheme,
      onBack = onBackToCalculator,
      backTag = "history_top_back_button",
      backContentDescription = strings.backToCalculator,
      modifier = Modifier.widthIn(max = 680.dp),
    )

    Spacer(modifier = Modifier.height(10.dp))

    // History header + Clear all action
    Row(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
        Text(
          text = strings.historyTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (entries.isNotEmpty()) {
          Text(
            text = strings.historyTapReuse,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      if (entries.isNotEmpty()) {
        TextButton(
          onClick = { showClearDialog = true },
          modifier = Modifier.testTag("history_clear_all_button"),
        ) {
          Text(
            text = strings.historyClearAll,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (entries.isEmpty()) {
      Box(
        modifier = Modifier.weight(1f).widthIn(max = 460.dp).fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          tonalElevation = 1.dp,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier =
                Modifier.size(64.dp)
                  .clip(RoundedCornerShape(18.dp))
                  .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = strings.historyEmptyTitle,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = strings.historyEmptyDesc,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(22.dp))

            Button(
              onClick = onBackToCalculator,
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
              modifier =
                Modifier.fillMaxWidth().height(48.dp).testTag("history_back_button"),
            ) {
              Text(text = strings.backToCalculator, style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f).widthIn(max = 680.dp).fillMaxWidth().testTag("history_list"),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        grouped.forEach { group ->
          item(key = "header_${group.dateKey}") {
            Text(
              text = group.headerLabel,
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp),
            )
          }

          items(items = group.entries, key = { it.id }) { entry ->
            HistoryEntryCard(
              entry = entry,
              timeLabel = timeFormatter.format(Date(entry.timestampMillis)),
              onReuse = { onReuseEntry(entry) },
              onDelete = { onDeleteEntry(entry.id) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HistoryEntryCard(
  entry: HistoryEntity,
  timeLabel: String,
  onReuse: () -> Unit,
  onDelete: () -> Unit,
) {
  val deleteCd = stringResource(R.string.cd_key_delete_entry)

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(role = Role.Button, onClick = onReuse)
        .testTag("history_entry_${entry.id}"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    tonalElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = entry.displayExpression,
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = SpaceGroteskFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = entry.resultText,
            style =
              MaterialTheme.typography.headlineSmall.copy(
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
              ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          Text(
            text = timeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(modifier = Modifier.width(4.dp))

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_history_${entry.id}"),
      ) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = deleteCd,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

private fun groupHistoryByDate(
  entries: List<HistoryEntity>,
  language: AppLanguage,
  todayLabel: String,
  yesterdayLabel: String,
): List<HistoryDateGroup> {
  if (entries.isEmpty()) return emptyList()

  val locale =
    if (language == AppLanguage.HINDI) Locale.forLanguageTag("hi-IN") else Locale.US
  val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val displayFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, locale)

  val cal = Calendar.getInstance()
  val todayKey = keyFormat.format(cal.time)
  cal.add(Calendar.DAY_OF_YEAR, -1)
  val yesterdayKey = keyFormat.format(cal.time)

  val grouped = LinkedHashMap<String, MutableList<HistoryEntity>>()
  for (entry in entries) {
    val dateKey = keyFormat.format(Date(entry.timestampMillis))
    grouped.getOrPut(dateKey) { mutableListOf() }.add(entry)
  }

  return grouped.entries.map { (dateKey, groupEntries) ->
    val header =
      when (dateKey) {
        todayKey -> todayLabel
        yesterdayKey -> yesterdayLabel
        else -> displayFormat.format(Date(groupEntries.first().timestampMillis))
      }
    HistoryDateGroup(dateKey = dateKey, headerLabel = header, entries = groupEntries)
  }
}
