package com.eemhaber.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.eemhaber.app.data.model.ThemeMode
import com.eemhaber.app.data.remote.ReleaseInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "eemhaber_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DISABLED_SOURCES = stringSetPreferencesKey("disabled_source_ids")
        val LAST_NEWS_SYNC = longPreferencesKey("last_news_sync_at")
        val LAST_JOBS_SYNC = longPreferencesKey("last_jobs_sync_at")
        val READER_FONT_SCALE = floatPreferencesKey("reader_font_scale")
        val SYNC_INTERVAL_HOURS = intPreferencesKey("sync_interval_hours")
        val AUTO_TRANSLATE_EN = booleanPreferencesKey("auto_translate_en")
        val CACHED_REMOTE_FEEDS_JSON = stringPreferencesKey("cached_remote_feeds_json")
        val LAST_REMOTE_CONFIG_SYNC = longPreferencesKey("last_remote_config_sync_at")
        val LATEST_AVAILABLE_VERSION = stringPreferencesKey("latest_available_version")
        val LATEST_RELEASE_TAG = stringPreferencesKey("latest_release_tag")
        val LATEST_RELEASE_TITLE = stringPreferencesKey("latest_release_title")
        val LATEST_RELEASE_NOTES = stringPreferencesKey("latest_release_notes")
        val LATEST_RELEASE_URL = stringPreferencesKey("latest_release_url")
        val LATEST_RELEASE_APK_URL = stringPreferencesKey("latest_release_apk_url")
        val LATEST_RELEASE_APK_SIZE = longPreferencesKey("latest_release_apk_size")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        ThemeMode.fromName(prefs[Keys.THEME_MODE])
    }

    val disabledSourceIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[Keys.DISABLED_SOURCES] ?: emptySet()
    }

    val lastNewsSyncAt: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_NEWS_SYNC] ?: 0L
    }

    val lastJobsSyncAt: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_JOBS_SYNC] ?: 0L
    }

    val readerFontScale: Flow<Float> = context.dataStore.data.map { prefs ->
        (prefs[Keys.READER_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f)
    }

    val syncIntervalHours: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.SYNC_INTERVAL_HOURS] ?: 3
    }

    val autoTranslateEn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTO_TRANSLATE_EN] ?: true
    }

    val cachedRemoteFeedsJson: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.CACHED_REMOTE_FEEDS_JSON]
    }

    val lastRemoteConfigSyncAt: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_REMOTE_CONFIG_SYNC] ?: 0L
    }

    val cachedAvailableUpdate: Flow<ReleaseInfo?> = context.dataStore.data.map { prefs ->
        val version = prefs[Keys.LATEST_AVAILABLE_VERSION].orEmpty()
        val tag = prefs[Keys.LATEST_RELEASE_TAG].orEmpty()
        val pageUrl = prefs[Keys.LATEST_RELEASE_URL].orEmpty()
        if (version.isBlank() || tag.isBlank() || pageUrl.isBlank()) {
            null
        } else {
            ReleaseInfo(
                versionName = version,
                tagName = tag,
                title = prefs[Keys.LATEST_RELEASE_TITLE].orEmpty().ifBlank { tag },
                notes = prefs[Keys.LATEST_RELEASE_NOTES].orEmpty(),
                apkDownloadUrl = prefs[Keys.LATEST_RELEASE_APK_URL]?.takeIf { it.isNotBlank() },
                apkSizeBytes = prefs[Keys.LATEST_RELEASE_APK_SIZE] ?: 0L,
                releasePageUrl = pageUrl
            )
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.DISABLED_SOURCES] ?: emptySet()).toMutableSet()
            if (enabled) current.remove(sourceId) else current.add(sourceId)
            prefs[Keys.DISABLED_SOURCES] = current
        }
    }

    suspend fun setLastNewsSyncAt(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_NEWS_SYNC] = timestamp }
    }

    suspend fun setLastJobsSyncAt(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_JOBS_SYNC] = timestamp }
    }

    suspend fun setReaderFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.READER_FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setSyncIntervalHours(hours: Int) {
        context.dataStore.edit { it[Keys.SYNC_INTERVAL_HOURS] = hours }
    }

    suspend fun setAutoTranslateEn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_TRANSLATE_EN] = enabled }
    }

    suspend fun saveRemoteFeedsJson(json: String, timestamp: Long) {
        context.dataStore.edit {
            it[Keys.CACHED_REMOTE_FEEDS_JSON] = json
            it[Keys.LAST_REMOTE_CONFIG_SYNC] = timestamp
        }
    }

    suspend fun saveAvailableUpdate(release: ReleaseInfo?) {
        context.dataStore.edit { prefs ->
            if (release == null) {
                prefs.remove(Keys.LATEST_AVAILABLE_VERSION)
                prefs.remove(Keys.LATEST_RELEASE_TAG)
                prefs.remove(Keys.LATEST_RELEASE_TITLE)
                prefs.remove(Keys.LATEST_RELEASE_NOTES)
                prefs.remove(Keys.LATEST_RELEASE_URL)
                prefs.remove(Keys.LATEST_RELEASE_APK_URL)
                prefs.remove(Keys.LATEST_RELEASE_APK_SIZE)
            } else {
                prefs[Keys.LATEST_AVAILABLE_VERSION] = release.versionName
                prefs[Keys.LATEST_RELEASE_TAG] = release.tagName
                prefs[Keys.LATEST_RELEASE_TITLE] = release.title
                prefs[Keys.LATEST_RELEASE_NOTES] = release.notes
                prefs[Keys.LATEST_RELEASE_URL] = release.releasePageUrl
                prefs[Keys.LATEST_RELEASE_APK_URL] = release.apkDownloadUrl.orEmpty()
                prefs[Keys.LATEST_RELEASE_APK_SIZE] = release.apkSizeBytes
            }
        }
    }
}
