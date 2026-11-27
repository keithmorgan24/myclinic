package com.keith.myclinic.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.keith.myclinic.data.repository.ClinicResourceRepositoryImpl
import java.util.concurrent.TimeUnit

/**
 * Background WorkManager Worker:
 * Ensures the Durable FIFO Queue drains reliably when the app is in the background or killed.
 */
class FifoSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val repository = ClinicResourceRepositoryImpl(applicationContext)
        val success = repository.synchronizePendingQueue()
        return if (success) Result.success() else Result.retry()
    }

    companion object {
        private const val WORK_NAME = "MyClinic_Fifo_Sync_Worker"

        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = PeriodicWorkRequestBuilder<FifoSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
        }
    }
}
