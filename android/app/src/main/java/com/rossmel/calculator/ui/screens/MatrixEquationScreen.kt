package com.rossmel.calculator.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rossmel.calculator.engine.MatrixEquationEngine
import com.rossmel.calculator.i18n.LocalStrings
import com.rossmel.calculator.ui.theme.InterFamily
import com.rossmel.calculator.ui.theme.JetBrainsMonoFamily
import com.rossmel.calculator.ui.theme.LocalRossColors

@Composable
fun MatrixEquationScreen(
    onResultChanged: (copyValue: String, shareText: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var mainTab by rememberSaveable { mutableIntStateOf(0) } // 0=Matrices, 1=Equations

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SubTabChip(strings.matricesTab, mainTab == 0, Modifier.weight(1f)) { mainTab = 0 }
            SubTabChip(strings.equationsTab, mainTab == 1, Modifier.weight(1f)) { mainTab = 1 }
        }

        if (mainTab == 0) {
            MatrixSection(onResultChanged)
        } else {
            EquationSection(onResultChanged)
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun MatrixSection(
    onResultChanged: (String, String) -> Unit
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var size by rememberSaveable { mutableIntStateOf(2) }
    var op by rememberSaveable { mutableStateOf("A×B") }
    // Store up to 4x4 flattened (16 cells)
    val cellsA = remember {
        mutableStateListOf(
            "1", "2", "0", "0",
            "3", "4", "0", "0",
            "0", "0", "1", "0",
            "0", "0", "0", "1"
        )
    }
    val cellsB = remember {
        mutableStateListOf(
            "2", "0", "0", "0",
            "1", "2", "0", "0",
            "0", "0", "1", "0",
            "0", "0", "0", "1"
        )
    }

    fun readMatrix(flat: List<String>, n: Int): Array<DoubleArray> =
        Array(n) { r -> DoubleArray(n) { c -> flat[r * 4 + c].toDoubleOrNull() ?: 0.0 } }

    val matA = readMatrix(cellsA, size)
    val matB = readMatrix(cellsB, size)
    val needsB = op in listOf("A+B", "A−B", "A×B")

    val ops = listOf("A+B", "A−B", "A×B", "Det(A)", "Aᵀ", "A⁻¹", strings.trace)

    // Size selector
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        listOf(2, 3, 4).forEach { n ->
            SubTabChip("${n}×${n}", size == n, Modifier.weight(1f)) { size = n }
        }
    }

    // Operation selector
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ops.forEach { o ->
            SubTabChip(o, op == o) { op = o }
        }
    }

    // Compute result
    val resultScalar: String?
    val resultMatrix: Array<DoubleArray>?
    var errorMsg: String? = null

    when (op) {
        "A+B" -> { resultMatrix = MatrixEquationEngine.add(matA, matB); resultScalar = null }
        "A−B" -> { resultMatrix = MatrixEquationEngine.subtract(matA, matB); resultScalar = null }
        "A×B" -> { resultMatrix = MatrixEquationEngine.multiply(matA, matB); resultScalar = null }
        "Aᵀ" -> { resultMatrix = MatrixEquationEngine.transpose(matA); resultScalar = null }
        "A⁻¹" -> {
            val inv = MatrixEquationEngine.inverse(matA)
            resultMatrix = inv
            resultScalar = null
            if (inv == null) errorMsg = strings.singularMatrix
        }
        "Det(A)" -> {
            resultMatrix = null
            resultScalar = "det(A) = ${MatrixEquationEngine.formatNum(MatrixEquationEngine.determinant(matA))}"
        }
        else -> {
            resultMatrix = null
            resultScalar = "${strings.trace}(A) = ${MatrixEquationEngine.formatNum(MatrixEquationEngine.trace(matA))}"
        }
    }

    val formattedResultText = when {
        errorMsg != null -> errorMsg
        resultScalar != null -> resultScalar
        resultMatrix != null -> resultMatrix.joinToString("\n") { row ->
            "[ " + row.joinToString("  ") { MatrixEquationEngine.formatNum(it) } + " ]"
        }
        else -> ""
    }
    onResultChanged(formattedResultText, "$op:\n$formattedResultText")

    // Result card
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = colors.bg2,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "${strings.resultLabel} ($op)".uppercase(),
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = colors.muted
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = formattedResultText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (resultScalar != null) 22.sp else 16.sp,
                color = if (errorMsg != null) colors.danger else colors.accentText
            )
        }
    }

    // Matrix A grid
    MatrixInputGrid(title = strings.matrixA, size = size, cells = cellsA)
    if (needsB) {
        MatrixInputGrid(title = strings.matrixB, size = size, cells = cellsB)
    }
}

