package com.unseen.app.core.domain.repository

import kotlinx.coroutines.flow.Flow

// How many writes are still waiting in the outbox. Settings shows it as the sync status, and
// the log-out dialog uses it to warn that unsent changes would be lost.
interface SyncRepository {

    val pendingCount: Flow<Int>
}
