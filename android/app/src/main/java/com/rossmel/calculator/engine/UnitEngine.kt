package com.rossmel.calculator.engine

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

data class UnitDef(
    val id: String,
    val symbol: String,
    val nameEn: String,
    val nameEs: String,
    val toBaseFactor: Double // multiplied by value to reach category base unit
) {
    fun displayName(isSpanish: Boolean): String = if (isSpanish) nameEs else nameEn
}

data class UnitCategory(
    val id: String,
    val nameEn: String,
    val nameEs: String,
    val units: List<UnitDef>,
    val defaultFromId: String,
    val defaultToId: String
) {
    fun displayName(isSpanish: Boolean): String = if (isSpanish) nameEs else nameEn
}

object UnitEngine {

    val categories: List<UnitCategory> = listOf(
        UnitCategory(
            id = "length", nameEn = "Length", nameEs = "Longitud",
            defaultFromId = "ft", defaultToId = "cm",
            units = listOf(
                UnitDef("mm", "mm", "Millimeters", "Milímetros", 0.001),
                UnitDef("cm", "cm", "Centimeters", "Centímetros", 0.01),
                UnitDef("m", "m", "Meters", "Metros", 1.0),
                UnitDef("km", "km", "Kilometers", "Kilómetros", 1000.0),
                UnitDef("in", "in", "Inches", "Pulgadas", 0.0254),
                UnitDef("ft", "ft", "Feet", "Pies", 0.3048),
                UnitDef("yd", "yd", "Yards", "Yardas", 0.9144),
                UnitDef("mi", "mi", "Miles", "Millas", 1609.344),
                UnitDef("nmi", "nmi", "Nautical Miles", "Millas Náuticas", 1852.0)
            )
        ),
        UnitCategory(
            id = "area", nameEn = "Area", nameEs = "Área",
            defaultFromId = "m2", defaultToId = "ft2",
            units = listOf(
                UnitDef("mm2", "mm²", "Sq Millimeters", "Milímetros²", 1e-6),
                UnitDef("cm2", "cm²", "Sq Centimeters", "Centímetros²", 1e-4),
                UnitDef("m2", "m²", "Sq Meters", "Metros²", 1.0),
                UnitDef("ha", "ha", "Hectares", "Hectáreas", 10000.0),
                UnitDef("km2", "km²", "Sq Kilometers", "Kilómetros²", 1e6),
                UnitDef("in2", "in²", "Sq Inches", "Pulgadas²", 0.00064516),
                UnitDef("ft2", "ft²", "Sq Feet", "Pies²", 0.09290304),
                UnitDef("yd2", "yd²", "Sq Yards", "Yardas²", 0.83612736),
                UnitDef("ac", "ac", "Acres", "Acres", 4046.8564224),
                UnitDef("mi2", "mi²", "Sq Miles", "Millas²", 2589988.110336)
            )
        ),
        UnitCategory(
            id = "temperature", nameEn = "Temperature", nameEs = "Temperatura",
            defaultFromId = "c", defaultToId = "f",
            units = listOf(
                UnitDef("c", "°C", "Celsius", "Celsius", 1.0),
                UnitDef("f", "°F", "Fahrenheit", "Fahrenheit", 1.0),
                UnitDef("k", "K", "Kelvin", "Kelvin", 1.0)
            )
        ),
        UnitCategory(
            id = "volume", nameEn = "Volume", nameEs = "Volumen",
            defaultFromId = "l", defaultToId = "gal",
            units = listOf(
                UnitDef("ml", "mL", "Milliliters", "Mililitros", 0.001),
                UnitDef("cm3", "cm³", "Cubic Centimeters", "Centímetros³", 0.001),
                UnitDef("l", "L", "Liters", "Litros", 1.0),
                UnitDef("m3", "m³", "Cubic Meters", "Metros³", 1000.0),
                UnitDef("tsp", "tsp", "Teaspoons", "Cucharaditas", 0.00492892159),
                UnitDef("tbsp", "tbsp", "Tablespoons", "Cucharadas", 0.01478676478),
                UnitDef("floz", "fl oz", "Fluid Ounces", "Onzas líquidas", 0.02957352956),
                UnitDef("cup", "cup", "Cups", "Tazas", 0.2365882365),
                UnitDef("pt", "pt", "Pints", "Pintas", 0.473176473),
                UnitDef("qt", "qt", "Quarts", "Cuartos", 0.946352946),
                UnitDef("gal", "gal", "Gallons (US)", "Galones (US)", 3.785411784),
                UnitDef("in3", "in³", "Cubic Inches", "Pulgadas³", 0.016387064),
                UnitDef("ft3", "ft³", "Cubic Feet", "Pies³", 28.316846592)
            )
        ),
        UnitCategory(
            id = "mass", nameEn = "Mass", nameEs = "Masa",
            defaultFromId = "kg", defaultToId = "lb",
            units = listOf(
                UnitDef("mg", "mg", "Milligrams", "Miligramos", 1e-6),
                UnitDef("g", "g", "Grams", "Gramos", 0.001),
                UnitDef("kg", "kg", "Kilograms", "Kilogramos", 1.0),
                UnitDef("t", "t", "Metric Tons", "Toneladas métricas", 1000.0),
                UnitDef("oz", "oz", "Ounces", "Onzas", 0.028349523125),
                UnitDef("lb", "lb", "Pounds", "Libras", 0.45359237),
                UnitDef("st", "st", "Stones", "Stones", 6.35029318),
                UnitDef("ton_us", "ton", "Short Tons (US)", "Toneladas cortas", 907.18474),
                UnitDef("ton_uk", "LT", "Long Tons (UK)", "Toneladas largas", 1016.0469088)
            )
        ),
        UnitCategory(
            id = "data", nameEn = "Data", nameEs = "Datos",
            defaultFromId = "gb", defaultToId = "mb",
            units = listOf(
                UnitDef("bit", "b", "Bits", "Bits", 0.125),
                UnitDef("byte", "B", "Bytes", "Bytes", 1.0),
                UnitDef("kb", "Kb", "Kilobits", "Kilobits", 125.0),
                UnitDef("kB", "KB", "Kilobytes", "Kilobytes", 1024.0),
                UnitDef("mb", "Mb", "Megabits", "Megabits", 125_000.0),
                UnitDef("MB", "MB", "Megabytes", "Megabytes", 1_048_576.0),
                UnitDef("gb", "Gb", "Gigabits", "Gigabits", 125_000_000.0),
                UnitDef("GB", "GB", "Gigabytes", "Gigabytes", 1_073_741_824.0),
                UnitDef("tb", "Tb", "Terabits", "Terabits", 125_000_000_000.0),
                UnitDef("TB", "TB", "Terabytes", "Terabytes", 1_099_511_627_776.0)
            )
        ),
        UnitCategory(
            id = "speed", nameEn = "Speed", nameEs = "Velocidad",
            defaultFromId = "kmh", defaultToId = "mph",
            units = listOf(
                UnitDef("ms", "m/s", "Meters/sec", "Metros/seg", 1.0),
                UnitDef("kmh", "km/h", "Kilometers/hour", "Kilómetros/hora", 1.0 / 3.6),
                UnitDef("mph", "mph", "Miles/hour", "Millas/hora", 0.44704),
                UnitDef("fts", "ft/s", "Feet/sec", "Pies/seg", 0.3048),
                UnitDef("kn", "kn", "Knots", "Nudos", 0.5144444444)
            )
        ),
        UnitCategory(
            id = "time", nameEn = "Time", nameEs = "Tiempo",
            defaultFromId = "h", defaultToId = "min",
            units = listOf(
                UnitDef("ms", "ms", "Milliseconds", "Milisegundos", 0.001),
                UnitDef("s", "s", "Seconds", "Segundos", 1.0),
                UnitDef("min", "min", "Minutes", "Minutos", 60.0),
                UnitDef("h", "h", "Hours", "Horas", 3600.0),
                UnitDef("d", "d", "Days", "Días", 86400.0),
                UnitDef("wk", "wk", "Weeks", "Semanas", 604800.0),
                UnitDef("yr", "yr", "Years (365d)", "Años (365d)", 31536000.0)
            )
        ),
        UnitCategory(
            id = "pressure", nameEn = "Pressure", nameEs = "Presión",
            defaultFromId = "bar", defaultToId = "psi",
            units = listOf(
                UnitDef("pa", "Pa", "Pascal", "Pascal", 1.0),
                UnitDef("kpa", "kPa", "Kilopascal", "Kilopascal", 1000.0),
                UnitDef("bar", "bar", "Bar", "Bar", 100_000.0),
                UnitDef("atm", "atm", "Atmosphere", "Atmósfera", 101_325.0),
                UnitDef("psi", "psi", "PSI", "PSI", 6894.757293168),
                UnitDef("mmhg", "mmHg", "mmHg (Torr)", "mmHg (Torr)", 133.322387415)
            )
        ),
        UnitCategory(
            id = "energy", nameEn = "Energy", nameEs = "Energía",
            defaultFromId = "kcal", defaultToId = "kj",
            units = listOf(
                UnitDef("j", "J", "Joules", "Julios", 1.0),
                UnitDef("kj", "kJ", "Kilojoules", "Kilojulios", 1000.0),
                UnitDef("cal", "cal", "Calories", "Calorías", 4.184),
                UnitDef("kcal", "kcal", "Kilocalories", "Kilocalorías", 4184.0),
                UnitDef("wh", "Wh", "Watt-hours", "Vatio-hora", 3600.0),
                UnitDef("kwh", "kWh", "Kilowatt-hours", "Kilovatio-hora", 3_600_000.0),
                UnitDef("btu", "BTU", "BTU", "BTU", 1055.05585262)
            )
        ),
        UnitCategory(
            id = "power", nameEn = "Power", nameEs = "Potencia",
            defaultFromId = "kw", defaultToId = "hp",
            units = listOf(
                UnitDef("w", "W", "Watts", "Vatios", 1.0),
                UnitDef("kw", "kW", "Kilowatts", "Kilovatios", 1000.0),
                UnitDef("mw", "MW", "Megawatts", "Megavatios", 1_000_000.0),
                UnitDef("hp", "hp", "Horsepower (mech)", "Caballos de fuerza", 745.69987158)
            )
        ),
        UnitCategory(
            id = "angle", nameEn = "Angle", nameEs = "Ángulo",
            defaultFromId = "deg", defaultToId = "rad",
            units = listOf(
                UnitDef("deg", "°", "Degrees", "Grados", 1.0),
                UnitDef("rad", "rad", "Radians", "Radianes", 180.0 / kotlin.math.PI),
                UnitDef("grad", "grad", "Gradians", "Gradianes", 0.9),
                UnitDef("turn", "rev", "Revolutions", "Revoluciones", 360.0)
            )
        )
    )

    fun convert(value: Double, category: UnitCategory, from: UnitDef, to: UnitDef): Double {
        if (from.id == to.id) return value
        if (category.id == "temperature") {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> celsius * 9.0 / 5.0 + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }
        val base = value * from.toBaseFactor
        return base / to.toBaseFactor
    }

    fun formatValue(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val bd = BigDecimal.valueOf(value)
        val absVal = bd.abs()
        if (absVal.compareTo(BigDecimal.ZERO) > 0 &&
            (absVal.compareTo(BigDecimal("1E12")) >= 0 || absVal.compareTo(BigDecimal("1E-6")) < 0)
        ) {
            val sci = String.format(java.util.Locale.US, "%.6E", value)
            val parts = sci.split("E")
            return "${parts[0].trimEnd('0').trimEnd('.')}E${parts[1].toInt()}"
        }
        val rounded = bd.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros()
        val s = if (rounded.compareTo(BigDecimal.ZERO) == 0) "0" else rounded.toPlainString()
        return if (s == "-0") "0" else s
    }
}
