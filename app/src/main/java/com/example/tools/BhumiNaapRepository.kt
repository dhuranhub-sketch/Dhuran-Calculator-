package com.example.tools

import android.content.Context
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import org.json.JSONArray
import org.json.JSONObject

data class BhumiUnitMeta(
  val id: String,
  val symbol: String,
  val nameEn: String,
  val nameHi: String,
)

data class BhumiDistrictConfig(
  val id: String,
  val nameEn: String,
  val nameHi: String,
  val source: String,
  val factorsSqFt: Map<String, BigDecimal>,
)

data class BhumiStateConfig(
  val id: String,
  val nameEn: String,
  val nameHi: String,
  val defaultFrom: String,
  val defaultTo: String,
  val source: String,
  val factorsSqFt: Map<String, BigDecimal>,
  val districts: List<BhumiDistrictConfig>,
)

data class BhumiNaapDataset(
  val units: List<BhumiUnitMeta>,
  val states: List<BhumiStateConfig>,
)

data class BhumiConversionOutput(
  val formattedValue: String,
  val plainValue: String,
  val formulaText: String,
  val activeSource: String,
  val basedOnEn: String,
  val basedOnHi: String,
)

data class BhumiWrongValueReport(
  val stateName: String,
  val districtName: String?,
  val fromUnit: String,
  val toUnit: String,
  val currentFormula: String,
  val expectedNote: String,
  val timestampMillis: Long,
)

interface BhumiNaapDataSource {
  fun loadDataset(): BhumiNaapDataset

  fun saveOfflineReport(report: BhumiWrongValueReport)

  fun getOfflineReportCount(): Int
}

class AssetBhumiNaapRepository(private val context: Context) : BhumiNaapDataSource {
  private val prefs =
    context.applicationContext.getSharedPreferences("dhuran_bhumi_reports", Context.MODE_PRIVATE)

  private var cachedDataset: BhumiNaapDataset? = null

  override fun loadDataset(): BhumiNaapDataset {
    cachedDataset?.let { return it }
    val jsonText =
      context.assets.open("bhumi_naap_factors.json").bufferedReader().use { it.readText() }
    return BhumiNaapJsonParser.parse(jsonText).also { cachedDataset = it }
  }

  override fun saveOfflineReport(report: BhumiWrongValueReport) {
    val existingRaw = prefs.getString(KEY_REPORTS, "[]") ?: "[]"
    val array = JSONArray(existingRaw)
    val item =
      JSONObject().apply {
        put("stateName", report.stateName)
        put("districtName", report.districtName ?: "")
        put("fromUnit", report.fromUnit)
        put("toUnit", report.toUnit)
        put("currentFormula", report.currentFormula)
        put("expectedNote", report.expectedNote)
        put("timestampMillis", report.timestampMillis)
      }
    array.put(item)
    prefs.edit().putString(KEY_REPORTS, array.toString()).apply()
  }

  override fun getOfflineReportCount(): Int {
    val existingRaw = prefs.getString(KEY_REPORTS, "[]") ?: "[]"
    return JSONArray(existingRaw).length()
  }

  companion object {
    private const val KEY_REPORTS = "offline_wrong_value_reports"
  }
}

object BhumiNaapJsonParser {
  fun parse(jsonText: String): BhumiNaapDataset {
    val root = JSONObject(jsonText)
    val unitsArr = root.getJSONArray("units")
    val units = buildList {
      for (i in 0 until unitsArr.length()) {
        val obj = unitsArr.getJSONObject(i)
        add(
          BhumiUnitMeta(
            id = obj.getString("id"),
            symbol = obj.getString("symbol"),
            nameEn = obj.getString("nameEn"),
            nameHi = obj.getString("nameHi"),
          )
        )
      }
    }

    val statesArr = root.getJSONArray("states")
    val states = buildList {
      for (i in 0 until statesArr.length()) {
        val sObj = statesArr.getJSONObject(i)
        val stateFactors = parseFactorMap(sObj.getJSONObject("factorsSqFt"))
        val distArr = sObj.optJSONArray("districts") ?: JSONArray()
        val districts = buildList {
          for (j in 0 until distArr.length()) {
            val dObj = distArr.getJSONObject(j)
            add(
              BhumiDistrictConfig(
                id = dObj.getString("id"),
                nameEn = dObj.getString("nameEn"),
                nameHi = dObj.getString("nameHi"),
                source = dObj.optString("source", "").trim(),
                factorsSqFt = parseFactorMap(dObj.getJSONObject("factorsSqFt")),
              )
            )
          }
        }
        add(
          BhumiStateConfig(
            id = sObj.getString("id"),
            nameEn = sObj.getString("nameEn"),
            nameHi = sObj.getString("nameHi"),
            defaultFrom = sObj.getString("defaultFrom"),
            defaultTo = sObj.getString("defaultTo"),
            source = sObj.optString("source", "").trim(),
            factorsSqFt = stateFactors,
            districts = districts,
          )
        )
      }
    }
    return BhumiNaapDataset(units = units, states = states)
  }

  private fun parseFactorMap(obj: JSONObject): Map<String, BigDecimal> {
    val map = LinkedHashMap<String, BigDecimal>()
    val keys = obj.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      val valueStr = obj.get(key).toString()
      map[key] = BigDecimal(valueStr)
    }
    return map
  }
}

object BhumiNaapEngine {
  private val mc = MathContext(15, RoundingMode.HALF_UP)

  fun convert(
    state: BhumiStateConfig,
    district: BhumiDistrictConfig?,
    fromUnit: BhumiUnitMeta,
    toUnit: BhumiUnitMeta,
    value: BigDecimal,
  ): BhumiConversionOutput {
    val mergedFactors = LinkedHashMap(state.factorsSqFt)
    if (district != null) {
      mergedFactors.putAll(district.factorsSqFt)
    }

    val fromFactor = mergedFactors[fromUnit.id] ?: BigDecimal.ONE
    val toFactor = mergedFactors[toUnit.id] ?: BigDecimal.ONE

    val sqFtValue = value.multiply(fromFactor, mc)
    val converted = sqFtValue.divide(toFactor, mc).let { normalize(it) }

    val unitRatio = normalize(fromFactor.divide(toFactor, mc))
    val formula =
      "1 ${fromUnit.symbol} = ${UnitConverterEngine.formatNumber(unitRatio)} ${toUnit.symbol}"

    val activeSource =
      when {
        district != null && district.source.isNotBlank() -> district.source
        district != null -> state.source
        else -> state.source
      }
    val basedOnEn =
      if (district != null) "${district.nameEn}, ${state.nameEn}" else state.nameEn
    val basedOnHi =
      if (district != null) "${district.nameHi}, ${state.nameHi}" else state.nameHi

    return BhumiConversionOutput(
      formattedValue = UnitConverterEngine.formatNumber(converted),
      plainValue = converted.toPlainString(),
      formulaText = formula,
      activeSource = activeSource,
      basedOnEn = basedOnEn,
      basedOnHi = basedOnHi,
    )
  }

  private fun normalize(value: BigDecimal): BigDecimal {
    val stripped =
      if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value.stripTrailingZeros()
    return if (stripped.scale() < 0) stripped.setScale(0, RoundingMode.UNNECESSARY) else stripped
  }
}
