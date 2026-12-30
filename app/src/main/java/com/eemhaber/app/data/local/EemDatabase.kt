package com.eemhaber.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.NewsArticle

@Database(
    entities = [NewsArticle::class, JobListing::class],
    version = 1,
    exportSchema = false
)
abstract class EemDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao
    abstract fun jobDao(): JobDao

    companion object {
        @Volatile
        private var instance: EemDatabase? = null

        fun getInstance(context: Context): EemDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EemDatabase::class.java,
                    "eemhaber.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
        }
    }
}
