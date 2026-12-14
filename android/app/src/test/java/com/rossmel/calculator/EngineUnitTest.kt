package com.rossmel.calculator

import com.rossmel.calculator.data.AppUpdater
import com.rossmel.calculator.data.ReleaseInfo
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.LocalDate

class EngineUnitTest {

    // 1 & 2. Basic + Scientific MathEngine
    @Test
    fun mathEngine_exactDecimalAndPercentages() {
        assertEquals("0.3", MathEngine.evaluateFormatted("0.1+0.2"))
        assertEquals("0.01", MathEngine.evaluateFormatted("0.1*0.1"))
        assertEquals("110", MathEngine.evaluateFormatted("100+10%"))
        assertEquals("170", MathEngine.evaluateFormatted("200-15%"))
        assertEquals("115.5", MathEngine.evaluateFormatted("100+10%+5%"))
        assertEquals("10", MathEngine.evaluateFormatted("50*20%"))
        assertEquals("0.1", MathEngine.evaluateFormatted("10%"))
        assertEquals("-25", MathEngine.evaluateFormatted("-5^2"))
        assertEquals("25", MathEngine.evaluateFormatted("(-5)^2"))
        assertEquals("0.125", MathEngine.evaluateFormatted("2^-3"))
    }

    @Test
    fun mathEngine_implicitMultiplicationScientificAndEdgeCases() {
        assertEquals("14", MathEngine.evaluateFormatted("2(3+4)"))
        assertEquals("45", MathEngine.evaluateFormatted("(2+3)(4+5)"))
        assertEquals("1", MathEngine.evaluateFormatted("0!"))
        assertEquals("120", MathEngine.evaluateFormatted("5!"))
        assertEquals("1", MathEngine.evaluateFormatted("sin(90)", isRadian = false))
        assertEquals("0", MathEngine.evaluateFormatted("cos(90)", isRadian = false))
        assertEquals("0.5", MathEngine.evaluateFormatted("sin(30)", isRadian = false))
        assertEquals("30", MathEngine.evaluateFormatted("sin⁻¹(0.5)", isRadian = false))
        assertEquals("45", MathEngine.evaluateFormatted("tan⁻¹(1)", isRadian = false))
        assertEquals("512", MathEngine.evaluateFormatted("2^3^2"))
        assertEquals("6", MathEngine.evaluateFormatted("2√(9)"))
        assertEquals("3", MathEngine.evaluateFormatted("∛(27)"))
        assertEquals("1", MathEngine.evaluateFormatted("10mod3"))
        assertEquals("3", MathEngine.evaluateFormatted("log2(8)"))
        assertEquals("20", MathEngine.evaluateFormatted("2ANS", ans = BigDecimal("10")))

        // Domain errors must fail cleanly (return null in evaluateFormatted)
        assertNull(MathEngine.evaluateFormatted("1/0"))
        assertNull(MathEngine.evaluateFormatted("√(-4)"))
        assertNull(MathEngine.evaluateFormatted("ln(0)"))
        assertNull(MathEngine.evaluateFormatted("tan(90)", isRadian = false))
    }

    // 3. Unit Converter (all 12 categories sanity + edge cases)
    @Test
    fun unitEngine_allCategoriesAndEdgeCases() {
        assertEquals(12, UnitEngine.categories.size)
        UnitEngine.categories.forEach { cat ->
            val from = cat.units.firstOrNull { it.id == cat.defaultFromId }
            val to = cat.units.firstOrNull { it.id == cat.defaultToId }
            assertNotNull("Default from missing in ${cat.id}", from)
            assertNotNull("Default to missing in ${cat.id}", to)
            // Round-trip conversion must recover original value
            val forward = UnitEngine.convert(42.5, cat, from!!, to!!)
            val back = UnitEngine.convert(forward, cat, to, from)
            assertEquals("Round-trip failed in ${cat.id}", 42.5, back, 1e-6)
        }

        val length = UnitEngine.categories.first { it.id == "length" }
        assertEquals(
            30.48,
            UnitEngine.convert(1.0, length, length.units.first { it.id == "ft" }, length.units.first { it.id == "cm" }),
            1e-6
        )

        val temp = UnitEngine.categories.first { it.id == "temperature" }
        val c = temp.units.first { it.id == "c" }
        val f = temp.units.first { it.id == "f" }
        val k = temp.units.first { it.id == "k" }
        assertEquals(212.0, UnitEngine.convert(100.0, temp, c, f), 1e-6)
        assertEquals(-40.0, UnitEngine.convert(-40.0, temp, c, f), 1e-6)
        assertEquals(273.15, UnitEngine.convert(0.0, temp, c, k), 1e-6)

        val data = UnitEngine.categories.first { it.id == "data" }
        assertEquals(
            1024.0,
            UnitEngine.convert(1.0, data, data.units.first { it.id == "GB" }, data.units.first { it.id == "MB" }),
            1e-6
        )
    }

