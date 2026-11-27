package com.keith.myclinic.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "processed_op_ids")
data class ProcessedOpIdEntity(
    @PrimaryKey
    val operationId: String,
    val processedAt: Long = System.currentTimeMillis()
)
