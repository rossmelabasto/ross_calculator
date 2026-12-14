package com.rossmel.calculator.engine

import kotlin.math.pow

data class CompoundResult(
    val finalAmount: Double,
    val totalDeposited: Double,
    val totalInterest: Double
)

data class LoanResult(
    val monthlyPayment: Double,
    val totalPayment: Double,
    val totalInterest: Double
)

data class DiscountResult(
    val savings: Double,
    val subtotalAfterDiscount: Double,
    val taxOrTip: Double,
    val finalPrice: Double
)

object FinanceEngine {

    fun compoundInterest(
        principal: Double,
        monthlyContribution: Double,
        annualRatePercent: Double,
        years: Double,
        compoundsPerYear: Int = 12
    ): CompoundResult {
        val p = principal.coerceAtLeast(0.0)
        val c = monthlyContribution.coerceAtLeast(0.0)
        val y = years.coerceAtLeast(0.0)
        val r = annualRatePercent / 100.0
        val n = compoundsPerYear.coerceAtLeast(1).toDouble()
        val totalDeposited = p + c * 12.0 * y

        if (y == 0.0) {
            return CompoundResult(p, p, 0.0)
        }
        if (r == 0.0) {
            return CompoundResult(totalDeposited, totalDeposited, 0.0)
        }

        val principalFuture = p * (1.0 + r / n).pow(n * y)
        // Monthly contributions compounded monthly (effective monthly rate)
        val effectiveMonthlyRate = (1.0 + r / n).pow(n / 12.0) - 1.0
        val months = y * 12.0
        val contribFuture = if (effectiveMonthlyRate == 0.0) {
            c * months
        } else {
            c * (((1.0 + effectiveMonthlyRate).pow(months) - 1.0) / effectiveMonthlyRate)
        }
        val finalAmount = principalFuture + contribFuture
        return CompoundResult(
            finalAmount = finalAmount,
            totalDeposited = totalDeposited,
            totalInterest = finalAmount - totalDeposited
        )
    }

    fun loanPayment(
        loanAmount: Double,
        annualRatePercent: Double,
        termMonths: Int
    ): LoanResult {
        val p = loanAmount.coerceAtLeast(0.0)
        val m = termMonths.coerceAtLeast(1)
        val monthlyRate = (annualRatePercent / 100.0) / 12.0
        val payment = if (monthlyRate == 0.0) {
            p / m
        } else {
            val factor = (1.0 + monthlyRate).pow(m)
            p * (monthlyRate * factor) / (factor - 1.0)
        }
        val total = payment * m
        return LoanResult(
            monthlyPayment = payment,
            totalPayment = total,
            totalInterest = total - p
        )
    }

    fun discountAndTax(
        originalPrice: Double,
        discountPercent: Double,
        taxOrTipPercent: Double
    ): DiscountResult {
        val price = originalPrice.coerceAtLeast(0.0)
        val savings = price * (discountPercent / 100.0)
        val discounted = (price - savings).coerceAtLeast(0.0)
        val tax = discounted * (taxOrTipPercent / 100.0)
        return DiscountResult(
            savings = savings,
            subtotalAfterDiscount = discounted,
            taxOrTip = tax,
            finalPrice = discounted + tax
        )
    }
}
