package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.calculator.AppLanguage
import com.example.calculator.AppTab

@Immutable
data class LocalizedStrings(
  val appTitle: String,
  val tabCalculator: String,
  val tabTools: String,
  val tabHistory: String,
  val tabSettings: String,
  val modeBasic: String,
  val modeScientific: String,
  val angleDeg: String,
  val angleRad: String,
  val tapToCopy: String,
  val copied: String,
  val copy: String,
  val errorDivideZero: String,
  val errorDomain: String,
  val errorInvalid: String,
  val historyTitle: String,
  val historyClearAll: String,
  val historyEmptyTitle: String,
  val historyEmptyDesc: String,
  val historyTapReuse: String,
  val historyToday: String,
  val historyYesterday: String,
  val historyClearConfirmTitle: String,
  val historyClearConfirmMsg: String,
  val cancel: String,
  val toolsSearchHint: String,
  val toolsRecent: String,
  val toolsCategories: String,
  val toolsNoResults: String,
  val toolsFrom: String,
  val toolsTo: String,
  val toolsLiveResult: String,
  val toolsFormula: String,
  val toolsBack: String,
  val tipBillLabel: String,
  val tipPercentLabel: String,
  val tipPeopleLabel: String,
  val tipPerPerson: String,
  val tipTotalTip: String,
  val tipTotalBill: String,
  val bhumiStateLabel: String,
  val bhumiDistrictLabel: String,
  val bhumiDistrictDefault: String,
  val bhumiBasedOnPrefix: String,
  val bhumiSourceLabel: String,
  val bhumiSourceMissing: String,
  val bhumiDisclaimerTitle: String,
  val bhumiDisclaimerBody: String,
  val bhumiReportBtn: String,
  val bhumiReportDialogTitle: String,
  val bhumiReportHint: String,
  val bhumiReportSave: String,
  val bhumiReportSaved: String,
  val bhumiSavedReportsCount: String,
  val placeholderBadge: String,
  val backToCalculator: String,
)

