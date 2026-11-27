package com.keith.myclinic.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.keith.myclinic.data.local.entities.SyncQueueEntity
import com.keith.myclinic.models.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncQueueDao {

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' OR status = 'FAILED' ORDER BY sequenceNumber ASC LIMIT 1")
    suspend fun getNextPendingOperation(): SyncQueueEntity?

    @Query("SELECT * FROM sync_queue ORDER BY sequenceNumber ASC")
    fun getAllPendingFlow(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue ORDER BY sequenceNumber ASC")
    suspend fun getAllPendingSnapshot(): List<SyncQueueEntity>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING' OR status = 'FAILED' OR status = 'SYNCING'")
    fun countPendingFlow(): Flow<Int>

    @Query("SELECT MAX(sequenceNumber) FROM sync_queue")
    suspend fun getMaxSequenceNumber(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(operation: SyncQueueEntity)

    @Query("""
        UPDATE sync_queue 
        SET status = :status, 
            lastError = :lastError, 
            retryCount = :retryCount 
        WHERE operationId = :operationId
    """)
    suspend fun updateOperationStatus(
        operationId: String,
        status: SyncStatus,
        lastError: String?,
        retryCount: Int
    )

    @Query("DELETE FROM sync_queue WHERE operationId = :operationId")
    suspend fun deleteOperation(operationId: String)

    @Query("DELETE FROM sync_queue")
    suspend fun clearQueue()
}
