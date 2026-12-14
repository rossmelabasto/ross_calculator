package com.rossmel.calculator.engine

import java.time.LocalDate
import java.time.Period
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

data class DateDiffResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingWeekDays: Long,
    val totalHours: Long
)

data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDaysLived: Long,
    val daysUntilNextBirthday: Long,
    val birthDayOfWeek: String
)

object DateEngine {

    fun difference(start: LocalDate, end: LocalDate): DateDiffResult {
        val (first, second) = if (!start.isAfter(end)) start to end else end to start
        val period = Period.between(first, second)
        val totalDays = ChronoUnit.DAYS.between(first, second)
        return DateDiffResult(
            years = period.years,
            months = period.months,
            days = period.days,
            totalDays = totalDays,
            totalWeeks = totalDays / 7L,
            remainingWeekDays = totalDays % 7L,
            totalHours = totalDays * 24L
        )
    }

    fun addOrSubtract(
        base: LocalDate,
        isAdd: Boolean,
        years: Long,
        months: Long,
        weeks: Long,
        days: Long
    ): LocalDate {
        return if (isAdd) {
            base.plusYears(years).plusMonths(months).plusWeeks(weeks).plusDays(days)
        } else {
            base.minusYears(years).minusMonths(months).minusWeeks(weeks).minusDays(days)
        }
    }

    fun calculateAge(birthDate: LocalDate, today: LocalDate = LocalDate.now(), isSpanish: Boolean): AgeResult {
        val safeBirth = if (birthDate.isAfter(today)) today else birthDate
        val period = Period.between(safeBirth, today)
        val totalDays = ChronoUnit.DAYS.between(safeBirth, today)
        var nextBday = safeBirth.withYear(today.year)
        if (!nextBday.isAfter(today)) {
            nextBday = nextBday.plusYears(1)
        }
        val daysToNext = ChronoUnit.DAYS.between(today, nextBday)
        val locale = if (isSpanish) Locale.forLanguageTag("es") else Locale.ENGLISH
        val dow = safeBirth.dayOfWeek.getDisplayName(TextStyle.FULL, locale)
            .replaceFirstChar { it.uppercase(locale) }
        return AgeResult(
            years = period.years,
            months = period.months,
            days = period.days,
            totalDaysLived = totalDays,
            daysUntilNextBirthday = daysToNext,
            birthDayOfWeek = dow
        )
    }
}
