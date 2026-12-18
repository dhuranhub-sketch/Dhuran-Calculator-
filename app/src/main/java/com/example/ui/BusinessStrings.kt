package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.calculator.AppLanguage
import com.example.tools.BusinessToolId
import com.example.tools.BusinessValidationError
import com.example.tools.CompoundFrequency

@Immutable
data class BusinessStrings(
  val quickAccessTitle: String,
  val gstTitle: String,
  val gstSub: String,
  val gstAdd: String,
  val gstRemove: String,
  val gstAmount: String,
  val gstRate: String,
  val gstNet: String,
  val gstTotalGst: String,
  val gstTotalAmount: String,
  val gstCgst: String,
  val gstSgst: String,
  val plTitle: String,
  val plSub: String,
  val plCp: String,
  val plSp: String,
  val plProfit: String,
  val plLoss: String,
  val plBreakEven: String,
  val plMargin: String,
  val plMarkup: String,
  val discountTitle: String,
  val discountSub: String,
  val discountPrice: String,
  val discountRate: String,
  val discountFinal: String,
  val discountSaved: String,
  val pctTitle: String,
  val pctSub: String,
  val pctXOfY: String,
  val pctChange: String,
  val pctX: String,
  val pctY: String,
  val pctOld: String,
  val pctNew: String,
  val pctIncrease: String,
  val pctDecrease: String,
  val emiTitle: String,
  val emiSub: String,
  val emiPrincipal: String,
  val emiRate: String,
  val emiTenure: String,
  val emiMonths: String,
  val emiYears: String,
  val emiMonthly: String,
  val emiTotalInterest: String,
  val emiTotalPayment: String,
  val emiScheduleTitle: String,
  val emiColMo: String,
  val emiColPrin: String,
  val emiColInt: String,
  val emiColBal: String,
  val intTitle: String,
  val intSub: String,
  val intSimple: String,
  val intCompound: String,
  val intYears: String,
  val intFreq: String,
  val intEarned: String,
  val freqYearly: String,
  val freqHalfYearly: String,
  val freqQuarterly: String,
  val freqMonthly: String,
  val errEmpty: String,
  val errNegative: String,
  val errPositive: String,
  val errDivZero: String,
  val errDiscount100: String,
  val errInvalid: String,
) {
  fun freqLabel(freq: CompoundFrequency): String =
    when (freq) {
      CompoundFrequency.YEARLY -> freqYearly
      CompoundFrequency.HALF_YEARLY -> freqHalfYearly
      CompoundFrequency.QUARTERLY -> freqQuarterly
      CompoundFrequency.MONTHLY -> freqMonthly
    }
  fun titleFor(id: BusinessToolId): String =
    when (id) {
      BusinessToolId.GST -> gstTitle
      BusinessToolId.PROFIT_LOSS -> plTitle
      BusinessToolId.DISCOUNT -> discountTitle
      BusinessToolId.PERCENTAGE -> pctTitle
      BusinessToolId.EMI -> emiTitle
      BusinessToolId.INTEREST -> intTitle
    }

  fun subtitleFor(id: BusinessToolId): String =
    when (id) {
      BusinessToolId.GST -> gstSub
      BusinessToolId.PROFIT_LOSS -> plSub
      BusinessToolId.DISCOUNT -> discountSub
      BusinessToolId.PERCENTAGE -> pctSub
      BusinessToolId.EMI -> emiSub
      BusinessToolId.INTEREST -> intSub
    }

  fun errorMessage(error: BusinessValidationError): String =
    when (error) {
      BusinessValidationError.EMPTY_FIELD -> errEmpty
      BusinessValidationError.NEGATIVE_VALUE -> errNegative
      BusinessValidationError.MUST_BE_POSITIVE -> errPositive
      BusinessValidationError.DIVIDE_BY_ZERO -> errDivZero
      BusinessValidationError.DISCOUNT_OVER_100 -> errDiscount100
      BusinessValidationError.INVALID_NUMBER -> errInvalid
    }
}

