package com.rossmel.calculator.ui.viewmodel

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import com.rossmel.calculator.engine.MathEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.math.BigDecimal

data class CalcUiState(
    val input: TextFieldValue = TextFieldValue(""),
    val liveResult: String = "",
    val isError: Boolean = false,
    val isRadian: Boolean = true,
    val isSecond: Boolean = false,
    val memory: BigDecimal? = null,
    val lastAnswer: BigDecimal? = null,
    val justEvaluated: Boolean = false
)

class CalculatorViewModel : ViewModel() {

    private val _state = MutableStateFlow(CalcUiState())
    val state: StateFlow<CalcUiState> = _state.asStateFlow()

    private val functionTokens = listOf(
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
        "asinh(", "acosh(", "atanh(",
        "sinh(", "cosh(", "tanh(",
        "sin(", "cos(", "tan(",
        "log2(", "log(", "ln(",
        "abs(", "fact(", "√(", "∛(", "1/(", "ANS"
    )

    private val binaryOps = setOf('+', '−', '×', '÷', '^', '*', '/', '-')

    fun onCursorChanged(newValue: TextFieldValue) {
        // Only allow selection/cursor movement (typing comes from our custom keypad)
        if (newValue.text == _state.value.input.text) {
            _state.value = _state.value.copy(input = newValue)
        }
    }

    fun toggleRadian() {
        val next = !_state.value.isRadian
        _state.value = _state.value.copy(isRadian = next)
        recomputeLive()
    }

    fun toggleSecond() {
        _state.value = _state.value.copy(isSecond = !_state.value.isSecond)
    }

    fun loadFromHistory(expression: String, result: String, loadResultOnly: Boolean = false) {
        val text = if (loadResultOnly) result else expression
        _state.value = _state.value.copy(
            input = TextFieldValue(text, TextRange(text.length)),
            isError = false,
            justEvaluated = false
        )
        recomputeLive()
    }

    fun clear() {
        _state.value = _state.value.copy(
            input = TextFieldValue(""),
            liveResult = "",
            isError = false,
            justEvaluated = false
        )
    }

    fun memoryClear() {
        _state.value = _state.value.copy(memory = null)
    }

    fun memoryRecall() {
        val mem = _state.value.memory ?: return
        insertText(MathEngine.formatBigDecimal(mem))
    }

    fun memoryAdd(subtract: Boolean = false) {
        val currentVal = resolveCurrentValue() ?: return
        val base = _state.value.memory ?: BigDecimal.ZERO
        val updated = if (subtract) base.subtract(currentVal) else base.add(currentVal)
        _state.value = _state.value.copy(memory = updated)
    }

    fun insertToken(token: String) {
        val st = _state.value
        val isOperator = token.length == 1 && token[0] in binaryOps
        if (st.justEvaluated) {
            if (isOperator || token == "%" || token == "!" || token == "^2" || token == "^3" || token == "^") {
                val base = st.input.text
                val next = base + token
                _state.value = st.copy(
                    input = TextFieldValue(next, TextRange(next.length)),
                    justEvaluated = false,
                    isError = false
                )
                recomputeLive()
                return
            } else {
                // Start fresh expression when typing a digit/function right after '='
                _state.value = st.copy(
                    input = TextFieldValue(token, TextRange(token.length)),
                    justEvaluated = false,
                    isError = false
                )
                recomputeLive()
                return
            }
        }
        insertText(token)
    }

    fun insertSmartParenthesis() {
        val st = _state.value
        val text = st.input.text
        val cursor = st.input.selection.start.coerceIn(0, text.length)
        val before = text.substring(0, cursor)
        val openCount = before.count { it == '(' }
        val closeCount = before.count { it == ')' }
        val lastChar = before.lastOrNull()
        val shouldClose = openCount > closeCount &&
            lastChar != null &&
            (lastChar.isDigit() || lastChar == ')' || lastChar == 'π' || lastChar == 'e' || lastChar == '%' || lastChar == '!')
        insertToken(if (shouldClose) ")" else "(")
    }

    fun toggleSign() {
        val st = _state.value
        val text = st.input.text
        if (text.isEmpty()) {
            insertText("−")
            return
        }
        val cursor = st.input.selection.start.coerceIn(0, text.length)
        val before = text.substring(0, cursor)
        val after = text.substring(cursor)

        // Find start of current number before cursor
        var start = before.length
        while (start > 0 && (before[start - 1].isDigit() || before[start - 1] == '.')) {
            start--
        }
        val nextText: String
        val nextCursor: Int
        if (start >= 2 && before.substring(start - 2, start) == "(−") {
            nextText = before.substring(0, start - 2) + before.substring(start) + after
            nextCursor = cursor - 2
        } else if (start == 1 && (before[0] == '−' || before[0] == '-')) {
            nextText = before.substring(1) + after
            nextCursor = cursor - 1
        } else if (start == 0) {
            nextText = "−" + before + after
            nextCursor = cursor + 1
        } else {
            nextText = before.substring(0, start) + "(−" + before.substring(start) + after
            nextCursor = cursor + 2
        }
        _state.value = st.copy(
            input = TextFieldValue(nextText, TextRange(nextCursor.coerceIn(0, nextText.length))),
            justEvaluated = false,
            isError = false
        )
        recomputeLive()
    }

