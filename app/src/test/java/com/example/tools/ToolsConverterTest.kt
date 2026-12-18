package com.example.tools

import com.example.data.ToolPreferencesStore
import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeToolPreferencesStore : ToolPreferencesStore {
  var recent = listOf(ToolCategoryId.LENGTH, ToolCategoryId.TIP)
  var favorites = emptySet<ToolCategoryId>()

  override fun loadRecentToolIds(): List<ToolCategoryId> = recent

  override fun saveRecentToolIds(ids: List<ToolCategoryId>) {
    recent = ids
  }

  override fun loadFavoriteToolIds(): Set<ToolCategoryId> = favorites

  override fun saveFavoriteToolIds(ids: Set<ToolCategoryId>) {
    favorites = ids
  }
}

private class FakeBhumiNaapDataSource : BhumiNaapDataSource {
  val reports = mutableListOf<BhumiWrongValueReport>()

  override fun loadDataset(): BhumiNaapDataset =
    BhumiNaapDataset(
      units =
        listOf(
          BhumiUnitMeta("bigha", "Bigha", "Bigha", "बीघा"),
          BhumiUnitMeta("sq_ft", "sq ft", "Square Foot", "वर्ग फ़ुट"),
        ),
      states =
        listOf(
          BhumiStateConfig(
            id = "bihar",
            nameEn = "Bihar",
            nameHi = "बिहार",
            defaultFrom = "bigha",
            defaultTo = "sq_ft",
            source = "Bihar Standard",
            factorsSqFt = mapOf("bigha" to BigDecimal("27225"), "sq_ft" to BigDecimal("1")),
            districts = emptyList(),
          )
        ),
    )

  override fun saveOfflineReport(report: BhumiWrongValueReport) {
    reports.add(report)
  }

  override fun getOfflineReportCount(): Int = reports.size
}

class ToolsConverterTest {

  @Test
  fun verifiesAllElevenCategoriesPresent() {
    assertEquals(11, ConversionData.categories.size)
    assertEquals(ToolCategoryId.BHUMI_NAAP, ConversionData.categories[0].id)
    assertEquals(ToolCategoryId.BUSINESS, ConversionData.categories[1].id)
    assertEquals(ToolCategoryId.TIP, ConversionData.categories[10].id)
  }

  @Test
  fun convertsLengthAreaMassVolumeSpeedTimeAndDataAccurately() {
    // Length: 1 mile = 1609.344 m
    val lengthCat = ConversionData.findCategory(ToolCategoryId.LENGTH)
    val mile = lengthCat.units.first { it.id == "mile" }
    val metre = lengthCat.units.first { it.id == "m" }
    assertEquals(
      "1609.344",
      UnitConverterEngine.convert(ToolCategoryId.LENGTH, mile, metre, BigDecimal.ONE).plainValue,
    )

    // Area: 1 hectare = 10000 m²
    val areaCat = ConversionData.findCategory(ToolCategoryId.AREA)
    val hectare = areaCat.units.first { it.id == "hectare" }
    val sqm = areaCat.units.first { it.id == "sqm" }
    assertEquals(
      "10000",
      UnitConverterEngine.convert(ToolCategoryId.AREA, hectare, sqm, BigDecimal.ONE).plainValue,
    )

    // Mass: 1 quintal = 100 kg
    val massCat = ConversionData.findCategory(ToolCategoryId.MASS)
    val quintal = massCat.units.first { it.id == "quintal" }
    val kg = massCat.units.first { it.id == "kg" }
    assertEquals(
      "100",
      UnitConverterEngine.convert(ToolCategoryId.MASS, quintal, kg, BigDecimal.ONE).plainValue,
    )

    // Volume: 1 m³ = 1000 L
    val volCat = ConversionData.findCategory(ToolCategoryId.VOLUME)
    val m3 = volCat.units.first { it.id == "m3" }
    val litre = volCat.units.first { it.id == "litre" }
    assertEquals(
      "1000",
      UnitConverterEngine.convert(ToolCategoryId.VOLUME, m3, litre, BigDecimal.ONE).plainValue,
    )

    // Speed: 36 km/h = 10 m/s
    val speedCat = ConversionData.findCategory(ToolCategoryId.SPEED)
    val kmh = speedCat.units.first { it.id == "kmh" }
    val ms = speedCat.units.first { it.id == "ms" }
    assertEquals(
      "10",
      UnitConverterEngine.convert(ToolCategoryId.SPEED, kmh, ms, BigDecimal("36")).plainValue,
    )

    // Time: 1 day = 86400 s
    val timeCat = ConversionData.findCategory(ToolCategoryId.TIME)
    val day = timeCat.units.first { it.id == "day" }
    val sec = timeCat.units.first { it.id == "second" }
    assertEquals(
      "86400",
      UnitConverterEngine.convert(ToolCategoryId.TIME, day, sec, BigDecimal.ONE).plainValue,
    )

    // Data: 1 GB = 1024 MB
    val dataCat = ConversionData.findCategory(ToolCategoryId.DATA)
    val gb = dataCat.units.first { it.id == "gb" }
    val mb = dataCat.units.first { it.id == "mb" }
    assertEquals(
      "1024",
      UnitConverterEngine.convert(ToolCategoryId.DATA, gb, mb, BigDecimal.ONE).plainValue,
    )
  }

