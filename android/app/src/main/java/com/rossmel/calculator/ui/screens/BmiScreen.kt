package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.data.BmiProfile
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import java.util.Locale

@Composable
fun BmiScreen(
    profile: BmiProfile,
    onProfileChange: (BmiProfile) -> Unit,
    hapticsEnabled: Boolean,
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = BMI, 1 = BMR/Calories
    var isMetric by rememberSaveable { mutableStateOf(profile.isMetric) }
    var heightText by rememberSaveable { mutableStateOf(profile.height) }
    var weightText by rememberSaveable { mutableStateOf(profile.weight) }
    var ageText by rememberSaveable { mutableStateOf(profile.age) }
    var isMale by rememberSaveable { mutableStateOf(profile.isMale) }
    var activeField by rememberSaveable { mutableIntStateOf(0) } // 0=height, 1=weight, 2=age

    // Sync from DataStore when persisted profile loads on startup
    LaunchedEffect(profile) {
        if (heightText != profile.height) heightText = profile.height
        if (weightText != profile.weight) weightText = profile.weight
        if (ageText != profile.age) ageText = profile.age
        if (isMale != profile.isMale) isMale = profile.isMale
        if (isMetric != profile.isMetric) isMetric = profile.isMetric
    }

    fun persist(
        h: String = heightText,
        w: String = weightText,
        a: String = ageText,
        male: Boolean = isMale,
        metric: Boolean = isMetric
    ) {
        onProfileChange(BmiProfile(height = h, weight = w, age = a, isMale = male, isMetric = metric))
    }

    val hVal = heightText.toDoubleOrNull() ?: 0.0
    val wVal = weightText.toDoubleOrNull() ?: 0.0
    val ageVal = ageText.toDoubleOrNull() ?: 23.0

    val heightCm = if (isMetric) hVal else hVal * 2.54
    val weightKg = if (isMetric) wVal else wVal * 0.45359237
    val heightM = heightCm / 100.0

    val bmi = if (heightM > 0.3 && weightKg > 1.0) weightKg / (heightM * heightM) else 0.0
    val (categoryText, statusColor) = when {
        bmi <= 0.0 -> strings.noData to colors.muted
        bmi < 18.5 -> strings.underweight to colors.info
        bmi < 25.0 -> strings.normalWeight to colors.success
        bmi < 30.0 -> strings.overweight to colors.highlight
        else -> strings.obesity to colors.danger
    }

    val idealMinKg = if (heightM > 0.3) 18.5 * heightM * heightM else 0.0
    val idealMaxKg = if (heightM > 0.3) 24.9 * heightM * heightM else 0.0
    val bmr = if (heightCm > 30 && weightKg > 10) {
        10.0 * weightKg + 6.25 * heightCm - 5.0 * ageVal + (if (isMale) 5.0 else -161.0)
    } else 0.0

    val bmiFormatted = String.format(Locale.US, "%.1f", bmi)
    val unitH = if (isMetric) "cm" else "in"
    val unitW = if (isMetric) "kg" else "lb"
    val shareStr = if (subTab == 0) {
        "${strings.height}: $heightText $unitH · ${strings.weight}: $weightText $unitW\nBMI: $bmiFormatted ($categoryText)"
    } else {
        "BMR: ${bmr.toInt()} kcal/day (${strings.moderate}: ${(bmr * 1.55).toInt()} kcal)"
    }
    onResultChanged(if (subTab == 0) bmiFormatted else "${bmr.toInt()} kcal", shareStr)

    fun handleKey(key: String) {
        val current = when (activeField) {
            0 -> heightText
            1 -> weightText
            else -> ageText
        }
        val next = when (key) {
            "C" -> "0"
            "DEL" -> current.dropLast(1).ifEmpty { "0" }
            "." -> if (activeField == 2 || '.' in current) current else "$current."
            else -> if (current == "0") key else (current + key).take(6)
        }
        when (activeField) {
            0 -> { heightText = next; persist(h = next) }
            1 -> { weightText = next; persist(w = next) }
            else -> { ageText = next; persist(a = next) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Sub-mode switcher: BMI vs BMR Calories
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SubTabChip(strings.bmiTab, subTab == 0, Modifier.weight(1f)) {
                subTab = 0
                if (activeField == 2) activeField = 1
            }
            SubTabChip(strings.bmrTab, subTab == 1, Modifier.weight(1f)) {
                subTab = 1
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Input rows
            Column {
                BmiInputRow(strings.height, heightText, unitH, activeField == 0) { activeField = 0 }
                HorizontalDivider(color = colors.line)
                BmiInputRow(strings.weight, weightText, unitW, activeField == 1) { activeField = 1 }
                if (subTab == 1) {
                    HorizontalDivider(color = colors.line)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            BmiInputRow(strings.age, ageText, "yr", activeField == 2) { activeField = 2 }
                        }
                        SubTabChip(strings.male, isMale) { isMale = true; persist(male = true) }
                        SubTabChip(strings.female, !isMale) { isMale = false; persist(male = false) }
                    }
                }
            }

            // Result card
            if (subTab == 0) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.bg2,
                            border = BorderStroke(1.5.dp, statusColor)
                        ) {
                            Text(
                                text = bmiFormatted,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.bg2,
                            border = BorderStroke(1.5.dp, statusColor)
                        ) {
                            Text(
                                text = categoryText,
                                fontFamily = InterFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Visual BMI spectrum bar using exact ross_brand colors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(Modifier.weight(1.85f).fillMaxSize().background(colors.info))
                        Box(Modifier.weight(2.5f).fillMaxSize().background(colors.success))
                        Box(Modifier.weight(2.0f).fillMaxSize().background(colors.highlight))
                        Box(Modifier.weight(2.5f).fillMaxSize().background(colors.danger))
                    }

                    if (idealMinKg > 0) {
                        val dispMin = if (isMetric) idealMinKg else idealMinKg / 0.45359237
                        val dispMax = if (isMetric) idealMaxKg else idealMaxKg / 0.45359237
                        Text(
                            text = "${strings.idealWeightRange}: ${String.format(Locale.US, "%.1f", dispMin)}–${String.format(Locale.US, "%.1f", dispMax)} $unitW",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = colors.muted,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = colors.bg2,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = strings.bmrResultLabel,
                            fontFamily = InterFamily,
                            fontSize = 11.sp,
                            color = colors.muted
                        )
                        Text(
                            text = "${bmr.toInt()} kcal / day",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = colors.accentText
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniCalMetric(strings.sedentary, (bmr * 1.2).toInt())
                            MiniCalMetric(strings.moderate, (bmr * 1.55).toInt())
                            MiniCalMetric(strings.active, (bmr * 1.725).toInt())
                        }
                    }
                }
            }
        }

        NumericDirectionalKeypad(
            bottomLeftLabel = null,
            bottomLeftIcon = Icons.Rounded.SwapHoriz,
            editingFirst = activeField == 0,
            hapticsEnabled = hapticsEnabled,
            onKey = ::handleKey,
            onFocusFirst = {
                val maxField = if (subTab == 1) 2 else 1
                activeField = if (activeField > 0) activeField - 1 else maxField
            },
            onFocusSecond = {
                val maxField = if (subTab == 1) 2 else 1
                activeField = if (activeField < maxField) activeField + 1 else 0
            },
            onBottomLeftClick = {
                val nextMetric = !isMetric
                isMetric = nextMetric
                persist(metric = nextMetric)
            }
        )
    }
}

@Composable
private fun BmiInputRow(
    label: String,
    value: String,
    unit: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            text = label,
            fontFamily = InterFamily,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 15.sp,
            color = if (active) colors.accentText else colors.muted
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = if (active) colors.fg else colors.fg.copy(alpha = 0.72f)
            )
            Text(
                text = " $unit",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 14.sp,
                color = colors.muted,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun MiniCalMetric(label: String, kcal: Int) {
    val colors = LocalRossColors.current
    Column {
        Text(label, fontFamily = InterFamily, fontSize = 11.sp, color = colors.muted)
        Text(
            "$kcal kcal",
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = colors.fg
        )
    }
}

@Composable
internal fun SubTabChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) colors.accent else colors.bg2
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp,
                color = if (selected) colors.accentInk else colors.muted,
                maxLines = 1
            )
        }
    }
}