@Composable
fun rememberBusinessStrings(language: AppLanguage): BusinessStrings {
  val hi = language == AppLanguage.HINDI
  return BusinessStrings(
    quickAccessTitle =
      stringResource(if (hi) R.string.business_quick_access_hi else R.string.business_quick_access_en),
    gstTitle = stringResource(if (hi) R.string.biz_gst_title_hi else R.string.biz_gst_title_en),
    gstSub = stringResource(if (hi) R.string.biz_gst_sub_hi else R.string.biz_gst_sub_en),
    gstAdd = stringResource(if (hi) R.string.biz_gst_add_hi else R.string.biz_gst_add_en),
    gstRemove = stringResource(if (hi) R.string.biz_gst_remove_hi else R.string.biz_gst_remove_en),
    gstAmount = stringResource(if (hi) R.string.biz_gst_amount_hi else R.string.biz_gst_amount_en),
    gstRate = stringResource(if (hi) R.string.biz_gst_rate_hi else R.string.biz_gst_rate_en),
    gstNet = stringResource(if (hi) R.string.biz_gst_net_hi else R.string.biz_gst_net_en),
    gstTotalGst =
      stringResource(if (hi) R.string.biz_gst_total_gst_hi else R.string.biz_gst_total_gst_en),
    gstTotalAmount =
      stringResource(if (hi) R.string.biz_gst_total_amount_hi else R.string.biz_gst_total_amount_en),
    gstCgst = stringResource(if (hi) R.string.biz_gst_cgst_hi else R.string.biz_gst_cgst_en),
    gstSgst = stringResource(if (hi) R.string.biz_gst_sgst_hi else R.string.biz_gst_sgst_en),
    plTitle = stringResource(if (hi) R.string.biz_pl_title_hi else R.string.biz_pl_title_en),
    plSub = stringResource(if (hi) R.string.biz_pl_sub_hi else R.string.biz_pl_sub_en),
    plCp = stringResource(if (hi) R.string.biz_pl_cp_hi else R.string.biz_pl_cp_en),
    plSp = stringResource(if (hi) R.string.biz_pl_sp_hi else R.string.biz_pl_sp_en),
    plProfit = stringResource(if (hi) R.string.biz_pl_profit_hi else R.string.biz_pl_profit_en),
    plLoss = stringResource(if (hi) R.string.biz_pl_loss_hi else R.string.biz_pl_loss_en),
    plBreakEven =
      stringResource(if (hi) R.string.biz_pl_breakeven_hi else R.string.biz_pl_breakeven_en),
    plMargin = stringResource(if (hi) R.string.biz_pl_margin_hi else R.string.biz_pl_margin_en),
    plMarkup = stringResource(if (hi) R.string.biz_pl_markup_hi else R.string.biz_pl_markup_en),
    discountTitle =
      stringResource(if (hi) R.string.biz_discount_title_hi else R.string.biz_discount_title_en),
    discountSub =
      stringResource(if (hi) R.string.biz_discount_sub_hi else R.string.biz_discount_sub_en),
    discountPrice =
      stringResource(if (hi) R.string.biz_discount_price_hi else R.string.biz_discount_price_en),
    discountRate =
      stringResource(if (hi) R.string.biz_discount_rate_hi else R.string.biz_discount_rate_en),
    discountFinal =
      stringResource(if (hi) R.string.biz_discount_final_hi else R.string.biz_discount_final_en),
    discountSaved =
      stringResource(if (hi) R.string.biz_discount_saved_hi else R.string.biz_discount_saved_en),
    pctTitle = stringResource(if (hi) R.string.biz_pct_title_hi else R.string.biz_pct_title_en),
    pctSub = stringResource(if (hi) R.string.biz_pct_sub_hi else R.string.biz_pct_sub_en),
    pctXOfY = stringResource(if (hi) R.string.biz_pct_x_of_y_hi else R.string.biz_pct_x_of_y_en),
    pctChange = stringResource(if (hi) R.string.biz_pct_change_hi else R.string.biz_pct_change_en),
    pctX = stringResource(if (hi) R.string.biz_pct_x_hi else R.string.biz_pct_x_en),
    pctY = stringResource(if (hi) R.string.biz_pct_y_hi else R.string.biz_pct_y_en),
    pctOld = stringResource(if (hi) R.string.biz_pct_old_hi else R.string.biz_pct_old_en),
    pctNew = stringResource(if (hi) R.string.biz_pct_new_hi else R.string.biz_pct_new_en),
    pctIncrease =
      stringResource(if (hi) R.string.biz_pct_increase_hi else R.string.biz_pct_increase_en),
    pctDecrease =
      stringResource(if (hi) R.string.biz_pct_decrease_hi else R.string.biz_pct_decrease_en),
    emiTitle = stringResource(if (hi) R.string.biz_emi_title_hi else R.string.biz_emi_title_en),
    emiSub = stringResource(if (hi) R.string.biz_emi_sub_hi else R.string.biz_emi_sub_en),
    emiPrincipal =
      stringResource(if (hi) R.string.biz_emi_principal_hi else R.string.biz_emi_principal_en),
    emiRate = stringResource(if (hi) R.string.biz_emi_rate_hi else R.string.biz_emi_rate_en),
    emiTenure = stringResource(if (hi) R.string.biz_emi_tenure_hi else R.string.biz_emi_tenure_en),
    emiMonths = stringResource(if (hi) R.string.biz_emi_months_hi else R.string.biz_emi_months_en),
    emiYears = stringResource(if (hi) R.string.biz_emi_years_hi else R.string.biz_emi_years_en),
    emiMonthly =
      stringResource(if (hi) R.string.biz_emi_monthly_hi else R.string.biz_emi_monthly_en),
    emiTotalInterest =
      stringResource(
        if (hi) R.string.biz_emi_total_interest_hi else R.string.biz_emi_total_interest_en
      ),
    emiTotalPayment =
      stringResource(
        if (hi) R.string.biz_emi_total_payment_hi else R.string.biz_emi_total_payment_en
      ),
    emiScheduleTitle =
      stringResource(if (hi) R.string.biz_emi_schedule_hi else R.string.biz_emi_schedule_en),
    emiColMo = stringResource(if (hi) R.string.biz_emi_col_mo_hi else R.string.biz_emi_col_mo_en),
    emiColPrin =
      stringResource(if (hi) R.string.biz_emi_col_prin_hi else R.string.biz_emi_col_prin_en),
    emiColInt = stringResource(if (hi) R.string.biz_emi_col_int_hi else R.string.biz_emi_col_int_en),
    emiColBal = stringResource(if (hi) R.string.biz_emi_col_bal_hi else R.string.biz_emi_col_bal_en),
    intTitle = stringResource(if (hi) R.string.biz_int_title_hi else R.string.biz_int_title_en),
    intSub = stringResource(if (hi) R.string.biz_int_sub_hi else R.string.biz_int_sub_en),
    intSimple = stringResource(if (hi) R.string.biz_int_simple_hi else R.string.biz_int_simple_en),
    intCompound =
      stringResource(if (hi) R.string.biz_int_compound_hi else R.string.biz_int_compound_en),
    intYears = stringResource(if (hi) R.string.biz_int_years_hi else R.string.biz_int_years_en),
    intFreq = stringResource(if (hi) R.string.biz_int_freq_hi else R.string.biz_int_freq_en),
    intEarned = stringResource(if (hi) R.string.biz_int_earned_hi else R.string.biz_int_earned_en),
    freqYearly =
      stringResource(if (hi) R.string.biz_freq_yearly_hi else R.string.biz_freq_yearly_en),
    freqHalfYearly =
      stringResource(
        if (hi) R.string.biz_freq_half_yearly_hi else R.string.biz_freq_half_yearly_en
      ),
    freqQuarterly =
      stringResource(if (hi) R.string.biz_freq_quarterly_hi else R.string.biz_freq_quarterly_en),
    freqMonthly =
      stringResource(if (hi) R.string.biz_freq_monthly_hi else R.string.biz_freq_monthly_en),
    errEmpty = stringResource(if (hi) R.string.biz_err_empty_hi else R.string.biz_err_empty_en),
    errNegative =
      stringResource(if (hi) R.string.biz_err_negative_hi else R.string.biz_err_negative_en),
    errPositive =
      stringResource(if (hi) R.string.biz_err_positive_hi else R.string.biz_err_positive_en),
    errDivZero =
      stringResource(if (hi) R.string.biz_err_div_zero_hi else R.string.biz_err_div_zero_en),
    errDiscount100 =
      stringResource(if (hi) R.string.biz_err_discount_100_hi else R.string.biz_err_discount_100_en),
    errInvalid =
      stringResource(if (hi) R.string.biz_err_invalid_hi else R.string.biz_err_invalid_en),
  )
}
