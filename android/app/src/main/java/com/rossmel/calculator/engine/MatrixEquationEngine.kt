package com.rossmel.calculator.engine

import kotlin.math.abs
import kotlin.math.sqrt

object MatrixEquationEngine {

    private const val EPS = 1e-10

    fun add(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { i -> DoubleArray(n) { j -> a[i][j] + b[i][j] } }
    }

    fun subtract(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { i -> DoubleArray(n) { j -> a[i][j] - b[i][j] } }
    }

    fun multiply(a: Array<DoubleArray>, b: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { i ->
            DoubleArray(n) { j ->
                var sum = 0.0
                for (k in 0 until n) sum += a[i][k] * b[k][j]
                clean(sum)
            }
        }
    }

    fun transpose(a: Array<DoubleArray>): Array<DoubleArray> {
        val n = a.size
        return Array(n) { i -> DoubleArray(n) { j -> a[j][i] } }
    }

    fun trace(a: Array<DoubleArray>): Double {
        var sum = 0.0
        for (i in a.indices) sum += a[i][i]
        return clean(sum)
    }

    fun determinant(a: Array<DoubleArray>): Double {
        val n = a.size
        val m = Array(n) { i -> a[i].copyOf() }
        var det = 1.0
        for (col in 0 until n) {
            var pivot = col
            for (row in col + 1 until n) {
                if (abs(m[row][col]) > abs(m[pivot][col])) pivot = row
            }
            if (abs(m[pivot][col]) < EPS) return 0.0
            if (pivot != col) {
                val tmp = m[col]
                m[col] = m[pivot]
                m[pivot] = tmp
                det = -det
            }
            det *= m[col][col]
            for (row in col + 1 until n) {
                val factor = m[row][col] / m[col][col]
                for (k in col until n) {
                    m[row][k] -= factor * m[col][k]
                }
            }
        }
        return clean(det)
    }

    fun inverse(a: Array<DoubleArray>): Array<DoubleArray>? {
        val n = a.size
        val aug = Array(n) { i ->
            DoubleArray(2 * n) { j ->
                when {
                    j < n -> a[i][j]
                    j - n == i -> 1.0
                    else -> 0.0
                }
            }
        }
        for (col in 0 until n) {
            var pivot = col
            for (row in col + 1 until n) {
                if (abs(aug[row][col]) > abs(aug[pivot][col])) pivot = row
            }
            if (abs(aug[pivot][col]) < EPS) return null
            if (pivot != col) {
                val tmp = aug[col]
                aug[col] = aug[pivot]
                aug[pivot] = tmp
            }
            val diag = aug[col][col]
            for (k in 0 until 2 * n) aug[col][k] /= diag
            for (row in 0 until n) {
                if (row != col) {
                    val factor = aug[row][col]
                    for (k in 0 until 2 * n) {
                        aug[row][k] -= factor * aug[col][k]
                    }
                }
            }
        }
        return Array(n) { i -> DoubleArray(n) { j -> clean(aug[i][j + n]) } }
    }

    fun solveLinear(a: Double, b: Double): String? {
        if (abs(a) < EPS) return null
        val x = clean(-b / a)
        return "x = ${formatNum(x)}"
    }

    fun solveQuadratic(a: Double, b: Double, c: Double): List<String> {
        if (abs(a) < EPS) {
            val lin = solveLinear(b, c)
            return if (lin != null) listOf(lin) else emptyList()
        }
        val disc = b * b - 4.0 * a * c
        return when {
            disc > EPS -> {
                val s = sqrt(disc)
                val x1 = clean((-b + s) / (2.0 * a))
                val x2 = clean((-b - s) / (2.0 * a))
                listOf("Δ = ${formatNum(disc)}", "x₁ = ${formatNum(x1)}", "x₂ = ${formatNum(x2)}")
            }
            abs(disc) <= EPS -> {
                val x = clean(-b / (2.0 * a))
                listOf("Δ = 0", "x₁ = x₂ = ${formatNum(x)}")
            }
            else -> {
                val real = clean(-b / (2.0 * a))
                val imag = clean(sqrt(-disc) / (2.0 * a))
                listOf(
                    "Δ = ${formatNum(disc)}",
                    "x₁ = ${formatNum(real)} + ${formatNum(imag)}i",
                    "x₂ = ${formatNum(real)} − ${formatNum(imag)}i"
                )
            }
        }
    }

    /**
     * Solves Ax = b via Gaussian elimination with partial pivoting (supports 2x2, 3x3, etc.).
     */
    fun solveLinearSystem(a: Array<DoubleArray>, b: DoubleArray): DoubleArray? {
        val n = a.size
        val aug = Array(n) { i ->
            DoubleArray(n + 1) { j -> if (j < n) a[i][j] else b[i] }
        }
        for (col in 0 until n) {
            var pivot = col
            for (row in col + 1 until n) {
                if (abs(aug[row][col]) > abs(aug[pivot][col])) pivot = row
            }
            if (abs(aug[pivot][col]) < EPS) return null
            if (pivot != col) {
                val tmp = aug[col]
                aug[col] = aug[pivot]
                aug[pivot] = tmp
            }
            val diag = aug[col][col]
            for (k in col..n) aug[col][k] /= diag
            for (row in 0 until n) {
                if (row != col) {
                    val factor = aug[row][col]
                    for (k in col..n) aug[row][k] -= factor * aug[col][k]
                }
            }
        }
        return DoubleArray(n) { i -> clean(aug[i][n]) }
    }

    private fun clean(v: Double): Double = if (abs(v) < EPS) 0.0 else v

    fun formatNum(v: Double): String {
        val c = clean(v)
        return if (c == c.toLong().toDouble()) {
            c.toLong().toString()
        } else {
            String.format(java.util.Locale.US, "%.4f", c).trimEnd('0').trimEnd('.')
        }
    }
}
