package com.eemhaber.app.data.model

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu");

    companion object {
        fun fromName(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class NewsLanguageFilter(val label: String) {
    ALL("Tümü"),
    TR("Türkçe"),
    EN("Uluslararası")
}

enum class SyncIntervalHours(val hours: Int, val shortLabel: String, val label: String) {
    OFF(0, "Kapalı", "Otomatik senkronizasyon kapalı"),
    ONE_HOUR(1, "1s", "Her 1 saatte bir"),
    THREE_HOURS(3, "3s", "Her 3 saatte bir"),
    SIX_HOURS(6, "6s", "Her 6 saatte bir"),
    TWELVE_HOURS(12, "12s", "Her 12 saatte bir");

    companion object {
        fun fromHours(hours: Int?): SyncIntervalHours =
            entries.firstOrNull { it.hours == hours } ?: THREE_HOURS
    }
}
