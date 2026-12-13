package com.unseen.app.core.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// The outbox. A write made offline is stored here and sent by SyncWorker when the internet is back.
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // What to replay, for example LIKE or SAVE, and the JSON body it needs.
    val type: String,
    val payload: String,
    val createdAt: Long,
    val attempts: Int = 0
)
