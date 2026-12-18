package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.calculator.AppLanguage

@Immutable
data class SettingsStrings(
  val title: String,
  val sectionLook: String,
  val sectionCalculator: String,
  val sectionLand: String,
  val sectionData: String,
  val sectionAbout: String,
  val themeLabel: String,
  val themeLight: String,
  val themeDark: String,
  val themeSystem: String,
  val languageLabel: String,
  val langEnglish: String,
  val langHindi: String,
  val decimalLabel: String,
  val decimalAuto: String,
  val angleLabel: String,
  val vibrationLabel: String,
  val vibrationSub: String,
  val soundLabel: String,
  val soundSub: String,
  val defaultStateLabel: String,
  val defaultDistrictLabel: String,
  val saveHistoryLabel: String,
  val saveHistorySub: String,
  val clearHistoryLabel: String,
  val clearHistoryEmpty: String,
  val clearHistoryCountTemplate: String,
  val versionLabel: String,
  val offlineBadge: String,
  val feedbackLabel: String,
  val feedbackSub: String,
  val feedbackHint: String,
  val feedbackSave: String,
  val feedbackEmail: String,
  val feedbackSaved: String,
  val privacyLabel: String,
  val privacySub: String,
  val privacyBody: String,
  val close: String,
)

@Composable
fun rememberSettingsStrings(language: AppLanguage): SettingsStrings {
  val hi = language == AppLanguage.HINDI
  return SettingsStrings(
    title = stringResource(if (hi) R.string.settings_title_hi else R.string.settings_title_en),
    sectionLook =
      stringResource(
        if (hi) R.string.settings_section_look_hi else R.string.settings_section_look_en
      ),
    sectionCalculator =
      stringResource(
        if (hi) R.string.settings_section_calculator_hi else R.string.settings_section_calculator_en
      ),
    sectionLand =
      stringResource(
        if (hi) R.string.settings_section_land_hi else R.string.settings_section_land_en
      ),
    sectionData =
      stringResource(
        if (hi) R.string.settings_section_data_hi else R.string.settings_section_data_en
      ),
    sectionAbout =
      stringResource(
        if (hi) R.string.settings_section_about_hi else R.string.settings_section_about_en
      ),
    themeLabel = stringResource(if (hi) R.string.settings_theme_hi else R.string.settings_theme_en),
    themeLight =
      stringResource(
        if (hi) R.string.settings_theme_light_hi else R.string.settings_theme_light_en
      ),
    themeDark =
      stringResource(if (hi) R.string.settings_theme_dark_hi else R.string.settings_theme_dark_en),
    themeSystem =
      stringResource(
        if (hi) R.string.settings_theme_system_hi else R.string.settings_theme_system_en
      ),
    languageLabel =
      stringResource(if (hi) R.string.settings_language_hi else R.string.settings_language_en),
    langEnglish =
      stringResource(
        if (hi) R.string.settings_lang_english_hi else R.string.settings_lang_english_en
      ),
    langHindi =
      stringResource(if (hi) R.string.settings_lang_hindi_hi else R.string.settings_lang_hindi_en),
    decimalLabel =
      stringResource(if (hi) R.string.settings_decimal_hi else R.string.settings_decimal_en),
    decimalAuto =
      stringResource(
        if (hi) R.string.settings_decimal_auto_hi else R.string.settings_decimal_auto_en
      ),
    angleLabel = stringResource(if (hi) R.string.settings_angle_hi else R.string.settings_angle_en),
    vibrationLabel =
      stringResource(if (hi) R.string.settings_vibration_hi else R.string.settings_vibration_en),
    vibrationSub =
      stringResource(
        if (hi) R.string.settings_vibration_sub_hi else R.string.settings_vibration_sub_en
      ),
    soundLabel = stringResource(if (hi) R.string.settings_sound_hi else R.string.settings_sound_en),
    soundSub =
      stringResource(if (hi) R.string.settings_sound_sub_hi else R.string.settings_sound_sub_en),
    defaultStateLabel =
      stringResource(
        if (hi) R.string.settings_default_state_hi else R.string.settings_default_state_en
      ),
    defaultDistrictLabel =
      stringResource(
        if (hi) R.string.settings_default_district_hi else R.string.settings_default_district_en
      ),
    saveHistoryLabel =
      stringResource(
        if (hi) R.string.settings_save_history_hi else R.string.settings_save_history_en
      ),
    saveHistorySub =
      stringResource(
        if (hi) R.string.settings_save_history_sub_hi else R.string.settings_save_history_sub_en
      ),
    clearHistoryLabel =
      stringResource(
        if (hi) R.string.settings_clear_history_hi else R.string.settings_clear_history_en
      ),
    clearHistoryEmpty =
      stringResource(
        if (hi) R.string.settings_clear_history_empty_hi
        else R.string.settings_clear_history_empty_en
      ),
    clearHistoryCountTemplate =
      stringResource(
        if (hi) R.string.settings_clear_history_count_hi
        else R.string.settings_clear_history_count_en
      ),
    versionLabel =
      stringResource(if (hi) R.string.settings_version_hi else R.string.settings_version_en),
    offlineBadge =
      stringResource(
        if (hi) R.string.settings_offline_badge_hi else R.string.settings_offline_badge_en
      ),
    feedbackLabel =
      stringResource(if (hi) R.string.settings_feedback_hi else R.string.settings_feedback_en),
    feedbackSub =
      stringResource(
        if (hi) R.string.settings_feedback_sub_hi else R.string.settings_feedback_sub_en
      ),
    feedbackHint =
      stringResource(
        if (hi) R.string.settings_feedback_hint_hi else R.string.settings_feedback_hint_en
      ),
    feedbackSave =
      stringResource(
        if (hi) R.string.settings_feedback_save_hi else R.string.settings_feedback_save_en
      ),
    feedbackEmail =
      stringResource(
        if (hi) R.string.settings_feedback_email_hi else R.string.settings_feedback_email_en
      ),
    feedbackSaved =
      stringResource(
        if (hi) R.string.settings_feedback_saved_hi else R.string.settings_feedback_saved_en
      ),
    privacyLabel =
      stringResource(if (hi) R.string.settings_privacy_hi else R.string.settings_privacy_en),
    privacySub =
      stringResource(
        if (hi) R.string.settings_privacy_sub_hi else R.string.settings_privacy_sub_en
      ),
    privacyBody =
      stringResource(
        if (hi) R.string.settings_privacy_body_hi else R.string.settings_privacy_body_en
      ),
    close = stringResource(if (hi) R.string.close_hi else R.string.close_en),
  )
}
