package com.rossmel.calculator

import com.rossmel.calculator.engine.BitOp
import com.rossmel.calculator.engine.DateEngine
import com.rossmel.calculator.engine.FinanceEngine
import com.rossmel.calculator.engine.MathEngine
import com.rossmel.calculator.engine.MatrixEquationEngine
import com.rossmel.calculator.engine.ProgrammerEngine
import com.rossmel.calculator.engine.Radix
import com.rossmel.calculator.engine.StatisticsEngine
import com.rossmel.calculator.engine.UnitEngine
import com.rossmel.calculator.engine.WordSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EngineUnitTest {

    @Test
    fun mathEngine_exactDecimalAndPercentages() {
        assertEquals("0.3", MathEngine.evaluateFormatted("0.1+0.2"))
        assertEquals("110", MathEngine.evaluateFormatted("100+10%"))
        assertEquals("170", MathEngine.evaluateFormatted("200-15%"))
        assertEquals("10", MathEngine.evaluateFormatted("50*20%"))
        assertEquals("0.1", MathEngine.evaluateFormatted("10%"))
    }

    @Test
    fun mathEngine_implicitMultiplicationAndScientific() {
        assertEquals("14", MathEngine.evaluateFormatted("2(3+4)"))
        assertEquals("45", MathEngine.evaluateFormatted("(2+3)(4+5)"))
        assertEquals("120", MathEngine.evaluateFormatted("5!"))
        assertEquals("1", MathEngine.evaluateFormatted("sin(90)", isRadian = false))
        assertEquals("0", MathEngine.evaluateFormatted("cos(90)", isRadian = false))
        assertEquals("0.5", MathEngine.evaluateFormatted("sin(30)", isRadian = false))
        assertEquals("512", MathEngine.evaluateFormatted("2^3^2"))
        assertEquals("6", MathEngine.evaluateFormatted("2√(9)"))
    }

    @Test
    fun mathEngine_graphCompileAndEval() {
        val node = MathEngine.compileForGraph("x^2 - 4").getOrThrow()
        assertEquals(0.0, MathEngine.evalDouble(node, 2.0), 1e-9)
        assertEquals(-4.0, MathEngine.evalDouble(node, 0.0), 1e-9)
    }

    @Test
    fun unitEngine_conversions() {
        val length = UnitEngine.categories.first { it.id == "length" }
        val ft = length.units.first { it.id == "ft" }
        val cm = length.units.first { it.id == "cm" }
        assertEquals(30.48, UnitEngine.convert(1.0, length, ft, cm), 1e-6)

        val temp = UnitEngine.categories.first { it.id == "temperature" }
        val c = temp.units.first { it.id == "c" }
        val f = temp.units.first { it.id == "f" }
        assertEquals(212.0, UnitEngine.convert(100.0, temp, c, f), 1e-6)
    }

    @Test
    fun programmerEngine_basesAndBitOps() {
        assertEquals("FF", ProgrammerEngine.format(255L, Radix.HEX, WordSize.DWORD))
        assertEquals("1111 1111", ProgrammerEngine.format(255L, Radix.BIN, WordSize.DWORD))
        assertEquals(2L, ProgrammerEngine.applyBinary(6L, 3L, BitOp.AND, WordSize.DWORD))
        assertEquals(5L, ProgrammerEngine.applyBinary(6L, 3L, BitOp.XOR, WordSize.DWORD))
        assertEquals(16L, ProgrammerEngine.applyBinary(2L, 3L, BitOp.LSH, WordSize.DWORD))
    }

    @Test
    fun financeEngine_loanAndDiscount() {
        val loan = FinanceEngine.loanPayment(12000.0, 0.0, 12)
        assertEquals(1000.0, loan.monthlyPayment, 1e-6)

        val disc = FinanceEngine.discountAndTax(200.0, 25.0, 10.0)
        assertEquals(50.0, disc.savings, 1e-6)
        assertEquals(165.0, disc.finalPrice, 1e-6)
    }

    @Test
    fun matrixAndEquations_correctness() {
        val a = arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))
        assertEquals(-2.0, MatrixEquationEngine.determinant(a), 1e-9)
        val inv = MatrixEquationEngine.inverse(a)
        assertNotNull(inv)
        assertEquals(-2.0, inv!![0][0], 1e-9)
        assertEquals(1.0, inv[0][1], 1e-9)

        val singular = arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(2.0, 4.0))
        assertNull(MatrixEquationEngine.inverse(singular))

        val quad = MatrixEquationEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertTrue(quad.any { it.contains("3") } && quad.any { it.contains("2") })

        val sys = MatrixEquationEngine.solveLinearSystem(
            arrayOf(doubleArrayOf(2.0, 1.0), doubleArrayOf(1.0, -1.0)),
            doubleArrayOf(5.0, 1.0)
        )
        assertNotNull(sys)
        assertEquals(2.0, sys!![0], 1e-9)
        assertEquals(1.0, sys[1], 1e-9)
    }

    @Test
    fun dateAndStatistics_correctness() {
        val diff = DateEngine.difference(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))
        assertEquals(30L, diff.totalDays)

        val stats = StatisticsEngine.analyze(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))
        assertNotNull(stats)
        assertEquals(5.0, stats!!.mean, 1e-9)
        assertEquals(4.5, stats.median, 1e-9)
        assertEquals(listOf(4.0), stats.modes)
        assertEquals(2.0, stats.stdDevPop, 1e-9)
    }
}
