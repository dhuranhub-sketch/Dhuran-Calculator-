package com.example.data

import android.content.Context
import com.example.tools.ToolCategoryId

interface ToolPreferencesStore {
  fun loadRecentToolIds(): List<ToolCategoryId>

  fun saveRecentToolIds(ids: List<ToolCategoryId>)

  fun loadFavoriteToolIds(): Set<ToolCategoryId>

  fun saveFavoriteToolIds(ids: Set<ToolCategoryId>)

  fun loadDefaultBhumiStateId(): String? = null

  fun loadDefaultBhumiDistrictId(): String? = null

  fun saveDefaultBhumiRegion(stateId: String, districtId: String?) {}
}

class SharedPrefsToolPreferencesStore(context: Context) : ToolPreferencesStore {
  private val prefs =
    context.applicationContext.getSharedPreferences("dhuran_tools_prefs", Context.MODE_PRIVATE)

  override fun loadRecentToolIds(): List<ToolCategoryId> {
    if (!prefs.contains(KEY_RECENT)) {
      return defaultRecentTools
    }
    val raw = prefs.getString(KEY_RECENT, "") ?: ""
    if (raw.isBlank()) return emptyList()
    return raw.split(',').mapNotNull { name ->
      ToolCategoryId.entries.firstOrNull { it.name == name }
    }
  }

  override fun saveRecentToolIds(ids: List<ToolCategoryId>) {
    prefs.edit().putString(KEY_RECENT, ids.joinToString(",") { it.name }).apply()
  }

  override fun loadFavoriteToolIds(): Set<ToolCategoryId> {
    val raw = prefs.getString(KEY_FAVORITES, "") ?: ""
    if (raw.isBlank()) return emptySet()
    return raw.split(',').mapNotNull { name ->
      ToolCategoryId.entries.firstOrNull { it.name == name }
    }.toSet()
  }

  override fun saveFavoriteToolIds(ids: Set<ToolCategoryId>) {
    prefs.edit().putString(KEY_FAVORITES, ids.joinToString(",") { it.name }).apply()
  }

  override fun loadDefaultBhumiStateId(): String? =
    prefs.getString(KEY_BHUMI_DEFAULT_STATE, null)?.takeIf { it.isNotBlank() }

  override fun loadDefaultBhumiDistrictId(): String? =
    prefs.getString(KEY_BHUMI_DEFAULT_DISTRICT, null)?.takeIf { it.isNotBlank() }

  override fun saveDefaultBhumiRegion(stateId: String, districtId: String?) {
    prefs
      .edit()
      .putString(KEY_BHUMI_DEFAULT_STATE, stateId)
      .putString(KEY_BHUMI_DEFAULT_DISTRICT, districtId ?: "")
      .apply()
  }

  companion object {
    private const val KEY_RECENT = "recent_tool_ids"
    private const val KEY_FAVORITES = "favorite_tool_ids"
    private const val KEY_BHUMI_DEFAULT_STATE = "bhumi_default_state"
    private const val KEY_BHUMI_DEFAULT_DISTRICT = "bhumi_default_district"

    val defaultRecentTools =
      listOf(
        ToolCategoryId.LENGTH,
        ToolCategoryId.AREA,
        ToolCategoryId.TEMPERATURE,
        ToolCategoryId.TIP,
      )
  }
}
