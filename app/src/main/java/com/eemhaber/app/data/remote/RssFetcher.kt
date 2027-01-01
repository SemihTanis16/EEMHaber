package com.eemhaber.app.data.remote

import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.JobSourceType
import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.data.model.RssSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class FeedFetchResult<T>(
    val items: List<T>,
    val succeededSources: Int,
    val failedSources: List<String>
)

class RssFetcher(
    private val client: OkHttpClient = defaultClient()
) {
    private val concurrencyLimit = Semaphore(6)

    suspend fun fetchNewsFeeds(sources: List<RssSource>): FeedFetchResult<NewsArticle> =
        withContext(Dispatchers.IO) {
            if (sources.isEmpty()) {
                return@withContext FeedFetchResult(emptyList(), 0, emptyList())
            }
            val now = System.currentTimeMillis()
            val results = coroutineScope {
                sources.map { source ->
                    async {
                        concurrencyLimit.withPermit {
                            runCatching {
                                val xml = downloadFeed(source.url)
                                RssParser.parseNews(xml, source, fetchedAt = now)
                            }.fold(
                                onSuccess = { source to Result.success(it) },
                                onFailure = { source to Result.failure(it) }
                            )
                        }
                    }
                }.awaitAll()
            }

            val allArticles = mutableListOf<NewsArticle>()
            val failed = mutableListOf<String>()
            var succeeded = 0

            for ((source, result) in results) {
                result.onSuccess { articles ->
                    if (articles.isNotEmpty()) {
                        allArticles.addAll(articles)
                        succeeded++
                    } else {
                        failed.add(source.name)
                    }
                }.onFailure {
                    failed.add(source.name)
                }
            }

            val deduped = allArticles
                .distinctBy { it.link.lowercase().trimEnd('/') }
                .sortedByDescending { it.publishedAt }

            FeedFetchResult(deduped, succeeded, failed)
        }

    suspend fun fetchBursaJobFeeds(sources: List<RssSource>): FeedFetchResult<JobListing> =
        withContext(Dispatchers.IO) {
            if (sources.isEmpty()) {
                return@withContext FeedFetchResult(emptyList(), 0, emptyList())
            }
            val now = System.currentTimeMillis()
            val results = coroutineScope {
                sources.map { source ->
                    async {
                        concurrencyLimit.withPermit {
                            runCatching {
                                val xml = downloadFeed(source.url)
                                val rawItems = RssParser.parseRaw(xml, fallbackNow = now)
                                rawItems.take(15).map { raw -> mapToBursaJob(raw, source) }
                            }.fold(
                                onSuccess = { source to Result.success(it) },
                                onFailure = { source to Result.failure(it) }
                            )
                        }
                    }
                }.awaitAll()
            }

            val allJobs = mutableListOf<JobListing>()
            val failed = mutableListOf<String>()
            var succeeded = 0

            for ((source, result) in results) {
                result.onSuccess { jobs ->
                    if (jobs.isNotEmpty()) {
                        allJobs.addAll(jobs)
                        succeeded++
                    } else {
                        failed.add(source.name)
                    }
                }.onFailure {
                    failed.add(source.name)
                }
            }

            FeedFetchResult(
                items = allJobs.distinctBy { it.id }.sortedByDescending { it.postedAt },
                succeededSources = succeeded,
                failedSources = failed
            )
        }

    private fun mapToBursaJob(raw: RawFeedItem, source: RssSource): JobListing {
        val combinedText = "${raw.title} ${raw.description}"
        val (city, district, osbZone) = CategoryClassifier.detectCityAndDistrict(
            text = combinedText,
            defaultCity = source.defaultCity ?: "Bursa"
        )
        val category = CategoryClassifier.classify(
            title = raw.title,
            summary = raw.description,
            tags = raw.categories,
            fallback = source.defaultCategory
        )
        val parts = raw.title.split(" - ")
        val cleanTitle = parts.firstOrNull()?.trim().orEmpty().ifBlank { raw.title }
        val publisher = if (parts.size > 1) parts.last().trim() else source.name

        val id = "rss_${RssParser.deterministicId(raw.link.ifBlank { raw.title })}"
        return JobListing(
            id = id,
            title = cleanTitle,
            company = publisher,
            city = city,
            district = district,
            osbZone = osbZone,
            category = category.name,
            experienceLevel = CategoryClassifier.detectExperienceLevel(combinedText),
            workMode = CategoryClassifier.detectWorkMode(combinedText),
            salaryRange = null,
            description = raw.content.ifBlank { raw.description },
            requirements = listOf(city, osbZone ?: district, category.shortName).joinToString(", "),
            applyUrl = raw.link,
            contactInfo = "Kaynak duyuru üzerinden başvuru",
            sourceType = JobSourceType.LIVE_RSS,
            sourceName = publisher,
            postedAt = raw.publishedAt,
            isBookmarked = false
        )
    }

    private fun downloadFeed(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
            )
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            return response.body?.string() ?: throw IllegalStateException("Boş yanıt")
        }
    }

    companion object {
        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
