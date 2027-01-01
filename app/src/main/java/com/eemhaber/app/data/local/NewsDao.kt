package com.eemhaber.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.eemhaber.app.data.model.NewsArticle
import kotlinx.coroutines.flow.Flow

data class ArticleTranslationSnapshot(
    val id: String,
    val translatedTitle: String?,
    val translatedSummary: String?,
    val translatedContent: String?
)

@Dao
interface NewsDao {
    @Query("SELECT * FROM news_articles ORDER BY publishedAt DESC")
    fun observeAll(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE isBookmarked = 1 ORDER BY publishedAt DESC")
    fun observeBookmarked(): Flow<List<NewsArticle>>

    @Query("SELECT * FROM news_articles WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<NewsArticle?>

    @Query("SELECT id FROM news_articles WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("SELECT id, translatedTitle, translatedSummary, translatedContent FROM news_articles WHERE translatedTitle IS NOT NULL")
    suspend fun getExistingTranslations(): List<ArticleTranslationSnapshot>

    @Query("SELECT * FROM news_articles WHERE language = 'EN' AND isSeed = 0 AND (translatedTitle IS NULL OR translatedTitle = '') ORDER BY publishedAt DESC LIMIT :limit")
    suspend fun getUntranslatedEnglish(limit: Int = 40): List<NewsArticle>

    @Query("UPDATE news_articles SET translatedTitle = :title, translatedSummary = :summary WHERE id = :id")
    suspend fun updatePreviewTranslation(id: String, title: String, summary: String)

    @Query("UPDATE news_articles SET translatedContent = :content WHERE id = :id")
    suspend fun updateContentTranslation(id: String, content: String)

    @Query("SELECT COUNT(*) FROM news_articles WHERE language = 'EN' AND isSeed = 0 AND translatedTitle IS NOT NULL AND translatedTitle != ''")
    fun observeTranslatedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(articles: List<NewsArticle>)

    @Query("UPDATE news_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("DELETE FROM news_articles WHERE isSeed = 1 AND isBookmarked = 0")
    suspend fun deleteSeedArticles()

    @Query("DELETE FROM news_articles WHERE isBookmarked = 0 AND isSeed = 0")
    suspend fun clearNonBookmarkedCache()

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun count(): Int
}
