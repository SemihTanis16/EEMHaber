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
    val isSeed: Boolean = false
) {
    val categoryEnum: EemCategory
        get() = EemCategory.fromNameOrDefault(category)
}
