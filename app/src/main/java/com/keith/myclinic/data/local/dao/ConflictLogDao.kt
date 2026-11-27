package com.keith.myclinic.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.keith.myclinic.data.local.entities.ConflictLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConflictLogDao {

    @Query("SELECT * FROM conflict_logs ORDER BY detectedAt DESC")
    fun getAllConflicts(): Flow<List<ConflictLogEntity>>

    @Query("SELECT * FROM conflict_logs WHERE recordId = :recordId ORDER BY detectedAt DESC")
    fun getConflictsForResource(recordId: String): Flow<List<ConflictLogEntity>>

    @Query("SELECT COUNT(*) FROM conflict_logs")
    fun countConflicts(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conflict: ConflictLogEntity)
}