  @Test
  fun convertsTemperatureBothWays() {
    val tempCat = ConversionData.findCategory(ToolCategoryId.TEMPERATURE)
    val c = tempCat.units.first { it.id == "c" }
    val f = tempCat.units.first { it.id == "f" }
    val k = tempCat.units.first { it.id == "k" }

    assertEquals(
      "212",
      UnitConverterEngine.convert(ToolCategoryId.TEMPERATURE, c, f, BigDecimal("100")).plainValue,
    )
    assertEquals(
      "0",
      UnitConverterEngine.convert(ToolCategoryId.TEMPERATURE, k, c, BigDecimal("273.15")).plainValue,
    )
  }

  @Test
  fun viewModelHandlesBidirectionalSwapFavoritesRecentAndTip() {
    val prefs = FakeToolPreferencesStore()
    val vm = ToolsViewModel(prefs, FakeBhumiNaapDataSource())

    vm.openTool(ToolCategoryId.LENGTH)
    assertEquals(ToolCategoryId.LENGTH, vm.uiState.value.activeCategory)
    assertEquals("100", vm.uiState.value.toInput)

    // Reverse input
    vm.onToInputChange("250")
    assertEquals("2.5", vm.uiState.value.fromInput)

    // Swap units (cm -> m)
    vm.swapUnits()
    assertEquals("cm", vm.uiState.value.fromUnitId)
    assertEquals("m", vm.uiState.value.toUnitId)

    // Favorite toggle
    vm.toggleFavorite(ToolCategoryId.LENGTH)
    assertTrue(ToolCategoryId.LENGTH in vm.uiState.value.favoriteToolIds)
    vm.toggleFavorite(ToolCategoryId.LENGTH)
    assertFalse(ToolCategoryId.LENGTH in vm.uiState.value.favoriteToolIds)

    // Tip calculation
    vm.openTool(ToolCategoryId.TIP)
    assertEquals(ToolCategoryId.TIP, vm.uiState.value.recentToolIds.first())
    vm.onTipBillChange("200")
    vm.onTipPercentChange("15")
    vm.setTipPeople(2)
    assertEquals("30", vm.uiState.value.tipCalculation.tipAmountFormatted)
    assertEquals("230", vm.uiState.value.tipCalculation.totalAmountFormatted)
    assertEquals("115", vm.uiState.value.tipCalculation.perPersonFormatted)

    vm.closeTool()
    assertNull(vm.uiState.value.activeCategory)
  }

