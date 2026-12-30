package com.eemhaber.app.data.repository

import com.eemhaber.app.data.local.EemDatabase
import com.eemhaber.app.data.local.PreferencesManager
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.data.model.RssSource
import com.eemhaber.app.data.model.RssSources
import com.eemhaber.app.data.model.ThemeMode
import com.eemhaber.app.data.remote.AppUpdateChecker
import com.eemhaber.app.data.remote.FeedFetchResult
import com.eemhaber.app.data.remote.ReleaseInfo
import com.eemhaber.app.data.remote.RemoteConfigFetcher
import com.eemhaber.app.data.remote.RssFetcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.UUID

class EemRepository(
    private val database: EemDatabase,
    val preferences: PreferencesManager,
    private val rssFetcher: RssFetcher = RssFetcher(),
    private val remoteConfigFetcher: RemoteConfigFetcher = RemoteConfigFetcher(),
    private val appUpdateChecker: AppUpdateChecker = AppUpdateChecker()
) {
    private val newsDao = database.newsDao()
    private val jobDao = database.jobDao()

    fun observeNews(): Flow<List<NewsArticle>> = newsDao.observeAll()
    fun observeBookmarkedNews(): Flow<List<NewsArticle>> = newsDao.observeBookmarked()
    fun observeArticle(id: String): Flow<NewsArticle?> = newsDao.observeById(id)

    fun observeJobs(): Flow<List<JobListing>> = jobDao.observeAll()
    fun observeBookmarkedJobs(): Flow<List<JobListing>> = jobDao.observeBookmarked()
    fun observeJob(id: String): Flow<JobListing?> = jobDao.observeById(id)

    val themeMode: Flow<ThemeMode> = preferences.themeMode
    val disabledSourceIds: Flow<Set<String>> = preferences.disabledSourceIds
    val lastNewsSyncAt: Flow<Long> = preferences.lastNewsSyncAt
    val lastJobsSyncAt: Flow<Long> = preferences.lastJobsSyncAt
    val readerFontScale: Flow<Float> = preferences.readerFontScale
    val syncIntervalHours: Flow<Int> = preferences.syncIntervalHours
    val lastRemoteConfigSyncAt: Flow<Long> = preferences.lastRemoteConfigSyncAt
    val cachedAvailableUpdate: Flow<ReleaseInfo?> = preferences.cachedAvailableUpdate

    val activeNewsSources: Flow<List<RssSource>> = preferences.cachedRemoteFeedsJson.map { cachedJson ->
        resolveNewsSources(cachedJson)
    }

    private fun resolveNewsSources(cachedJson: String?): List<RssSource> {
        if (cachedJson.isNullOrBlank()) return RssSources.newsSources
        return runCatching {
            val catalog = RemoteConfigFetcher.parseFeedsJson(cachedJson)
            catalog.newsSources.ifEmpty { RssSources.newsSources }
        }.getOrDefault(RssSources.newsSources)
    }

    private fun resolveBursaJobSources(cachedJson: String?): List<RssSource> {
        if (cachedJson.isNullOrBlank()) return RssSources.bursaJobSources
        return runCatching {
            val catalog = RemoteConfigFetcher.parseFeedsJson(cachedJson)
            catalog.bursaJobSources.ifEmpty { RssSources.bursaJobSources }
        }.getOrDefault(RssSources.bursaJobSources)
    }

    suspend fun ensureSeeded() {
        val now = System.currentTimeMillis()
        if (newsDao.count() == 0) {
            newsDao.upsertAll(SeedData.initialNews(now))
        }
        if (jobDao.count() == 0) {
            jobDao.upsertAll(SeedData.initialBursaJobs(now))
        }
    }

    suspend fun syncRemoteConfig(): Boolean {
        var anyUpdated = false
        val feedsRes = remoteConfigFetcher.fetchFeedsCatalogRaw()
        feedsRes.onSuccess { json ->
            runCatching {
                val parsed = RemoteConfigFetcher.parseFeedsJson(json)
                if (parsed.newsSources.isNotEmpty()) {
                    preferences.saveRemoteFeedsJson(json, System.currentTimeMillis())
                    anyUpdated = true
                }
            }
        }

        val remoteJobsRes = remoteConfigFetcher.fetchBursaJobsRemote()
        remoteJobsRes.onSuccess { remoteJobs ->
            if (remoteJobs.isNotEmpty()) {
                val bookmarkedIds = jobDao.getBookmarkedIds().toSet()
                val merged = remoteJobs.map { job ->
                    if (job.id in bookmarkedIds) job.copy(isBookmarked = true) else job
                }
                jobDao.deleteRemoteCuratedNonBookmarked()
                jobDao.upsertAll(merged)
                anyUpdated = true
            }
        }
        return anyUpdated
    }

    suspend fun refreshNews(): FeedFetchResult<NewsArticle> {
        val cachedJson = preferences.cachedRemoteFeedsJson.first()
        val sources = resolveNewsSources(cachedJson)
        val disabled = preferences.disabledSourceIds.first()
        val enabledSources = sources.filterNot { it.id in disabled }
        if (enabledSources.isEmpty()) {
            return FeedFetchResult(emptyList(), 0, emptyList())
        }

        val result = rssFetcher.fetchNewsFeeds(enabledSources)
        if (result.items.isNotEmpty()) {
            val bookmarkedIds = newsDao.getBookmarkedIds().toSet()
            val merged = result.items.map { article ->
                if (article.id in bookmarkedIds) article.copy(isBookmarked = true) else article
            }
            newsDao.deleteSeedArticles()
            newsDao.upsertAll(merged)
            preferences.setLastNewsSyncAt(System.currentTimeMillis())
        }
        return result
    }

    suspend fun refreshBursaJobs(): FeedFetchResult<JobListing> {
        val cachedJson = preferences.cachedRemoteFeedsJson.first()
        val sources = resolveBursaJobSources(cachedJson)
        val result = rssFetcher.fetchBursaJobFeeds(sources)
        if (result.items.isNotEmpty()) {
            val bookmarkedIds = jobDao.getBookmarkedIds().toSet()
            val merged = result.items.map { job ->
                if (job.id in bookmarkedIds) job.copy(isBookmarked = true) else job
            }
            jobDao.deleteLiveRssNonBookmarked()
            jobDao.upsertAll(merged)
            preferences.setLastJobsSyncAt(System.currentTimeMillis())
        }
        return result
    }

    suspend fun checkAppUpdate(currentVersion: String): Result<ReleaseInfo?> {
        val result = appUpdateChecker.checkLatestRelease(currentVersion)
        result.onSuccess { release ->
            preferences.saveAvailableUpdate(release)
        }
        return result
    }

    suspend fun downloadAppUpdate(
        release: ReleaseInfo,
        destFile: File,
        onProgress: (Int) -> Unit
    ): Result<File> {
        val url = release.apkDownloadUrl
            ?: return Result.failure(IllegalStateException("Sürümde indirilebilir APK dosyası bulunamadı"))
        return appUpdateChecker.downloadApk(url, destFile, onProgress)
    }

    suspend fun dismissAvailableUpdate() {
        preferences.saveAvailableUpdate(null)
    }

    suspend fun toggleNewsBookmark(id: String, currentlyBookmarked: Boolean) {
        newsDao.setBookmarked(id, !currentlyBookmarked)
    }

    suspend fun toggleJobBookmark(id: String, currentlyBookmarked: Boolean) {
        jobDao.setBookmarked(id, !currentlyBookmarked)
    }

    suspend fun saveUserJob(
        existingId: String?,
        title: String,
        company: String,
        district: String,
        osbZone: String?,
        category: String,
        experienceLevel: String,
        workMode: String,
        salaryRange: String?,
        description: String,
        requirements: String,
        applyUrl: String?,
        contactInfo: String?
    ): String {
        val id = existingId ?: "user_${UUID.randomUUID()}"
        val existing = existingId?.let { jobDao.getById(it) }
        val job = JobListing(
            id = id,
            title = title.trim(),
            company = company.trim(),
            district = district.trim(),
            osbZone = osbZone?.trim()?.takeIf { it.isNotBlank() },
            category = category,
            experienceLevel = experienceLevel,
            workMode = workMode,
            salaryRange = salaryRange?.trim()?.takeIf { it.isNotBlank() },
            description = description.trim(),
            requirements = requirements.trim(),
            applyUrl = normalizeUrl(applyUrl),
            contactInfo = contactInfo?.trim()?.takeIf { it.isNotBlank() },
            sourceType = com.eemhaber.app.data.model.JobSourceType.USER,
            sourceName = "Sizin İlanınız",
            postedAt = existing?.postedAt ?: System.currentTimeMillis(),
            isBookmarked = existing?.isBookmarked ?: false
        )
        jobDao.upsert(job)
        return id
    }

    suspend fun deleteUserJob(id: String) {
        jobDao.deleteById(id)
    }

    suspend fun clearNewsCache() {
        newsDao.clearNonBookmarkedCache()
        if (newsDao.count() == 0) {
            newsDao.upsertAll(SeedData.initialNews())
        }
        preferences.setLastNewsSyncAt(0L)
    }

    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) =
        preferences.setSourceEnabled(sourceId, enabled)
    suspend fun setReaderFontScale(scale: Float) = preferences.setReaderFontScale(scale)
    suspend fun setSyncIntervalHours(hours: Int) = preferences.setSyncIntervalHours(hours)

    private fun normalizeUrl(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return null
        return when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) ||
                trimmed.startsWith("mailto:", ignoreCase = true) ||
                trimmed.startsWith("tel:", ignoreCase = true) -> trimmed
            trimmed.contains("@") && !trimmed.contains(" ") -> "mailto:$trimmed"
            trimmed.contains(".") && !trimmed.contains(" ") -> "https://$trimmed"
            else -> trimmed
        }
    }
}
