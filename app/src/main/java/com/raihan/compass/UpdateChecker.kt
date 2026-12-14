package com.raihan.compass

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

enum class UpdateStatus { AVAILABLE, UP_TO_DATE, NO_RELEASES, ERROR }

data class UpdateInfo(
    val version: String,
    val notes: String,
    val apkUrl: String?,
    val pageUrl: String,
)

data class UpdateResult(
    val status: UpdateStatus,
    val currentVersion: String,
    val info: UpdateInfo? = null,
)

/** Checks the latest GitHub Release of AppConfig.UPDATE_REPO_NAME. */
object UpdateChecker {

    fun currentVersion(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
    } catch (_: Exception) {
        "0.0.0"
    }

    suspend fun check(context: Context): UpdateResult = withContext(Dispatchers.IO) {
        val current = currentVersion(context)
        var conn: HttpURLConnection? = null
        try {
            val url = URL(
                "https://api.github.com/repos/${AppConfig.UPDATE_REPO_OWNER}/" +
                    "${AppConfig.UPDATE_REPO_NAME}/releases/latest"
            )
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "CompassApp")
            }

            when (conn.responseCode) {
                200 -> Unit
                404 -> return@withContext UpdateResult(UpdateStatus.NO_RELEASES, current)
                else -> return@withContext UpdateResult(UpdateStatus.ERROR, current)
            }

            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val tag = json.optString("tag_name").trim()
            val version = tag.removePrefix("v").removePrefix("V")
            val notes = json.optString("body").trim()
            val pageUrl = json.optString(
                "html_url",
                "https://github.com/${AppConfig.UPDATE_REPO_OWNER}/${AppConfig.UPDATE_REPO_NAME}/releases"
            )

            var apkUrl: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    if (a.optString("name").lowercase().endsWith(".apk")) {
                        apkUrl = a.optString("browser_download_url").ifEmpty { null }
                        break
                    }
                }
            }

            if (version.isNotEmpty() && isNewer(version, current)) {
                UpdateResult(
                    UpdateStatus.AVAILABLE,
                    current,
                    UpdateInfo(
                        version = version,
                        notes = notes.ifEmpty { "Bug fixes and improvements." },
                        apkUrl = apkUrl,
                        pageUrl = pageUrl,
                    ),
                )
            } else {
                UpdateResult(UpdateStatus.UP_TO_DATE, current)
            }
        } catch (_: Exception) {
            UpdateResult(UpdateStatus.ERROR, current)
        } finally {
            conn?.disconnect()
        }
    }

    /** True when [a] is a higher version than [b] (1.10.0 > 1.9.0). */
    private fun isNewer(a: String, b: String): Boolean {
        fun parse(v: String) = v.substringBefore('+').substringBefore('-')
            .split('.').map { it.toIntOrNull() ?: 0 }
        val x = parse(a)
        val y = parse(b)
        for (i in 0 until maxOf(x.size, y.size)) {
            val xi = x.getOrElse(i) { 0 }
            val yi = y.getOrElse(i) { 0 }
            if (xi != yi) return xi > yi
        }
        return false
    }
}
