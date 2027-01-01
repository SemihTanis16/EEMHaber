package com.eemhaber.app.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.eemhaber.app.BuildConfig
import com.eemhaber.app.EemHaberApplication
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class BackgroundSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? EemHaberApplication ?: return Result.failure()
        val repository = app.repository
        return runCatching {
            repository.syncRemoteConfig()
            repository.refreshNews()
            if (repository.autoTranslateEn.first()) {
                repository.prepareTranslationModel()
                repository.translatePendingEnglishNews(limit = 25)
            }
            repository.refreshBursaJobs()
            repository.checkAppUpdate(BuildConfig.VERSION_NAME)
            Result.success()
        }.getOrElse {
            Result.retry()
        }
    }
}

object SyncScheduler {
    private const val UNIQUE_WORK_NAME = "eemhaber_auto_sync"

    fun schedule(context: Context, intervalHours: Int) {
        val manager = WorkManager.getInstance(context)
        if (intervalHours <= 0) {
            manager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }
        val clampedHours = intervalHours.coerceAtLeast(1).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = PeriodicWorkRequestBuilder<BackgroundSyncWorker>(clampedHours, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        manager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
