package com.eemhaber.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.eemhaber.app.data.model.JobListing
import kotlinx.coroutines.flow.Flow

@Dao
interface JobDao {
    @Query(
        """
        SELECT * FROM job_listings
        ORDER BY CASE sourceType
            WHEN 'USER' THEN 0
            WHEN 'LIVE_RSS' THEN 1
            WHEN 'REMOTE_CURATED' THEN 2
            ELSE 3
        END, postedAt DESC
        """
    )
    fun observeAll(): Flow<List<JobListing>>

    @Query("SELECT * FROM job_listings WHERE isBookmarked = 1 ORDER BY postedAt DESC")
    fun observeBookmarked(): Flow<List<JobListing>>

    @Query("SELECT * FROM job_listings WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<JobListing?>

    @Query("SELECT * FROM job_listings WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): JobListing?

    @Query("SELECT id FROM job_listings WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(job: JobListing)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(jobs: List<JobListing>)

    @Query("UPDATE job_listings SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("DELETE FROM job_listings WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM job_listings WHERE sourceType = 'LIVE_RSS' AND isBookmarked = 0")
    suspend fun deleteLiveRssNonBookmarked()

    @Query("DELETE FROM job_listings WHERE sourceType = 'REMOTE_CURATED' AND isBookmarked = 0")
    suspend fun deleteRemoteCuratedNonBookmarked()

    @Query("SELECT COUNT(*) FROM job_listings")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM job_listings WHERE city = :city")
    suspend fun countByCity(city: String): Int
}
