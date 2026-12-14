package com.rossmel.calculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.acosh
import kotlin.math.asin
import kotlin.math.asinh
import kotlin.math.atan
import kotlin.math.atanh
import kotlin.math.cbrt
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.cosh
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.sqrt
import kotlin.math.tan
import kotlin.math.tanh

/**
 * High-precision expression parser & evaluator in pure Kotlin.
 * - Uses BigDecimal (DECIMAL128, 34-digit precision) for exact decimal arithmetic (+, -, *, /, integer ^)
 * - Contextual percentages: 100 + 10% = 110, 200 - 15% = 170, 50 * 20% = 10, 10% = 0.1
 * - Implicit multiplication: 2π, 2(3+4), (2+3)(4+5), 3sin(30), 2√(9)
 * - Full scientific functions, inverse trig, hyperbolic, factorial (! and fact()), RAD/DEG
 * - Compilable AST supporting variable 'x' for fast 2D graphing
 */
object MathEngine {

    private val MC = MathContext.DECIMAL128
    private val BD_100 = BigDecimal("100")
    private val BD_PI = BigDecimal("3.141592653589793238462643383279503")
    private val BD_E = BigDecimal("2.718281828459045235360287471352662")
    private val ZERO_EPS = 1e-12

    sealed interface Token {
        data class Num(val text: String) : Token
        data class Ident(val name: String) : Token
        data class Op(val symbol: String) : Token
        data object LParen : Token
        data object RParen : Token
        data object Comma : Token
        data object Percent : Token
        data object Factorial : Token
    }

    sealed interface Node {
        data class NumberNode(val value: BigDecimal) : Node
        data class VarNode(val name: String) : Node
        data class UnaryNode(val op: String, val operand: Node) : Node
        data class PercentNode(val operand: Node) : Node
        data class FactorialNode(val operand: Node) : Node
        data class BinaryNode(val op: String, val left: Node, val right: Node) : Node
        data class FuncNode(val name: String, val args: List<Node>) : Node
    }

    fun evaluate(expression: String, isRadian: Boolean = true, ans: BigDecimal? = null): Result<BigDecimal> {
        return runCatching {
            val cleaned = preprocess(expression)
            if (cleaned.isBlank()) return Result.success(BigDecimal.ZERO)
            val tokens = tokenize(cleaned)
            val expanded = insertImplicitMultiplication(tokens)
            val parser = Parser(expanded)
            val ast = parser.parseExpression()
            if (!parser.isAtEnd()) throw IllegalArgumentException("Unexpected token")
            evalBigDecimal(ast, isRadian, ans, null)
        }
    }

    fun evaluateFormatted(expression: String, isRadian: Boolean = true, ans: BigDecimal? = null): String? {
        val res = evaluate(expression, isRadian, ans).getOrNull() ?: return null
        return formatBigDecimal(res)
    }

    fun compileForGraph(expression: String): Result<Node> {
        return runCatching {
            val cleaned = preprocess(expression)
            if (cleaned.isBlank()) throw IllegalArgumentException("Empty expression")
            val tokens = tokenize(cleaned)
            val expanded = insertImplicitMultiplication(tokens)
            val parser = Parser(expanded)
            val ast = parser.parseExpression()
            if (!parser.isAtEnd()) throw IllegalArgumentException("Unexpected token")
            ast
        }
    }

    fun evalDouble(node: Node, x: Double, isRadian: Boolean = true): Double {
        return try {
            val v = evalFastDouble(node, x, isRadian)
            if (v.isNaN() || v.isInfinite()) Double.NaN else v
        } catch (_: Exception) {
            Double.NaN
        }
    }

