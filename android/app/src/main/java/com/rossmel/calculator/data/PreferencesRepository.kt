package com.rossmel.calculator.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rossmel.calculator.model.AppLanguage
import com.rossmel.calculator.model.AppSettings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.model.HistoryItem
import com.rossmel.calculator.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ross_calculator_prefs")

data class CachedCurrencyData(
    val ratesJson: String?,
    val updatedLabel: String?,
    val fetchedAtMillis: Long
)

data class BmiProfile(
    val height: String = "175",
    val weight: String = "70",
    val age: String = "23",
    val isMale: Boolean = true,
    val isMetric: Boolean = true
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val PINNED_SLOT_2 = stringPreferencesKey("pinned_slot_2")
        val PINNED_SLOT_3 = stringPreferencesKey("pinned_slot_3")
        val LAST_MODE = stringPreferencesKey("last_mode")
        val HISTORY_JSON = stringPreferencesKey("history_json")
        val CURRENCY_RATES_JSON = stringPreferencesKey("currency_rates_json")
        val CURRENCY_UPDATED_LABEL = stringPreferencesKey("currency_updated_label")
        val CURRENCY_FETCHED_AT = longPreferencesKey("currency_fetched_at")
        val BMI_HEIGHT = stringPreferencesKey("bmi_height")
        val BMI_WEIGHT = stringPreferencesKey("bmi_weight")
        val BMI_AGE = stringPreferencesKey("bmi_age")
        val BMI_IS_MALE = booleanPreferencesKey("bmi_is_male")
        val BMI_IS_METRIC = booleanPreferencesKey("bmi_is_metric")
        val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromId(prefs[Keys.THEME]),
            language = AppLanguage.fromId(prefs[Keys.LANGUAGE]),
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            pinnedSlot2 = CalculatorMode.fromId(prefs[Keys.PINNED_SLOT_2] ?: CalculatorMode.SCIENTIFIC.id),
            pinnedSlot3 = CalculatorMode.fromId(prefs[Keys.PINNED_SLOT_3] ?: CalculatorMode.UNITS.id),
            lastMode = CalculatorMode.fromId(prefs[Keys.LAST_MODE])
        )
    }

    val historyFlow: Flow<List<HistoryItem>> = context.dataStore.data.map { prefs ->
        parseHistory(prefs[Keys.HISTORY_JSON])
    }

    val bmiProfileFlow: Flow<BmiProfile> = context.dataStore.data.map { prefs ->
        BmiProfile(
            height = prefs[Keys.BMI_HEIGHT] ?: "175",
            weight = prefs[Keys.BMI_WEIGHT] ?: "70",
            age = prefs[Keys.BMI_AGE] ?: "23",
            isMale = prefs[Keys.BMI_IS_MALE] ?: true,
            isMetric = prefs[Keys.BMI_IS_METRIC] ?: true
        )
    }

    suspend fun saveBmiProfile(profile: BmiProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.BMI_HEIGHT] = profile.height
            prefs[Keys.BMI_WEIGHT] = profile.weight
            prefs[Keys.BMI_AGE] = profile.age
            prefs[Keys.BMI_IS_MALE] = profile.isMale
            prefs[Keys.BMI_IS_METRIC] = profile.isMetric
        }
    }

    suspend fun getLastUpdateCheck(): Long {
        return context.dataStore.data.first()[Keys.LAST_UPDATE_CHECK] ?: 0L
    }

    suspend fun setLastUpdateCheck(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_UPDATE_CHECK] = millis }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.id }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.id }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setLastMode(mode: CalculatorMode) {
        context.dataStore.edit { it[Keys.LAST_MODE] = mode.id }
    }

    suspend fun pinModeToSlot(slotIndex: Int, mode: CalculatorMode) {
        if (mode == CalculatorMode.BASIC) return
        context.dataStore.edit { prefs ->
            val currentS2 = CalculatorMode.fromId(prefs[Keys.PINNED_SLOT_2] ?: CalculatorMode.SCIENTIFIC.id)
            val currentS3 = CalculatorMode.fromId(prefs[Keys.PINNED_SLOT_3] ?: CalculatorMode.UNITS.id)
            if (slotIndex == 2) {
                if (currentS3 == mode) {
                    // Swap slots so there are never duplicates
                    prefs[Keys.PINNED_SLOT_3] = currentS2.id
                }
                prefs[Keys.PINNED_SLOT_2] = mode.id
            } else {
                if (currentS2 == mode) {
                    prefs[Keys.PINNED_SLOT_2] = currentS3.id
                }
                prefs[Keys.PINNED_SLOT_3] = mode.id
            }
        }
    }

    suspend fun appendHistory(item: HistoryItem) {
        context.dataStore.edit { prefs ->
            val list = parseHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
            list.add(0, item)
            val trimmed = list.take(200)
            prefs[Keys.HISTORY_JSON] = serializeHistory(trimmed)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it[Keys.HISTORY_JSON] = "[]" }
    }

    suspend fun getCachedCurrency(): CachedCurrencyData {
        val prefs = context.dataStore.data.first()
        return CachedCurrencyData(
            ratesJson = prefs[Keys.CURRENCY_RATES_JSON],
            updatedLabel = prefs[Keys.CURRENCY_UPDATED_LABEL],
            fetchedAtMillis = prefs[Keys.CURRENCY_FETCHED_AT] ?: 0L
        )
    }

    suspend fun saveCachedCurrency(ratesJson: String, updatedLabel: String, fetchedAtMillis: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CURRENCY_RATES_JSON] = ratesJson
            prefs[Keys.CURRENCY_UPDATED_LABEL] = updatedLabel
            prefs[Keys.CURRENCY_FETCHED_AT] = fetchedAtMillis
        }
    }

    private fun parseHistory(raw: String?): List<HistoryItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        HistoryItem(
                            id = obj.optLong("id", i.toLong()),
                            expression = obj.optString("expression", ""),
                            result = obj.optString("result", ""),
                            modeId = obj.optString("modeId", CalculatorMode.BASIC.id),
                            timestamp = obj.optLong("timestamp", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun serializeHistory(items: List<HistoryItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("expression", item.expression)
                    put("result", item.result)
                    put("modeId", item.modeId)
                    put("timestamp", item.timestamp)
                }
            )
        }
        return arr.toString()
    }
}
