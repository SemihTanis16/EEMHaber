package com.eemhaber.app.data.remote

import com.eemhaber.app.data.model.AppEndpoints
import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.JobSourceType
import com.eemhaber.app.data.model.RssSource
import com.eemhaber.app.data.model.RssSources
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

data class RemoteFeedsCatalog(
    val configVersion: Int,
    val newsSources: List<RssSource>,
    val bursaJobSources: List<RssSource>
)

class RemoteConfigFetcher(
    private val client: OkHttpClient = RssFetcher.defaultClient()
) {
    suspend fun fetchFeedsCatalogRaw(): Result<String> = withContext(Dispatchers.IO) {
        downloadText(AppEndpoints.REMOTE_FEEDS_URL)
    }

    suspend fun fetchBursaJobsRemote(now: Long = System.currentTimeMillis()): Result<List<JobListing>> =
        withContext(Dispatchers.IO) {
            downloadText(AppEndpoints.REMOTE_BURSA_JOBS_URL).mapCatching { json ->
                parseBursaJobsJson(json, now)
            }
        }

    private fun downloadText(url: String): Result<String> = runCatching {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "EEMHaber/1.1 (+${AppEndpoints.GITHUB_REPO_URL})")
            .header("Accept", "application/json")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            response.body?.string() ?: throw IllegalStateException("Boş yanıt")
        }
    }

    companion object {
        fun parseFeedsJson(json: String): RemoteFeedsCatalog {
            val root = JSONObject(json)
            val version = root.optInt("configVersion", 1)
            val newsSources = parseSourceArray(
                root.optJSONArray("newsSources"),
                defaultGroup = RssSources.GROUP_GLOBAL_EE
            )
            val bursaJobSources = parseSourceArray(
                root.optJSONArray("bursaJobSources"),
                defaultGroup = RssSources.GROUP_BURSA_JOBS
            )
            return RemoteFeedsCatalog(
                configVersion = version,
                newsSources = newsSources,
                bursaJobSources = bursaJobSources
            )
        }

        private fun parseSourceArray(array: JSONArray?, defaultGroup: String): List<RssSource> {
            if (array == null) return emptyList()
            val list = mutableListOf<RssSource>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                val url = obj.optString("url").trim()
                if (id.isBlank() || name.isBlank() || url.isBlank()) continue
                val lang = obj.optString("language", "EN").trim().uppercase()
                val desc = obj.optString("description", "").trim()
                val defaultCat = EemCategory.fromNameOrDefault(obj.optString("defaultCategory"))
                val reqFilter = obj.optBoolean("requiresKeywordFilter", false)
                val group = obj.optString("group", defaultGroup).trim().ifBlank { defaultGroup }
                val defaultCompany = obj.optString("defaultCompany", "").trim().takeIf { it.isNotBlank() }
                val defaultCity = obj.optString("defaultCity", "").trim().takeIf { it.isNotBlank() }
                list.add(
                    RssSource(
                        id = id,
                        name = name,
                        url = url,
                        language = lang,
                        description = desc,
                        defaultCategory = defaultCat,
                        requiresKeywordFilter = reqFilter,
                        group = group,
                        defaultCompany = defaultCompany,
                        defaultCity = defaultCity
                    )
                )
            }
            return list
        }

        fun parseBursaJobsJson(json: String, now: Long = System.currentTimeMillis()): List<JobListing> {
            val root = JSONObject(json)
            val arr = root.optJSONArray("jobs") ?: return emptyList()
            val list = mutableListOf<JobListing>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                val title = obj.optString("title").trim()
                val company = obj.optString("company").trim()
                val description = obj.optString("description").trim()
                if (id.isBlank() || title.isBlank() || company.isBlank()) continue
                list.add(
                    JobListing(
                        id = id,
                        title = title,
                        company = company,
                        city = obj.optString("city", "Bursa").trim().ifBlank { "Bursa" },
                        district = obj.optString("district", "Nilüfer").trim(),
                        osbZone = obj.optString("osbZone", "").trim().takeIf { it.isNotBlank() },
                        category = EemCategory.fromNameOrDefault(obj.optString("category")).name,
                        experienceLevel = obj.optString("experienceLevel", "Deneyimli (2-5 Yıl)").trim(),
                        workMode = obj.optString("workMode", "Tam Zamanlı").trim(),
                        salaryRange = obj.optString("salaryRange", "").trim().takeIf { it.isNotBlank() },
                        description = description,
                        requirements = obj.optString("requirements", "").trim(),
                        applyUrl = obj.optString("applyUrl", "").trim().takeIf { it.isNotBlank() },
                        contactInfo = obj.optString("contactInfo", "").trim().takeIf { it.isNotBlank() },
                        sourceType = JobSourceType.REMOTE_CURATED,
                        sourceName = obj.optString("sourceName", "GitHub Bölge Kataloğu").trim(),
                        postedAt = obj.optLong("postedAt", now - i * 3_600_000L),
                        isBookmarked = false
                    )
                )
            }
            return list
        }
    }
}
