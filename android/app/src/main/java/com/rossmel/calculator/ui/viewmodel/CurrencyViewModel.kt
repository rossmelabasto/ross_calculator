package com.rossmel.calculator.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rossmel.calculator.data.CurrencyRepository
import com.rossmel.calculator.engine.UnitEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CurrencyUiState(
    val rates: Map<String, Double> = CurrencyRepository.fallbackRates,
    val fromCode: String = "USD",
    val toCode: String = "BOB",
    val fromText: String = "1",
    val toText: String = "12.08",
    val editingFirst: Boolean = true,
    val updatedLabel: String = "Offline",
    val isLiveOrCached: Boolean = false,
    val isRefreshing: Boolean = false
)

class CurrencyViewModel : ViewModel() {

    private val _state = MutableStateFlow(CurrencyUiState())
    val state: StateFlow<CurrencyUiState> = _state.asStateFlow()

    private var repo: CurrencyRepository? = null
    private var initialized = false

    fun attach(repository: CurrencyRepository) {
        repo = repository
        if (!initialized) {
            initialized = true
            refresh(force = false)
        }
    }

    fun refresh(force: Boolean) {
        val r = repo ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isRefreshing = true)
            val snap = r.loadRates(forceRefresh = force)
            _state.value = _state.value.copy(
                rates = snap.ratesFromUsd,
                updatedLabel = snap.updatedLabel,
                isLiveOrCached = snap.isLiveOrCached,
                isRefreshing = false
            )
            recompute()
        }
    }

    fun selectFrom(code: String) {
        _state.value = _state.value.copy(fromCode = code)
        recompute()
    }

    fun selectTo(code: String) {
        _state.value = _state.value.copy(toCode = code)
        recompute()
    }

    fun setEditingFirst(first: Boolean) {
        _state.value = _state.value.copy(editingFirst = first)
    }

    fun swap() {
        val st = _state.value
        _state.value = st.copy(
            fromCode = st.toCode,
            toCode = st.fromCode,
            fromText = st.toText,
            toText = st.fromText
        )
        recompute()
    }

    fun onKeypadAction(key: String) {
        val st = _state.value
        val active = if (st.editingFirst) st.fromText else st.toText
        val updated = when (key) {
            "C" -> "0"
            "DEL" -> active.dropLast(1).ifEmpty { "0" }
            "." -> if ('.' in active) active else "$active."
            else -> if (active == "0") key else active + key
        }
        _state.value = if (st.editingFirst) st.copy(fromText = updated) else st.copy(toText = updated)
        recompute()
    }

    private fun recompute() {
        val st = _state.value
        val rFrom = st.rates[st.fromCode] ?: 1.0
        val rTo = st.rates[st.toCode] ?: 1.0
        if (st.editingFirst) {
            val v = st.fromText.toDoubleOrNull() ?: 0.0
            val out = (v / rFrom) * rTo
            _state.value = st.copy(toText = formatMoney(out))
        } else {
            val v = st.toText.toDoubleOrNull() ?: 0.0
            val out = (v / rTo) * rFrom
            _state.value = st.copy(fromText = formatMoney(out))
        }
    }

    fun unitRateLabel(): String {
        val st = _state.value
        val rFrom = st.rates[st.fromCode] ?: 1.0
        val rTo = st.rates[st.toCode] ?: 1.0
        val rate = rTo / rFrom
        return "1 ${st.fromCode} = ${UnitEngine.formatValue(rate)} ${st.toCode}"
    }

    private fun formatMoney(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "0"
        return if (v >= 1.0 || v == 0.0) {
            String.format(java.util.Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
                .ifEmpty { "0" }
        } else {
            UnitEngine.formatValue(v)
        }
    }

    fun shareText(): String = "${_state.value.fromText} ${_state.value.fromCode} = ${_state.value.toText} ${_state.value.toCode}"
    fun copyValue(): String = if (_state.value.editingFirst) _state.value.toText else _state.value.fromText
}
