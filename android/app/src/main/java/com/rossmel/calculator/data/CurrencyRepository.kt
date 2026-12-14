package com.rossmel.calculator.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class CurrencySnapshot(
    val ratesFromUsd: Map<String, Double>,
    val updatedLabel: String,
    val isLiveOrCached: Boolean
)

class CurrencyRepository(private val prefs: PreferencesRepository) {

    companion object {
        private const val API_URL = "https://open.er-api.com/v6/latest/USD"
        private const val TTL_MILLIS = 24L * 60L * 60L * 1000L // 1 call per day

        // Fallback snapshot (verified 2026-12-14 against open.er-api.com) for instant offline start
        val fallbackRates: Map<String, Double> = mapOf(
            "USD" to 1.0,
            "BOB" to 12.082225,
            "EUR" to 0.926923,
            "GBP" to 0.77397,
            "ARS" to 1629.1393,
            "BRL" to 5.743835,
            "CLP" to 1035.031029,
            "PEN" to 3.476069,
            "PYG" to 7900.0,
            "UYU" to 42.5,
            "COP" to 3520.447521,
            "MXN" to 19.84738,
            "CAD" to 1.40,
            "JPY" to 161.400256,
            "CNY" to 7.25,
            "CHF" to 0.88,
            "AUD" to 1.54,
            "KRW" to 1410.0,
            "INR" to 84.5
        )

        val currencyNames: Map<String, Pair<String, String>> = mapOf(
            "USD" to ("US Dollar" to "Dólar estadounidense"),
            "BOB" to ("Bolivian Boliviano" to "Boliviano"),
            "EUR" to ("Euro" to "Euro"),
            "GBP" to ("British Pound" to "Libra esterlina"),
            "ARS" to ("Argentine Peso" to "Peso argentino"),
            "BRL" to ("Brazilian Real" to "Real brasileño"),
            "CLP" to ("Chilean Peso" to "Peso chileno"),
            "PEN" to ("Peruvian Sol" to "Sol peruano"),
            "PYG" to ("Paraguayan Guaraní" to "Guaraní paraguayo"),
            "UYU" to ("Uruguayan Peso" to "Peso uruguayo"),
            "COP" to ("Colombian Peso" to "Peso colombiano"),
            "MXN" to ("Mexican Peso" to "Peso mexicano"),
            "CAD" to ("Canadian Dollar" to "Dólar canadiense"),
            "JPY" to ("Japanese Yen" to "Yen japonés"),
            "CNY" to ("Chinese Yuan" to "Yuan chino"),
            "CHF" to ("Swiss Franc" to "Franco suizo"),
            "AUD" to ("Australian Dollar" to "Dólar australiano"),
            "KRW" to ("South Korean Won" to "Won surcoreano"),
            "INR" to ("Indian Rupee" to "Rupia india"),
            "VES" to ("Venezuelan Bolívar" to "Bolívar venezolano"),
            "CRC" to ("Costa Rican Colón" to "Colón costarricense"),
            "DOP" to ("Dominican Peso" to "Peso dominicano"),
            "GTQ" to ("Guatemalan Quetzal" to "Quetzal guatemalteco"),
            "HNL" to ("Honduran Lempira" to "Lempira hondureño"),
            "PAB" to ("Panamanian Balboa" to "Balboa panameño"),
            "SEK" to ("Swedish Krona" to "Corona sueca"),
            "NOK" to ("Norwegian Krone" to "Corona noruega"),
            "RUB" to ("Russian Ruble" to "Rublo ruso"),
            "TRY" to ("Turkish Lira" to "Lira turca"),
            "ZAR" to ("South African Rand" to "Rand sudafricano"),
            "NZD" to ("New Zealand Dollar" to "Dólar neozelandés"),
            "SGD" to ("Singapore Dollar" to "Dólar de Singapur"),
            "HKD" to ("Hong Kong Dollar" to "Dólar de Hong Kong")
        )

        val quickCodes = listOf("USD", "BOB", "EUR", "ARS", "BRL", "PEN", "CLP", "MXN")
    }

    suspend fun loadRates(forceRefresh: Boolean = false): CurrencySnapshot {
        val cached = prefs.getCachedCurrency()
        val now = System.currentTimeMillis()
        val cacheValid = !cached.ratesJson.isNullOrBlank() && (now - cached.fetchedAtMillis) < TTL_MILLIS

        if (!forceRefresh && cacheValid) {
            val parsed = parseRatesMap(cached.ratesJson!!)
            if (parsed.isNotEmpty()) {
                return CurrencySnapshot(
                    ratesFromUsd = parsed,
                    updatedLabel = cached.updatedLabel ?: "Cached",
                    isLiveOrCached = true
                )
            }
        }

        val remote = fetchRemote()
        if (remote != null) {
            prefs.saveCachedCurrency(remote.first, remote.second, now)
            val parsed = parseRatesMap(remote.first)
            if (parsed.isNotEmpty()) {
                return CurrencySnapshot(
                    ratesFromUsd = parsed,
                    updatedLabel = remote.second,
                    isLiveOrCached = true
                )
            }
        }

        // Fall back to stale cache if present, otherwise built-in snapshot
        if (!cached.ratesJson.isNullOrBlank()) {
            val parsed = parseRatesMap(cached.ratesJson)
            if (parsed.isNotEmpty()) {
                return CurrencySnapshot(
                    ratesFromUsd = parsed,
                    updatedLabel = cached.updatedLabel ?: "Cached",
                    isLiveOrCached = true
                )
            }
        }

        return CurrencySnapshot(
            ratesFromUsd = fallbackRates,
            updatedLabel = "2026-12-14 (Offline)",
            isLiveOrCached = false
        )
    }

    private suspend fun fetchRemote(): Pair<String, String>? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != 200) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                if (json.optString("result") != "success") return@runCatching null
                val ratesObj = json.getJSONObject("rates")
                val rawDate = json.optString("time_last_update_utc", "").take(16).trim()
                ratesObj.toString() to (rawDate.ifBlank { "Today" })
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun parseRatesMap(ratesJson: String): Map<String, Double> {
        return runCatching {
            val obj = JSONObject(ratesJson)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val code = keys.next()
                    val v = obj.optDouble(code, Double.NaN)
                    if (!v.isNaN() && v > 0.0) put(code, v)
                }
            }
        }.getOrDefault(emptyMap())
    }
}
