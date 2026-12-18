package com.example.tools

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

enum class ToolCategoryId(
  val isPlaceholder: Boolean = false,
  val isTip: Boolean = false,
  val isBhumiNaap: Boolean = false,
  val isBusiness: Boolean = false,
) {
  BHUMI_NAAP(isBhumiNaap = true),
  BUSINESS(isBusiness = true),
  LENGTH,
  AREA,
  MASS,
  VOLUME,
  TEMPERATURE,
  SPEED,
  TIME,
  DATA,
  TIP(isTip = true),
}

data class UnitDef(
  val id: String,
  val symbol: String,
  val nameEn: String,
  val nameHi: String,
  // Factor to convert 1 unit -> category base unit (null for non-linear like Temperature)
  val factorToBase: BigDecimal? = null,
)

data class ToolCategoryDef(
  val id: ToolCategoryId,
  val titleEn: String,
  val titleHi: String,
  val subtitleEn: String,
  val subtitleHi: String,
  val units: List<UnitDef> = emptyList(),
  val defaultFromId: String = "",
  val defaultToId: String = "",
) {
  val isPlaceholder: Boolean
    get() = id.isPlaceholder

  val isTip: Boolean
    get() = id.isTip

  val isBhumiNaap: Boolean
    get() = id.isBhumiNaap

  val isBusiness: Boolean
    get() = id.isBusiness
}

object ConversionData {
  val mathContext = MathContext(15, RoundingMode.HALF_UP)

