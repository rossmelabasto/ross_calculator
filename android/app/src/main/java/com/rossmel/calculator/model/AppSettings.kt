package com.rossmel.calculator.model

enum class ThemeMode(val id: String) {
    DARK("dark"),
    LIGHT("light"),
    SYSTEM("system");

    companion object {
        fun fromId(id: String?): ThemeMode = entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AppLanguage(val id: String) {
    SYSTEM("system"),
    ES("es"),
    EN("en");

    companion object {
        fun fromId(id: String?): AppLanguage = entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val hapticsEnabled: Boolean = true,
    val pinnedSlot2: CalculatorMode = CalculatorMode.SCIENTIFIC,
    val pinnedSlot3: CalculatorMode = CalculatorMode.UNITS,
    val lastMode: CalculatorMode = CalculatorMode.BASIC
) {
    /**
     * Always returns the 3 pinned bottom-bar modes:
     * Slot 1 is strictly BASIC, Slots 2 & 3 are user-customizable and non-duplicate.
     */
    fun bottomBarModes(): List<CalculatorMode> {
        val s2 = if (pinnedSlot2 == CalculatorMode.BASIC) CalculatorMode.SCIENTIFIC else pinnedSlot2
        val s3 = if (pinnedSlot3 == CalculatorMode.BASIC || pinnedSlot3 == s2) {
            CalculatorMode.entries.first { it != CalculatorMode.BASIC && it != s2 }
        } else {
            pinnedSlot3
        }
        return listOf(CalculatorMode.BASIC, s2, s3)
    }
}
