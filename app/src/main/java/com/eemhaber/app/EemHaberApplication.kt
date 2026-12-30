package com.eemhaber.app

import android.app.Application
import com.eemhaber.app.data.local.EemDatabase
import com.eemhaber.app.data.local.PreferencesManager
import com.eemhaber.app.data.repository.EemRepository
import com.eemhaber.app.worker.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EemHaberApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val repository: EemRepository by lazy {
        val db = EemDatabase.getInstance(this)
        val prefs = PreferencesManager(this)
        EemRepository(db, prefs)
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            val hours = runCatching { repository.syncIntervalHours.first() }.getOrDefault(3)
            SyncScheduler.schedule(this@EemHaberApplication, hours)
        }
    }
}