    fun autoCloseParentheses(expr: String): String {
        val open = expr.count { it == '(' }
        val close = expr.count { it == ')' }
        return if (open > close) expr + ")".repeat(open - close) else expr
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val cleaned = if (value.abs().compareTo(BigDecimal("1E-12")) < 0) BigDecimal.ZERO else value
        val absVal = cleaned.abs()
        // Use scientific notation for very large or very small non-zero values
        if (absVal.compareTo(BigDecimal.ZERO) > 0 &&
            (absVal.compareTo(BigDecimal("1E12")) >= 0 || absVal.compareTo(BigDecimal("1E-7")) < 0)
        ) {
            val rounded = cleaned.round(MathContext(9, RoundingMode.HALF_UP))
            val parts = rounded.toEngineeringString() // fallback
            val sci = String.format(java.util.Locale.US, "%.8E", cleaned.toDouble())
            val split = sci.split("E")
            val mantissa = split[0].trimEnd('0').trimEnd('.')
            val expVal = split[1].toInt()
            return "${mantissa}E$expVal"
        }
        val rounded = cleaned.setScale(10, RoundingMode.HALF_UP).stripTrailingZeros()
        val plain = if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private fun preprocess(raw: String): String {
        var s = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace("∛", "cbrt")
            .replace("sin⁻¹", "asin")
            .replace("cos⁻¹", "acos")
            .replace("tan⁻¹", "atan")
            .replace(" ", "")
        s = autoCloseParentheses(s)
        return s
    }

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isDigit() || c == '.' -> {
                    val start = i
                    var hasDot = c == '.'
                    i++
                    while (i < input.length && (input[i].isDigit() || (!hasDot && input[i] == '.'))) {
                        if (input[i] == '.') hasDot = true
                        i++
                    }
                    // Scientific notation like 1.5E-4 or 2E8
                    if (i < input.length && (input[i] == 'E' || input[i] == 'e')) {
                        val expStart = i
                        var j = i + 1
                        if (j < input.length && (input[j] == '+' || input[j] == '-')) j++
                        val digitStart = j
                        while (j < input.length && input[j].isDigit()) j++
                        if (j > digitStart) {
                            i = j
                        } else {
                            i = expStart
                        }
                    }
                    tokens.add(Token.Num(input.substring(start, i)))
                }
                c.isLetter() -> {
                    val start = i
                    i++
                    while (i < input.length && input[i].isLetter()) {
                        i++
                    }
                    var word = input.substring(start, i).lowercase()
                    // Allow log10(...) and log2(...) without swallowing digits after operators like "10mod3"
                    if (word == "log") {
                        if (input.startsWith("10", i)) {
                            word = "log10"
                            i += 2
                        } else if (i < input.length && input[i] == '2' && input.getOrNull(i + 1) == '(') {
                            word = "log2"
                            i += 1
                        }
                    }
                    if (word == "mod") {
                        tokens.add(Token.Op("mod"))
                    } else {
                        tokens.add(Token.Ident(word))
                    }
                }
                c == '(' -> { tokens.add(Token.LParen); i++ }
                c == ')' -> { tokens.add(Token.RParen); i++ }
                c == ',' -> { tokens.add(Token.Comma); i++ }
                c == '%' -> { tokens.add(Token.Percent); i++ }
                c == '!' -> { tokens.add(Token.Factorial); i++ }
                c in listOf('+', '-', '*', '/', '^') -> { tokens.add(Token.Op(c.toString())); i++ }
                else -> throw IllegalArgumentException("Invalid character: $c")
            }
        }
        return tokens
    }

    private val constantsAndVars = setOf("pi", "e", "x", "ans")

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.isEmpty()) return tokens
        val out = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val curr = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Num ||
                    prev is Token.RParen ||
                    prev is Token.Percent ||
                    prev is Token.Factorial ||
                    (prev is Token.Ident && prev.name in constantsAndVars)
                val currStartsValue = curr is Token.Num ||
                    curr is Token.LParen ||
                    curr is Token.Ident
                if (prevEndsValue && currStartsValue) {
                    // Don't insert '*' between function name and '(' (only constants/vars are in prevEndsValue)
                    out.add(Token.Op("*"))
                }
            }
            out.add(curr)
        }
        return out
    }

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)
        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Node = parseAddSub()

        private fun parseAddSub(): Node {
            var left = parseMulDiv()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
                    consume()
                    val right = parseMulDiv()
                    left = Node.BinaryNode(t.symbol, left, right)
                } else {
                    break
                }
            }
            return left
        }

        private fun parseMulDiv(): Node {
            var left = parseUnary()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == "*" || t.symbol == "/" || t.symbol == "mod")) {
                    consume()
                    val right = parseUnary()
                    left = Node.BinaryNode(t.symbol, left, right)
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Node {
            val t = peek()
            if (t is Token.Op && (t.symbol == "+" || t.symbol == "-")) {
                consume()
                val operand = parseUnary()
                return Node.UnaryNode(t.symbol, operand)
            }
            return parsePower()
        }

        private fun parsePower(): Node {
            val base = parsePostfix()
            val t = peek()
            if (t is Token.Op && t.symbol == "^") {
                consume()
                val exponent = parseUnary() // right-associative, supports 2^-3 and 2^3^2
                return Node.BinaryNode("^", base, exponent)
            }
            return base
        }

        private fun parsePostfix(): Node {
            var node = parsePrimary()
            while (true) {
                when (peek()) {
                    Token.Percent -> {
                        consume()
                        node = Node.PercentNode(node)
                    }
                    Token.Factorial -> {
                        consume()
                        node = Node.FactorialNode(node)
                    }
                    else -> break
                }
            }
            return node
        }

        private fun parsePrimary(): Node {
            val t = peek() ?: throw IllegalArgumentException("Unexpected end of expression")
            return when (t) {
                is Token.Num -> {
                    consume()
                    Node.NumberNode(BigDecimal(t.text))
                }
                is Token.Ident -> {
                    consume()
                    if (peek() == Token.LParen) {
                        consume() // '('
                        val args = mutableListOf<Node>()
                        if (peek() != Token.RParen) {
                            args.add(parseExpression())
                            while (peek() == Token.Comma) {
                                consume()
                                args.add(parseExpression())
                            }
                        }
                        if (peek() != Token.RParen) throw IllegalArgumentException("Missing ')'")
                        consume()
                        Node.FuncNode(t.name, args)
                    } else if (t.name in constantsAndVars) {
                        Node.VarNode(t.name)
                    } else {
                        // Allow function without parens for single primary like sqrt9 or sin30
                        val arg = parseUnary()
                        Node.FuncNode(t.name, listOf(arg))
                    }
                }
                Token.LParen -> {
                    consume()
                    val inner = parseExpression()
                    if (peek() != Token.RParen) throw IllegalArgumentException("Missing ')'")
                    consume()
                    inner
                }
                else -> throw IllegalArgumentException("Unexpected token: $t")
            }
        }
    }

    private fun evalBigDecimal(
        node: Node,
        isRadian: Boolean,
        ans: BigDecimal?,
        xVal: BigDecimal?
    ): BigDecimal {
        return when (node) {
            is Node.NumberNode -> node.value
            is Node.VarNode -> when (node.name) {
                "pi" -> BD_PI
                "e" -> BD_E
                "ans" -> ans ?: BigDecimal.ZERO
                "x" -> xVal ?: throw IllegalArgumentException("Variable x undefined")
                else -> throw IllegalArgumentException("Unknown variable: ${node.name}")
            }
            is Node.UnaryNode -> {
                val v = evalBigDecimal(node.operand, isRadian, ans, xVal)
                if (node.op == "-") v.negate() else v
            }
            is Node.PercentNode -> {
                val v = evalBigDecimal(node.operand, isRadian, ans, xVal)
                v.divide(BD_100, MC)
            }
            is Node.FactorialNode -> {
                val v = evalBigDecimal(node.operand, isRadian, ans, xVal)
                factorialBigDecimal(v)
            }
            is Node.BinaryNode -> {
                val left = evalBigDecimal(node.left, isRadian, ans, xVal)
                // Contextual percentage for + and -: e.g., 100 + 10% -> 100 + (100 * 10 / 100) = 110
                if ((node.op == "+" || node.op == "-") && node.right is Node.PercentNode) {
                    val pct = evalBigDecimal(node.right.operand, isRadian, ans, xVal)
                    val delta = left.multiply(pct, MC).divide(BD_100, MC)
                    return if (node.op == "+") left.add(delta, MC) else left.subtract(delta, MC)
                }
                val right = evalBigDecimal(node.right, isRadian, ans, xVal)
                when (node.op) {
                    "+" -> left.add(right, MC)
                    "-" -> left.subtract(right, MC)
                    "*" -> left.multiply(right, MC)
                    "/" -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Division by zero")
                        }
                        left.divide(right, MC)
                    }
                    "mod" -> {
                        if (right.compareTo(BigDecimal.ZERO) == 0) {
                            throw ArithmeticException("Modulo by zero")
                        }
                        left.remainder(right, MC)
                    }
                    "^" -> powBigDecimal(left, right)
                    else -> throw IllegalArgumentException("Unknown operator: ${node.op}")
                }
            }
            is Node.FuncNode -> {
                val args = node.args.map { evalBigDecimal(it, isRadian, ans, xVal) }
                evalFunction(node.name, args, isRadian)
            }
        }
    }

    private fun powBigDecimal(base: BigDecimal, expVal: BigDecimal): BigDecimal {
        // Exact integer power for small exponents
        val stripped = expVal.stripTrailingZeros()
        if (stripped.scale() <= 0) {
            val intExp = runCatching { stripped.intValueExact() }.getOrNull()
            if (intExp != null && intExp in -999..999) {
                return if (intExp >= 0) {
                    base.pow(intExp, MC)
                } else {
                    if (base.compareTo(BigDecimal.ZERO) == 0) throw ArithmeticException("0^negative")
                    BigDecimal.ONE.divide(base.pow(-intExp, MC), MC)
                }
            }
        }
        val d = base.toDouble().pow(expVal.toDouble())
        return doubleToCleanBigDecimal(d)
    }

    private fun factorialBigDecimal(value: BigDecimal): BigDecimal {
        val stripped = value.stripTrailingZeros()
        if (stripped.scale() > 0 || stripped.signum() < 0) {
            throw ArithmeticException("Factorial requires non-negative integer")
        }
        val n = stripped.intValueExact()
        if (n > 170) throw ArithmeticException("Factorial overflow")
        var acc = BigDecimal.ONE
        for (i in 2..n) {
            acc = acc.multiply(BigDecimal.valueOf(i.toLong()), MC)
        }
        return acc
    }

    private fun evalFunction(name: String, args: List<BigDecimal>, isRadian: Boolean): BigDecimal {
        if (args.isEmpty()) throw IllegalArgumentException("Function $name requires arguments")
        val a0 = args[0].toDouble()
        val toRad = { deg: Double -> deg * PI / 180.0 }
        val fromRad = { rad: Double -> rad * 180.0 / PI }

        val resDouble: Double = when (name) {
            "sin" -> sin(if (isRadian) a0 else toRad(a0))
            "cos" -> cos(if (isRadian) a0 else toRad(a0))
            "tan" -> {
                if (!isRadian) {
                    val mod = ((a0 % 180.0) + 180.0) % 180.0
                    if (abs(mod - 90.0) < 1e-9) throw ArithmeticException("Undefined tan(90°)")
                }
                tan(if (isRadian) a0 else toRad(a0))
            }
            "asin" -> {
                val r = asin(a0)
                if (isRadian) r else fromRad(r)
            }
            "acos" -> {
                val r = acos(a0)
                if (isRadian) r else fromRad(r)
            }
            "atan" -> {
                val r = atan(a0)
                if (isRadian) r else fromRad(r)
            }
            "sinh" -> sinh(a0)
            "cosh" -> cosh(a0)
            "tanh" -> tanh(a0)
            "asinh" -> asinh(a0)
            "acosh" -> acosh(a0)
            "atanh" -> atanh(a0)
            "ln" -> {
                if (a0 <= 0.0) throw ArithmeticException("ln domain")
                ln(a0)
            }
            "log", "log10" -> {
                if (a0 <= 0.0) throw ArithmeticException("log10 domain")
                log10(a0)
            }
            "log2" -> {
                if (a0 <= 0.0) throw ArithmeticException("log2 domain")
                log2(a0)
            }
            "sqrt" -> {
                if (a0 < 0.0) throw ArithmeticException("sqrt domain")
                sqrt(a0)
            }
            "cbrt" -> cbrt(a0)
            "abs" -> return args[0].abs()
            "exp" -> exp(a0)
            "fact" -> return factorialBigDecimal(args[0])
            "floor" -> floor(a0)
            "ceil" -> ceil(a0)
            "round" -> round(a0)
            "ncr" -> {
                if (args.size < 2) throw IllegalArgumentException("nCr requires 2 arguments")
                val n = args[0].intValueExact()
                val r = args[1].intValueExact()
                if (r < 0 || r > n) throw ArithmeticException("Invalid nCr")
                return factorialBigDecimal(args[0]).divide(
                    factorialBigDecimal(args[1]).multiply(factorialBigDecimal(BigDecimal(n - r)), MC),
                    MC
                )
            }
            "npr" -> {
                if (args.size < 2) throw IllegalArgumentException("nPr requires 2 arguments")
                val n = args[0].intValueExact()
                val r = args[1].intValueExact()
                if (r < 0 || r > n) throw ArithmeticException("Invalid nPr")
                return factorialBigDecimal(args[0]).divide(
                    factorialBigDecimal(BigDecimal(n - r)),
                    MC
                )
            }
            else -> throw IllegalArgumentException("Unknown function: $name")
        }
        return doubleToCleanBigDecimal(resDouble)
    }

    private fun doubleToCleanBigDecimal(d: Double): BigDecimal {
        if (d.isNaN() || d.isInfinite()) throw ArithmeticException("Result is undefined")
        val cleaned = if (abs(d) < ZERO_EPS) {
            0.0
        } else {
            val nearestInt = round(d)
            if (abs(d - nearestInt) < ZERO_EPS && abs(nearestInt) < 1e14) nearestInt else d
        }
        return BigDecimal.valueOf(cleaned)
    }

    private fun evalFastDouble(node: Node, x: Double, isRadian: Boolean): Double {
        return when (node) {
            is Node.NumberNode -> node.value.toDouble()
            is Node.VarNode -> when (node.name) {
                "pi" -> PI
                "e" -> kotlin.math.E
                "x" -> x
                else -> 0.0
            }
            is Node.UnaryNode -> {
                val v = evalFastDouble(node.operand, x, isRadian)
                if (node.op == "-") -v else v
            }
            is Node.PercentNode -> evalFastDouble(node.operand, x, isRadian) / 100.0
            is Node.FactorialNode -> {
                val n = evalFastDouble(node.operand, x, isRadian).toInt()
                if (n < 0 || n > 170) Double.NaN else (2..n).fold(1.0) { acc, i -> acc * i }
            }
            is Node.BinaryNode -> {
                val l = evalFastDouble(node.left, x, isRadian)
                val r = evalFastDouble(node.right, x, isRadian)
                when (node.op) {
                    "+" -> l + r
                    "-" -> l - r
                    "*" -> l * r
                    "/" -> l / r
                    "mod" -> l % r
                    "^" -> l.pow(r)
                    else -> Double.NaN
                }
            }
            is Node.FuncNode -> {
                val a = evalFastDouble(node.args[0], x, isRadian)
                val rad = if (isRadian) a else a * PI / 180.0
                when (node.name) {
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> tan(rad)
                    "asin" -> if (isRadian) asin(a) else asin(a) * 180.0 / PI
                    "acos" -> if (isRadian) acos(a) else acos(a) * 180.0 / PI
                    "atan" -> if (isRadian) atan(a) else atan(a) * 180.0 / PI
                    "sinh" -> sinh(a)
                    "cosh" -> cosh(a)
                    "tanh" -> tanh(a)
                    "ln" -> ln(a)
                    "log", "log10" -> log10(a)
                    "log2" -> log2(a)
                    "sqrt" -> sqrt(a)
                    "cbrt" -> cbrt(a)
                    "abs" -> abs(a)
                    "exp" -> exp(a)
                    "floor" -> floor(a)
                    "ceil" -> ceil(a)
                    "round" -> round(a)
                    else -> Double.NaN
                }
            }
        }
    }
}
