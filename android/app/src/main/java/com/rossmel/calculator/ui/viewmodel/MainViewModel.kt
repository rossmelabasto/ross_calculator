package com.rossmel.calculator.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rossmel.calculator.data.CurrencyRepository
import com.rossmel.calculator.data.PreferencesRepository
import com.rossmel.calculator.model.AppLanguage
import com.rossmel.calculator.model.AppSettings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.model.HistoryItem
import com.rossmel.calculator.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val prefs = PreferencesRepository(application)
    val currencyRepo = CurrencyRepository(prefs)

    val settings: StateFlow<AppSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    val history: StateFlow<List<HistoryItem>> = prefs.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentMode = MutableStateFlow(CalculatorMode.BASIC)
    val currentMode: StateFlow<CalculatorMode> = _currentMode.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefs.settingsFlow.first()
            _currentMode.value = saved.lastMode
        }
    }

    fun selectMode(mode: CalculatorMode) {
        _currentMode.value = mode
        viewModelScope.launch { prefs.setLastMode(mode) }
    }

    fun pinModeToSlot(slotIndex: Int, mode: CalculatorMode) {
        viewModelScope.launch { prefs.pinModeToSlot(slotIndex, mode) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(language) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    }

    fun addHistory(expression: String, result: String, mode: CalculatorMode) {
        if (expression.isBlank() || result.isBlank() || result == "Error") return
        viewModelScope.launch {
            prefs.appendHistory(
                HistoryItem(
                    id = System.currentTimeMillis(),
                    expression = expression,
                    result = result,
                    modeId = mode.id,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch { prefs.clearHistory() }
    }
}
