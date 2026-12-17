package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.calc.AngleUnit
import com.example.calc.NumberFormatMode
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scicalc_prefs")

data class CalculationHistoryItem(
  val id: Long,
  val expression: String,
  val result: String,
  val angleUnit: AngleUnit,
  val timestampMs: Long,
)

data class UserPreferencesState(
  val isLoaded: Boolean = false,
  val hasCompletedWelcome: Boolean = false,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val numberFormat: NumberFormatMode = NumberFormatMode.NORMAL,
  val hapticEnabled: Boolean = true,
  val livePreviewEnabled: Boolean = true,
  val themeMode: AppThemeMode = AppThemeMode.COSMIC_NEON,
  val memoryValue: Double = 0.0,
  val hasMemory: Boolean = false,
  val lastAnswer: Double = 0.0,
  val history: List<CalculationHistoryItem> = emptyList(),
)

class AppPreferencesRepository(private val context: Context) {

  private object Keys {
    val HAS_COMPLETED_WELCOME = booleanPreferencesKey("has_completed_welcome")
    val ANGLE_UNIT = stringPreferencesKey("angle_unit")
    val NUMBER_FORMAT = stringPreferencesKey("number_format")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val LIVE_PREVIEW = booleanPreferencesKey("live_preview")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val MEMORY_VALUE = doublePreferencesKey("memory_value")
    val HAS_MEMORY = booleanPreferencesKey("has_memory")
    val LAST_ANSWER = doublePreferencesKey("last_answer")
    val HISTORY_JSON = stringPreferencesKey("history_json")
  }

  val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
    UserPreferencesState(
      isLoaded = true,
      hasCompletedWelcome = prefs[Keys.HAS_COMPLETED_WELCOME] ?: false,
      angleUnit = prefs[Keys.ANGLE_UNIT]?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() }
        ?: AngleUnit.DEG,
      numberFormat = prefs[Keys.NUMBER_FORMAT]?.let {
        runCatching { NumberFormatMode.valueOf(it) }.getOrNull()
      } ?: NumberFormatMode.NORMAL,
      hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
      livePreviewEnabled = prefs[Keys.LIVE_PREVIEW] ?: true,
      themeMode = prefs[Keys.THEME_MODE]?.let {
        runCatching { AppThemeMode.valueOf(it) }.getOrNull()
      } ?: AppThemeMode.COSMIC_NEON,
      memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0,
      hasMemory = prefs[Keys.HAS_MEMORY] ?: false,
      lastAnswer = prefs[Keys.LAST_ANSWER] ?: 0.0,
      history = decodeHistory(prefs[Keys.HISTORY_JSON]),
    )
  }

  suspend fun setWelcomeCompleted(completed: Boolean) {
    context.dataStore.edit { it[Keys.HAS_COMPLETED_WELCOME] = completed }
  }

  suspend fun setAngleUnit(unit: AngleUnit) {
    context.dataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
  }

  suspend fun setNumberFormat(mode: NumberFormatMode) {
    context.dataStore.edit { it[Keys.NUMBER_FORMAT] = mode.name }
  }

  suspend fun setHapticEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTIC_ENABLED] = enabled }
  }

  suspend fun setLivePreviewEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.LIVE_PREVIEW] = enabled }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun updateMemory(value: Double, hasMemory: Boolean) {
    context.dataStore.edit {
      it[Keys.MEMORY_VALUE] = value
      it[Keys.HAS_MEMORY] = hasMemory
    }
  }

  suspend fun saveCalculation(item: CalculationHistoryItem, answerValue: Double) {
    context.dataStore.edit { prefs ->
      prefs[Keys.LAST_ANSWER] = answerValue
      val current = decodeHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
      current.add(0, item)
      val trimmed = current.take(50)
      prefs[Keys.HISTORY_JSON] = encodeHistory(trimmed)
    }
  }

  suspend fun clearHistory() {
    context.dataStore.edit { it[Keys.HISTORY_JSON] = "[]" }
  }

  private fun encodeHistory(items: List<CalculationHistoryItem>): String {
    val array = JSONArray()
    items.forEach { item ->
      val obj = JSONObject()
      obj.put("id", item.id)
      obj.put("expression", item.expression)
      obj.put("result", item.result)
      obj.put("angleUnit", item.angleUnit.name)
      obj.put("timestampMs", item.timestampMs)
      array.put(obj)
    }
    return array.toString()
  }

  private fun decodeHistory(json: String?): List<CalculationHistoryItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(json)
      List(array.length()) { idx ->
        val obj = array.getJSONObject(idx)
        CalculationHistoryItem(
          id = obj.getLong("id"),
          expression = obj.getString("expression"),
          result = obj.getString("result"),
          angleUnit = runCatching { AngleUnit.valueOf(obj.getString("angleUnit")) }
            .getOrDefault(AngleUnit.DEG),
          timestampMs = obj.getLong("timestampMs"),
        )
      }
    }.getOrDefault(emptyList())
  }
}