    // 4. Programmer Mode
    @Test
    fun programmerEngine_basesWordSizesAndBitOps() {
        assertEquals("FF", ProgrammerEngine.format(255L, Radix.HEX, WordSize.DWORD))
        assertEquals("1111 1111", ProgrammerEngine.format(255L, Radix.BIN, WordSize.DWORD))
        assertEquals("377", ProgrammerEngine.format(255L, Radix.OCT, WordSize.DWORD))
        // Signed 8-bit overflow: 127 + 1 = -128 (0x80)
        assertEquals(-128L, ProgrammerEngine.applyBinary(127L, 1L, BitOp.ADD, WordSize.BYTE))
        assertEquals("80", ProgrammerEngine.format(-128L, Radix.HEX, WordSize.BYTE))
        assertEquals(2L, ProgrammerEngine.applyBinary(6L, 3L, BitOp.AND, WordSize.DWORD))
        assertEquals(7L, ProgrammerEngine.applyBinary(6L, 3L, BitOp.OR, WordSize.DWORD))
        assertEquals(5L, ProgrammerEngine.applyBinary(6L, 3L, BitOp.XOR, WordSize.DWORD))
        assertEquals(16L, ProgrammerEngine.applyBinary(2L, 3L, BitOp.LSH, WordSize.DWORD))
        assertEquals(4L, ProgrammerEngine.applyBinary(16L, 2L, BitOp.RSH, WordSize.DWORD))
        assertNull(ProgrammerEngine.applyBinary(10L, 0L, BitOp.DIV, WordSize.DWORD))
        assertNull(ProgrammerEngine.applyBinary(10L, 0L, BitOp.MOD, WordSize.DWORD))
    }

    // 5. Finance Engine
    @Test
    fun financeEngine_compoundLoanAndDiscount() {
        val comp = FinanceEngine.compoundInterest(1000.0, 0.0, 10.0, 1.0, compoundsPerYear = 1)
        assertEquals(1100.0, comp.finalAmount, 1e-6)
        assertEquals(100.0, comp.totalInterest, 1e-6)

        val compZero = FinanceEngine.compoundInterest(1000.0, 100.0, 0.0, 2.0)
        assertEquals(3400.0, compZero.finalAmount, 1e-6)
        assertEquals(0.0, compZero.totalInterest, 1e-6)

        val loanZero = FinanceEngine.loanPayment(12000.0, 0.0, 12)
        assertEquals(1000.0, loanZero.monthlyPayment, 1e-6)

        val loan12 = FinanceEngine.loanPayment(10000.0, 12.0, 12)
        assertEquals(888.49, loan12.monthlyPayment, 0.01)

        val disc = FinanceEngine.discountAndTax(200.0, 25.0, 10.0)
        assertEquals(50.0, disc.savings, 1e-6)
        assertEquals(15.0, disc.taxOrTip, 1e-6)
        assertEquals(165.0, disc.finalPrice, 1e-6)
    }

    // 6. Graphing 2D
    @Test
    fun mathEngine_graphCompileAndEval() {
        val poly = MathEngine.compileForGraph("x^2 - 4").getOrThrow()
        assertEquals(0.0, MathEngine.evalDouble(poly, 2.0), 1e-9)
        assertEquals(-4.0, MathEngine.evalDouble(poly, 0.0), 1e-9)

        val asym = MathEngine.compileForGraph("1/x").getOrThrow()
        assertTrue(MathEngine.evalDouble(asym, 0.0).isNaN())
        assertEquals(0.5, MathEngine.evalDouble(asym, 2.0), 1e-9)
    }

    // 7. Matrices & Equations
    @Test
    fun matrixAndEquations_2x2_3x3_4x4_andComplexRoots() {
        // 2x2 determinant & inverse
        val a2 = arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(3.0, 4.0))
        assertEquals(-2.0, MatrixEquationEngine.determinant(a2), 1e-9)
        val inv2 = MatrixEquationEngine.inverse(a2)!!
        val prod2 = MatrixEquationEngine.multiply(a2, inv2)
        assertEquals(1.0, prod2[0][0], 1e-8)
        assertEquals(0.0, prod2[0][1], 1e-8)
        assertEquals(0.0, prod2[1][0], 1e-8)
        assertEquals(1.0, prod2[1][1], 1e-8)

