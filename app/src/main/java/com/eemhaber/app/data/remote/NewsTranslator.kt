package com.eemhaber.app.data.remote

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.net.URLEncoder

enum class TranslationModelState(val label: String) {
    IDLE("Hazırlanıyor"),
    DOWNLOADING("Çeviri modeli indiriliyor"),
    READY("Cihaz içi ML Kit hazır"),
    ONLINE_FALLBACK("Çevrimiçi çeviri aktif")
}

object TranslationParser {
    fun parseGoogleTranslateJson(json: String): String? {
        if (json.isBlank()) return null
        return runCatching {
            val root = JSONArray(json)
            val sentences = root.optJSONArray(0) ?: return null
            val sb = StringBuilder()
            for (i in 0 until sentences.length()) {
                val segment = sentences.optJSONArray(i) ?: continue
                val piece = segment.optString(0, "")
                sb.append(piece)
            }
            sb.toString().trim().takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun chunkText(text: String, maxChunkSize: Int = 1400): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()
        if (cleaned.length <= maxChunkSize) return listOf(cleaned)

        val chunks = mutableListOf<String>()
        val paragraphs = cleaned.split(Regex("\\n{2,}"))
        val current = StringBuilder()

        for (para in paragraphs) {
            val trimmedPara = para.trim()
            if (trimmedPara.isEmpty()) continue
            if (trimmedPara.length > maxChunkSize) {
                if (current.isNotEmpty()) {
                    chunks.add(current.toString().trim())
                    current.setLength(0)
                }
                chunks.addAll(splitBySentences(trimmedPara, maxChunkSize))
            } else if (current.isEmpty()) {
                current.append(trimmedPara)
            } else if (current.length + 2 + trimmedPara.length <= maxChunkSize) {
                current.append("\n\n").append(trimmedPara)
            } else {
                chunks.add(current.toString().trim())
                current.setLength(0)
                current.append(trimmedPara)
            }
        }
        if (current.isNotEmpty()) {
            chunks.add(current.toString().trim())
        }
        return chunks
    }

    private fun splitBySentences(text: String, maxChunkSize: Int): List<String> {
        val parts = text.split(Regex("(?<=[.!?])\\s+"))
        val out = mutableListOf<String>()
        val buf = StringBuilder()
        for (part in parts) {
            if (part.length > maxChunkSize) {
                if (buf.isNotEmpty()) {
                    out.add(buf.toString().trim())
                    buf.setLength(0)
                }
                var idx = 0
                while (idx < part.length) {
                    val end = (idx + maxChunkSize).coerceAtMost(part.length)
                    out.add(part.substring(idx, end).trim())
                    idx = end
                }
            } else if (buf.isEmpty()) {
                buf.append(part)
            } else if (buf.length + 1 + part.length <= maxChunkSize) {
                buf.append(' ').append(part)
            } else {
                out.add(buf.toString().trim())
                buf.setLength(0)
                buf.append(part)
            }
        }
        if (buf.isNotEmpty()) {
            out.add(buf.toString().trim())
        }
        return out
    }
}

class NewsTranslator(
    private val client: OkHttpClient = RssFetcher.defaultClient()
) {
    private val _modelState = MutableStateFlow(TranslationModelState.IDLE)
    val modelState: StateFlow<TranslationModelState> = _modelState.asStateFlow()

    private val modelMutex = Mutex()
    private val mlKitClient: Translator? by lazy {
        runCatching {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.TURKISH)
                .build()
            Translation.getClient(options)
        }.getOrNull()
    }

    suspend fun ensureModelReady(): Boolean = withContext(Dispatchers.IO) {
        if (_modelState.value == TranslationModelState.READY) return@withContext true
        modelMutex.withLock {
            if (_modelState.value == TranslationModelState.READY) return@withLock true
            val translator = mlKitClient ?: run {
                _modelState.value = TranslationModelState.ONLINE_FALLBACK
                return@withLock false
            }
            _modelState.value = TranslationModelState.DOWNLOADING
            val conditions = DownloadConditions.Builder().build()
            val ok = runCatching {
                translator.downloadModelIfNeeded(conditions).await()
                true
            }.getOrDefault(false)
            _modelState.value = if (ok) {
                TranslationModelState.READY
            } else {
                TranslationModelState.ONLINE_FALLBACK
            }
            ok
        }
    }

    suspend fun translateEnToTr(text: String): String? = withContext(Dispatchers.IO) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return@withContext null

        val chunks = TranslationParser.chunkText(cleaned, maxChunkSize = 1200)
        if (chunks.isEmpty()) return@withContext null

        val useMlKit = _modelState.value == TranslationModelState.READY && mlKitClient != null
        val translatedChunks = mutableListOf<String>()

        for (chunk in chunks) {
            val translated = if (useMlKit) {
                runCatching { mlKitClient!!.translate(chunk).await().trim() }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: translateOnline(chunk)
            } else {
                translateOnline(chunk)
            }
            if (translated.isNullOrBlank()) return@withContext null
            translatedChunks.add(translated)
        }
        translatedChunks.joinToString("\n\n").trim().takeIf { it.isNotBlank() }
    }

    suspend fun translateArticlePreview(title: String, summary: String): Pair<String, String>? {
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        if (cleanTitle.isBlank()) return null

        val trTitle = translateEnToTr(cleanTitle) ?: return null
        val trSummary = if (cleanSummary.isBlank() || cleanSummary == cleanTitle) {
            trTitle
        } else {
            translateEnToTr(cleanSummary) ?: cleanSummary
        }
        return trTitle to trSummary
    }

    suspend fun translateFullContent(content: String): String? = translateEnToTr(content)

    private fun translateOnline(chunk: String): String? {
        return runCatching {
            val encoded = URLEncoder.encode(chunk, "UTF-8")
            val url =
                "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=tr&dt=t&q=$encoded"
            val request = Request.Builder()
                .url(url)
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
                )
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                TranslationParser.parseGoogleTranslateJson(body)
            }
        }.getOrNull()
    }
}
