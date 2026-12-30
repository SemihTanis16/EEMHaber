package com.eemhaber.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.eemhaber.app.data.model.NewsArticle
import kotlinx.coroutines.flow.Flow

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
