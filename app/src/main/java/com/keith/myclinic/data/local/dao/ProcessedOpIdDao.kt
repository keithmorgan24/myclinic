package com.keith.myclinic.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.keith.myclinic.data.local.entities.ProcessedOpIdEntity

@Dao
interface ProcessedOpIdDao {

    @Query("SELECT COUNT(*) > 0 FROM processed_op_ids WHERE operationId = :operationId")
    suspend fun isProcessed(operationId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(processed: ProcessedOpIdEntity)

    @Query("SELECT operationId FROM processed_op_ids")
    suspend fun getAllProcessedIds(): List<String>
}
