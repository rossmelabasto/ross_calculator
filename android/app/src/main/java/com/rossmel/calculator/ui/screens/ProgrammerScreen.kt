package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.BitOp
import com.rossmel.calculator.engine.Radix
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.model.CalculatorMode
import com.rossmel.calculator.ui.components.CalcKey
import com.rossmel.calculator.ui.components.KeyStyle
import com.rossmel.calculator.ui.components.PillKeyShape
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import com.rossmel.calculator.ui.viewmodel.ProgrammerViewModel

@Composable
fun ProgrammerScreen(
    viewModel: ProgrammerViewModel,
    hapticsEnabled: Boolean,
    onHistoryEntry: (String, String, CalculatorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    val bitRows = listOf(
        listOf("WORD", "AND", "OR", "XOR", "NOT"),
        listOf("<<", ">>", "MOD", "C", "DEL"),
        listOf("A", "B", "7", "8", "9"),
        listOf("C_HEX", "D", "4", "5", "6"),
        listOf("E", "F", "1", "2", "3"),
        listOf("÷", "×", "−", "+", "0"),
        listOf("+/-", "NAND", "NOR", "=")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        // Active big readout + pending op badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.clickable { viewModel.cycleWordSize() },
                shape = RoundedCornerShape(999.dp),
                color = colors.bg2
            ) {
                Text(
                    text = "${state.wordSize.label} (${state.wordSize.bits}b)",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = colors.accentText,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            if (state.pendingOp != null) {
                Text(
                    text = "${state.pendingOp!!.symbol}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.accentText
                )
            }
        }

        Text(
            text = if (state.error) strings.error else state.activeText,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (state.activeText.length > 16) 22.sp else 32.sp,
            color = if (state.error) colors.danger else colors.fg,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )

        // All 4 synchronized bases: HEX, DEC, OCT, BIN
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BaseRow(Radix.HEX, state.hexText, state.radix == Radix.HEX) { viewModel.setRadix(Radix.HEX) }
            BaseRow(Radix.DEC, state.decText, state.radix == Radix.DEC) { viewModel.setRadix(Radix.DEC) }
            BaseRow(Radix.OCT, state.octText, state.radix == Radix.OCT) { viewModel.setRadix(Radix.OCT) }
            BaseRow(Radix.BIN, state.binText, state.radix == Radix.BIN) { viewModel.setRadix(Radix.BIN) }
        }

        Spacer(Modifier.height(8.dp))

        // Dynamic radix-aware keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            bitRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    row.forEach { token ->
                        val displayLabel = when (token) {
                            "C_HEX" -> "C"
                            "WORD" -> state.wordSize.label
                            "DEL" -> null
                            else -> token
                        }
                        val isDigitToken = token in listOf(
                            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9",
                            "A", "B", "C_HEX", "D", "E", "F"
                        )
                        val digitChar = if (token == "C_HEX") "C" else token
                        val digitEnabled = if (isDigitToken) {
                            (digitChar.toIntOrNull(16) ?: 99) < state.radix.base
                        } else true

                        val style = when (token) {
                            "C" -> KeyStyle.CLEAR
                            "DEL", "+/-", "WORD" -> KeyStyle.SPECIAL
                            "÷", "×", "−", "+" -> KeyStyle.OPERATOR
                            "=" -> KeyStyle.EQUALS
                            "AND", "OR", "XOR", "NOT", "NAND", "NOR", "<<", ">>", "MOD" -> KeyStyle.SCI_FUNC
                            else -> KeyStyle.DIGIT
                        }

                        CalcKey(
                            label = displayLabel,
                            icon = if (token == "DEL") Icons.AutoMirrored.Rounded.Backspace else null,
                            style = style,
                            shape = PillKeyShape,
                            fontSize = if ((displayLabel?.length ?: 0) >= 3) 13.sp else 18.sp,
                            enabled = digitEnabled,
                            hapticsEnabled = hapticsEnabled,
                            onClick = {
                                when (token) {
                                    "WORD" -> viewModel.cycleWordSize()
                                    "C" -> viewModel.clear()
                                    "DEL" -> viewModel.backspace()
                                    "+/-" -> viewModel.negate()
                                    "NOT" -> viewModel.applyNot()
                                    "AND" -> viewModel.selectOp(BitOp.AND)
                                    "OR" -> viewModel.selectOp(BitOp.OR)
                                    "XOR" -> viewModel.selectOp(BitOp.XOR)
                                    "NAND" -> viewModel.selectOp(BitOp.NAND)
                                    "NOR" -> viewModel.selectOp(BitOp.NOR)
                                    "<<" -> viewModel.selectOp(BitOp.LSH)
                                    ">>" -> viewModel.selectOp(BitOp.RSH)
                                    "MOD" -> viewModel.selectOp(BitOp.MOD)
                                    "+" -> viewModel.selectOp(BitOp.ADD)
                                    "−" -> viewModel.selectOp(BitOp.SUB)
                                    "×" -> viewModel.selectOp(BitOp.MUL)
                                    "÷" -> viewModel.selectOp(BitOp.DIV)
                                    "=" -> viewModel.evaluateEquals()?.let { (e, r) ->
                                        onHistoryEntry(e, r, CalculatorMode.PROGRAMMER)
                                    }
                                    else -> viewModel.appendDigit(digitChar)
                                }
                            },
                            onLongClick = if (token == "DEL") ({ viewModel.clear() }) else null,
                            modifier = Modifier
                                .weight(if (token == "=") 2f else 1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BaseRow(
    radix: Radix,
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.bg3 else colors.bg2,
        border = if (selected) BorderStroke(1.dp, colors.accent) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = radix.label,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (selected) colors.accentText else colors.muted,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = text,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                color = if (selected) colors.fg else colors.muted,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
