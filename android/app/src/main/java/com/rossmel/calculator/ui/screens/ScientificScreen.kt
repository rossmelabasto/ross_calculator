package com.rossmel.calculator.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.ui.components.CalcKey
import com.rossmel.calculator.ui.components.KeyStyle
import com.rossmel.calculator.ui.components.PillKeyShape
import com.rossmel.calculator.ui.viewmodel.CalculatorViewModel

@Composable
fun ScientificScreen(
    viewModel: CalculatorViewModel,
    hapticsEnabled: Boolean,
    onHistoryEntry: (String, String, CalculatorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val angleLabel = if (state.isRadian) "Rad" else "Deg"

    // 4 complete scientific rows (no empty slots!) — 2nd toggles inverse/hyperbolic/extra powers
    val sciRows = if (!state.isSecond) {
        listOf(
            listOf("2nd", angleLabel, "√", "|x|"),
            listOf("sin", "cos", "tan", "π"),
            listOf("ln", "log", "1/x", "e"),
            listOf("eˣ", "x²", "xʸ", "x!")
        )
    } else {
        listOf(
            listOf("2nd", angleLabel, "∛", "ANS"),
            listOf("sin⁻¹", "cos⁻¹", "tan⁻¹", "sinh"),
            listOf("log₂", "10ˣ", "cosh", "tanh"),
            listOf("2ˣ", "x³", "mod", "x!")
        )
    }

    val basicRows = listOf(
        listOf("( )", "%", "÷", "DEL"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("+/-", "0", ".", "=")
    )

    if (isLandscape) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 2.dp)
        ) {
            CalculatorDisplay(
                state = state,
                showAngleBadge = true,
                onCursorChanged = viewModel::onCursorChanged,
                onClear = viewModel::clear,
                onMemoryClear = viewModel::memoryClear,
                onMemoryRecall = viewModel::memoryRecall,
                onMemoryAdd = { viewModel.memoryAdd(false) },
                onMemorySub = { viewModel.memoryAdd(true) }
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SciKeyGrid(
                    rows = sciRows,
                    isSecondActive = state.isSecond,
                    hapticsEnabled = hapticsEnabled,
                    onAction = { handleCalcAction(it, viewModel, CalculatorMode.SCIENTIFIC, onHistoryEntry) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                SciKeyGrid(
                    rows = basicRows,
                    isSecondActive = false,
                    hapticsEnabled = hapticsEnabled,
                    onAction = { handleCalcAction(it, viewModel, CalculatorMode.SCIENTIFIC, onHistoryEntry) },
                    modifier = Modifier.weight(1.1f).fillMaxHeight()
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            CalculatorDisplay(
                state = state,
                showAngleBadge = true,
                onCursorChanged = viewModel::onCursorChanged,
                onClear = viewModel::clear,
                onMemoryClear = viewModel::memoryClear,
                onMemoryRecall = viewModel::memoryRecall,
                onMemoryAdd = { viewModel.memoryAdd(false) },
                onMemorySub = { viewModel.memoryAdd(true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.9f)
            )
            Spacer(Modifier.height(6.dp))
            SciKeyGrid(
                rows = sciRows + basicRows,
                isSecondActive = state.isSecond,
                hapticsEnabled = hapticsEnabled,
                onAction = { handleCalcAction(it, viewModel, CalculatorMode.SCIENTIFIC, onHistoryEntry) },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2.65f)
            )
        }
    }
}

@Composable
private fun SciKeyGrid(
    rows: List<List<String>>,
    isSecondActive: Boolean,
    hapticsEnabled: Boolean,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val style = when (key) {
                        "%", "÷", "×", "−", "+" -> KeyStyle.OPERATOR
                        "=" -> KeyStyle.EQUALS
                        "Rad", "Deg" -> KeyStyle.SCI_ACTIVE
                        "2nd" -> if (isSecondActive) KeyStyle.SCI_ACTIVE else KeyStyle.SPECIAL
                        "( )", "+/-", ".", "DEL" -> KeyStyle.SPECIAL
                        "0", "1", "2", "3", "4", "5", "6", "7", "8", "9" -> KeyStyle.DIGIT
                        else -> KeyStyle.SCI_FUNC
                    }
                    val fontSize = when {
                        key.length >= 4 -> 14.sp
                        key.length == 3 -> 15.sp
                        key in listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "+", "−", "×", "÷", "=", "%") -> 20.sp
                        else -> 16.sp
                    }
                    CalcKey(
                        label = if (key == "DEL" || key == "2nd") null else key,
                        icon = when (key) {
                            "DEL" -> Icons.AutoMirrored.Rounded.Backspace
                            "2nd" -> Icons.Rounded.SwapHoriz
                            else -> null
                        },
                        style = style,
                        shape = PillKeyShape,
                        fontSize = fontSize,
                        hapticsEnabled = hapticsEnabled,
                        onClick = { onAction(key) },
                        onLongClick = if (key == "DEL") ({ onAction("C") }) else null,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}
