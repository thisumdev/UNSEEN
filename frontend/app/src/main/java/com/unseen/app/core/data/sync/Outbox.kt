package com.unseen.app.core.data.sync

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.unseen.app.core.data.local.dao.PendingOperationDao
import com.unseen.app.core.data.local.entity.PendingOperationEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// The writing end of the outbox: a repository hands a failed-or-offline action to this class,
// which stores it and asks WorkManager to send it as soon as there is internet again.
@Singleton
class Outbox @Inject constructor(
    private val pendingOperationDao: PendingOperationDao,
    @param:ApplicationContext private val context: Context
) {

    suspend fun add(type: PendingOperationType, payload: String) {
        try {
            pendingOperationDao.insert(
                PendingOperationEntity(
                    type = type.name,
                    payload = payload,
                    createdAt = System.currentTimeMillis()
                )
            )
            println("[sync] queued $type")
            scheduleSync()
        } catch (error: Exception) {
            // The action is lost, but the screen has already shown it; crashing would be worse.
            println("[sync] could not queue $type: $error")
        }
    }

    // One named job: asking twice while it is already waiting must not queue a second worker.
    fun scheduleSync() {
        try {
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                SyncWorker.WORK_NAME,
                ExistingWorkPolicy.KEEP,
                request
            )
            println("[sync] sync work scheduled")
        } catch (error: Exception) {
            println("[sync] could not schedule the sync: $error")
        }
    }
}
