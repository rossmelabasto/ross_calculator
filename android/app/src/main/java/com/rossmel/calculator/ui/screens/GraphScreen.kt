package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.MathEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow

@Composable
fun GraphScreen(
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    val functions = remember { mutableStateListOf("sin(x)", "0.25*x^2 - 2") }
    var activeFnIndex by remember { mutableStateOf(0) }
    var centerX by remember { mutableFloatStateOf(0f) }
    var centerY by remember { mutableFloatStateOf(0f) }
    var pixelsPerUnit by remember { mutableFloatStateOf(52f) }
    var tracedPoint by remember { mutableStateOf<Pair<Double, Double>?>(null) }

    val curveColors = listOf(colors.accent, colors.info, colors.pink)

    val compiled = functions.map { expr ->
        MathEngine.compileForGraph(expr).getOrNull()
    }

    val summary = functions.mapIndexed { idx, f -> "f${idx + 1}(x) = $f" }.joinToString("\n")
    onResultChanged(
        tracedPoint?.let { (x, y) ->
            "(${String.format(Locale.US, "%.2f", x)}, ${String.format(Locale.US, "%.2f", y)})"
        } ?: functions.firstOrNull().orEmpty(),
        summary
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Interactive 2D Graph Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(13.dp))
                .background(colors.bg2)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        pixelsPerUnit = (pixelsPerUnit * zoom).coerceIn(10f, 320f)
                        centerX -= pan.x / pixelsPerUnit
                        centerY += pan.y / pixelsPerUnit
                        tracedPoint = null
                    }
                }
                .pointerInput(functions.toList(), activeFnIndex, centerX, centerY, pixelsPerUnit) {
                    detectTapGestures { offset ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val worldX = centerX + (offset.x - w / 2f) / pixelsPerUnit
                        val node = compiled.getOrNull(activeFnIndex)
                        if (node != null) {
                            val y = MathEngine.evalDouble(node, worldX.toDouble(), isRadian = true)
                            if (!y.isNaN() && abs(y) < 1e6) {
                                tracedPoint = worldX.toDouble() to y
                            }
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val halfW = w / 2f
                val halfH = h / 2f

                fun toScreenX(wx: Float): Float = halfW + (wx - centerX) * pixelsPerUnit
                fun toScreenY(wy: Float): Float = halfH - (wy - centerY) * pixelsPerUnit

                // Adaptive grid step
                val rawStep = 80f / pixelsPerUnit
                val mag = 10.0.pow(floor(kotlin.math.log10(rawStep.toDouble()))).toFloat()
                val step = when {
                    rawStep / mag < 2f -> mag
                    rawStep / mag < 5f -> 2f * mag
                    else -> 5f * mag
                }

                val minWorldX = centerX - halfW / pixelsPerUnit
                val maxWorldX = centerX + halfW / pixelsPerUnit
                val minWorldY = centerY - halfH / pixelsPerUnit
                val maxWorldY = centerY + halfH / pixelsPerUnit

                // Grid lines
                var gx = floor(minWorldX / step) * step
                while (gx <= maxWorldX) {
                    val sx = toScreenX(gx)
                    drawLine(colors.line.copy(alpha = 0.55f), Offset(sx, 0f), Offset(sx, h), strokeWidth = 1f)
                    gx += step
                }
                var gy = floor(minWorldY / step) * step
                while (gy <= maxWorldY) {
                    val sy = toScreenY(gy)
                    drawLine(colors.line.copy(alpha = 0.55f), Offset(0f, sy), Offset(w, sy), strokeWidth = 1f)
                    gy += step
                }

                // Axes
                val axisX = toScreenY(0f)
                val axisY = toScreenX(0f)
                if (axisX in 0f..h) {
                    drawLine(colors.muted, Offset(0f, axisX), Offset(w, axisX), strokeWidth = 2f)
                }
                if (axisY in 0f..w) {
                    drawLine(colors.muted, Offset(axisY, 0f), Offset(axisY, h), strokeWidth = 2f)
                }

                // Plot each function
                val samples = 260
                compiled.forEachIndexed { idx, node ->
                    if (node == null) return@forEachIndexed
                    val strokeColor = curveColors[idx % curveColors.size]
                    val path = Path()
                    var started = false
                    var lastSy = 0f

                    for (i in 0..samples) {
                        val sx = (i.toFloat() / samples) * w
                        val wx = centerX + (sx - halfW) / pixelsPerUnit
                        val wy = MathEngine.evalDouble(node, wx.toDouble(), isRadian = true)
                        if (wy.isNaN() || abs(wy) > 1e5) {
                            started = false
                            continue
                        }
                        val sy = toScreenY(wy.toFloat())
                        // Break path across vertical asymptotes (e.g., tan(x), 1/x)
                        if (started && abs(sy - lastSy) > h * 0.9f) {
                            started = false
                        }
                        if (!started) {
                            path.moveTo(sx, sy)
                            started = true
                        } else {
                            path.lineTo(sx, sy)
                        }
                        lastSy = sy
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = if (idx == activeFnIndex) 5f else 3.2f, cap = StrokeCap.Round)
                    )
                }

                // Traced point marker
                tracedPoint?.let { (tx, ty) ->
                    val sx = toScreenX(tx.toFloat())
                    val sy = toScreenY(ty.toFloat())
                    if (sx in 0f..w && sy in 0f..h) {
                        val c = curveColors[activeFnIndex % curveColors.size]
                        drawLine(c.copy(alpha = 0.4f), Offset(sx, 0f), Offset(sx, h), strokeWidth = 1.5f)
                        drawLine(c.copy(alpha = 0.4f), Offset(0f, sy), Offset(w, sy), strokeWidth = 1.5f)
                        drawCircle(color = colors.bg, radius = 10f, center = Offset(sx, sy))
                        drawCircle(color = c, radius = 7f, center = Offset(sx, sy))
                    }
                }
            }

            // Overlay readout + Reset button
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = colors.bg.copy(alpha = 0.82f)) {
                    Text(
                        text = tracedPoint?.let { (tx, ty) ->
                            "x=${String.format(Locale.US, "%.2f", tx)}  y=${String.format(Locale.US, "%.2f", ty)}"
                        } ?: strings.graphHint,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = if (tracedPoint != null) colors.accentText else colors.muted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clickable {
                        centerX = 0f
                        centerY = 0f
                        pixelsPerUnit = 52f
                        tracedPoint = null
                    },
                shape = CircleShape,
                color = colors.bg.copy(alpha = 0.85f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = strings.resetView,
                    tint = colors.accentText,
                    modifier = Modifier.padding(10.dp).size(18.dp)
                )
            }
        }

        // Quick preset chips
        val presets = listOf("sin(x)", "cos(x)", "x^2 - 4", "x^3 - 3x", "1/x", "ln(x)", "abs(x)")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { preset ->
                Surface(
                    modifier = Modifier.clickable {
                        if (activeFnIndex in functions.indices) {
                            functions[activeFnIndex] = preset
                            tracedPoint = null
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = colors.bg2
                ) {
                    Text(
                        text = preset,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = colors.fg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Up to 3 simultaneous functions
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            functions.forEachIndexed { idx, expr ->
                val c = curveColors[idx % curveColors.size]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(c)
                            .clickable { activeFnIndex = idx }
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = expr,
                        onValueChange = {
                            functions[idx] = it
                            activeFnIndex = idx
                            tracedPoint = null
                        },
                        prefix = {
                            Text(
                                "f${idx + 1}(x) = ",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 13.sp,
                                color = c
                            )
                        },
                        placeholder = { Text(strings.expressionPlaceholder, fontSize = 12.sp, color = colors.muted) },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 14.sp,
                            color = colors.fg
                        ),
                        shape = RoundedCornerShape(13.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c,
                            unfocusedBorderColor = colors.line,
                            cursorColor = c
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (functions.size > 1) {
                        IconButton(
                            onClick = {
                                functions.removeAt(idx)
                                activeFnIndex = activeFnIndex.coerceAtMost(functions.lastIndex)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.muted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (functions.size < 3) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            functions.add("cos(x)")
                            activeFnIndex = functions.lastIndex
                        },
                    shape = RoundedCornerShape(13.dp),
                    color = colors.bg2
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.accentText, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.addFunction,
                            fontFamily = InterFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = colors.accentText
                        )
                    }
                }
            }
        }
    }
}
