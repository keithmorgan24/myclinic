package com.keith.myclinic.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.keith.myclinic.models.ConflictEntry
import java.util.UUID

@Entity(
    tableName = "conflict_logs",
    indices = [
        Index(value = ["recordId"]),
        Index(value = ["detectedAt"])
    ]
)
data class ConflictLogEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val recordId: String,
    val operationId: String,
    val winningVersion: Long,
    val rejectedVersion: Long,
    val winningPayload: String,
    val rejectedPayload: String,
    val detectedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): ConflictEntry = ConflictEntry(
        id = id,
        recordId = recordId,
        operationId = operationId,
        winningVersion = winningVersion,
        rejectedVersion = rejectedVersion,
        winningPayload = winningPayload,
        rejectedPayload = rejectedPayload,
        detectedAt = detectedAt
    )

    companion object {
        fun fromDomain(entry: ConflictEntry): ConflictLogEntity = ConflictLogEntity(
            id = entry.id,
            recordId = entry.recordId,
            operationId = entry.operationId,
            winningVersion = entry.winningVersion,
            rejectedVersion = entry.rejectedVersion,
            winningPayload = entry.winningPayload,
            rejectedPayload = entry.rejectedPayload,
            detectedAt = entry.detectedAt
        )
    }
}
