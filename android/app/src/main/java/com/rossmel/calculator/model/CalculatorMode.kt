package com.rossmel.calculator.model

enum class ModeCategory {
    CORE,
    CONVERTERS,
    ENGINEERING,
    ANALYSIS
}

enum class CalculatorMode(
    val id: String,
    val category: ModeCategory,
    val isAlwaysPinned: Boolean = false
) {
    BASIC("basic", ModeCategory.CORE, isAlwaysPinned = true),
    SCIENTIFIC("scientific", ModeCategory.CORE),
    UNITS("units", ModeCategory.CONVERTERS),
    CURRENCY("currency", ModeCategory.CONVERTERS),
    BMI("bmi", ModeCategory.CONVERTERS),
    PROGRAMMER("programmer", ModeCategory.ENGINEERING),
    GRAPHING("graphing", ModeCategory.ENGINEERING),
    MATRIX("matrix", ModeCategory.ENGINEERING),
    FINANCE("finance", ModeCategory.ANALYSIS),
    DATE("date", ModeCategory.ANALYSIS),
    STATISTICS("statistics", ModeCategory.ANALYSIS);

    companion object {
        fun fromId(id: String?): CalculatorMode =
            entries.firstOrNull { it.id == id } ?: BASIC

        val defaultPinnedSlots: List<CalculatorMode> = listOf(SCIENTIFIC, UNITS)
    }
}
