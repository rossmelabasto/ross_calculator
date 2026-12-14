package com.rossmel.calculator.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.awaitCancellation
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.ui.components.CalcKey
import com.rossmel.calculator.ui.components.KeyStyle
import com.rossmel.calculator.ui.components.PillKeyShape
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.viewmodel.CalcUiState
import com.rossmel.calculator.ui.viewmodel.CalculatorViewModel

@Composable
fun BasicScreen(
    viewModel: CalculatorViewModel,
    hapticsEnabled: Boolean,
    onHistoryEntry: (String, String, CalculatorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom
            ) {
                CalculatorDisplay(
                    state = state,
                    showAngleBadge = false,
                    onCursorChanged = viewModel::onCursorChanged,
                    onClear = viewModel::clear,
                    onMemoryClear = viewModel::memoryClear,
                    onMemoryRecall = viewModel::memoryRecall,
                    onMemoryAdd = { viewModel.memoryAdd(false) },
                    onMemorySub = { viewModel.memoryAdd(true) }
                )
            }
            BasicKeypad(
                hapticsEnabled = hapticsEnabled,
                compact = true,
                onAction = { handleCalcAction(it, viewModel, CalculatorMode.BASIC, onHistoryEntry) },
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight()
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CalculatorDisplay(
                state = state,
                showAngleBadge = false,
                onCursorChanged = viewModel::onCursorChanged,
                onClear = viewModel::clear,
                onMemoryClear = viewModel::memoryClear,
                onMemoryRecall = viewModel::memoryRecall,
                onMemoryAdd = { viewModel.memoryAdd(false) },
                onMemorySub = { viewModel.memoryAdd(true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Spacer(Modifier.height(6.dp))
            BasicKeypad(
                hapticsEnabled = hapticsEnabled,
                compact = false,
                onAction = { handleCalcAction(it, viewModel, CalculatorMode.BASIC, onHistoryEntry) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun CalculatorDisplay(
    state: CalcUiState,
    showAngleBadge: Boolean,
    onCursorChanged: (androidx.compose.ui.text.input.TextFieldValue) -> Unit,
    onClear: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val exprLen = state.input.text.length
    val exprFontSize = when {
        exprLen > 22 -> 24.sp
        exprLen > 14 -> 32.sp
        else -> 44.sp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Badges + compact memory/clear bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (showAngleBadge) {
                    DisplayChip(
                        text = if (state.isRadian) "RAD" else "DEG",
                        accent = true,
                        onClick = null
                    )
                }
                if (state.memory != null) {
                    DisplayChip(text = "M", accent = true, onClick = onMemoryRecall)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                DisplayChip("MC", accent = false, enabled = state.memory != null, onClick = onMemoryClear)
                DisplayChip("MR", accent = false, enabled = state.memory != null, onClick = onMemoryRecall)
                DisplayChip("M+", accent = false, onClick = onMemoryAdd)
                DisplayChip("M-", accent = false, onClick = onMemorySub)
                DisplayChip(
                    text = "C",
                    accent = false,
                    danger = true,
                    onClick = onClear
                )
            }
        }

        // Editable cursor expression field (soft keyboard suppressed so our keypad owns input)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState(), reverseScrolling = true),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (state.input.text.isEmpty()) {
                Text(
                    text = "0",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    color = colors.fg,
                    textAlign = TextAlign.End
                )
            } else {
                // Block the system soft keyboard while keeping full cursor/selection touch editing
                InterceptPlatformTextInput(
                    interceptor = { _, _ -> awaitCancellation() }
                ) {
                    BasicTextField(
                        value = state.input,
                        onValueChange = onCursorChanged,
                        singleLine = true,
                        cursorBrush = SolidColor(colors.accent),
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = exprFontSize,
                            color = colors.fg,
                            textAlign = TextAlign.End
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // Live preview / error line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            when {
                state.isError -> Text(
                    text = strings.error,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    color = colors.danger
                )
                state.liveResult.isNotEmpty() -> Text(
                    text = "= ${state.liveResult}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 24.sp,
                    color = colors.muted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DisplayChip(
    text: String,
    accent: Boolean,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)?
) {
    val colors = LocalRossColors.current
    val fg = when {
        !enabled -> colors.muted.copy(alpha = 0.4f)
        danger -> colors.danger
        accent -> colors.accentText
        else -> colors.muted
    }
    Surface(
        modifier = if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier,
        shape = RoundedCornerShape(8.dp),
        color = colors.bg2
    ) {
        Text(
            text = text,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BasicKeypad(
    hapticsEnabled: Boolean,
    compact: Boolean,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        listOf("( )", "%", "÷", "DEL"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("+/-", "0", ".", "=")
    )
    val spacing = if (compact) 6.dp else 10.dp
    val shape = if (compact) PillKeyShape else CircleShape

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing)
    ) {
        rows.forEach { row ->
            Row(
                modifier = if (compact) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                row.forEach { key ->
                    val style = when (key) {
                        "%", "÷", "×", "−", "+" -> KeyStyle.OPERATOR
                        "=" -> KeyStyle.EQUALS
                        "( )", "+/-", ".", "DEL" -> KeyStyle.SPECIAL
                        else -> KeyStyle.DIGIT
                    }
                    CalcKey(
                        label = if (key == "DEL") null else key,
                        icon = if (key == "DEL") Icons.AutoMirrored.Rounded.Backspace else null,
                        style = style,
                        shape = shape,
                        fontSize = if (compact) 20.sp else 26.sp,
                        hapticsEnabled = hapticsEnabled,
                        onClick = { onAction(key) },
                        onLongClick = if (key == "DEL") ({ onAction("C") }) else null,
                        modifier = Modifier
                            .weight(1f)
                            .then(if (compact) Modifier.fillMaxHeight() else Modifier.aspectRatio(1f))
                    )
                }
            }
        }
    }
}

internal fun handleCalcAction(
    key: String,
    vm: CalculatorViewModel,
    mode: CalculatorMode,
    onHistoryEntry: (String, String, CalculatorMode) -> Unit
) {
    when (key) {
        "C" -> vm.clear()
        "DEL" -> vm.backspace()
        "( )" -> vm.insertSmartParenthesis()
        "+/-" -> vm.toggleSign()
        "Rad", "Deg" -> vm.toggleRadian()
        "2nd" -> vm.toggleSecond()
        "=" -> {
            vm.evaluateEquals()?.let { (expr, res) ->
                onHistoryEntry(expr, res, mode)
            }
        }
        "sin" -> vm.insertToken("sin(")
        "cos" -> vm.insertToken("cos(")
        "tan" -> vm.insertToken("tan(")
        "sin⁻¹" -> vm.insertToken("sin⁻¹(")
        "cos⁻¹" -> vm.insertToken("cos⁻¹(")
        "tan⁻¹" -> vm.insertToken("tan⁻¹(")
        "sinh" -> vm.insertToken("sinh(")
        "cosh" -> vm.insertToken("cosh(")
        "tanh" -> vm.insertToken("tanh(")
        "ln" -> vm.insertToken("ln(")
        "log" -> vm.insertToken("log(")
        "log₂" -> vm.insertToken("log2(")
        "√" -> vm.insertToken("√(")
        "∛" -> vm.insertToken("∛(")
        "|x|" -> vm.insertToken("abs(")
        "1/x" -> vm.insertToken("1/(")
        "eˣ" -> vm.insertToken("e^(")
        "2ˣ" -> vm.insertToken("2^(")
        "10ˣ" -> vm.insertToken("10^(")
        "x²" -> vm.insertToken("^2")
        "x³" -> vm.insertToken("^3")
        "xʸ" -> vm.insertToken("^")
        "x!" -> vm.insertToken("!")
        "ANS" -> vm.insertToken("ANS")
        else -> vm.insertToken(key)
    }
}
