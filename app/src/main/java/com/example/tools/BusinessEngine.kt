package com.example.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.pow

enum class BusinessToolId {
  GST,
  PROFIT_LOSS,
  DISCOUNT,
  PERCENTAGE,
  EMI,
  INTEREST,
}

enum class GstMode {
  ADD,
  REMOVE,
}

enum class PercentageSubMode {
  X_PERCENT_OF_Y,
  PERCENT_CHANGE,
}

enum class TenureUnit {
  MONTHS,
  YEARS,
}

enum class InterestMode {
  SIMPLE,
  COMPOUND,
}

enum class CompoundFrequency(val periodsPerYear: Int) {
  YEARLY(1),
  HALF_YEARLY(2),
  QUARTERLY(4),
  MONTHLY(12),
}

enum class BusinessValidationError {
  EMPTY_FIELD,
  NEGATIVE_VALUE,
  MUST_BE_POSITIVE,
  DIVIDE_BY_ZERO,
  DISCOUNT_OVER_100,
  INVALID_NUMBER,
}

sealed interface BusinessEval<out T> {
  data class Valid<T>(val data: T) : BusinessEval<T>

  data class Invalid(val error: BusinessValidationError, val fieldTag: String = "") :
    BusinessEval<Nothing>
}

data class GstResult(
  val netAmount: String,
  val gstAmount: String,
  val cgstAmount: String,
  val sgstAmount: String,
  val totalAmount: String,
  val copyableValue: String,
  val formulaText: String,
)

data class ProfitLossResult(
  val isProfit: Boolean,
  val isBreakEven: Boolean,
  val diffAmount: String,
  val profitLossPercent: String,
  val marginPercent: String,
  val markupPercent: String,
  val copyableValue: String,
  val formulaText: String,
)

data class DiscountResult(
  val finalPrice: String,
  val savedAmount: String,
  val copyableValue: String,
  val formulaText: String,
)

data class PercentageResult(
  val primaryResult: String,
  val copyableValue: String,
  val isIncrease: Boolean? = null,
  val diffAmount: String = "",
  val formulaText: String,
)

data class AmortizationRow(
  val month: Int,
  val emi: String,
  val principal: String,
  val interest: String,
  val balance: String,
)

data class EmiResult(
  val monthlyEmi: String,
  val totalInterest: String,
  val totalPayment: String,
  val copyableValue: String,
  val formulaText: String,
  val schedule: List<AmortizationRow>,
)

data class InterestResult(
  val interestAmount: String,
  val totalAmount: String,
  val copyableValue: String,
  val formulaText: String,
)

object BusinessEngine {
  private val mc = MathContext(15, RoundingMode.HALF_UP)

