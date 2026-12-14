package com.rossmel.calculator.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.rossmel.calculator.engine.BitOp
import com.rossmel.calculator.engine.ProgrammerEngine
import com.rossmel.calculator.engine.Radix
import com.rossmel.calculator.engine.WordSize
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProgrammerUiState(
    val value: Long = 0L,
    val radix: Radix = Radix.DEC,
    val wordSize: WordSize = WordSize.QWORD,
    val accumulator: Long? = null,
    val pendingOp: BitOp? = null,
    val resetOnNextDigit: Boolean = false,
    val error: Boolean = false
) {
    val hexText: String get() = ProgrammerEngine.format(value, Radix.HEX, wordSize)
    val decText: String get() = ProgrammerEngine.format(value, Radix.DEC, wordSize)
    val octText: String get() = ProgrammerEngine.format(value, Radix.OCT, wordSize)
    val binText: String get() = ProgrammerEngine.format(value, Radix.BIN, wordSize)
    val activeText: String get() = ProgrammerEngine.format(value, radix, wordSize)
}

class ProgrammerViewModel : ViewModel() {

    private val _state = MutableStateFlow(ProgrammerUiState())
    val state: StateFlow<ProgrammerUiState> = _state.asStateFlow()

    fun setRadix(radix: Radix) {
        _state.value = _state.value.copy(radix = radix)
    }

    fun cycleWordSize() {
        val all = WordSize.entries
        val next = all[(all.indexOf(_state.value.wordSize) + 1) % all.size]
        _state.value = _state.value.copy(
            wordSize = next,
            value = next.mask(_state.value.value)
        )
    }

    fun appendDigit(digitChar: String) {
        val st = _state.value
        val dVal = digitChar.toIntOrNull(st.radix.base) ?: return
        val baseVal = if (st.resetOnNextDigit) 0L else st.value
        val unsignedCurrent = if (st.radix == Radix.DEC) baseVal else st.wordSize.unsignedMask(baseVal)
        val candidate = if (st.radix == Radix.DEC && baseVal < 0) {
            baseVal * 10L - dVal
        } else {
            unsignedCurrent * st.radix.base + dVal
        }
        val masked = st.wordSize.mask(candidate)
        _state.value = st.copy(value = masked, resetOnNextDigit = false, error = false)
    }

    fun backspace() {
        val st = _state.value
        if (st.resetOnNextDigit) {
            _state.value = st.copy(value = 0L, resetOnNextDigit = false)
            return
        }
        val next = if (st.radix == Radix.DEC) {
            st.value / 10L
        } else {
            java.lang.Long.divideUnsigned(st.wordSize.unsignedMask(st.value), st.radix.base.toLong())
        }
        _state.value = st.copy(value = st.wordSize.mask(next), error = false)
    }

    fun clear() {
        _state.value = _state.value.copy(
            value = 0L,
            accumulator = null,
            pendingOp = null,
            resetOnNextDigit = false,
            error = false
        )
    }

    fun applyNot() {
        val st = _state.value
        _state.value = st.copy(value = ProgrammerEngine.applyNot(st.value, st.wordSize), error = false)
    }

    fun negate() {
        val st = _state.value
        _state.value = st.copy(value = ProgrammerEngine.negate(st.value, st.wordSize), error = false)
    }

    fun selectOp(op: BitOp) {
        val st = _state.value
        if (st.accumulator != null && st.pendingOp != null && !st.resetOnNextDigit) {
            val res = ProgrammerEngine.applyBinary(st.accumulator, st.value, st.pendingOp, st.wordSize)
            if (res == null) {
                _state.value = st.copy(error = true, accumulator = null, pendingOp = null)
                return
            }
            _state.value = st.copy(
                value = res,
                accumulator = res,
                pendingOp = op,
                resetOnNextDigit = true,
                error = false
            )
        } else {
            _state.value = st.copy(
                accumulator = st.value,
                pendingOp = op,
                resetOnNextDigit = true,
                error = false
            )
        }
    }

    fun evaluateEquals(): Pair<String, String>? {
        val st = _state.value
        val acc = st.accumulator ?: return null
        val op = st.pendingOp ?: return null
        val res = ProgrammerEngine.applyBinary(acc, st.value, op, st.wordSize)
        if (res == null) {
            _state.value = st.copy(error = true, accumulator = null, pendingOp = null)
            return null
        }
        val expr = "${ProgrammerEngine.format(acc, st.radix, st.wordSize)} ${op.symbol} ${st.activeText} (${st.radix.label})"
        val resText = ProgrammerEngine.format(res, st.radix, st.wordSize)
        _state.value = st.copy(
            value = res,
            accumulator = null,
            pendingOp = null,
            resetOnNextDigit = true,
            error = false
        )
        return expr to resText
    }

    fun shareText(): String {
        val st = _state.value
        return "DEC: ${st.decText}\nHEX: ${st.hexText}\nOCT: ${st.octText}\nBIN: ${st.binText}"
    }
}
