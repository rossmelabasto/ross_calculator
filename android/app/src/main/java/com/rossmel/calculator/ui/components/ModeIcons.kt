package com.rossmel.calculator.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.ui.graphics.vector.ImageVector
import com.rossmel.calculator.model.CalculatorMode

fun modeIcon(mode: CalculatorMode): ImageVector = when (mode) {
    CalculatorMode.BASIC -> Icons.Rounded.Calculate
    CalculatorMode.SCIENTIFIC -> Icons.Rounded.Functions
    CalculatorMode.UNITS -> Icons.Rounded.Straighten
    CalculatorMode.CURRENCY -> Icons.Rounded.CurrencyExchange
    CalculatorMode.BMI -> Icons.Rounded.MonitorHeart
    CalculatorMode.PROGRAMMER -> Icons.Rounded.Code
    CalculatorMode.GRAPHING -> Icons.AutoMirrored.Rounded.ShowChart
    CalculatorMode.MATRIX -> Icons.Rounded.GridOn
    CalculatorMode.FINANCE -> Icons.Rounded.AccountBalance
    CalculatorMode.DATE -> Icons.Rounded.CalendarMonth
    CalculatorMode.STATISTICS -> Icons.Rounded.BarChart
}
