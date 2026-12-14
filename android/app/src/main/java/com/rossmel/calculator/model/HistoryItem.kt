package com.rossmel.calculator.model

data class HistoryItem(
    val id: Long = System.currentTimeMillis(),
    val expression: String,
    val result: String,
    val modeId: String = CalculatorMode.BASIC.id,
    val timestamp: Long = System.currentTimeMillis()
)
