package com.eemhaber.app.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.eemhaber.app.data.model.AppEndpoints
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val title: String,
    val notes: String,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long,
    val releasePageUrl: String
)

object VersionComparator {
    fun normalize(raw: String): String =
        raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .trim()

    fun isNewer(remoteVersion: String, currentVersion: String): Boolean {
        val remoteParts = parseSegments(remoteVersion) ?: return false
        val currentParts = parseSegments(currentVersion) ?: return false
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseSegments(raw: String): List<Int>? {
        val cleaned = normalize(raw)
        if (cleaned.isBlank()) return null
        val parts = cleaned.split('.')
        val parsed = parts.map { it.toIntOrNull() ?: return null }
        return if (parsed.isEmpty()) null else parsed
    }
}

class AppUpdateChecker(
    private val client: OkHttpClient = RssFetcher.defaultClient()
) {
    suspend fun checkLatestRelease(currentVersion: String): Result<ReleaseInfo?> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder()
                    .url(AppEndpoints.GITHUB_LATEST_RELEASE_API)
                    .header("User-Agent", "EEMHaber/$currentVersion")
                    .header("Accept", "application/vnd.github+json")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.code == 404) return@use null
                    if (!response.isSuccessful) {
                        throw IllegalStateException("GitHub API HTTP ${response.code}")
                    }
                    val body = response.body?.string() ?: return@use null
                    val release = parseReleaseJson(body) ?: return@use null
                    if (VersionComparator.isNewer(release.tagName, currentVersion)) {
                        release
                    } else {
                        null
                    }
                }
            }
        }

    suspend fun downloadApk(
        url: String,
        destFile: File,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            destFile.parentFile?.mkdirs()
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "EEMHaber-Updater")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("İndirme hatası: HTTP ${response.code}")
                }
                val body = response.body ?: throw IllegalStateException("Boş APK yanıtı")
                val totalBytes = body.contentLength()
                var downloaded = 0L
                var lastPct = -1

                body.byteStream().use { input ->
                    FileOutputStream(destFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            if (totalBytes > 0L) {
                                val pct = ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                if (pct != lastPct) {
                                    lastPct = pct
                                    onProgress(pct)
                                }
                            }
                        }
                        output.flush()
                    }
                }
                onProgress(100)
                destFile
            }
        }
    }

    companion object {
        fun parseReleaseJson(json: String): ReleaseInfo? {
            val root = JSONObject(json)
            val tagName = root.optString("tag_name").trim()
            if (tagName.isBlank()) return null
            val releasePageUrl = root.optString("html_url", AppEndpoints.GITHUB_REPO_URL).trim()
            val title = root.optString("name", tagName).trim().ifBlank { tagName }
            val notes = root.optString("body", "").trim()

            var apkUrl: String? = null
            var apkSize = 0L
            val assets = root.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name").lowercase()
                    if (name.endsWith(".apk")) {
                        apkUrl = asset.optString("browser_download_url").trim().takeIf { it.isNotBlank() }
                        apkSize = asset.optLong("size", 0L)
                        break
                    }
                }
            }

            return ReleaseInfo(
                versionName = VersionComparator.normalize(tagName),
                tagName = tagName,
                title = title,
                notes = notes,
                apkDownloadUrl = apkUrl,
                apkSizeBytes = apkSize,
                releasePageUrl = releasePageUrl
            )
        }

        fun promptInstallApk(context: Context, apkFile: File): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(settingsIntent)
                return false
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            return true
        }
    }
}