@Composable
private fun MatrixInputGrid(
    title: String,
    size: Int,
    cells: MutableList<String>
) {
    val colors = LocalRossColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            fontFamily = InterFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = colors.fg
        )
        for (r in 0 until size) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until size) {
                    val idx = r * 4 + c
                    OutlinedTextField(
                        value = cells[idx],
                        onValueChange = { raw ->
                            cells[idx] = raw.filter { it.isDigit() || it == '.' || it == '-' }.take(7)
                        },
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            color = colors.fg
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.line,
                            cursorColor = colors.accent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EquationSection(
    onResultChanged: (String, String) -> Unit
) {
    val colors = LocalRossColors.current
    val strings = LocalStrings.current

    var eqType by rememberSaveable { mutableIntStateOf(1) } // 0=Linear, 1=Quadratic, 2=2x2, 3=3x3

    // Quadratic / linear coeffs
    var a by rememberSaveable { mutableStateOf("1") }
    var b by rememberSaveable { mutableStateOf("-5") }
    var c by rememberSaveable { mutableStateOf("6") }

    // System 2x2 / 3x3 coeffs: up to 3 rows of 4 values (x, y, z, rhs)
    val sys = remember {
        mutableStateListOf(
            "2", "1", "0", "5",
            "1", "-1", "0", "1",
            "1", "1", "1", "6"
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        SubTabChip(strings.linearEq, eqType == 0) { eqType = 0 }
        SubTabChip(strings.quadraticEq, eqType == 1) { eqType = 1 }
        SubTabChip(strings.system2x2, eqType == 2) { eqType = 2 }
        SubTabChip(strings.system3x3, eqType == 3) { eqType = 3 }
    }

    val solutionLines: List<String> = when (eqType) {
        0 -> {
            val sol = MatrixEquationEngine.solveLinear(a.toDoubleOrNull() ?: 0.0, b.toDoubleOrNull() ?: 0.0)
            if (sol != null) listOf(sol) else listOf(strings.noUniqueSolution)
        }
        1 -> {
            val sols = MatrixEquationEngine.solveQuadratic(
                a.toDoubleOrNull() ?: 0.0,
                b.toDoubleOrNull() ?: 0.0,
                c.toDoubleOrNull() ?: 0.0
            )
            sols.ifEmpty { listOf(strings.noUniqueSolution) }
        }
        2 -> {
            val mat = Array(2) { r -> DoubleArray(2) { col -> sys[r * 4 + col].toDoubleOrNull() ?: 0.0 } }
            val rhs = DoubleArray(2) { r -> sys[r * 4 + 3].toDoubleOrNull() ?: 0.0 }
            val sol = MatrixEquationEngine.solveLinearSystem(mat, rhs)
            if (sol != null) {
                listOf(
                    "x = ${MatrixEquationEngine.formatNum(sol[0])}",
                    "y = ${MatrixEquationEngine.formatNum(sol[1])}"
                )
            } else listOf(strings.noUniqueSolution)
        }
        else -> {
            val mat = Array(3) { r -> DoubleArray(3) { col -> sys[r * 4 + col].toDoubleOrNull() ?: 0.0 } }
            val rhs = DoubleArray(3) { r -> sys[r * 4 + 3].toDoubleOrNull() ?: 0.0 }
            val sol = MatrixEquationEngine.solveLinearSystem(mat, rhs)
            if (sol != null) {
                listOf(
                    "x = ${MatrixEquationEngine.formatNum(sol[0])}",
                    "y = ${MatrixEquationEngine.formatNum(sol[1])}",
                    "z = ${MatrixEquationEngine.formatNum(sol[2])}"
                )
            } else listOf(strings.noUniqueSolution)
        }
    }

    val joined = solutionLines.joinToString("\n")
    onResultChanged(joined, joined)

    Surface(
        shape = RoundedCornerShape(13.dp),
        color = colors.bg2,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val formula = when (eqType) {
                0 -> "ax + b = 0"
                1 -> "ax² + bx + c = 0"
                2 -> "a₁x + b₁y = c₁"
                else -> "a₁x + b₁y + c₁z = d₁"
            }
            Text(formula, fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = colors.muted)
            solutionLines.forEach { line ->
                Text(
                    text = line,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = if (line == strings.noUniqueSolution) colors.danger else colors.accentText
                )
            }
        }
    }

    when (eqType) {
        0 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BrandNumberField("a", a, Modifier.weight(1f)) { a = it }
            BrandNumberField("b", b, Modifier.weight(1f)) { b = it }
        }
        1 -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            BrandNumberField("a", a, Modifier.weight(1f)) { a = it }
            BrandNumberField("b", b, Modifier.weight(1f)) { b = it }
            BrandNumberField("c", c, Modifier.weight(1f)) { c = it }
        }
        2 -> {
            for (r in 0..1) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField("x${r + 1}", sys[r * 4], Modifier.weight(1f)) { sys[r * 4] = it }
                    BrandNumberField("y${r + 1}", sys[r * 4 + 1], Modifier.weight(1f)) { sys[r * 4 + 1] = it }
                    BrandNumberField("= c${r + 1}", sys[r * 4 + 3], Modifier.weight(1f)) { sys[r * 4 + 3] = it }
                }
            }
        }
        else -> {
            for (r in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    BrandNumberField("x", sys[r * 4], Modifier.weight(1f)) { sys[r * 4] = it }
                    BrandNumberField("y", sys[r * 4 + 1], Modifier.weight(1f)) { sys[r * 4 + 1] = it }
                    BrandNumberField("z", sys[r * 4 + 2], Modifier.weight(1f)) { sys[r * 4 + 2] = it }
                    BrandNumberField("=", sys[r * 4 + 3], Modifier.weight(1f)) { sys[r * 4 + 3] = it }
                }
            }
        }
    }
}
