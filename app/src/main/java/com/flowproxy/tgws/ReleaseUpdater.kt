package com.flowproxy.tgws

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object ReleaseUpdater {
    const val REPO_URL = "https://github.com/MarcoGera/PQFlowProxy"
    const val RELEASES_URL = "https://github.com/MarcoGera/PQFlowProxy/releases/latest"
    private const val API_URL = "https://api.github.com/repos/MarcoGera/PQFlowProxy/releases/latest"
    private const val FALLBACK_APK_URL = "$RELEASES_URL/download/PQFlowProxy.apk"

    data class Release(
        val tag: String,
        val version: String,
        val apkUrl: String,
        val pageUrl: String
    )

    private val _available = MutableStateFlow<Release?>(null)
    val available: StateFlow<Release?> = _available.asStateFlow()

    @Volatile
    var cachedLatest: Release? = null
        private set

    suspend fun checkForUpdate(): Release? {
        val release = try {
            fetchLatest()
        } catch (_: Exception) {
            return null
        }
        if (isNewer(release.version, BuildConfig.VERSION_NAME)) {
            if (_available.value?.version != release.version) {
                AppLog.i("Доступно обновление: версия ${release.version}")
            }
            _available.value = release
            return release
        }
        _available.value = null
        return null
    }

    suspend fun downloadAndInstall(context: Context, release: Release) = runCatching {
        val file = downloadApk(context, release.apkUrl, "PQFlowProxy-${release.version}.apk")
        AppLog.i("APK версии ${release.version} загружен")
        installApk(context, file)
    }

    suspend fun fetchLatest(): Release = withContext(Dispatchers.IO) {
        val conn = (URL(API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 12000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "PQFlowProxy")
        }
        try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IllegalStateException("HTTP $code")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "")
            val pageUrl = json.optString("html_url", RELEASES_URL)
            var apkUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.optString("name", "")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url", "")
                        if (name.equals("PQFlowProxy.apk", ignoreCase = true)) break
                    }
                }
            }
            Release(
                tag = tag,
                version = versionFromTag(tag),
                apkUrl = apkUrl.ifBlank { FALLBACK_APK_URL },
                pageUrl = pageUrl
            ).also { cachedLatest = it }
        } finally {
            conn.disconnect()
        }
    }

    fun versionFromTag(tag: String): String =
        tag.trim().removePrefix("v").removePrefix("V")

    fun isNewer(remote: String, local: String): Boolean {
        val r = parse(remote)
        val l = parse(local)
        if (r.isEmpty() || l.isEmpty()) return false
        for (i in 0 until maxOf(r.size, l.size)) {
            val a = r.getOrElse(i) { 0 }
            val b = l.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun parse(value: String): List<Int> =
        value.trim().removePrefix("v").removePrefix("V")
            .split('.', '-', '_')
            .mapNotNull { it.toIntOrNull() }

    suspend fun downloadApk(context: Context, url: String, fileName: String): File =
        withContext(Dispatchers.IO) {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: File(context.filesDir, "downloads").apply { mkdirs() }
            val out = File(dir, fileName)
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 10000
                readTimeout = 60000
                setRequestProperty("User-Agent", "PQFlowProxy")
            }
            try {
                if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                    throw IllegalStateException("HTTP ${conn.responseCode}")
                }
                conn.inputStream.use { input ->
                    out.outputStream().use { output -> input.copyTo(output) }
                }
            } catch (e: Exception) {
                out.delete()
                throw e
            } finally {
                conn.disconnect()
            }
            if (out.length() < 100_000L) {
                out.delete()
                throw IllegalStateException("Downloaded file is too small")
            }
            out
        }

    fun installApk(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
