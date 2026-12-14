package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.DateEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateScreen(
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current
    val fmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    var tab by rememberSaveable { mutableIntStateOf(0) } // 0=Diff, 1=Add/Sub, 2=Age
    var date1Str by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var date2Str by rememberSaveable { mutableStateOf(LocalDate.now().plusMonths(3).toString()) }
    var birthStr by rememberSaveable { mutableStateOf("2003-01-01") }

    var isAdd by rememberSaveable { mutableStateOf(true) }
    var deltaYears by rememberSaveable { mutableStateOf("0") }
    var deltaMonths by rememberSaveable { mutableStateOf("0") }
    var deltaWeeks by rememberSaveable { mutableStateOf("0") }
    var deltaDays by rememberSaveable { mutableStateOf("30") }

    var pickingTarget by remember { mutableStateOf<Int?>(null) } // 1=date1, 2=date2, 3=birth

    val date1 = runCatching { LocalDate.parse(date1Str) }.getOrDefault(LocalDate.now())
    val date2 = runCatching { LocalDate.parse(date2Str) }.getOrDefault(LocalDate.now())
    val birth = runCatching { LocalDate.parse(birthStr) }.getOrDefault(LocalDate.of(2003, 1, 1))

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubTabChip(strings.diffTab, tab == 0, Modifier.weight(1f)) { tab = 0 }
            SubTabChip(strings.addSubTab, tab == 1, Modifier.weight(1f)) { tab = 1 }
            SubTabChip(strings.ageTab, tab == 2, Modifier.weight(1f)) { tab = 2 }
        }

        when (tab) {
            0 -> {
                val diff = DateEngine.difference(date1, date2)
                val hero = "${diff.years}y ${diff.months}m ${diff.days}d"
                onResultChanged(
                    "${diff.totalDays} ${strings.days}",
                    "$date1Str → $date2Str\n$hero (${diff.totalDays} ${strings.days})"
                )

                Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${diff.years} ${strings.yearsUnit}, ${diff.months} ${strings.months}, ${diff.days} ${strings.days}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = colors.accentText
                        )
                        Spacer(Modifier.height(4.dp))
                        DateMetricRow(strings.totalDays, "${diff.totalDays}")
                        DateMetricRow(strings.totalWeeks, "${diff.totalWeeks} (+${diff.remainingWeekDays}d)")
                        DateMetricRow("Hours", "${diff.totalHours}")
                    }
                }

                DatePickerField(strings.startDate, date1.format(fmt)) { pickingTarget = 1 }
                DatePickerField(strings.endDate, date2.format(fmt)) { pickingTarget = 2 }
            }

            1 -> {
                val resultDate = DateEngine.addOrSubtract(
                    base = date1,
                    isAdd = isAdd,
                    years = deltaYears.toLongOrNull() ?: 0L,
                    months = deltaMonths.toLongOrNull() ?: 0L,
                    weeks = deltaWeeks.toLongOrNull() ?: 0L,
                    days = deltaDays.toLongOrNull() ?: 0L
                )
                val resFormatted = resultDate.format(fmt)
                onResultChanged(resFormatted, "$date1Str → $resFormatted")

                Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(strings.resultLabel.uppercase(), fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = colors.muted)
                        Text(
                            text = resFormatted,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = colors.accentText
                        )
                    }
                }

                DatePickerField(strings.startDate, date1.format(fmt)) { pickingTarget = 1 }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SubTabChip("+ ${strings.addLabel}", isAdd, Modifier.weight(1f)) { isAdd = true }
                    SubTabChip("− ${strings.subtractLabel}", !isAdd, Modifier.weight(1f)) { isAdd = false }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField(strings.yearsUnit, deltaYears, Modifier.weight(1f)) { deltaYears = it }
                    BrandNumberField(strings.months, deltaMonths, Modifier.weight(1f)) { deltaMonths = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField(strings.weeks, deltaWeeks, Modifier.weight(1f)) { deltaWeeks = it }
                    BrandNumberField(strings.days, deltaDays, Modifier.weight(1f)) { deltaDays = it }
                }
            }

            else -> {
                val age = DateEngine.calculateAge(birth, isSpanish = strings.isSpanish)
                onResultChanged(
                    "${age.years} ${strings.yearsUnit}",
                    "${age.years} ${strings.yearsUnit}, ${age.months} ${strings.months}, ${age.days} ${strings.days}"
                )

                Surface(shape = RoundedCornerShape(13.dp), color = colors.bg2, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${age.years} ${strings.yearsUnit}",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = colors.accentText
                        )
                        Text(
                            text = "${age.months} ${strings.months}, ${age.days} ${strings.days}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 15.sp,
                            color = colors.fg
                        )
                        Spacer(Modifier.height(6.dp))
                        DateMetricRow(strings.totalDays, "${age.totalDaysLived}")
                        DateMetricRow(strings.nextBirthdayIn, "${age.daysUntilNextBirthday} ${strings.days}")
                        DateMetricRow(strings.dayOfWeek, age.birthDayOfWeek)
                    }
                }

                DatePickerField(strings.birthDate, birth.format(fmt)) { pickingTarget = 3 }
            }
        }
        Spacer(Modifier.height(14.dp))
    }

    val target = pickingTarget
    if (target != null) {
        val current = when (target) {
            1 -> date1
            2 -> date2
            else -> birth
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingTarget = null },
            confirmButton = {
                TextButton(onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) {
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        when (target) {
                            1 -> date1Str = picked.toString()
                            2 -> date2Str = picked.toString()
                            else -> birthStr = picked.toString()
                        }
                    }
                    pickingTarget = null
                }) {
                    Text("OK", color = colors.accentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingTarget = null }) {
                    Text("Cancel", color = colors.muted)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DatePickerField(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    val colors = LocalRossColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = colors.bg2
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontFamily = InterFamily, fontSize = 12.sp, color = colors.muted)
                Text(
                    value,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = colors.fg
                )
            }
            Icon(Icons.Rounded.CalendarToday, contentDescription = null, tint = colors.accentText)
        }
    }
}

@Composable
private fun DateMetricRow(label: String, value: String) {
    val colors = LocalRossColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontFamily = InterFamily, fontSize = 13.sp, color = colors.muted)
        Text(value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = colors.fg)
    }
}