  fun parseValidated(
    raw: String,
    fieldTag: String,
    allowZero: Boolean = true,
    zeroIsDivideByZero: Boolean = false,
  ): BusinessEval<BigDecimal> {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) {
      return BusinessEval.Invalid(BusinessValidationError.EMPTY_FIELD, fieldTag)
    }
    val value =
      trimmed.toBigDecimalOrNull()
        ?: return BusinessEval.Invalid(BusinessValidationError.INVALID_NUMBER, fieldTag)
    if (value < BigDecimal.ZERO) {
      return BusinessEval.Invalid(BusinessValidationError.NEGATIVE_VALUE, fieldTag)
    }
    if (!allowZero && value.compareTo(BigDecimal.ZERO) == 0) {
      return BusinessEval.Invalid(
        if (zeroIsDivideByZero) {
          BusinessValidationError.DIVIDE_BY_ZERO
        } else {
          BusinessValidationError.MUST_BE_POSITIVE
        },
        fieldTag,
      )
    }
    return BusinessEval.Valid(value)
  }

  fun calculateGst(amountRaw: String, rateRaw: String, mode: GstMode): BusinessEval<GstResult> {
    val amountRes = parseValidated(amountRaw, "amount", allowZero = false)
    if (amountRes is BusinessEval.Invalid) return amountRes
    val rateRes = parseValidated(rateRaw, "rate", allowZero = true)
    if (rateRes is BusinessEval.Invalid) return rateRes

    val amount = (amountRes as BusinessEval.Valid).data
    val rate = (rateRes as BusinessEval.Valid).data
    val hundred = BigDecimal(100)
    val two = BigDecimal(2)

    val net: BigDecimal
    val gst: BigDecimal
    val total: BigDecimal
    val formula: String

    if (mode == GstMode.ADD) {
      net = amount
      gst = amount.multiply(rate, mc).divide(hundred, mc)
      total = amount.add(gst, mc)
      formula = "${fmt(amount)} + (${fmt(amount)} × ${fmt(rate)}%) = ${fmtMoney(total)}"
    } else {
      val divisor = BigDecimal.ONE.add(rate.divide(hundred, mc), mc)
      if (divisor.compareTo(BigDecimal.ZERO) == 0) {
        return BusinessEval.Invalid(BusinessValidationError.DIVIDE_BY_ZERO, "rate")
      }
      total = amount
      net = amount.divide(divisor, mc)
      gst = total.subtract(net, mc)
      formula = "${fmt(amount)} ÷ (1 + ${fmt(rate)}%) = ${fmtMoney(net)}"
    }

    val halfGst = gst.divide(two, mc)
    val primaryPlain = if (mode == GstMode.ADD) plainMoney(total) else plainMoney(net)

    return BusinessEval.Valid(
      GstResult(
        netAmount = fmtMoney(net),
        gstAmount = fmtMoney(gst),
        cgstAmount = fmtMoney(halfGst),
        sgstAmount = fmtMoney(halfGst),
        totalAmount = fmtMoney(total),
        copyableValue = primaryPlain,
        formulaText = formula,
      )
    )
  }

  fun calculateProfitLoss(cpRaw: String, spRaw: String): BusinessEval<ProfitLossResult> {
    val cpRes = parseValidated(cpRaw, "cp", allowZero = false, zeroIsDivideByZero = true)
    if (cpRes is BusinessEval.Invalid) return cpRes
    val spRes = parseValidated(spRaw, "sp", allowZero = false, zeroIsDivideByZero = true)
    if (spRes is BusinessEval.Invalid) return spRes

    val cp = (cpRes as BusinessEval.Valid).data
    val sp = (spRes as BusinessEval.Valid).data
    val hundred = BigDecimal(100)

    val diff = sp.subtract(cp, mc)
    val isBreakEven = diff.compareTo(BigDecimal.ZERO) == 0
    val isProfit = diff > BigDecimal.ZERO
    val absDiff = diff.abs()

    val profitLossPct = diff.divide(cp, mc).multiply(hundred, mc)
    val marginPct = diff.divide(sp, mc).multiply(hundred, mc)
    val markupPct = diff.divide(cp, mc).multiply(hundred, mc)

    val formula =
      "((${fmt(sp)} − ${fmt(cp)}) ÷ ${fmt(sp)}) × 100% | ((${fmt(sp)} − ${fmt(cp)}) ÷ ${fmt(cp)}) × 100%"

    return BusinessEval.Valid(
      ProfitLossResult(
        isProfit = isProfit,
        isBreakEven = isBreakEven,
        diffAmount = fmtMoney(absDiff),
        profitLossPercent = "${fmtMoney(profitLossPct.abs())}%",
        marginPercent = "${fmtMoney(marginPct)}%",
        markupPercent = "${fmtMoney(markupPct)}%",
        copyableValue = plainMoney(absDiff),
        formulaText = formula,
      )
    )
  }

  fun calculateDiscount(priceRaw: String, discountRaw: String): BusinessEval<DiscountResult> {
    val priceRes = parseValidated(priceRaw, "price", allowZero = false)
    if (priceRes is BusinessEval.Invalid) return priceRes
    val discRes = parseValidated(discountRaw, "discount", allowZero = true)
    if (discRes is BusinessEval.Invalid) return discRes

    val price = (priceRes as BusinessEval.Valid).data
    val disc = (discRes as BusinessEval.Valid).data
    val hundred = BigDecimal(100)
    if (disc > hundred) {
      return BusinessEval.Invalid(BusinessValidationError.DISCOUNT_OVER_100, "discount")
    }

    val saved = price.multiply(disc, mc).divide(hundred, mc)
    val finalPrice = price.subtract(saved, mc)
    val formula = "${fmt(price)} − (${fmt(price)} × ${fmt(disc)}%) = ${fmtMoney(finalPrice)}"

    return BusinessEval.Valid(
      DiscountResult(
        finalPrice = fmtMoney(finalPrice),
        savedAmount = fmtMoney(saved),
        copyableValue = plainMoney(finalPrice),
        formulaText = formula,
      )
    )
  }

  fun calculatePercentage(
    firstRaw: String,
    secondRaw: String,
    subMode: PercentageSubMode,
  ): BusinessEval<PercentageResult> {
    return if (subMode == PercentageSubMode.X_PERCENT_OF_Y) {
      val xRes = parseValidated(firstRaw, "x", allowZero = true)
      if (xRes is BusinessEval.Invalid) return xRes
      val yRes = parseValidated(secondRaw, "y", allowZero = true)
      if (yRes is BusinessEval.Invalid) return yRes

      val x = (xRes as BusinessEval.Valid).data
      val y = (yRes as BusinessEval.Valid).data
      val res = x.multiply(y, mc).divide(BigDecimal(100), mc)
      val formula = "(${fmt(x)} ÷ 100) × ${fmt(y)} = ${fmtMoney(res)}"

      BusinessEval.Valid(
        PercentageResult(
          primaryResult = fmtMoney(res),
          copyableValue = plainMoney(res),
          formulaText = formula,
        )
      )
    } else {
      val oldRes = parseValidated(firstRaw, "old", allowZero = false, zeroIsDivideByZero = true)
      if (oldRes is BusinessEval.Invalid) return oldRes
      val newRes = parseValidated(secondRaw, "new", allowZero = true)
      if (newRes is BusinessEval.Invalid) return newRes

      val oldVal = (oldRes as BusinessEval.Valid).data
      val newVal = (newRes as BusinessEval.Valid).data
      val diff = newVal.subtract(oldVal, mc)
      val pctChange = diff.divide(oldVal, mc).multiply(BigDecimal(100), mc)
      val isIncrease =
        when {
          diff > BigDecimal.ZERO -> true
          diff < BigDecimal.ZERO -> false
          else -> null
        }
      val signPrefix = if (pctChange > BigDecimal.ZERO) "+" else ""
      val formattedPct = "$signPrefix${fmtMoney(pctChange)}%"
      val formula = "((${fmt(newVal)} − ${fmt(oldVal)}) ÷ ${fmt(oldVal)}) × 100 = $formattedPct"

      BusinessEval.Valid(
        PercentageResult(
          primaryResult = formattedPct,
          copyableValue = plainMoney(pctChange),
          isIncrease = isIncrease,
          diffAmount = fmtMoney(diff.abs()),
          formulaText = formula,
        )
      )
    }
  }

  fun calculateEmi(
    principalRaw: String,
    annualRateRaw: String,
    tenureRaw: String,
    tenureUnit: TenureUnit,
  ): BusinessEval<EmiResult> {
    val pRes = parseValidated(principalRaw, "principal", allowZero = false)
    if (pRes is BusinessEval.Invalid) return pRes
    val rRes = parseValidated(annualRateRaw, "rate", allowZero = true)
    if (rRes is BusinessEval.Invalid) return rRes
    val tRes = parseValidated(tenureRaw, "tenure", allowZero = false)
    if (tRes is BusinessEval.Invalid) return tRes

    val p = (pRes as BusinessEval.Valid).data.toDouble()
    val annualRate = (rRes as BusinessEval.Valid).data.toDouble()
    val tenureVal = (tRes as BusinessEval.Valid).data.toDouble()
    if (!p.isFinite() || !annualRate.isFinite() || !tenureVal.isFinite()) {
      return BusinessEval.Invalid(BusinessValidationError.INVALID_NUMBER, "principal")
    }
    val monthsDouble = if (tenureUnit == TenureUnit.YEARS) tenureVal * 12.0 else tenureVal
    val months =
      if (monthsDouble > 600.0) 600 else kotlin.math.round(monthsDouble).toInt()
    if (months <= 0) {
      return BusinessEval.Invalid(BusinessValidationError.MUST_BE_POSITIVE, "tenure")
    }
    val cappedMonths = months.coerceAtMost(600)

    val monthlyRate = annualRate / 12.0 / 100.0
    val emiVal: Double =
      if (monthlyRate == 0.0) {
        p / cappedMonths
      } else {
        val factor = (1.0 + monthlyRate).pow(cappedMonths.toDouble())
        if (!factor.isFinite()) Double.POSITIVE_INFINITY
        else p * monthlyRate * factor / (factor - 1.0)
      }

    if (emiVal.isNaN() || emiVal.isInfinite()) {
      return BusinessEval.Invalid(BusinessValidationError.INVALID_NUMBER, "rate")
    }

    val emiBd = BigDecimal.valueOf(emiVal).setScale(2, RoundingMode.HALF_UP)
    val rateBd = BigDecimal.valueOf(annualRate).divide(BigDecimal(1200), mc)
    val schedule = ArrayList<AmortizationRow>(cappedMonths)
    var balanceBd = (pRes.data).setScale(2, RoundingMode.HALF_UP)
    var totalInterestBd = BigDecimal.ZERO
    var totalPaymentBd = BigDecimal.ZERO

    for (m in 1..cappedMonths) {
      val interestPart = balanceBd.multiply(rateBd, mc).setScale(2, RoundingMode.HALF_UP)
      var principalPart = emiBd.subtract(interestPart)
      if (m == cappedMonths || principalPart > balanceBd) {
        principalPart = balanceBd
      }
      val rowEmi = principalPart.add(interestPart)
      balanceBd = balanceBd.subtract(principalPart).max(BigDecimal.ZERO)
      totalInterestBd = totalInterestBd.add(interestPart)
      totalPaymentBd = totalPaymentBd.add(rowEmi)
      schedule.add(
        AmortizationRow(
          month = m,
          emi = fmtMoney(rowEmi),
          principal = fmtMoney(principalPart),
          interest = fmtMoney(interestPart),
          balance = fmtMoney(balanceBd),
        )
      )
    }

    val formula =
      if (monthlyRate == 0.0) {
        "P ÷ N = ${fmt(BigDecimal.valueOf(p))} ÷ $cappedMonths"
      } else {
        "P × r × (1+r)ⁿ ÷ ((1+r)ⁿ − 1), n = $cappedMonths"
      }

    return BusinessEval.Valid(
      EmiResult(
        monthlyEmi = fmtMoney(emiBd),
        totalInterest = fmtMoney(totalInterestBd),
        totalPayment = fmtMoney(totalPaymentBd),
        copyableValue = plainMoney(emiBd),
        formulaText = formula,
        schedule = schedule,
      )
    )
  }

  fun calculateInterest(
    principalRaw: String,
    rateRaw: String,
    yearsRaw: String,
    mode: InterestMode,
    frequency: CompoundFrequency,
  ): BusinessEval<InterestResult> {
    val pRes = parseValidated(principalRaw, "principal", allowZero = false)
    if (pRes is BusinessEval.Invalid) return pRes
    val rRes = parseValidated(rateRaw, "rate", allowZero = true)
    if (rRes is BusinessEval.Invalid) return rRes
    val tRes = parseValidated(yearsRaw, "years", allowZero = false)
    if (tRes is BusinessEval.Invalid) return tRes

    val p = (pRes as BusinessEval.Valid).data
    val r = (rRes as BusinessEval.Valid).data
    val t = (tRes as BusinessEval.Valid).data

    return if (mode == InterestMode.SIMPLE) {
      val interest = p.multiply(r, mc).multiply(t, mc).divide(BigDecimal(100), mc)
      val total = p.add(interest, mc)
      val formula = "(${fmt(p)} × ${fmt(r)} × ${fmt(t)}) ÷ 100 = ${fmtMoney(interest)}"

      BusinessEval.Valid(
        InterestResult(
          interestAmount = fmtMoney(interest),
          totalAmount = fmtMoney(total),
          copyableValue = plainMoney(interest),
          formulaText = formula,
        )
      )
    } else {
      val pD = p.toDouble()
      val rD = r.toDouble() / 100.0
      val tD = t.toDouble()
      if (!pD.isFinite() || !rD.isFinite() || !tD.isFinite()) {
        return BusinessEval.Invalid(BusinessValidationError.INVALID_NUMBER, "principal")
      }
      val n = frequency.periodsPerYear.toDouble()
      val totalD = pD * (1.0 + rD / n).pow(n * tD)
      if (totalD.isNaN() || totalD.isInfinite()) {
        return BusinessEval.Invalid(BusinessValidationError.INVALID_NUMBER, "years")
      }
      val totalBd = BigDecimal.valueOf(totalD)
      val interestBd = totalBd.subtract(p, mc)
      val formula =
        "${fmt(p)} × (1 + ${fmt(r)}%/ ${frequency.periodsPerYear})^(${frequency.periodsPerYear}×${fmt(t)})"

      BusinessEval.Valid(
        InterestResult(
          interestAmount = fmtMoney(interestBd),
          totalAmount = fmtMoney(totalBd),
          copyableValue = plainMoney(totalBd),
          formulaText = formula,
        )
      )
    }
  }

  private fun fmt(value: BigDecimal): String = UnitConverterEngine.formatNumber(value)

  private fun fmtMoney(value: BigDecimal): String {
    val scaled = value.setScale(2, RoundingMode.HALF_UP)
    val stripped =
      if (scaled.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else scaled.stripTrailingZeros()
    return if (stripped.scale() <= 0) {
      UnitConverterEngine.formatNumber(stripped)
    } else {
      val plain = scaled.toPlainString()
      val parts = plain.split('.')
      val intFormatted = UnitConverterEngine.formatNumber(parts[0].toBigDecimal())
      "$intFormatted.${parts[1]}"
    }
  }

  private fun plainMoney(value: BigDecimal): String {
    val scaled = value.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    val fixed = if (scaled.scale() < 0) scaled.setScale(0, RoundingMode.UNNECESSARY) else scaled
    return fixed.toPlainString()
  }
}
