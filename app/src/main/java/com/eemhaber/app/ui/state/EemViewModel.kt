package com.eemhaber.app.ui.state

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.eemhaber.app.BuildConfig
import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.model.JobCities
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.JobSourceType
import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.data.model.NewsLanguageFilter
import com.eemhaber.app.data.model.RssSource
import com.eemhaber.app.data.model.RssSources
import com.eemhaber.app.data.model.ThemeMode
import com.eemhaber.app.data.remote.AppUpdateChecker
import com.eemhaber.app.data.remote.CategoryClassifier
import com.eemhaber.app.data.remote.ReleaseInfo
import com.eemhaber.app.data.remote.TranslationModelState
import com.eemhaber.app.data.repository.EemRepository
import com.eemhaber.app.worker.SyncScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class JobSourceFilter(val label: String) {
    ALL("Tümü"),
    LIVE_RSS("Canlı RSS"),
    REMOTE_CURATED("GitHub Rehber"),
    USER("Sizin İlanlar"),
    SAMPLE("Örnek Rehber")
}

data class NewsFilterState(
    val query: String = "",
    val category: EemCategory = EemCategory.ALL,
    val language: NewsLanguageFilter = NewsLanguageFilter.ALL,
    val selectedCompany: String = "Tümü"
)

data class JobsFilterState(
    val query: String = "",
    val city: String = JobCities.ALL,
    val district: String = "Tümü",
    val experience: String = "Tümü",
    val workMode: String = "Tümü",
    val sourceFilter: JobSourceFilter = JobSourceFilter.ALL
)

class EemViewModel(private val repository: EemRepository) : ViewModel() {

    private val _newsFilter = MutableStateFlow(NewsFilterState())
    val newsFilter: StateFlow<NewsFilterState> = _newsFilter.asStateFlow()

    private val _jobsFilter = MutableStateFlow(JobsFilterState())
    val jobsFilter: StateFlow<JobsFilterState> = _jobsFilter.asStateFlow()

    private val _isRefreshingNews = MutableStateFlow(false)
    val isRefreshingNews: StateFlow<Boolean> = _isRefreshingNews.asStateFlow()

    private val _isRefreshingJobs = MutableStateFlow(false)
    val isRefreshingJobs: StateFlow<Boolean> = _isRefreshingJobs.asStateFlow()

    private val _isTranslatingNews = MutableStateFlow(false)
    val isTranslatingNews: StateFlow<Boolean> = _isTranslatingNews.asStateFlow()

    private val _translatingArticleId = MutableStateFlow<String?>(null)
    val translatingArticleId: StateFlow<String?> = _translatingArticleId.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _updateDownloadProgress = MutableStateFlow<Int?>(null)
    val updateDownloadProgress: StateFlow<Int?> = _updateDownloadProgress.asStateFlow()

    private val _newsBanner = MutableStateFlow<String?>(null)
    val newsBanner: StateFlow<String?> = _newsBanner.asStateFlow()

    private val _jobsBanner = MutableStateFlow<String?>(null)
    val jobsBanner: StateFlow<String?> = _jobsBanner.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val themeMode: StateFlow<ThemeMode> = repository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    val autoTranslateEn: StateFlow<Boolean> = repository.autoTranslateEn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val translationModelState: StateFlow<TranslationModelState> = repository.translationModelState

