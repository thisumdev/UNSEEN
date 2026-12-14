package com.unseen.app.core.data.repository

import com.unseen.app.core.data.local.dao.PendingOperationDao
import com.unseen.app.core.domain.repository.SyncRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepositoryImpl @Inject constructor(
    private val pendingOperationDao: PendingOperationDao
) : SyncRepository {

    // A broken read should only mean "nothing waiting", not a crashing Settings screen.
    override val pendingCount: Flow<Int> = pendingOperationDao.observePendingCount()
        .catch { error ->
            println("[sync] could not count the outbox: $error")
            emit(0)
        }
}
