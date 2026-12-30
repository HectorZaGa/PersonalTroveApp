package com.hectorzaga.personaltrove.data

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hectorzaga.personaltrove.PersonalTroveApplication
import java.util.concurrent.TimeUnit

class CatalogSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? PersonalTroveApplication ?: return Result.failure()
        return when (app.repository.syncNow(force = false)) {
            is SyncResult.Updated, SyncResult.UpToDate -> Result.success()
            is SyncResult.Error -> Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "personal_trove_periodic_sync"

        fun schedule(context: Context, config: SyncConfig) {
            val manager = WorkManager.getInstance(context)
            if (!config.autoSyncEnabled) {
                manager.cancelUniqueWork(WORK_NAME)
                return
            }

            val constraints = Constraints.Builder()
                .setRequiredNetworkType(
                    if (config.wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED
                )
                .build()

            val intervalHours = config.autoSyncIntervalHours.coerceAtLeast(1L)
            val request = PeriodicWorkRequestBuilder<CatalogSyncWorker>(
                intervalHours,
                TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()

            manager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
