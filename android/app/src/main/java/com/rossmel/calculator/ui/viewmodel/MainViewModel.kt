package com.rossmel.calculator.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rossmel.calculator.data.AppUpdater
import com.rossmel.calculator.data.BmiProfile
import com.rossmel.calculator.data.CurrencyRepository
import com.rossmel.calculator.data.InstallProgress
import com.rossmel.calculator.data.PreferencesRepository
import com.rossmel.calculator.data.ReleaseInfo
import com.rossmel.calculator.data.UpdateCheckResult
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

data class UpdateUiState(
    val checking: Boolean = false,
    val available: ReleaseInfo? = null,
    val upToDate: Boolean = false,
    val errorMessage: String? = null,
    val downloadingPercent: Int? = null,
    val needsInstallPermission: Boolean = false,
    val showBanner: Boolean = false
)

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

    val bmiProfile: StateFlow<BmiProfile> = prefs.bmiProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BmiProfile()
    )

    private val _currentMode = MutableStateFlow(CalculatorMode.BASIC)
    val currentMode: StateFlow<CalculatorMode> = _currentMode.asStateFlow()

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = prefs.settingsFlow.first()
            _currentMode.value = saved.lastMode
        }
        checkForUpdates(force = false)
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

    fun saveBmiProfile(profile: BmiProfile) {
        viewModelScope.launch { prefs.saveBmiProfile(profile) }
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

    fun dismissUpdateBanner() {
        _updateState.value = _updateState.value.copy(showBanner = false)
    }

    fun checkForUpdates(force: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (!force) {
                val last = prefs.getLastUpdateCheck()
                if (now - last < AppUpdater.AUTO_CHECK_INTERVAL_MS) return@launch
            }
            _updateState.value = _updateState.value.copy(
                checking = true,
                upToDate = false,
                errorMessage = null,
                needsInstallPermission = false
            )
            val result = AppUpdater.checkForUpdate(getApplication())
            prefs.setLastUpdateCheck(System.currentTimeMillis())
            _updateState.value = when (result) {
                is UpdateCheckResult.Available -> UpdateUiState(
                    checking = false,
                    available = result.release,
                    showBanner = true
                )
                UpdateCheckResult.UpToDate -> UpdateUiState(
                    checking = false,
                    upToDate = force
                )
                is UpdateCheckResult.Error -> UpdateUiState(
                    checking = false,
                    errorMessage = if (force) result.message else null
                )
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val release = _updateState.value.available ?: return
        viewModelScope.launch {
            _updateState.value = _updateState.value.copy(
                downloadingPercent = 0,
                errorMessage = null,
                needsInstallPermission = false
            )
            AppUpdater.downloadAndInstall(getApplication(), release) { progress ->
                _updateState.value = when (progress) {
                    InstallProgress.NeedsPermission -> _updateState.value.copy(
                        downloadingPercent = null,
                        needsInstallPermission = true
                    )
                    is InstallProgress.Downloading -> _updateState.value.copy(
                        downloadingPercent = progress.percent
                    )
                    InstallProgress.ReadyToInstall -> _updateState.value.copy(
                        downloadingPercent = null
                    )
                    is InstallProgress.Error -> _updateState.value.copy(
                        downloadingPercent = null,
                        errorMessage = progress.message
                    )
                }
            }
        }
    }
}
