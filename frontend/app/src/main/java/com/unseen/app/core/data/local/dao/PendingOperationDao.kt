package com.unseen.app.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.unseen.app.core.data.local.entity.PendingOperationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingOperationDao {

    // Oldest first, so offline actions reach the server in the order the user made them.
    @Query("SELECT * FROM pending_operations ORDER BY createdAt ASC")
    suspend fun pendingOperations(): List<PendingOperationEntity>

    @Query("SELECT COUNT(*) FROM pending_operations")
    fun observePendingCount(): Flow<Int>

    @Insert
    suspend fun insert(operation: PendingOperationEntity)

    // Kept so a repeatedly failing action can be seen in the logs.
    @Query("UPDATE pending_operations SET attempts = attempts + 1 WHERE id = :id")
    suspend fun countAttempt(id: Long)

    @Delete
    suspend fun delete(operation: PendingOperationEntity)

    @Query("DELETE FROM pending_operations")
    suspend fun clear()
}
