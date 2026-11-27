package com.keith.myclinic.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.keith.myclinic.data.local.entities.ResourceEntity
import com.keith.myclinic.models.SyncStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ResourceDao {

    @Query("SELECT * FROM resources WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAllActive(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources ORDER BY name ASC")
    fun getAllIncludingTombstones(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ResourceEntity?

    @Query("SELECT * FROM resources WHERE id = :id LIMIT 1")
    fun getByIdFlow(id: String): Flow<ResourceEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(resource: ResourceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(resources: List<ResourceEntity>)

    @Query("""
        UPDATE resources 
        SET isDeleted = 1, 
            version = version + 1, 
            updatedAt = :timestamp, 
            updatedBy = :updatedBy, 
            clientId = :clientId,
            syncStatus = :syncStatus
        WHERE id = :id
    """)
    suspend fun markDeleted(
        id: String,
        timestamp: Long,
        updatedBy: String,
        clientId: String,
        syncStatus: SyncStatus = SyncStatus.PENDING
    )

    @Query("UPDATE resources SET syncStatus = :status WHERE id = :id")
    suspend fun updateSyncStatus(id: String, status: SyncStatus)

    @Query("SELECT COUNT(*) FROM resources WHERE isDeleted = 0 AND quantity <= reorderThreshold")
    fun countLowStock(): Flow<Int>

    @Query("SELECT COUNT(*) FROM resources WHERE isDeleted = 0")
    fun countAllActive(): Flow<Int>

    @Query("SELECT * FROM resources WHERE isDeleted = 0")
    suspend fun getAllActiveSnapshot(): List<ResourceEntity>
}