@Composable
fun rememberLocalizedStrings(language: AppLanguage): LocalizedStrings {
  val isHindi = language == AppLanguage.HINDI
  return LocalizedStrings(
    appTitle = stringResource(if (isHindi) R.string.title_app_hi else R.string.title_app_en),
    tabCalculator =
      stringResource(if (isHindi) R.string.tab_calculator_hi else R.string.tab_calculator_en),
    tabTools = stringResource(if (isHindi) R.string.tab_tools_hi else R.string.tab_tools_en),
    tabHistory = stringResource(if (isHindi) R.string.tab_history_hi else R.string.tab_history_en),
    tabSettings =
      stringResource(if (isHindi) R.string.tab_settings_hi else R.string.tab_settings_en),
    modeBasic = stringResource(if (isHindi) R.string.mode_basic_hi else R.string.mode_basic_en),
    modeScientific =
      stringResource(if (isHindi) R.string.mode_scientific_hi else R.string.mode_scientific_en),
    angleDeg = stringResource(if (isHindi) R.string.angle_deg_hi else R.string.angle_deg_en),
    angleRad = stringResource(if (isHindi) R.string.angle_rad_hi else R.string.angle_rad_en),
    tapToCopy = stringResource(if (isHindi) R.string.tap_to_copy_hi else R.string.tap_to_copy_en),
    copied = stringResource(if (isHindi) R.string.copied_hi else R.string.copied_en),
    copy = stringResource(if (isHindi) R.string.copy_hi else R.string.copy_en),
    errorDivideZero =
      stringResource(if (isHindi) R.string.error_divide_zero_hi else R.string.error_divide_zero_en),
    errorDomain =
      stringResource(if (isHindi) R.string.error_domain_hi else R.string.error_domain_en),
    errorInvalid =
      stringResource(if (isHindi) R.string.error_invalid_hi else R.string.error_invalid_en),
    historyTitle =
      stringResource(if (isHindi) R.string.history_title_hi else R.string.history_title_en),
    historyClearAll =
      stringResource(if (isHindi) R.string.history_clear_all_hi else R.string.history_clear_all_en),
    historyEmptyTitle =
      stringResource(
        if (isHindi) R.string.history_empty_title_hi else R.string.history_empty_title_en
      ),
    historyEmptyDesc =
      stringResource(
        if (isHindi) R.string.history_empty_desc_hi else R.string.history_empty_desc_en
      ),
    historyTapReuse =
      stringResource(if (isHindi) R.string.history_tap_reuse_hi else R.string.history_tap_reuse_en),
    historyToday =
      stringResource(if (isHindi) R.string.history_today_hi else R.string.history_today_en),
    historyYesterday =
      stringResource(
        if (isHindi) R.string.history_yesterday_hi else R.string.history_yesterday_en
      ),
    historyClearConfirmTitle =
      stringResource(
        if (isHindi) R.string.history_clear_confirm_title_hi
        else R.string.history_clear_confirm_title_en
      ),
    historyClearConfirmMsg =
      stringResource(
        if (isHindi) R.string.history_clear_confirm_msg_hi
        else R.string.history_clear_confirm_msg_en
      ),
    cancel = stringResource(if (isHindi) R.string.cancel_hi else R.string.cancel_en),
    toolsSearchHint =
      stringResource(if (isHindi) R.string.tools_search_hint_hi else R.string.tools_search_hint_en),
    toolsRecent =
      stringResource(if (isHindi) R.string.tools_recent_hi else R.string.tools_recent_en),
    toolsCategories =
      stringResource(if (isHindi) R.string.tools_categories_hi else R.string.tools_categories_en),
    toolsNoResults =
      stringResource(if (isHindi) R.string.tools_no_results_hi else R.string.tools_no_results_en),
    toolsFrom = stringResource(if (isHindi) R.string.tools_from_hi else R.string.tools_from_en),
    toolsTo = stringResource(if (isHindi) R.string.tools_to_hi else R.string.tools_to_en),
    toolsLiveResult =
      stringResource(if (isHindi) R.string.tools_live_result_hi else R.string.tools_live_result_en),
    toolsFormula =
      stringResource(if (isHindi) R.string.tools_formula_hi else R.string.tools_formula_en),
    toolsBack = stringResource(if (isHindi) R.string.tools_back_hi else R.string.tools_back_en),
    tipBillLabel =
      stringResource(if (isHindi) R.string.tip_bill_label_hi else R.string.tip_bill_label_en),
    tipPercentLabel =
      stringResource(if (isHindi) R.string.tip_percent_label_hi else R.string.tip_percent_label_en),
    tipPeopleLabel =
      stringResource(if (isHindi) R.string.tip_people_label_hi else R.string.tip_people_label_en),
    tipPerPerson =
      stringResource(if (isHindi) R.string.tip_per_person_hi else R.string.tip_per_person_en),
    tipTotalTip =
      stringResource(if (isHindi) R.string.tip_total_tip_hi else R.string.tip_total_tip_en),
    tipTotalBill =
      stringResource(if (isHindi) R.string.tip_total_bill_hi else R.string.tip_total_bill_en),
    bhumiStateLabel =
      stringResource(if (isHindi) R.string.bhumi_state_label_hi else R.string.bhumi_state_label_en),
    bhumiDistrictLabel =
      stringResource(
        if (isHindi) R.string.bhumi_district_label_hi else R.string.bhumi_district_label_en
      ),
    bhumiDistrictDefault =
      stringResource(
        if (isHindi) R.string.bhumi_district_default_hi else R.string.bhumi_district_default_en
      ),
    bhumiBasedOnPrefix =
      stringResource(
        if (isHindi) R.string.bhumi_based_on_prefix_hi else R.string.bhumi_based_on_prefix_en
      ),
    bhumiSourceLabel =
      stringResource(
        if (isHindi) R.string.bhumi_source_label_hi else R.string.bhumi_source_label_en
      ),
    bhumiSourceMissing =
      stringResource(
        if (isHindi) R.string.bhumi_source_missing_hi else R.string.bhumi_source_missing_en
      ),
    bhumiDisclaimerTitle =
      stringResource(
        if (isHindi) R.string.bhumi_disclaimer_title_hi else R.string.bhumi_disclaimer_title_en
      ),
    bhumiDisclaimerBody =
      stringResource(
        if (isHindi) R.string.bhumi_disclaimer_body_hi else R.string.bhumi_disclaimer_body_en
      ),
    bhumiReportBtn =
      stringResource(if (isHindi) R.string.bhumi_report_btn_hi else R.string.bhumi_report_btn_en),
    bhumiReportDialogTitle =
      stringResource(
        if (isHindi) R.string.bhumi_report_dialog_title_hi
        else R.string.bhumi_report_dialog_title_en
      ),
    bhumiReportHint =
      stringResource(if (isHindi) R.string.bhumi_report_hint_hi else R.string.bhumi_report_hint_en),
    bhumiReportSave =
      stringResource(if (isHindi) R.string.bhumi_report_save_hi else R.string.bhumi_report_save_en),
    bhumiReportSaved =
      stringResource(
        if (isHindi) R.string.bhumi_report_saved_hi else R.string.bhumi_report_saved_en
      ),
    bhumiSavedReportsCount =
      stringResource(
        if (isHindi) R.string.bhumi_saved_reports_count_hi
        else R.string.bhumi_saved_reports_count_en
      ),
    placeholderBadge =
      stringResource(
        if (isHindi) R.string.placeholder_badge_hi else R.string.placeholder_badge_en
      ),
    backToCalculator =
      stringResource(
        if (isHindi) R.string.back_to_calculator_hi else R.string.back_to_calculator_en
      ),
  )
}

fun LocalizedStrings.tabLabel(tab: AppTab): String =
  when (tab) {
    AppTab.CALCULATOR -> tabCalculator
    AppTab.TOOLS -> tabTools
    AppTab.HISTORY -> tabHistory
    AppTab.SETTINGS -> tabSettings
  }
