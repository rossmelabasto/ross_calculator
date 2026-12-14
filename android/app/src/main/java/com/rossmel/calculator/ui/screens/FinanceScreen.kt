package com.rossmel.calculator.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.FinanceEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors
import java.util.Locale

@Composable
fun FinanceScreen(
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var tab by rememberSaveable { mutableIntStateOf(0) } // 0=Compound, 1=Loan, 2=Discount

    // Compound state
    var principal by rememberSaveable { mutableStateOf("1000") }
    var monthlyContrib by rememberSaveable { mutableStateOf("100") }
    var annualRate by rememberSaveable { mutableStateOf("8") }
    var years by rememberSaveable { mutableStateOf("5") }

    // Loan state
    var loanAmount by rememberSaveable { mutableStateOf("10000") }
    var loanRate by rememberSaveable { mutableStateOf("12") }
    var loanMonths by rememberSaveable { mutableStateOf("36") }

    // Discount state
    var originalPrice by rememberSaveable { mutableStateOf("250") }
    var discountPct by rememberSaveable { mutableStateOf("15") }
    var taxPct by rememberSaveable { mutableStateOf("13") }

    fun fmt(v: Double): String = String.format(Locale.US, "%,.2f", v)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SubTabChip(strings.compoundTab, tab == 0, Modifier.weight(1f)) { tab = 0 }
            SubTabChip(strings.loanTab, tab == 1, Modifier.weight(1f)) { tab = 1 }
            SubTabChip(strings.discountTab, tab == 2, Modifier.weight(1f)) { tab = 2 }
        }

        when (tab) {
            0 -> {
                val res = FinanceEngine.compoundInterest(
                    principal = principal.toDoubleOrNull() ?: 0.0,
                    monthlyContribution = monthlyContrib.toDoubleOrNull() ?: 0.0,
                    annualRatePercent = annualRate.toDoubleOrNull() ?: 0.0,
                    years = years.toDoubleOrNull() ?: 0.0
                )
                onResultChanged(
                    fmt(res.finalAmount),
                    "${strings.finalAmount}: ${fmt(res.finalAmount)}\n${strings.totalDeposited}: ${fmt(res.totalDeposited)}\n${strings.totalInterest}: ${fmt(res.totalInterest)}"
                )

                FinanceResultCard(
                    heroLabel = strings.finalAmount,
                    heroValue = fmt(res.finalAmount),
                    rows = listOf(
                        strings.totalDeposited to fmt(res.totalDeposited),
                        strings.totalInterest to "+${fmt(res.totalInterest)}"
                    )
                )

                BrandNumberField(strings.principal, principal) { principal = it }
                BrandNumberField(strings.monthlyContribution, monthlyContrib) { monthlyContrib = it }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField(strings.annualRate, annualRate, Modifier.weight(1f)) { annualRate = it }
                    BrandNumberField(strings.years, years, Modifier.weight(1f)) { years = it }
                }
            }

            1 -> {
                val res = FinanceEngine.loanPayment(
                    loanAmount = loanAmount.toDoubleOrNull() ?: 0.0,
                    annualRatePercent = loanRate.toDoubleOrNull() ?: 0.0,
                    termMonths = (loanMonths.toIntOrNull() ?: 1).coerceAtLeast(1)
                )
                onResultChanged(
                    fmt(res.monthlyPayment),
                    "${strings.monthlyPayment}: ${fmt(res.monthlyPayment)}\n${strings.totalPayment}: ${fmt(res.totalPayment)}\n${strings.totalInterest}: ${fmt(res.totalInterest)}"
                )

                FinanceResultCard(
                    heroLabel = strings.monthlyPayment,
                    heroValue = fmt(res.monthlyPayment),
                    rows = listOf(
                        strings.totalPayment to fmt(res.totalPayment),
                        strings.totalInterest to fmt(res.totalInterest)
                    )
                )

                BrandNumberField(strings.loanAmount, loanAmount) { loanAmount = it }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField(strings.annualRate, loanRate, Modifier.weight(1f)) { loanRate = it }
                    BrandNumberField(strings.termMonths, loanMonths, Modifier.weight(1f)) { loanMonths = it }
                }
            }

            else -> {
                val res = FinanceEngine.discountAndTax(
                    originalPrice = originalPrice.toDoubleOrNull() ?: 0.0,
                    discountPercent = discountPct.toDoubleOrNull() ?: 0.0,
                    taxOrTipPercent = taxPct.toDoubleOrNull() ?: 0.0
                )
                onResultChanged(
                    fmt(res.finalPrice),
                    "${strings.finalPrice}: ${fmt(res.finalPrice)}\n${strings.youSave}: ${fmt(res.savings)}\n${strings.taxAmount}: ${fmt(res.taxOrTip)}"
                )

                FinanceResultCard(
                    heroLabel = strings.finalPrice,
                    heroValue = fmt(res.finalPrice),
                    rows = listOf(
                        strings.youSave to "−${fmt(res.savings)}",
                        strings.taxAmount to "+${fmt(res.taxOrTip)}"
                    )
                )

                BrandNumberField(strings.originalPrice, originalPrice) { originalPrice = it }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField(strings.discountPct, discountPct, Modifier.weight(1f)) { discountPct = it }
                    BrandNumberField(strings.taxOrTipPct, taxPct, Modifier.weight(1f)) { taxPct = it }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FinanceResultCard(
    heroLabel: String,
    heroValue: String,
    rows: List<Pair<String, String>>
) {
    val colors = LocalRossColors.current
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = colors.bg2,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = heroLabel.uppercase(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = colors.muted
            )
            Text(
                text = heroValue,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = colors.accentText,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
            rows.forEach { (k, v) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(k, fontFamily = InterFamily, fontSize = 13.sp, color = colors.muted)
                    Text(
                        v,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.fg
                    )
                }
            }
        }
    }
}

@Composable
internal fun BrandNumberField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onValueChange: (String) -> Unit
) {
    val colors = LocalRossColors.current
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' || it == '-' }
            onValueChange(filtered)
        },
        label = { Text(label, fontFamily = InterFamily, fontSize = 12.sp) },
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = colors.fg
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(13.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colors.accent,
            unfocusedBorderColor = colors.line,
            focusedLabelColor = colors.accentText,
            unfocusedLabelColor = colors.muted,
            cursorColor = colors.accent
        ),
        modifier = modifier.fillMaxWidth()
    )
}