        // 3x3 inverse verification: A * A^-1 == I
        val a3 = arrayOf(
            doubleArrayOf(2.0, -1.0, 0.0),
            doubleArrayOf(-1.0, 2.0, -1.0),
            doubleArrayOf(0.0, -1.0, 2.0)
        )
        assertEquals(4.0, MatrixEquationEngine.determinant(a3), 1e-8)
        val inv3 = MatrixEquationEngine.inverse(a3)!!
        val prod3 = MatrixEquationEngine.multiply(a3, inv3)
        for (i in 0..2) for (j in 0..2) {
            assertEquals(if (i == j) 1.0 else 0.0, prod3[i][j], 1e-8)
        }

        // Singular matrix has no inverse
        val singular = arrayOf(doubleArrayOf(1.0, 2.0), doubleArrayOf(2.0, 4.0))
        assertNull(MatrixEquationEngine.inverse(singular))

        // Quadratic real & complex roots
        val quadReal = MatrixEquationEngine.solveQuadratic(1.0, -5.0, 6.0)
        assertTrue(quadReal.any { it.contains("3") } && quadReal.any { it.contains("2") })

        val quadComplex = MatrixEquationEngine.solveQuadratic(1.0, 2.0, 5.0)
        assertTrue(quadComplex.any { it.contains("-1 + 2i") })
        assertTrue(quadComplex.any { it.contains("-1 − 2i") })

        // 3x3 linear system
        val sys3 = MatrixEquationEngine.solveLinearSystem(
            arrayOf(
                doubleArrayOf(1.0, 1.0, 1.0),
                doubleArrayOf(0.0, 2.0, 5.0),
                doubleArrayOf(2.0, 5.0, -1.0)
            ),
            doubleArrayOf(6.0, -4.0, 27.0)
        )
        assertNotNull(sys3)
        assertEquals(5.0, sys3!![0], 1e-8)
        assertEquals(3.0, sys3[1], 1e-8)
        assertEquals(-2.0, sys3[2], 1e-8)
    }

    // 8. Date Engine
    @Test
    fun dateEngine_leapYearReversedAndBirthday() {
        val leap = DateEngine.difference(LocalDate.of(2024, 2, 1), LocalDate.of(2024, 3, 1))
        assertEquals(29L, leap.totalDays)

        // Reversed order must still yield positive difference
        val rev = DateEngine.difference(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 1, 1))
        assertEquals(30L, rev.totalDays)

        val added = DateEngine.addOrSubtract(LocalDate.of(2026, 1, 15), true, 1, 2, 1, 3)
        assertEquals(LocalDate.of(2027, 3, 25), added)

        // Leap day birthday on non-leap year must not crash
        val age = DateEngine.calculateAge(
            birthDate = LocalDate.of(2000, 2, 29),
            today = LocalDate.of(2026, 12, 14),
            isSpanish = true
        )
        assertEquals(26, age.years)
        assertTrue(age.daysUntilNextBirthday in 1..366)
    }

    // 9. Statistics Engine
    @Test
    fun statisticsEngine_singleMultimodalAndNegatives() {
        val s = StatisticsEngine.analyze(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))!!
        assertEquals(5.0, s.mean, 1e-9)
        assertEquals(4.5, s.median, 1e-9)
        assertEquals(listOf(4.0), s.modes)
        assertEquals(2.0, s.stdDevPop, 1e-9)

        val single = StatisticsEngine.analyze(listOf(42.0))!!
        assertEquals(42.0, single.mean, 1e-9)
        assertNull(single.stdDevSample)
        assertTrue(single.modes.isEmpty())

        val multi = StatisticsEngine.analyze(listOf(-5.0, -5.0, 0.0, 5.0, 5.0))!!
        assertEquals(0.0, multi.mean, 1e-9)
        assertEquals(listOf(-5.0, 5.0), multi.modes)
        assertEquals(10.0, multi.range, 1e-9)
    }

    // 10. Updater SemVer & versionCode comparison
    @Test
    fun appUpdater_versionComparisons() {
        assertTrue(AppUpdater.compareSemVer("v2.2.0", "2.1.0") > 0)
        assertTrue(AppUpdater.compareSemVer("2.1.10", "2.1.2") > 0)
        assertEquals(0, AppUpdater.compareSemVer("v2.1.0", "2.1.0"))
        assertTrue(AppUpdater.compareSemVer("1.9.9", "2.0.0") < 0)

        val newerByCode = ReleaseInfo(versionCode = 4, versionName = "2.1.0", apkUrl = "https://x/a.apk", notes = "")
        assertTrue(AppUpdater.isNewer(newerByCode, localCode = 3, localName = "2.1.0"))

        val sameByCode = ReleaseInfo(versionCode = 3, versionName = "2.2.0", apkUrl = "https://x/a.apk", notes = "")
        assertFalse(AppUpdater.isNewer(sameByCode, localCode = 3, localName = "2.1.0"))
    }
}
