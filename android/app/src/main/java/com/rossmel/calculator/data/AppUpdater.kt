package com.rossmel.calculator.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class ReleaseInfo(
    val versionCode: Int?,
    val versionName: String,
    val apkUrl: String,
    val notes: String
)

sealed interface UpdateCheckResult {
    data class Available(val release: ReleaseInfo) : UpdateCheckResult
    data object UpToDate : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface InstallProgress {
    data object NeedsPermission : InstallProgress
    data class Downloading(val percent: Int) : InstallProgress
    data object ReadyToInstall : InstallProgress
    data class Error(val message: String) : InstallProgress
}

/**
 * In-app APK updater:
 * 1. Checks https://calc.rossmel.com/app/version.json (primary, hosted with the web app)
 * 2. Falls back to GitHub Releases API (rossmelabasto/ross_calculator)
 * Downloads the APK into cacheDir/updates/update.apk with progress and launches the system installer.
 */
object AppUpdater {

    private const val PRIMARY_VERSION_URL = "https://calc.rossmel.com/app/version.json"
    private const val GITHUB_RELEASES_URL = "https://api.github.com/repos/rossmelabasto/ross_calculator/releases/latest"
    const val AUTO_CHECK_INTERVAL_MS = 6L * 60L * 60L * 1000L // every 6 hours

    fun currentVersionCode(context: Context): Int {
        return runCatching {
            val pi: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pi.longVersionCode.toInt()
            else @Suppress("DEPRECATION") pi.versionCode
        }.getOrDefault(0)
    }

    fun currentVersionName(context: Context): String {
        return runCatching {
            val pi: PackageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pi.versionName ?: "0.0.0"
        }.getOrDefault("0.0.0")
    }

    /**
     * Pure SemVer comparison (handles optional leading 'v', e.g. "v2.2.0" vs "2.1.0").
     * Returns > 0 if remote > local, 0 if equal, < 0 if remote < local.
     */
    fun compareSemVer(remote: String, local: String): Int {
        fun parse(v: String): List<Int> =
            v.trim().removePrefix("v").removePrefix("V")
                .substringBefore('-')
                .split('.')
                .map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }

        val r = parse(remote)
        val l = parse(local)
        val len = maxOf(r.size, l.size)
        for (i in 0 until len) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv.compareTo(lv)
        }
        return 0
    }

    fun isNewer(release: ReleaseInfo, localCode: Int, localName: String): Boolean {
        if (release.versionCode != null && release.versionCode > 0 && localCode > 0) {
            return release.versionCode > localCode
        }
        return compareSemVer(release.versionName, localName) > 0
    }

    suspend fun checkForUpdate(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        val localCode = currentVersionCode(context)
        val localName = currentVersionName(context)

        val primary = fetchFromPrimary()
        val release = primary ?: fetchFromGitHub()
        if (release == null) {
            return@withContext UpdateCheckResult.Error("No release metadata reachable")
        }
        if (isNewer(release, localCode, localName) && release.apkUrl.isNotBlank()) {
            UpdateCheckResult.Available(release)
        } else {
            UpdateCheckResult.UpToDate
        }
    }

    private fun fetchFromPrimary(): ReleaseInfo? = runCatching {
        val conn = (URL(PRIMARY_VERSION_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val j = JSONObject(body)
            val apkUrl = j.optString("apkUrl", "").trim()
            val vName = j.optString("versionName", "").trim()
            if (apkUrl.isBlank() || vName.isBlank()) return@runCatching null
            val vCode = if (j.has("versionCode")) j.optInt("versionCode") else null
            ReleaseInfo(
                versionCode = vCode,
                versionName = vName,
                apkUrl = apkUrl,
                notes = j.optString("notes", "").trim()
            )
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun fetchFromGitHub(): ReleaseInfo? = runCatching {
        val conn = (URL(GITHUB_RELEASES_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 10000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "RossCalculator-Android")
        }
        try {
            if (conn.responseCode != 200) return@runCatching null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val j = JSONObject(body)
            val tag = j.optString("tag_name", "").trim()
            val assets = j.optJSONArray("assets") ?: return@runCatching null
            var apkUrl = ""
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name", "")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url", "")
                    break
                }
            }
            if (tag.isBlank() || apkUrl.isBlank()) return@runCatching null
            ReleaseInfo(
                versionCode = null,
                versionName = tag.removePrefix("v").removePrefix("V"),
                apkUrl = apkUrl,
                notes = j.optString("body", "").trim().take(400)
            )
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    suspend fun downloadAndInstall(
        context: Context,
        release: ReleaseInfo,
        onProgress: (InstallProgress) -> Unit
    ) {
        val app = context.applicationContext
        if (!app.packageManager.canRequestPackageInstalls()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${app.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            app.startActivity(intent)
            onProgress(InstallProgress.NeedsPermission)
            return
        }

        withContext(Dispatchers.IO) {
            runCatching {
                val dir = File(app.cacheDir, "updates").apply { mkdirs() }
                val apkFile = File(dir, "update.apk")
                val tmpFile = File(dir, "update.apk.part")

                val conn = (URL(release.apkUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = true
                    connectTimeout = 15000
                    readTimeout = 45000
                    setRequestProperty("User-Agent", "RossCalculator-Android")
                }
                try {
                    if (conn.responseCode != 200) {
                        throw IllegalStateException("HTTP ${conn.responseCode}")
                    }
                    val total = conn.contentLengthLong
                    var done = 0L
                    var lastPct = -1
                    conn.inputStream.use { input ->
                        FileOutputStream(tmpFile).use { output ->
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                output.write(buf, 0, read)
                                done += read
                                if (total > 0) {
                                    val pct = ((done * 100L) / total).toInt().coerceIn(0, 100)
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        withContext(Dispatchers.Main) {
                                            onProgress(InstallProgress.Downloading(pct))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (total > 0 && done != total) {
                        throw IllegalStateException("Incomplete download")
                    }
                } finally {
                    conn.disconnect()
                }

                if (apkFile.exists()) apkFile.delete()
                if (!tmpFile.renameTo(apkFile)) {
                    throw IllegalStateException("Could not finalize APK")
                }

                val uri = FileProvider.getUriForFile(app, "${app.packageName}.provider", apkFile)
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                withContext(Dispatchers.Main) {
                    app.startActivity(installIntent)
                    onProgress(InstallProgress.ReadyToInstall)
                }
            }.onFailure { err ->
                withContext(Dispatchers.Main) {
                    onProgress(InstallProgress.Error(err.localizedMessage ?: "Download failed"))
                }
            }
        }
    }
}
