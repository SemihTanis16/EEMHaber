package com.eemhaber.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_articles")
data class NewsArticle(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val link: String,
    val imageUrl: String?,
    val sourceName: String,
    val sourceId: String,
    val language: String,
    val category: String,
    val companyTag: String? = null,
    val publishedAt: Long,
    val fetchedAt: Long,
    val isBookmarked: Boolean = false,
    val isSeed: Boolean = false,
    val translatedTitle: String? = null,
    val translatedSummary: String? = null,
    val translatedContent: String? = null
) {
    val categoryEnum: EemCategory
        get() = EemCategory.fromNameOrDefault(category)

    val hasTurkishTranslation: Boolean
        get() = language == "EN" && !translatedTitle.isNullOrBlank()

    fun displayTitle(preferTurkish: Boolean): String =
        if (preferTurkish && language == "EN" && !translatedTitle.isNullOrBlank()) {
            translatedTitle
        } else {
            title
        }

    fun displaySummary(preferTurkish: Boolean): String =
        if (preferTurkish && language == "EN" && !translatedSummary.isNullOrBlank()) {
            translatedSummary
        } else {
            summary
        }

    fun displayContent(preferTurkish: Boolean): String =
        if (preferTurkish && language == "EN" && !translatedContent.isNullOrBlank()) {
            translatedContent
        } else {
            content.ifBlank { displaySummary(preferTurkish) }
        }
}
