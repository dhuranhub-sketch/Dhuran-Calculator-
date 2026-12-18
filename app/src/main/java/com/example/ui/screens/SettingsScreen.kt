package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.calculator.AngleMode
import com.example.calculator.AppLanguage
import com.example.calculator.CalculatorUiState
import com.example.data.DecimalPlacesOption
import com.example.data.ThemeMode
import com.example.tools.ToolsUiState
import com.example.ui.LocalizedStrings
import com.example.ui.rememberSettingsStrings
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  uiState: CalculatorUiState,
  toolsState: ToolsUiState,
  historyCount: Int,
  strings: LocalizedStrings,
  onSelectThemeMode: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectDecimalPlaces: (DecimalPlacesOption) -> Unit,
  onSelectAngleMode: (AngleMode) -> Unit,
  onToggleVibration: (Boolean) -> Unit,
  onToggleSound: (Boolean) -> Unit,
  onSelectDefaultBhumiRegion: (String, String?) -> Unit,
  onToggleSaveHistory: (Boolean) -> Unit,
  onClearHistory: () -> Unit,
  onSubmitFeedback: (String) -> Unit,
  onBackToCalculator: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val s = rememberSettingsStrings(uiState.language)
  val context = LocalContext.current
  val isHindi = uiState.language == AppLanguage.HINDI

  var showClearConfirm by remember { mutableStateOf(false) }
  var showFeedbackDialog by remember { mutableStateOf(false) }
  var showPrivacyDialog by remember { mutableStateOf(false) }
  var feedbackText by remember { mutableStateOf("") }
  var feedbackSavedBanner by remember { mutableStateOf(false) }

  LaunchedEffect(feedbackSavedBanner) {
    if (feedbackSavedBanner) {
      delay(2400L)
      feedbackSavedBanner = false
    }
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text(text = strings.historyClearConfirmTitle, style = MaterialTheme.typography.titleLarge) },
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
            showClearConfirm = false
            onClearHistory()
          },
          modifier = Modifier.testTag("settings_confirm_clear_history_button"),
        ) {
          Text(
            text = strings.historyClearAll,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) {
          Text(text = strings.cancel, style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  if (showFeedbackDialog) {
    AlertDialog(
      onDismissRequest = { showFeedbackDialog = false },
      title = { Text(text = s.feedbackLabel, style = MaterialTheme.typography.titleLarge) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = s.feedbackSub,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          OutlinedTextField(
            value = feedbackText,
            onValueChange = { feedbackText = it },
            placeholder = { Text(s.feedbackHint) },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("settings_feedback_input"),
          )
        }
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          TextButton(
            onClick = {
              val text = feedbackText.trim()
              if (text.isNotEmpty()) {
                onSubmitFeedback(text)
              }
              val intent =
                Intent(Intent.ACTION_SENDTO).apply {
                  data = Uri.parse("mailto:support@dhurancalc.local")
                  putExtra(Intent.EXTRA_SUBJECT, "Dhuran Calculator v${BuildConfig.VERSION_NAME} Feedback")
                  putExtra(Intent.EXTRA_TEXT, text)
                }
              try {
                context.startActivity(intent)
              } catch (_: ActivityNotFoundException) {
                // Offline fallback already saved locally
              }
              feedbackText = ""
              showFeedbackDialog = false
              if (text.isNotEmpty()) feedbackSavedBanner = true
            },
            modifier = Modifier.testTag("settings_feedback_email_btn"),
          ) {
            Text(s.feedbackEmail, style = MaterialTheme.typography.labelLarge)
          }

          TextButton(
            onClick = {
              val text = feedbackText.trim()
              if (text.isNotEmpty()) {
                onSubmitFeedback(text)
                feedbackText = ""
                showFeedbackDialog = false
                feedbackSavedBanner = true
              }
            },
            enabled = feedbackText.isNotBlank(),
            modifier = Modifier.testTag("settings_feedback_save_btn"),
          ) {
            Text(s.feedbackSave, style = MaterialTheme.typography.labelLarge)
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { showFeedbackDialog = false }) {
          Text(strings.cancel, style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = { Text(text = s.privacyLabel, style = MaterialTheme.typography.titleLarge) },
      text = {
        Text(
          text = s.privacyBody,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.testTag("settings_privacy_body_text"),
        )
      },
      confirmButton = {
        TextButton(
          onClick = { showPrivacyDialog = false },
          modifier = Modifier.testTag("settings_privacy_close_btn"),
        ) {
          Text(text = s.close, style = MaterialTheme.typography.labelLarge)
        }
      },
    )
  }

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top bar with Back to Calculator
    Row(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        IconButton(
          onClick = onBackToCalculator,
          modifier = Modifier.testTag("settings_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = strings.backToCalculator,
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = s.title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = s.offlineBadge,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Column(
      modifier =
        Modifier.weight(1f)
          .widthIn(max = 680.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .testTag("settings_scroll_list"),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. LOOK SECTION
      SettingsSectionCard(
        title = s.sectionLook,
        icon = Icons.Outlined.Palette,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = s.themeLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          SegmentedOptionBar(
            options =
              listOf(
                Triple(ThemeMode.LIGHT, s.themeLight, "theme_mode_light"),
                Triple(ThemeMode.DARK, s.themeDark, "theme_mode_dark"),
                Triple(ThemeMode.SYSTEM, s.themeSystem, "theme_mode_system"),
              ),
            selected = uiState.themeMode,
            onSelect = onSelectThemeMode,
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = s.languageLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          SegmentedOptionBar(
            options =
              listOf(
                Triple(AppLanguage.ENGLISH, s.langEnglish, "settings_lang_en"),
                Triple(AppLanguage.HINDI, s.langHindi, "settings_lang_hi"),
              ),
            selected = uiState.language,
            onSelect = onSelectLanguage,
          )
        }
      }

      // 2. CALCULATOR SECTION
      SettingsSectionCard(
        title = s.sectionCalculator,
        icon = Icons.Outlined.Calculate,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = s.decimalLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          SegmentedOptionBar(
            options =
              listOf(
                Triple(DecimalPlacesOption.TWO, "2", "decimal_2"),
                Triple(DecimalPlacesOption.FOUR, "4", "decimal_4"),
                Triple(DecimalPlacesOption.SIX, "6", "decimal_6"),
                Triple(DecimalPlacesOption.AUTO, s.decimalAuto, "decimal_auto"),
              ),
            selected = uiState.decimalPlaces,
            onSelect = onSelectDecimalPlaces,
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = s.angleLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          SegmentedOptionBar(
            options =
              listOf(
                Triple(AngleMode.DEG, strings.angleDeg, "settings_angle_deg"),
                Triple(AngleMode.RAD, strings.angleRad, "settings_angle_rad"),
              ),
            selected = uiState.angleMode,
            onSelect = onSelectAngleMode,
          )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        SettingsSwitchRow(
          title = s.vibrationLabel,
          subtitle = s.vibrationSub,
          checked = uiState.vibrationEnabled,
          onCheckedChange = onToggleVibration,
          tag = "settings_vibration_switch",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        SettingsSwitchRow(
          title = s.soundLabel,
          subtitle = s.soundSub,
          checked = uiState.soundEnabled,
          onCheckedChange = onToggleSound,
          tag = "settings_sound_switch",
        )
      }

      // 3. LAND SECTION (Default Bhumi Naap State & District)
      SettingsSectionCard(
        title = s.sectionLand,
        icon = Icons.Outlined.Landscape,
      ) {
        val states = toolsState.bhumiNaap.states
        val defaultState =
          states.firstOrNull { it.id == toolsState.defaultBhumiStateId } ?: states.firstOrNull()

        if (defaultState != null) {
          SettingsDropdownField(
            label = s.defaultStateLabel,
            selectedText = if (isHindi) defaultState.nameHi else defaultState.nameEn,
            dropdownTag = "settings_bhumi_state_dropdown",
            items = states.map { st -> st.id to (if (isHindi) st.nameHi else st.nameEn) },
            onSelect = { newStateId -> onSelectDefaultBhumiRegion(newStateId, null) },
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

          val defaultDistrict =
            defaultState.districts.firstOrNull { it.id == toolsState.defaultBhumiDistrictId }
          val districtItems =
            listOf<Pair<String?, String>>(null to strings.bhumiDistrictDefault) +
              defaultState.districts.map { d -> d.id to (if (isHindi) d.nameHi else d.nameEn) }
          val districtLabel =
            when {
              defaultDistrict == null -> strings.bhumiDistrictDefault
              isHindi -> defaultDistrict.nameHi
              else -> defaultDistrict.nameEn
            }

          SettingsDropdownField(
            label = s.defaultDistrictLabel,
            selectedText = districtLabel,
            dropdownTag = "settings_bhumi_district_dropdown",
            items = districtItems,
            onSelect = { distId -> onSelectDefaultBhumiRegion(defaultState.id, distId) },
          )
        }
      }

      // 4. DATA SECTION
      SettingsSectionCard(
        title = s.sectionData,
        icon = Icons.Outlined.Storage,
      ) {
        SettingsSwitchRow(
          title = s.saveHistoryLabel,
          subtitle = s.saveHistorySub,
          checked = uiState.saveHistoryEnabled,
          onCheckedChange = onToggleSaveHistory,
          tag = "settings_save_history_switch",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        val historyCountText =
          if (historyCount > 0) {
            String.format(s.clearHistoryCountTemplate, historyCount)
          } else {
            s.clearHistoryEmpty
          }

        SettingsActionRow(
          title = s.clearHistoryLabel,
          subtitle = historyCountText,
          leadingIcon = Icons.Outlined.DeleteOutline,
          tint =
            if (historyCount > 0) {
              MaterialTheme.colorScheme.error
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          enabled = historyCount > 0,
          onClick = { showClearConfirm = true },
          tag = "settings_clear_history_button",
        )
      }

      // 5. ABOUT SECTION
      SettingsSectionCard(
        title = s.sectionAbout,
        icon = Icons.Outlined.Info,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = s.versionLabel,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = strings.appTitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              text = "v${BuildConfig.VERSION_NAME}",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }

        if (feedbackSavedBanner) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = s.feedbackSaved,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        SettingsActionRow(
          title = s.feedbackLabel,
          subtitle = s.feedbackSub,
          leadingIcon = Icons.Outlined.Feedback,
          tint = MaterialTheme.colorScheme.primary,
          enabled = true,
          onClick = { showFeedbackDialog = true },
          tag = "settings_feedback_button",
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

        SettingsActionRow(
          title = s.privacyLabel,
          subtitle = s.privacySub,
          leadingIcon = Icons.Outlined.PrivacyTip,
          tint = MaterialTheme.colorScheme.primary,
          enabled = true,
          onClick = { showPrivacyDialog = true },
          tag = "settings_privacy_button",
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(
      modifier = Modifier.padding(horizontal = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(18.dp),
      )
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.primary,
      )
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      tonalElevation = 1.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        content()
      }
    }
  }
}

@Composable
private fun <T> SegmentedOptionBar(
  options: List<Triple<T, String, String>>,
  selected: T,
  onSelect: (T) -> Unit,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
        .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { (value, label, tag) ->
      val isSelected = value == selected
      Surface(
        modifier =
          Modifier.weight(1f)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button) { onSelect(value) }
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color =
              if (isSelected) {
                MaterialTheme.colorScheme.onPrimary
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
private fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(role = Role.Switch) { onCheckedChange(!checked) }
        .padding(vertical = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
          checkedTrackColor = MaterialTheme.colorScheme.primary,
        ),
      modifier = Modifier.testTag(tag),
    )
  }
}

@Composable
private fun SettingsActionRow(
  title: String,
  subtitle: String,
  leadingIcon: ImageVector,
  tint: Color,
  enabled: Boolean,
  onClick: () -> Unit,
  tag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(12.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .padding(vertical = 4.dp)
        .testTag(tag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = leadingIcon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color =
            if (enabled) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    Icon(
      imageVector = Icons.Outlined.ChevronRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun <T> SettingsDropdownField(
  label: String,
  selectedText: String,
  dropdownTag: String,
  items: List<Pair<T, String>>,
  onSelect: (T) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Box(modifier = Modifier.fillMaxWidth()) {
      Surface(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button) { expanded = true }
            .testTag(dropdownTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = selectedText,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.Rounded.ArrowDropDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        items.forEach { (id, text) ->
          DropdownMenuItem(
            text = { Text(text = text, style = MaterialTheme.typography.bodyMedium) },
            onClick = {
              expanded = false
              onSelect(id)
            },
          )
        }
      }
    }
  }
}
