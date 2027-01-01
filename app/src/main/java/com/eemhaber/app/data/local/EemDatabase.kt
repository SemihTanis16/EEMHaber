package com.eemhaber.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.NewsArticle

@Database(
    entities = [NewsArticle::class, JobListing::class],
    version = 2,
    exportSchema = false
)
abstract class EemDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
    abstract fun jobDao(): JobDao

    companion object {
        @Volatile
        private var instance: EemDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE news_articles ADD COLUMN translatedTitle TEXT")
                db.execSQL("ALTER TABLE news_articles ADD COLUMN translatedSummary TEXT")
                db.execSQL("ALTER TABLE news_articles ADD COLUMN translatedContent TEXT")
                db.execSQL("ALTER TABLE job_listings ADD COLUMN city TEXT NOT NULL DEFAULT 'Bursa'")
            }
        }

        fun getInstance(context: Context): EemDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EemDatabase::class.java,
                    "eemhaber.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
