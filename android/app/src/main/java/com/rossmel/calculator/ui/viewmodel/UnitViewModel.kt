package com.rossmel.calculator.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.rossmel.calculator.engine.UnitCategory
import com.rossmel.calculator.engine.UnitDef
import com.rossmel.calculator.engine.UnitEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UnitUiState(
    val category: UnitCategory = UnitEngine.categories.first(),
    val fromUnit: UnitDef = UnitEngine.categories.first().units.first { it.id == UnitEngine.categories.first().defaultFromId },
    val toUnit: UnitDef = UnitEngine.categories.first().units.first { it.id == UnitEngine.categories.first().defaultToId },
    val fromText: String = "1",
    val toText: String = UnitEngine.formatValue(
        UnitEngine.convert(
            1.0,
            UnitEngine.categories.first(),
            UnitEngine.categories.first().units.first { it.id == UnitEngine.categories.first().defaultFromId },
            UnitEngine.categories.first().units.first { it.id == UnitEngine.categories.first().defaultToId }
        )
    ),
    val editingFirst: Boolean = true
)

class UnitViewModel : ViewModel() {

    private val _state = MutableStateFlow(UnitUiState())
    val state: StateFlow<UnitUiState> = _state.asStateFlow()

    fun selectCategory(cat: UnitCategory) {
        val from = cat.units.firstOrNull { it.id == cat.defaultFromId } ?: cat.units.first()
        val to = cat.units.firstOrNull { it.id == cat.defaultToId } ?: cat.units.last()
        val converted = UnitEngine.formatValue(UnitEngine.convert(1.0, cat, from, to))
        _state.value = UnitUiState(
            category = cat,
            fromUnit = from,
            toUnit = to,
            fromText = "1",
            toText = converted,
            editingFirst = true
        )
    }

    fun selectFromUnit(unit: UnitDef) {
        _state.value = _state.value.copy(fromUnit = unit)
        recompute()
    }

    fun selectToUnit(unit: UnitDef) {
        _state.value = _state.value.copy(toUnit = unit)
        recompute()
    }

    fun setEditingFirst(first: Boolean) {
        _state.value = _state.value.copy(editingFirst = first)
    }

    fun swapUnits() {
        val st = _state.value
        _state.value = st.copy(
            fromUnit = st.toUnit,
            toUnit = st.fromUnit,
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
            "DEL" -> {
                val d = active.dropLast(1)
                if (d.isEmpty() || d == "-") "0" else d
            }
            "+/-" -> {
                if (active == "0") "0"
                else if (active.startsWith("-")) active.drop(1) else "-$active"
            }
            "." -> {
                if ('.' in active) active else "$active."
            }
            else -> {
                if (active == "0") key else if (active == "-0") "-$key" else active + key
            }
        }
        _state.value = if (st.editingFirst) st.copy(fromText = updated) else st.copy(toText = updated)
        recompute()
    }

    private fun recompute() {
        val st = _state.value
        if (st.editingFirst) {
            val v = st.fromText.toDoubleOrNull() ?: 0.0
            val res = UnitEngine.convert(v, st.category, st.fromUnit, st.toUnit)
            _state.value = st.copy(toText = UnitEngine.formatValue(res))
        } else {
            val v = st.toText.toDoubleOrNull() ?: 0.0
            val res = UnitEngine.convert(v, st.category, st.toUnit, st.fromUnit)
            _state.value = st.copy(fromText = UnitEngine.formatValue(res))
        }
    }

    fun shareText(): String {
        val st = _state.value
        return "${st.fromText} ${st.fromUnit.symbol} = ${st.toText} ${st.toUnit.symbol}"
    }

    fun copyValue(): String {
        val st = _state.value
        return if (st.editingFirst) st.toText else st.fromText
    }
}