  val categories: List<ToolCategoryDef> =
    listOf(
      ToolCategoryDef(
        id = ToolCategoryId.BHUMI_NAAP,
        titleEn = "Bhumi Naap",
        titleHi = "भूमि नाप",
        subtitleEn = "State land units",
        subtitleHi = "राज्य भूमि माप",
      ),
      ToolCategoryDef(
        id = ToolCategoryId.BUSINESS,
        titleEn = "Business",
        titleHi = "व्यापार",
        subtitleEn = "GST, EMI & profit",
        subtitleHi = "जीएसटी, ईएमआई और लाभ",
      ),
      ToolCategoryDef(
        id = ToolCategoryId.LENGTH,
        titleEn = "Length",
        titleHi = "लंबाई",
        subtitleEn = "mm to mile",
        subtitleHi = "मिमी से मील",
        defaultFromId = "m",
        defaultToId = "cm",
        units =
          listOf(
            UnitDef("mm", "mm", "Millimetre", "मिलीमीटर", BigDecimal("0.001")),
            UnitDef("cm", "cm", "Centimetre", "सेंटीमीटर", BigDecimal("0.01")),
            UnitDef("m", "m", "Metre", "मीटर", BigDecimal("1")),
            UnitDef("km", "km", "Kilometre", "किलोमीटर", BigDecimal("1000")),
            UnitDef("inch", "in", "Inch", "इंच", BigDecimal("0.0254")),
            UnitDef("feet", "ft", "Foot", "फ़ुट", BigDecimal("0.3048")),
            UnitDef("yard", "yd", "Yard", "गज (यार्ड)", BigDecimal("0.9144")),
            UnitDef("mile", "mi", "Mile", "मील", BigDecimal("1609.344")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.AREA,
        titleEn = "Area",
        titleHi = "क्षेत्रफल",
        subtitleEn = "m² to acre",
        subtitleHi = "वर्ग मी से एकड़",
        defaultFromId = "acre",
        defaultToId = "sqft",
        units =
          listOf(
            UnitDef("sqm", "m²", "Square Metre", "वर्ग मीटर", BigDecimal("1")),
            UnitDef("sqkm", "km²", "Square Kilometre", "वर्ग किमी", BigDecimal("1000000")),
            UnitDef("hectare", "ha", "Hectare", "हेक्टेयर", BigDecimal("10000")),
            UnitDef("acre", "acre", "Acre", "एकड़", BigDecimal("4046.8564224")),
            UnitDef("sqft", "sq ft", "Square Foot", "वर्ग फ़ुट", BigDecimal("0.09290304")),
            UnitDef("sqyd", "sq yd", "Square Yard", "वर्ग गज", BigDecimal("0.83612736")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.MASS,
        titleEn = "Mass",
        titleHi = "द्रव्यमान",
        subtitleEn = "mg to tonne",
        subtitleHi = "मिग्रा से टन",
        defaultFromId = "kg",
        defaultToId = "g",
        units =
          listOf(
            UnitDef("mg", "mg", "Milligram", "मिलीग्राम", BigDecimal("0.000001")),
            UnitDef("g", "g", "Gram", "ग्राम", BigDecimal("0.001")),
            UnitDef("kg", "kg", "Kilogram", "किलोग्राम", BigDecimal("1")),
            UnitDef("quintal", "q", "Quintal", "क्विंटल", BigDecimal("100")),
            UnitDef("tonne", "t", "Tonne", "टन", BigDecimal("1000")),
            UnitDef("pound", "lb", "Pound", "पाउंड", BigDecimal("0.45359237")),
            UnitDef("ounce", "oz", "Ounce", "औंस", BigDecimal("0.028349523125")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.VOLUME,
        titleEn = "Volume",
        titleHi = "आयतन",
        subtitleEn = "ml to m³",
        subtitleHi = "मिली से घन मी",
        defaultFromId = "litre",
        defaultToId = "ml",
        units =
          listOf(
            UnitDef("ml", "ml", "Millilitre", "मिलीलीटर", BigDecimal("0.001")),
            UnitDef("litre", "L", "Litre", "लीटर", BigDecimal("1")),
            UnitDef("m3", "m³", "Cubic Metre", "घन मीटर", BigDecimal("1000")),
            UnitDef("gallon", "gal", "US Gallon", "गैलन", BigDecimal("3.785411784")),
            UnitDef("cup", "cup", "Cup", "कप", BigDecimal("0.24")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.TEMPERATURE,
        titleEn = "Temperature",
        titleHi = "तापमान",
        subtitleEn = "°C, °F, K",
        subtitleHi = "सेल्सियस, फ़ारेनहाइट",
        defaultFromId = "c",
        defaultToId = "f",
        units =
          listOf(
            UnitDef("c", "°C", "Celsius", "सेल्सियस"),
            UnitDef("f", "°F", "Fahrenheit", "फ़ारेनहाइट"),
            UnitDef("k", "K", "Kelvin", "केल्विन"),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.SPEED,
        titleEn = "Speed",
        titleHi = "गति",
        subtitleEn = "m/s to knot",
        subtitleHi = "मी/से से नॉट",
        defaultFromId = "kmh",
        defaultToId = "ms",
        units =
          listOf(
            UnitDef("ms", "m/s", "Metre/sec", "मीटर/सेकंड", BigDecimal("1")),
            UnitDef(
              "kmh",
              "km/h",
              "Km/hour",
              "किमी/घंटा",
              BigDecimal("1").divide(BigDecimal("3.6"), mathContext),
            ),
            UnitDef("mph", "mph", "Miles/hour", "मील/घंटा", BigDecimal("0.44704")),
            UnitDef(
              "knot",
              "kn",
              "Knot",
              "नॉट",
              BigDecimal("1852").divide(BigDecimal("3600"), mathContext),
            ),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.TIME,
        titleEn = "Time",
        titleHi = "समय",
        subtitleEn = "sec to year",
        subtitleHi = "सेकंड से वर्ष",
        defaultFromId = "hour",
        defaultToId = "minute",
        units =
          listOf(
            UnitDef("second", "s", "Second", "सेकंड", BigDecimal("1")),
            UnitDef("minute", "min", "Minute", "मिनट", BigDecimal("60")),
            UnitDef("hour", "hr", "Hour", "घंटा", BigDecimal("3600")),
            UnitDef("day", "day", "Day", "दिन", BigDecimal("86400")),
            UnitDef("week", "wk", "Week", "सप्ताह", BigDecimal("604800")),
            UnitDef("month", "mo", "Month (30d)", "माह (30 दिन)", BigDecimal("2592000")),
            UnitDef("year", "yr", "Year (365d)", "वर्ष (365 दिन)", BigDecimal("31536000")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.DATA,
        titleEn = "Data",
        titleHi = "डेटा",
        subtitleEn = "bit to TB",
        subtitleHi = "बिट से टेराबाइट",
        defaultFromId = "gb",
        defaultToId = "mb",
        units =
          listOf(
            UnitDef("bit", "bit", "Bit", "बिट", BigDecimal("0.125")),
            UnitDef("byte", "B", "Byte", "बाइट", BigDecimal("1")),
            UnitDef("kb", "KB", "Kilobyte", "किलोबाइट", BigDecimal("1024")),
            UnitDef("mb", "MB", "Megabyte", "मेगाबाइट", BigDecimal("1048576")),
            UnitDef("gb", "GB", "Gigabyte", "गीगाबाइट", BigDecimal("1073741824")),
            UnitDef("tb", "TB", "Terabyte", "टेराबाइट", BigDecimal("1099511627776")),
          ),
      ),
      ToolCategoryDef(
        id = ToolCategoryId.TIP,
        titleEn = "Tip",
        titleHi = "टिप",
        subtitleEn = "Split & tip %",
        subtitleHi = "बिल और टिप विभाजन",
      ),
    )

  fun findCategory(id: ToolCategoryId): ToolCategoryDef = categories.first { it.id == id }
}

data class ConversionOutput(
  val convertedValue: BigDecimal,
  val formattedValue: String,
  val plainValue: String,
  val formulaText: String,
)

object UnitConverterEngine {
  private val mc = ConversionData.mathContext
  private val symbols = DecimalFormatSymbols(Locale.US)

  fun convert(
    categoryId: ToolCategoryId,
    fromUnit: UnitDef,
    toUnit: UnitDef,
    value: BigDecimal,
  ): ConversionOutput {
    if (categoryId == ToolCategoryId.TEMPERATURE) {
      return convertTemperature(fromUnit, toUnit, value)
    }

    val fromFactor = fromUnit.factorToBase ?: BigDecimal.ONE
    val toFactor = toUnit.factorToBase ?: BigDecimal.ONE

    val baseValue = value.multiply(fromFactor, mc)
    val result = baseValue.divide(toFactor, mc)
    val normalized = normalize(result)

    val unitRatio = normalize(fromFactor.divide(toFactor, mc))
    val formula = "1 ${fromUnit.symbol} = ${formatNumber(unitRatio)} ${toUnit.symbol}"

    return ConversionOutput(
      convertedValue = normalized,
      formattedValue = formatNumber(normalized),
      plainValue = normalized.toPlainString(),
      formulaText = formula,
    )
  }

  private fun convertTemperature(
    fromUnit: UnitDef,
    toUnit: UnitDef,
    value: BigDecimal,
  ): ConversionOutput {
    val nineFifths = BigDecimal("1.8")
    val offset32 = BigDecimal("32")
    val kelvinOffset = BigDecimal("273.15")

    val celsius =
      when (fromUnit.id) {
        "c" -> value
        "f" -> value.subtract(offset32, mc).divide(nineFifths, mc)
        "k" -> value.subtract(kelvinOffset, mc)
        else -> value
      }

    val result =
      when (toUnit.id) {
        "c" -> celsius
        "f" -> celsius.multiply(nineFifths, mc).add(offset32, mc)
        "k" -> celsius.add(kelvinOffset, mc)
        else -> celsius
      }

    val normalized = normalize(result)
    val formula =
      when (fromUnit.id to toUnit.id) {
        "c" to "f" -> "(°C × 9/5) + 32 = °F"
        "f" to "c" -> "(°F − 32) × 5/9 = °C"
        "c" to "k" -> "°C + 273.15 = K"
        "k" to "c" -> "K − 273.15 = °C"
        "f" to "k" -> "((°F − 32) × 5/9) + 273.15 = K"
        "k" to "f" -> "((K − 273.15) × 9/5) + 32 = °F"
        else -> "1 ${fromUnit.symbol} = 1 ${toUnit.symbol}"
      }

    return ConversionOutput(
      convertedValue = normalized,
      formattedValue = formatNumber(normalized),
      plainValue = normalized.toPlainString(),
      formulaText = formula,
    )
  }

  fun formatNumber(value: BigDecimal): String {
    val norm = normalize(value)
    if (norm.compareTo(BigDecimal.ZERO) == 0) return "0"
    val absVal = norm.abs()
    if (absVal >= BigDecimal("1000000000000") ||
      (absVal > BigDecimal.ZERO && absVal < BigDecimal("0.000001"))
    ) {
      return DecimalFormat("0.######E0", symbols).format(norm)
    }

    val rounded = norm.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
    val fixed =
      if (rounded.scale() < 0) rounded.setScale(0, RoundingMode.UNNECESSARY) else rounded
    val plain = fixed.toPlainString()
    val parts = plain.split('.')
    val intPart = parts[0]
    val negative = intPart.startsWith("-")
    val digits = if (negative) intPart.substring(1) else intPart
    val grouped = buildString {
      for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) append(',')
        append(digits[i])
      }
    }
    val prefix = if (negative) "-$grouped" else grouped
    return if (parts.size == 2) "$prefix.${parts[1]}" else prefix
  }

  private fun normalize(value: BigDecimal): BigDecimal {
    val stripped =
      if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value.stripTrailingZeros()
    return if (stripped.scale() < 0) stripped.setScale(0, RoundingMode.UNNECESSARY) else stripped
  }
}
