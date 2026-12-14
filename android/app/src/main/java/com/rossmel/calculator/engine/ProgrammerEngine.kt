package com.rossmel.calculator.engine

enum class Radix(val base: Int, val label: String) {
    HEX(16, "HEX"),
    DEC(10, "DEC"),
    OCT(8, "OCT"),
    BIN(2, "BIN")
}

enum class WordSize(val bits: Int, val label: String) {
    QWORD(64, "QWORD"),
    DWORD(32, "DWORD"),
    WORD(16, "WORD"),
    BYTE(8, "BYTE");

    fun mask(value: Long): Long = when (this) {
        QWORD -> value
        DWORD -> value.toInt().toLong()
        WORD -> value.toShort().toLong()
        BYTE -> value.toByte().toLong()
    }

    fun unsignedMask(value: Long): Long = when (this) {
        QWORD -> value
        DWORD -> value and 0xFFFFFFFFL
        WORD -> value and 0xFFFFL
        BYTE -> value and 0xFFL
    }
}

enum class BitOp(val symbol: String) {
    ADD("+"),
    SUB("−"),
    MUL("×"),
    DIV("÷"),
    MOD("MOD"),
    AND("AND"),
    OR("OR"),
    XOR("XOR"),
    NAND("NAND"),
    NOR("NOR"),
    LSH("<<"),
    RSH(">>")
}

object ProgrammerEngine {

    fun format(value: Long, radix: Radix, wordSize: WordSize): String {
        val masked = wordSize.mask(value)
        return when (radix) {
            Radix.DEC -> masked.toString()
            Radix.HEX -> {
                val raw = java.lang.Long.toUnsignedString(wordSize.unsignedMask(masked), 16).uppercase()
                groupFromRight(raw, 4)
            }
            Radix.OCT -> {
                val raw = java.lang.Long.toUnsignedString(wordSize.unsignedMask(masked), 8)
                groupFromRight(raw, 3)
            }
            Radix.BIN -> {
                val raw = java.lang.Long.toUnsignedString(wordSize.unsignedMask(masked), 2)
                groupFromRight(raw, 4)
            }
        }
    }

    fun parse(input: String, radix: Radix, wordSize: WordSize): Long? {
        val clean = input.replace(" ", "").trim()
        if (clean.isEmpty() || clean == "-") return 0L
        return runCatching {
            val raw = if (radix == Radix.DEC) {
                clean.toLong(10)
            } else {
                java.lang.Long.parseUnsignedLong(clean, radix.base)
            }
            wordSize.mask(raw)
        }.getOrNull()
    }

    fun applyBinary(a: Long, b: Long, op: BitOp, wordSize: WordSize): Long? {
        val la = wordSize.mask(a)
        val lb = wordSize.mask(b)
        val res = when (op) {
            BitOp.ADD -> la + lb
            BitOp.SUB -> la - lb
            BitOp.MUL -> la * lb
            BitOp.DIV -> if (lb == 0L) return null else la / lb
            BitOp.MOD -> if (lb == 0L) return null else la % lb
            BitOp.AND -> la and lb
            BitOp.OR -> la or lb
            BitOp.XOR -> la xor lb
            BitOp.NAND -> (la and lb).inv()
            BitOp.NOR -> (la or lb).inv()
            BitOp.LSH -> la shl (lb.toInt() and (wordSize.bits - 1))
            BitOp.RSH -> la shr (lb.toInt() and (wordSize.bits - 1))
        }
        return wordSize.mask(res)
    }

    fun applyNot(a: Long, wordSize: WordSize): Long = wordSize.mask(a.inv())

    fun negate(a: Long, wordSize: WordSize): Long = wordSize.mask(-a)

    private fun groupFromRight(s: String, groupSize: Int): String {
        if (s.length <= groupSize) return s
        val sb = StringBuilder()
        var count = 0
        for (i in s.length - 1 downTo 0) {
            if (count > 0 && count % groupSize == 0) sb.append(' ')
            sb.append(s[i])
            count++
        }
        return sb.reverse().toString()
    }
}
