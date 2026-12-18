package com.example.data

import android.content.Context
import com.example.calculator.AngleMode
import com.example.calculator.AppLanguage
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode {
  LIGHT,
  DARK,
  SYSTEM,
}

enum class DecimalPlacesOption(val scale: Int?) {
  TWO(2),
  FOUR(4),
  SIX(6),
  AUTO(null),
}

data class AppSettings(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.ENGLISH,
  val decimalPlaces: DecimalPlacesOption = DecimalPlacesOption.AUTO,
  val angleMode: AngleMode = AngleMode.DEG,
  val vibrationEnabled: Boolean = true,
  val soundEnabled: Boolean = false,
  val saveHistoryEnabled: Boolean = true,
)

interface AppSettingsStore {
  fun loadSettings(): AppSettings

  fun saveSettings(settings: AppSettings)

  fun saveFeedback(message: String)

  fun getFeedbackCount(): Int
}

class InMemoryAppSettingsStore(initial: AppSettings = AppSettings()) : AppSettingsStore {
  private var current = initial
  private val feedbacks = mutableListOf<String>()

  override fun loadSettings(): AppSettings = current

  override fun saveSettings(settings: AppSettings) {
    current = settings
  }

  override fun saveFeedback(message: String) {
    feedbacks.add(message)
  }

  override fun getFeedbackCount(): Int = feedbacks.size
}

class SharedPrefsAppSettingsStore(context: Context) : AppSettingsStore {
  private val prefs =
    context.applicationContext.getSharedPreferences("dhuran_app_settings", Context.MODE_PRIVATE)

  override fun loadSettings(): AppSettings {
    val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
    val langName = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.name)
    val decName = prefs.getString(KEY_DECIMAL_PLACES, DecimalPlacesOption.AUTO.name)
    val angleName = prefs.getString(KEY_ANGLE_MODE, AngleMode.DEG.name)

    return AppSettings(
      themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM,
      language = AppLanguage.entries.firstOrNull { it.name == langName } ?: AppLanguage.ENGLISH,
      decimalPlaces =
        DecimalPlacesOption.entries.firstOrNull { it.name == decName } ?: DecimalPlacesOption.AUTO,
      angleMode = AngleMode.entries.firstOrNull { it.name == angleName } ?: AngleMode.DEG,
      vibrationEnabled = prefs.getBoolean(KEY_VIBRATION, true),
      soundEnabled = prefs.getBoolean(KEY_SOUND, false),
      saveHistoryEnabled = prefs.getBoolean(KEY_SAVE_HISTORY, true),
    )
  }

  override fun saveSettings(settings: AppSettings) {
    prefs
      .edit()
      .putString(KEY_THEME_MODE, settings.themeMode.name)
      .putString(KEY_LANGUAGE, settings.language.name)
      .putString(KEY_DECIMAL_PLACES, settings.decimalPlaces.name)
      .putString(KEY_ANGLE_MODE, settings.angleMode.name)
      .putBoolean(KEY_VIBRATION, settings.vibrationEnabled)
      .putBoolean(KEY_SOUND, settings.soundEnabled)
      .putBoolean(KEY_SAVE_HISTORY, settings.saveHistoryEnabled)
      .apply()
  }

  override fun saveFeedback(message: String) {
    val raw = prefs.getString(KEY_FEEDBACKS, "[]") ?: "[]"
    val arr = JSONArray(raw)
    arr.put(
      JSONObject().apply {
        put("message", message.trim())
        put("timestampMillis", System.currentTimeMillis())
      }
    )
    prefs.edit().putString(KEY_FEEDBACKS, arr.toString()).apply()
  }

  override fun getFeedbackCount(): Int {
    val raw = prefs.getString(KEY_FEEDBACKS, "[]") ?: "[]"
    return JSONArray(raw).length()
  }

  companion object {
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DECIMAL_PLACES = "decimal_places"
    private const val KEY_ANGLE_MODE = "angle_mode"
    private const val KEY_VIBRATION = "vibration_enabled"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_SAVE_HISTORY = "save_history_enabled"
    private const val KEY_FEEDBACKS = "offline_feedback_entries"
  }
}
