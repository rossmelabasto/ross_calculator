package com.rossmel.calculator.engine

import kotlin.math.sqrt

data class StatisticsResult(
    val count: Int,
    val sum: Double,
    val mean: Double,
    val median: Double,
    val modes: List<Double>,
    val min: Double,
    val max: Double,
    val range: Double,
    val variancePop: Double,
    val stdDevPop: Double,
    val varianceSample: Double?,
    val stdDevSample: Double?,
    val q1: Double,
    val q2: Double,
    val q3: Double,
    val iqr: Double
)

object StatisticsEngine {

    fun analyze(values: List<Double>): StatisticsResult? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val n = sorted.size
        val sum = sorted.sum()
        val mean = sum / n
        val median = medianOf(sorted)
        val min = sorted.first()
        val max = sorted.last()
        val range = max - min

        // Mode(s)
        val freq = sorted.groupingBy { it }.eachCount()
        val maxFreq = freq.values.maxOrNull() ?: 1
        val modes = if (maxFreq > 1) {
            freq.filterValues { it == maxFreq }.keys.sorted()
        } else {
            emptyList()
        }

        val sqDiffSum = sorted.sumOf { (it - mean) * (it - mean) }
        val varPop = sqDiffSum / n
        val sdPop = sqrt(varPop)
        val varSample = if (n > 1) sqDiffSum / (n - 1) else null
        val sdSample = varSample?.let { sqrt(it) }

        val lowerHalf = sorted.subList(0, n / 2)
        val upperHalf = sorted.subList(if (n % 2 == 0) n / 2 else n / 2 + 1, n)
        val q1 = if (lowerHalf.isNotEmpty()) medianOf(lowerHalf) else median
        val q3 = if (upperHalf.isNotEmpty()) medianOf(upperHalf) else median

        return StatisticsResult(
            count = n,
            sum = sum,
            mean = mean,
            median = median,
            modes = modes,
            min = min,
            max = max,
            range = range,
            variancePop = varPop,
            stdDevPop = sdPop,
            varianceSample = varSample,
            stdDevSample = sdSample,
            q1 = q1,
            q2 = median,
            q3 = q3,
            iqr = q3 - q1
        )
    }

    private fun medianOf(sorted: List<Double>): Double {
        val n = sorted.size
        return if (n % 2 == 1) sorted[n / 2] else (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
    }
}