    val translatedEnglishCount: StateFlow<Int> = repository.observeTranslatedEnglishCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val disabledSourceIds: StateFlow<Set<String>> = repository.disabledSourceIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val activeNewsSources: StateFlow<List<RssSource>> = repository.activeNewsSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RssSources.newsSources)

    val lastNewsSyncAt: StateFlow<Long> = repository.lastNewsSyncAt
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val lastJobsSyncAt: StateFlow<Long> = repository.lastJobsSyncAt
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val lastRemoteConfigSyncAt: StateFlow<Long> = repository.lastRemoteConfigSyncAt
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0L)

    val syncIntervalHours: StateFlow<Int> = repository.syncIntervalHours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 3)

    val readerFontScale: StateFlow<Float> = repository.readerFontScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 1.0f)

    val availableUpdate: StateFlow<ReleaseInfo?> = repository.cachedAvailableUpdate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val allNews: StateFlow<List<NewsArticle>> = repository.observeNews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalEnglishCount: StateFlow<Int> = allNews
        .map { list -> list.count { it.language == "EN" && !it.isSeed } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val allJobs: StateFlow<List<JobListing>> = repository.observeJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredNews: StateFlow<List<NewsArticle>> = combine(allNews, _newsFilter) { items, filter ->
        val queryLower = CategoryClassifier.toTrLower(filter.query.trim())
        val selectedCompany = filter.selectedCompany
        items.filter { article ->
            val matchCat = filter.category == EemCategory.ALL || article.category == filter.category.name
            val matchLang = when (filter.language) {
                NewsLanguageFilter.ALL -> true
                NewsLanguageFilter.TR -> article.language == "TR"
                NewsLanguageFilter.EN -> article.language == "EN"
            }
            val matchCompany = selectedCompany == "Tümü" ||
                article.companyTag.equals(selectedCompany, ignoreCase = true) ||
                CategoryClassifier.toTrLower("${article.title} ${article.summary}")
                    .contains(CategoryClassifier.toTrLower(selectedCompany))
            val matchQuery = queryLower.isBlank() ||
                CategoryClassifier.toTrLower(article.title).contains(queryLower) ||
                CategoryClassifier.toTrLower(article.summary).contains(queryLower) ||
                CategoryClassifier.toTrLower(article.translatedTitle.orEmpty()).contains(queryLower) ||
                CategoryClassifier.toTrLower(article.translatedSummary.orEmpty()).contains(queryLower) ||
                CategoryClassifier.toTrLower(article.sourceName).contains(queryLower) ||
                CategoryClassifier.toTrLower(article.companyTag.orEmpty()).contains(queryLower)
            matchCat && matchLang && matchCompany && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredJobs: StateFlow<List<JobListing>> = combine(allJobs, _jobsFilter) { items, filter ->
        val queryLower = CategoryClassifier.toTrLower(filter.query.trim())
        items.filter { job ->
            val matchCity = filter.city == JobCities.ALL || job.city.equals(filter.city, ignoreCase = true)
            val matchDistrict = filter.district == "Tümü" ||
                job.district.equals(filter.district, ignoreCase = true) ||
                (job.osbZone?.equals(filter.district, ignoreCase = true) == true)
            val matchExp = filter.experience == "Tümü" || job.experienceLevel == filter.experience
            val matchMode = filter.workMode == "Tümü" || job.workMode == filter.workMode
            val matchSource = when (filter.sourceFilter) {
                JobSourceFilter.ALL -> true
                JobSourceFilter.LIVE_RSS -> job.sourceType == JobSourceType.LIVE_RSS
                JobSourceFilter.REMOTE_CURATED -> job.sourceType == JobSourceType.REMOTE_CURATED
                JobSourceFilter.USER -> job.sourceType == JobSourceType.USER
                JobSourceFilter.SAMPLE -> job.sourceType == JobSourceType.SAMPLE
            }
            val matchQuery = queryLower.isBlank() ||
                CategoryClassifier.toTrLower(job.title).contains(queryLower) ||
                CategoryClassifier.toTrLower(job.company).contains(queryLower) ||
                CategoryClassifier.toTrLower(job.city).contains(queryLower) ||
                CategoryClassifier.toTrLower(job.locationLabel).contains(queryLower) ||
                CategoryClassifier.toTrLower(job.requirements).contains(queryLower) ||
                CategoryClassifier.toTrLower(job.description).contains(queryLower)
            matchCity && matchDistrict && matchExp && matchMode && matchSource && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedNews: StateFlow<List<NewsArticle>> = repository.observeBookmarkedNews()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val bookmarkedJobs: StateFlow<List<JobListing>> = repository.observeBookmarkedJobs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshAllInternal(showSuccessToast = false)
            repository.checkAppUpdate(BuildConfig.VERSION_NAME)
        }
    }

    fun observeArticle(id: String): Flow<NewsArticle?> = repository.observeArticle(id)
    fun observeJob(id: String): Flow<JobListing?> = repository.observeJob(id)

    fun updateNewsQuery(query: String) {
        _newsFilter.value = _newsFilter.value.copy(query = query)
    }

    fun updateNewsCategory(category: EemCategory) {
        _newsFilter.value = _newsFilter.value.copy(category = category)
    }

    fun updateNewsLanguage(language: NewsLanguageFilter) {
        _newsFilter.value = _newsFilter.value.copy(language = language)
    }

    fun updateNewsCompany(company: String) {
        _newsFilter.value = _newsFilter.value.copy(selectedCompany = company)
    }

    fun resetNewsFilters() {
        _newsFilter.value = NewsFilterState()
    }

    fun updateJobsQuery(query: String) {
        _jobsFilter.value = _jobsFilter.value.copy(query = query)
    }

    fun updateJobsCity(city: String) {
        _jobsFilter.value = _jobsFilter.value.copy(city = city, district = "Tümü")
    }

    fun updateJobsDistrict(district: String) {
        _jobsFilter.value = _jobsFilter.value.copy(district = district)
    }

    fun updateJobsExperience(experience: String) {
        _jobsFilter.value = _jobsFilter.value.copy(experience = experience)
    }

    fun updateJobsWorkMode(mode: String) {
        _jobsFilter.value = _jobsFilter.value.copy(workMode = mode)
    }

    fun updateJobsSourceFilter(filter: JobSourceFilter) {
        _jobsFilter.value = _jobsFilter.value.copy(sourceFilter = filter)
    }

    fun resetJobsFilters() {
        _jobsFilter.value = JobsFilterState()
    }

    fun toggleAutoTranslateEn() {
        setAutoTranslateEn(!autoTranslateEn.value)
    }

    fun setAutoTranslateEn(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoTranslateEn(enabled)
            if (enabled) {
                _snackbarEvents.tryEmit("Otomatik Türkçe çeviri açıldı.")
                triggerPendingTranslation(showFeedback = false)
            } else {
                _snackbarEvents.tryEmit("Orijinal İngilizce görünüm seçildi.")
            }
        }
    }

    fun translateAllPendingNow() {
        triggerPendingTranslation(showFeedback = true)
    }

    private fun triggerPendingTranslation(showFeedback: Boolean) {
        if (_isTranslatingNews.value) return
        viewModelScope.launch {
            _isTranslatingNews.value = true
            try {
                repository.prepareTranslationModel()
                val count = repository.translatePendingEnglishNews(limit = 40)
                if (showFeedback) {
                    _snackbarEvents.tryEmit(
                        if (count > 0) "$count İngilizce haber Türkçeye çevrildi."
                        else "Tüm güncel İngilizce haberler zaten çevrilmiş durumda."
                    )
                }
            } finally {
                _isTranslatingNews.value = false
            }
        }
    }

    fun ensureArticleTranslated(article: NewsArticle) {
        if (article.language != "EN") return
        if (_translatingArticleId.value == article.id) return
        viewModelScope.launch {
            _translatingArticleId.value = article.id
            try {
                repository.translateArticleContentIfNeeded(article)
            } finally {
                if (_translatingArticleId.value == article.id) {
                    _translatingArticleId.value = null
                }
            }
        }
    }

    fun syncRemoteCatalogNow() {
        viewModelScope.launch {
            val updated = repository.syncRemoteConfig()
            _snackbarEvents.tryEmit(
                if (updated) "GitHub OTA kaynak listesi ve bölge kataloğu güncellendi."
                else "Uzak kaynak listesine şu an ulaşılamadı; yerel liste kullanılıyor."
            )
        }
    }

    fun refreshNews(showFeedback: Boolean = true) {
        if (_isRefreshingNews.value) return
        viewModelScope.launch {
            _isRefreshingNews.value = true
            try {
                val result = repository.refreshNews()
                when {
                    result.items.isNotEmpty() -> {
                        _newsBanner.value = if (result.failedSources.isNotEmpty()) {
                            "${result.items.size} güncel haber yüklendi (${result.failedSources.size} kaynak yanıt vermedi)."
                        } else null
                        if (showFeedback) {
                            _snackbarEvents.tryEmit("${result.succeededSources} kaynaktan ${result.items.size} haber güncellendi.")
                        }
                        if (repository.autoTranslateEn.first()) {
                            triggerPendingTranslation(showFeedback = false)
                        }
                    }
                    result.succeededSources == 0 && result.failedSources.isEmpty() -> {
                        _newsBanner.value = "Tüm haber kaynakları kapalı. Ayarlar'dan en az bir kaynak etkinleştirin."
                    }
                    else -> {
                        _newsBanner.value = "Canlı RSS bağlantısı kurulamadı. Çevrimdışı önbellek gösteriliyor."
                        if (showFeedback) {
                            _snackbarEvents.tryEmit("Çevrimdışı mod: önbellekteki haberler gösteriliyor.")
                        }
                    }
                }
            } finally {
                _isRefreshingNews.value = false
            }
        }
    }

    fun refreshBursaJobs(showFeedback: Boolean = true) {
        if (_isRefreshingJobs.value) return
        viewModelScope.launch {
            _isRefreshingJobs.value = true
            try {
                repository.syncRemoteConfig()
                val result = repository.refreshBursaJobs()
                if (result.items.isNotEmpty()) {
                    _jobsBanner.value = null
                    if (showFeedback) {
                        _snackbarEvents.tryEmit("Bursa & Balıkesir canlı akışından ${result.items.size} duyuru güncellendi.")
                    }
                } else {
                    _jobsBanner.value = "Canlı RSS akışı alınamadı; GitHub rehberi ve kayıtlı ilanlar gösteriliyor."
                    if (showFeedback) {
                        _snackbarEvents.tryEmit("Canlı ilan akışına şu an ulaşılamıyor.")
                    }
                }
            } finally {
                _isRefreshingJobs.value = false
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch { refreshAllInternal(showSuccessToast = true) }
    }

    private suspend fun refreshAllInternal(showSuccessToast: Boolean) {
        _isRefreshingNews.value = true
        _isRefreshingJobs.value = true
        try {
            repository.syncRemoteConfig()
            val newsResult = repository.refreshNews()
            _newsBanner.value = when {
                newsResult.items.isNotEmpty() && newsResult.failedSources.isNotEmpty() ->
                    "${newsResult.failedSources.size} kaynak yanıt vermedi; diğer kaynaklar güncel."
                newsResult.items.isEmpty() && newsResult.failedSources.isNotEmpty() ->
                    "İnternet bağlantısı yok veya kaynaklar yanıt vermiyor. Çevrimdışı önbellek gösteriliyor."
                else -> null
            }
            val jobsResult = repository.refreshBursaJobs()
            _jobsBanner.value = if (jobsResult.items.isEmpty()) {
                "Canlı ilan akışına şu an ulaşılamıyor; GitHub kataloğu ve kayıtlı ilanlar gösteriliyor."
            } else null
            if (showSuccessToast) {
                _snackbarEvents.tryEmit(
                    "Güncellendi: ${newsResult.items.size} haber, ${jobsResult.items.size} bölgesel duyuru"
                )
            }
            if (repository.autoTranslateEn.first() && newsResult.items.isNotEmpty()) {
                triggerPendingTranslation(showFeedback = false)
            }
        } finally {
            _isRefreshingNews.value = false
            _isRefreshingJobs.value = false
        }
    }

    fun checkForAppUpdate(manual: Boolean = true) {
        if (_isCheckingUpdate.value) return
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            try {
                val result = repository.checkAppUpdate(BuildConfig.VERSION_NAME)
                result.onSuccess { release ->
                    if (release != null) {
                        _snackbarEvents.tryEmit("Yeni sürüm bulundu: v${release.versionName}")
                    } else if (manual) {
                        _snackbarEvents.tryEmit("Uygulamanız güncel (v${BuildConfig.VERSION_NAME}).")
                    }
                }.onFailure {
                    if (manual) {
                        _snackbarEvents.tryEmit("Güncelleme kontrol edilemedi; internet bağlantınızı kontrol edin.")
                    }
                }
            } finally {
                _isCheckingUpdate.value = false
            }
        }
    }

    fun downloadAndInstallUpdate(context: Context) {
        val release = availableUpdate.value ?: return
        if (_updateDownloadProgress.value != null) return
        viewModelScope.launch {
            val destFile = File(File(context.cacheDir, "updates"), "EEMHaber-${release.versionName}.apk")
            _updateDownloadProgress.value = 0
            val result = repository.downloadAppUpdate(release, destFile) { pct ->
                _updateDownloadProgress.value = pct
            }
            _updateDownloadProgress.value = null
            result.onSuccess { file ->
                val started = AppUpdateChecker.promptInstallApk(context, file)
                if (!started) {
                    _snackbarEvents.tryEmit("Kurulum için 'Bu kaynaktan izin ver' seçeneğini açıp tekrar dokunun.")
                }
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "APK indirilemedi.")
            }
        }
    }

    fun dismissUpdateBanner() {
        viewModelScope.launch { repository.dismissAvailableUpdate() }
    }

    fun setSyncInterval(context: Context, hours: Int) {
        viewModelScope.launch {
            repository.setSyncIntervalHours(hours)
            SyncScheduler.schedule(context.applicationContext, hours)
            _snackbarEvents.tryEmit(
                if (hours <= 0) "Arka plan otomatik senkronizasyon kapatıldı"
                else "Otomatik güncelleme her $hours saatte bir çalışacak"
            )
        }
    }

    fun toggleNewsBookmark(article: NewsArticle) {
        viewModelScope.launch {
            repository.toggleNewsBookmark(article.id, article.isBookmarked)
            _snackbarEvents.tryEmit(
                if (article.isBookmarked) "Yer imlerinden kaldırıldı" else "Kaydedilenlere eklendi"
            )
        }
    }

    fun toggleJobBookmark(job: JobListing) {
        viewModelScope.launch {
            repository.toggleJobBookmark(job.id, job.isBookmarked)
            _snackbarEvents.tryEmit(
                if (job.isBookmarked) "İlan kaydedilenlerden kaldırıldı" else "İlan kaydedilenlere eklendi"
            )
        }
    }

    fun saveUserJob(
        existingId: String?,
        title: String,
        company: String,
        city: String,
        district: String,
        osbZone: String?,
        category: String,
        experienceLevel: String,
        workMode: String,
        salaryRange: String?,
        description: String,
        requirements: String,
        applyUrl: String?,
        contactInfo: String?,
        onSaved: (String) -> Unit
    ) {
        viewModelScope.launch {
            val savedId = repository.saveUserJob(
                existingId = existingId,
                title = title,
                company = company,
                city = city,
                district = district,
                osbZone = osbZone,
                category = category,
                experienceLevel = experienceLevel,
                workMode = workMode,
                salaryRange = salaryRange,
                description = description,
                requirements = requirements,
                applyUrl = applyUrl,
                contactInfo = contactInfo
            )
            _snackbarEvents.tryEmit(if (existingId == null) "$city iş ilanı eklendi" else "İlan güncellendi")
            onSaved(savedId)
        }
    }

    fun deleteUserJob(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteUserJob(id)
            _snackbarEvents.tryEmit("İlan silindi")
            onDeleted()
        }
    }

    fun cycleThemeMode() {
        val next = when (themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setSourceEnabled(sourceId: String, enabled: Boolean) {
        viewModelScope.launch { repository.setSourceEnabled(sourceId, enabled) }
    }

    fun adjustReaderFontScale(delta: Float) {
        viewModelScope.launch { repository.setReaderFontScale(readerFontScale.value + delta) }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearNewsCache()
            _snackbarEvents.tryEmit("Kaydedilmeyen haber önbelleği temizlendi")
        }
    }

    class Factory(private val repository: EemRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EemViewModel(repository) as T
        }
    }
}
