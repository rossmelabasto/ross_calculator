package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.MatrixEquationEngine
import com.rossmel.calculator.engine.StatisticsEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatisticsScreen(
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    val values = remember { mutableStateListOf(12.0, 15.0, 18.0, 18.0, 21.0, 25.0, 30.0) }
    var input by remember { mutableStateOf("") }

    fun addFromInput() {
        val parts = input.split(',', ' ', ';', '\n').mapNotNull { it.trim().toDoubleOrNull() }
        if (parts.isNotEmpty()) {
            values.addAll(parts)
            input = ""
        }
    }

    val stats = StatisticsEngine.analyze(values)
    val fmt = MatrixEquationEngine::formatNum

    if (stats != null) {
        val summary = "${strings.meanLabel}=${fmt(stats.mean)}, ${strings.medianLabel}=${fmt(stats.median)}, s=${stats.stdDevSample?.let(fmt) ?: "-"}, σ=${fmt(stats.stdDevPop)}"
        onResultChanged(fmt(stats.mean), summary)
    } else {
        onResultChanged("0", "")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Input bar (accepts single value or comma-separated list)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(strings.valuePlaceholder, fontSize = 12.sp, color = colors.muted) },
                singleLine = true,
                textStyle = TextStyle(fontFamily = JetBrainsMonoFamily, fontSize = 15.sp, color = colors.fg),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { addFromInput() }),
                shape = RoundedCornerShape(13.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accent,
                    unfocusedBorderColor = colors.line,
                    cursorColor = colors.accent
                ),
                modifier = Modifier.weight(1f)
            )
            Surface(
                modifier = Modifier.clickable { addFromInput() },
                shape = RoundedCornerShape(13.dp),
                color = colors.accent
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.addValue,
                    tint = colors.accentInk,
                    modifier = Modifier.padding(14.dp)
                )
            }
            IconButton(onClick = { values.clear() }, enabled = values.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = strings.clear,
                    tint = if (values.isNotEmpty()) colors.danger else colors.muted
                )
            }
        }

        // Removable data chips
        if (values.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                values.forEachIndexed { idx, v ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.bg2,
                        modifier = Modifier.clickable { values.removeAt(idx) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = fmt(v),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = colors.fg
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = colors.muted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }

        if (stats == null) {
            Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(strings.sampleDataHint, fontFamily = InterFamily, color = colors.muted)
                }
            }
        } else {
            // Mini bar chart of values
            Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                val barColor = colors.accent
                val meanColor = colors.info
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .padding(12.dp)
                ) {
                    val maxAbs = values.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6)
                    val gap = 6f
                    val barW = ((size.width - gap * (values.size - 1)) / values.size).coerceAtLeast(4f)
                    values.forEachIndexed { i, v ->
                        val frac = (kotlin.math.abs(v) / maxAbs).toFloat().coerceIn(0.05f, 1f)
                        val bh = size.height * frac
                        val x = i * (barW + gap)
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(x, size.height - bh),
                            size = Size(barW, bh),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                    // Mean line
                    val meanFrac = (kotlin.math.abs(stats.mean) / maxAbs).toFloat().coerceIn(0f, 1f)
                    val meanY = size.height * (1f - meanFrac)
                    drawLine(meanColor, Offset(0f, meanY), Offset(size.width, meanY), strokeWidth = 2.5f)
                }
            }

            // Detailed metrics table
            Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatRow(strings.meanLabel, fmt(stats.mean), highlight = true)
                    StatRow(strings.medianLabel, fmt(stats.median), highlight = true)
                    StatRow(
                        strings.modeLabel,
                        if (stats.modes.isEmpty()) "—" else stats.modes.joinToString(", ") { fmt(it) }
                    )
                    StatRow(strings.countLabel, "${stats.count}")
                    StatRow(strings.sumLabel, fmt(stats.sum))
                    StatRow(strings.minMaxLabel, "${fmt(stats.min)} / ${fmt(stats.max)}")
                    StatRow(strings.rangeLabel, fmt(stats.range))
                    StatRow(strings.stdDevSample, stats.stdDevSample?.let(fmt) ?: "—")
                    StatRow(strings.stdDevPop, fmt(stats.stdDevPop))
                    StatRow(strings.varianceSample, stats.varianceSample?.let(fmt) ?: "—")
                    StatRow(strings.quartilesLabel, "${fmt(stats.q1)} / ${fmt(stats.q2)} / ${fmt(stats.q3)} (IQR ${fmt(stats.iqr)})")
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun StatRow(label: String, value: String, highlight: Boolean = false) {
    val colors = LocalRossColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontFamily = InterFamily, fontSize = 13.sp, color = colors.muted)
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = if (highlight) 17.sp else 14.sp,
            color = if (highlight) colors.accentText else colors.fg
        )
    }
}
