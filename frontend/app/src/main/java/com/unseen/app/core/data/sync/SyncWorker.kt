package com.unseen.app.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.unseen.app.core.data.local.dao.PendingOperationDao
import com.unseen.app.core.data.local.dao.PlaceDao
import com.unseen.app.core.data.local.entity.PendingOperationEntity
import com.unseen.app.core.data.remote.UnseenApi
import com.unseen.app.core.data.remote.dto.ReportRequestDto
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.serialization.json.Json

// Sends everything waiting in the outbox, oldest first, and leaves behind anything that failed
// so WorkManager can try it again. The constraint on the request means it only runs online.
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val api: UnseenApi,
    private val pendingOperationDao: PendingOperationDao,
    private val placeDao: PlaceDao,
    private val json: Json
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val operations = try {
            pendingOperationDao.pendingOperations()
        } catch (error: Exception) {
            println("[sync] could not read the outbox: $error")
            return Result.retry()
        }

        if (operations.isEmpty()) {
            println("[sync] nothing to send")
            return Result.success()
        }

        println("[sync] sending ${operations.size} queued actions")
        var failed = 0

        for (operation in operations) {
            if (send(operation)) {
                remove(operation)
            } else {
                failed++
                countAttempt(operation)
            }
        }

        println("[sync] finished with $failed still waiting")
        if (failed == 0) {
            clearMarkers()
            return Result.success()
        }
        return Result.retry()
    }

    // One queued action. The payload is the place id, except for a report, which is its body.
    private suspend fun send(operation: PendingOperationEntity): Boolean = try {
        when (operation.type) {
            PendingOperationType.LIKE.name -> api.toggleLike(operation.payload)
            PendingOperationType.SAVE.name -> api.savePlace(operation.payload)
            PendingOperationType.UNSAVE.name -> api.unsavePlace(operation.payload)
            PendingOperationType.REPORT.name ->
                api.createReport(json.decodeFromString<ReportRequestDto>(operation.payload))
            // A row written by an older version of the app is dropped rather than retried forever.
            else -> println("[sync] unknown action ${operation.type}, dropping it")
        }
        true
    } catch (error: Exception) {
        println("[sync] ${operation.type} failed: ${error.javaClass.simpleName}")
        false
    }

    private suspend fun remove(operation: PendingOperationEntity) {
        try {
            pendingOperationDao.delete(operation)
        } catch (error: Exception) {
            println("[sync] could not drop a sent action: $error")
        }
    }

    private suspend fun countAttempt(operation: PendingOperationEntity) {
        try {
            pendingOperationDao.countAttempt(operation.id)
        } catch (error: Exception) {
            println("[sync] could not count the attempt: $error")
        }
    }

    // Only once the whole outbox is empty do the "Waiting to sync" markers come off.
    private suspend fun clearMarkers() {
        try {
            placeDao.clearPendingChanges()
        } catch (error: Exception) {
            println("[sync] could not clear the markers: $error")
        }
    }

    companion object {
        const val WORK_NAME = "unseen-sync"
    }
}