    fun backspace() {
        val st = _state.value
        val text = st.input.text
        if (text.isEmpty()) return

        val selStart = st.input.selection.min.coerceIn(0, text.length)
        val selEnd = st.input.selection.max.coerceIn(0, text.length)
        if (selStart != selEnd) {
            val next = text.removeRange(selStart, selEnd)
            _state.value = st.copy(
                input = TextFieldValue(next, TextRange(selStart)),
                justEvaluated = false,
                isError = false
            )
            recomputeLive()
            return
        }

        if (selStart == 0) return
        val before = text.substring(0, selStart)
        val after = text.substring(selStart)

        val matchedFunc = functionTokens.firstOrNull { before.endsWith(it) }
        val dropLen = matchedFunc?.length ?: 1
        val newBefore = before.dropLast(dropLen)
        val next = newBefore + after
        _state.value = st.copy(
            input = TextFieldValue(next, TextRange(newBefore.length)),
            justEvaluated = false,
            isError = false
        )
        recomputeLive()
    }

    /**
     * Evaluates the expression on '=' press.
     * Returns Pair(expression, formattedResult) if successful for history logging.
     */
    fun evaluateEquals(): Pair<String, String>? {
        val st = _state.value
        val raw = st.input.text.trim()
        if (raw.isEmpty()) return null
        val fixed = MathEngine.autoCloseParentheses(raw)
        val eval = MathEngine.evaluate(fixed, st.isRadian, st.lastAnswer)
        return eval.fold(
            onSuccess = { bd ->
                val formatted = MathEngine.formatBigDecimal(bd)
                _state.value = st.copy(
                    input = TextFieldValue(formatted, TextRange(formatted.length)),
                    liveResult = "",
                    isError = false,
                    lastAnswer = bd,
                    justEvaluated = true
                )
                fixed to formatted
            },
            onFailure = {
                _state.value = st.copy(isError = true, liveResult = "")
                null
            }
        )
    }

    fun currentShareableText(): String {
        val st = _state.value
        return when {
            st.input.text.isBlank() -> "0"
            st.liveResult.isNotBlank() -> "${st.input.text} = ${st.liveResult}"
            else -> st.input.text
        }
    }

    fun currentCopyableValue(): String {
        val st = _state.value
        return st.liveResult.ifBlank { st.input.text.ifBlank { "0" } }
    }

    private fun insertText(token: String) {
        val st = _state.value
        val text = st.input.text
        val start = st.input.selection.min.coerceIn(0, text.length)
        val end = st.input.selection.max.coerceIn(0, text.length)

        // Prevent duplicate decimal point inside the same number segment
        if (token == ".") {
            val before = text.substring(0, start)
            val currentSegment = before.takeLastWhile { it.isDigit() || it == '.' }
            if ('.' in currentSegment) return
        }

        // Replace trailing binary operator if another binary operator is pressed consecutively
        var effectiveStart = start
        if (token.length == 1 && token[0] in binaryOps && start == end && start > 0) {
            val prev = text[start - 1]
            if (prev in binaryOps && !(token == "−" && prev != '−' && prev != '+')) {
                effectiveStart = start - 1
            }
        }

        val next = text.substring(0, effectiveStart) + token + text.substring(end)
        val nextCursor = effectiveStart + token.length
        _state.value = st.copy(
            input = TextFieldValue(next, TextRange(nextCursor)),
            justEvaluated = false,
            isError = false
        )
        recomputeLive()
    }

    private fun recomputeLive() {
        val st = _state.value
        val expr = st.input.text.trim()
        if (expr.isEmpty()) {
            _state.value = st.copy(liveResult = "", isError = false)
            return
        }
        val formatted = MathEngine.evaluateFormatted(expr, st.isRadian, st.lastAnswer)
        val displayLive = if (formatted != null && formatted != expr) formatted else ""
        _state.value = st.copy(liveResult = displayLive, isError = false)
    }

    private fun resolveCurrentValue(): BigDecimal? {
        val st = _state.value
        if (st.input.text.isBlank()) return st.lastAnswer
        return MathEngine.evaluate(st.input.text, st.isRadian, st.lastAnswer).getOrNull()
    }
}
