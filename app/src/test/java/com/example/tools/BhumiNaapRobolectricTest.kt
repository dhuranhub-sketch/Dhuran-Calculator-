package com.example.tools

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.SharedPrefsToolPreferencesStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BhumiNaapRobolectricTest {

  @Test
  fun loadsOfflineJsonWithAllSixStatesAndSixteenUnits() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = AssetBhumiNaapRepository(context)
    val dataset = repo.loadDataset()

    val expectedStates =
      listOf("bihar", "uttar_pradesh", "rajasthan", "madhya_pradesh", "punjab", "haryana")
    assertEquals(expectedStates, dataset.states.map { it.id })

    val expectedUnits =
      setOf(
        "bigha",
        "biswa",
        "biswansi",
        "katha",
        "dhur",
        "kanal",
        "marla",
        "killa",
        "vigha",
        "guntha",
        "cent",
        "decimal",
        "acre",
        "hectare",
        "sq_ft",
        "sq_m",
      )
    assertEquals(expectedUnits, dataset.units.map { it.id }.toSet())

    dataset.states.forEach { state ->
      assertTrue("Missing source on state ${state.id}", state.source.isNotBlank())
      assertTrue("Missing districts on state ${state.id}", state.districts.isNotEmpty())
      expectedUnits.forEach { unitId ->
        assertTrue(
          "State ${state.id} missing factor for $unitId",
          state.factorsSqFt.containsKey(unitId),
        )
      }
      state.districts.forEach { dist ->
        assertTrue("Missing source on district ${dist.id}", dist.source.isNotBlank())
      }
    }
  }

  @Test
  fun convertsByStateAndOptionalDistrictAndSavesOfflineReport() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefsStore = SharedPrefsToolPreferencesStore(context)
    val repo = AssetBhumiNaapRepository(context)
    val vm = ToolsViewModel(prefsStore, repo)

    vm.openTool(ToolCategoryId.BHUMI_NAAP)
    // Default Bihar: 1 Katha = 1,361.25 sq ft
    assertEquals("Bihar", vm.uiState.value.bhumiNaap.basedOnEn)
    assertEquals("1361.25", vm.uiState.value.bhumiNaap.toInput)

    // Switch to Muzaffarpur district in Bihar: 1 Katha = 1,901.25 sq ft
    vm.selectBhumiDistrict("muzaffarpur")
    assertEquals("Muzaffarpur, Bihar", vm.uiState.value.bhumiNaap.basedOnEn)
    assertEquals("1901.25", vm.uiState.value.bhumiNaap.toInput)

    // Switch to Uttar Pradesh -> Agra district (Kachcha Bigha = 9,075 sq ft)
    vm.selectBhumiState("uttar_pradesh")
    vm.selectBhumiToUnit("sq_ft")
    assertEquals("27225", vm.uiState.value.bhumiNaap.toInput)
    vm.selectBhumiDistrict("agra")
    assertEquals("Agra, Uttar Pradesh", vm.uiState.value.bhumiNaap.basedOnEn)
    assertEquals("9075", vm.uiState.value.bhumiNaap.toInput)

    // Save offline wrong-value report
    val summary = vm.submitBhumiWrongValueReport("Local tehsil uses 9000 sq ft")
    assertTrue(summary.contains("Agra, Uttar Pradesh"))
    assertEquals(1, vm.uiState.value.bhumiNaap.offlineReportCount)
  }

  @Test
  fun parsesEditableJsonSafelyEvenWhenSourceFieldIsMissing() {
    val jsonMissingSource =
      """
      {
        "units": [
          { "id": "bigha", "symbol": "Bigha", "nameEn": "Bigha", "nameHi": "बीघा" },
          { "id": "sq_ft", "symbol": "sq ft", "nameEn": "Square Foot", "nameHi": "वर्ग फ़ुट" }
        ],
        "states": [
          {
            "id": "custom_state",
            "nameEn": "Custom State",
            "nameHi": "कस्टम राज्य",
            "defaultFrom": "bigha",
            "defaultTo": "sq_ft",
            "factorsSqFt": { "bigha": 27225.0, "sq_ft": 1.0 },
            "districts": [
              {
                "id": "custom_dist",
                "nameEn": "Custom Dist",
                "nameHi": "कस्टम ज़िला",
                "factorsSqFt": { "bigha": 13612.5 }
              }
            ]
          }
        ]
      }
      """
        .trimIndent()

    val dataset = BhumiNaapJsonParser.parse(jsonMissingSource)
    val state = dataset.states.single()
    val dist = state.districts.single()
    assertEquals("", state.source)
    assertEquals("", dist.source)

    val out =
      BhumiNaapEngine.convert(
        state = state,
        district = dist,
        fromUnit = dataset.units[0],
        toUnit = dataset.units[1],
        value = java.math.BigDecimal.ONE,
      )
    assertEquals("13612.5", out.plainValue)
    assertEquals("", out.activeSource)
  }
}