  @Test
  fun verifiesSpotChecksAndBidirectionalRoundTripAcrossAllEightCategories() {
    // 1 km = 1000 m
    val len = ConversionData.findCategory(ToolCategoryId.LENGTH)
    val km = len.units.first { it.id == "km" }
    val m = len.units.first { it.id == "m" }
    assertEquals("1000", UnitConverterEngine.convert(ToolCategoryId.LENGTH, km, m, BigDecimal.ONE).plainValue)
    assertEquals("1", UnitConverterEngine.convert(ToolCategoryId.LENGTH, m, km, BigDecimal("1000")).plainValue)

    // 1 acre = 4046.8564224 m² (~4046.86 m²)
    val area = ConversionData.findCategory(ToolCategoryId.AREA)
    val acre = area.units.first { it.id == "acre" }
    val sqm = area.units.first { it.id == "sqm" }
    assertEquals(
      "4046.8564224",
      UnitConverterEngine.convert(ToolCategoryId.AREA, acre, sqm, BigDecimal.ONE).plainValue,
    )
    assertEquals(
      "1",
      UnitConverterEngine.convert(ToolCategoryId.AREA, sqm, acre, BigDecimal("4046.8564224")).plainValue,
    )

    // 0°C = 32°F and 32°F = 0°C
    val temp = ConversionData.findCategory(ToolCategoryId.TEMPERATURE)
    val c = temp.units.first { it.id == "c" }
    val f = temp.units.first { it.id == "f" }
    assertEquals("32", UnitConverterEngine.convert(ToolCategoryId.TEMPERATURE, c, f, BigDecimal.ZERO).plainValue)
    assertEquals("0", UnitConverterEngine.convert(ToolCategoryId.TEMPERATURE, f, c, BigDecimal("32")).plainValue)

    // 1 GB = 1024 MB and 1024 MB = 1 GB
    val data = ConversionData.findCategory(ToolCategoryId.DATA)
    val gb = data.units.first { it.id == "gb" }
    val mb = data.units.first { it.id == "mb" }
    assertEquals("1024", UnitConverterEngine.convert(ToolCategoryId.DATA, gb, mb, BigDecimal.ONE).plainValue)
    assertEquals("1", UnitConverterEngine.convert(ToolCategoryId.DATA, mb, gb, BigDecimal("1024")).plainValue)

    // Mass, Volume, Speed, Time reverse spot checks
    val mass = ConversionData.findCategory(ToolCategoryId.MASS)
    assertEquals(
      "2",
      UnitConverterEngine.convert(
          ToolCategoryId.MASS,
          mass.units.first { it.id == "g" },
          mass.units.first { it.id == "kg" },
          BigDecimal("2000"),
        )
        .plainValue,
    )
    val vol = ConversionData.findCategory(ToolCategoryId.VOLUME)
    assertEquals(
      "1.5",
      UnitConverterEngine.convert(
          ToolCategoryId.VOLUME,
          vol.units.first { it.id == "ml" },
          vol.units.first { it.id == "litre" },
          BigDecimal("1500"),
        )
        .plainValue,
    )
    val speed = ConversionData.findCategory(ToolCategoryId.SPEED)
    assertEquals(
      "36",
      UnitConverterEngine.convert(
          ToolCategoryId.SPEED,
          speed.units.first { it.id == "ms" },
          speed.units.first { it.id == "kmh" },
          BigDecimal("10"),
        )
        .plainValue,
    )
    val time = ConversionData.findCategory(ToolCategoryId.TIME)
    assertEquals(
      "2",
      UnitConverterEngine.convert(
          ToolCategoryId.TIME,
          time.units.first { it.id == "minute" },
          time.units.first { it.id == "hour" },
          BigDecimal("120"),
        )
        .plainValue,
    )

    // Multi-person tip split: 1000 + 18% = 1180 / 4 = 295 per person
    val vm = ToolsViewModel(FakeToolPreferencesStore(), FakeBhumiNaapDataSource())
    vm.openTool(ToolCategoryId.TIP)
    vm.onTipBillChange("1000")
    vm.onTipPercentChange("18")
    vm.setTipPeople(4)
    assertEquals("180", vm.uiState.value.tipCalculation.tipAmountFormatted)
    assertEquals("1,180", vm.uiState.value.tipCalculation.totalAmountFormatted)
    assertEquals("295", vm.uiState.value.tipCalculation.perPersonFormatted)
  }
}
