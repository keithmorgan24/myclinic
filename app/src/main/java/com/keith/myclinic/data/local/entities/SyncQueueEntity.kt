package com.keith.myclinic.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.keith.myclinic.models.OperationType
import com.keith.myclinic.models.SyncOperation
import com.keith.myclinic.models.SyncStatus

@Entity(
    tableName = "sync_queue",
    indices = [
        Index(value = ["sequenceNumber"], unique = true),
        Index(value = ["recordId"]),
        Index(value = ["status"])
    ]
)
data class SyncQueueEntity(
    @PrimaryKey
    val operationId: String,
    val recordId: String,
    val operationType: OperationType,
    val payloadJson: String,
    val clientVersion: Long,
    val clientTimestamp: Long = System.currentTimeMillis(),
    val sequenceNumber: Long = 0,
    val status: SyncStatus = SyncStatus.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null
) {
    fun toDomain(): SyncOperation = SyncOperation(
        operationId = operationId,
        recordId = recordId,
        operationType = operationType,
        payloadJson = payloadJson,
        clientVersion = clientVersion,
        clientTimestamp = clientTimestamp,
        sequenceNumber = sequenceNumber,
        status = status,
        retryCount = retryCount,
        lastError = lastError
    )

    companion object {
        fun fromDomain(op: SyncOperation): SyncQueueEntity = SyncQueueEntity(
            operationId = op.operationId,
            recordId = op.recordId,
            operationType = op.operationType,
            payloadJson = op.payloadJson,
            clientVersion = op.clientVersion,
            clientTimestamp = op.clientTimestamp,
            sequenceNumber = op.sequenceNumber,
            status = op.status,
            retryCount = op.retryCount,
            lastError = op.lastError
        )
    }
}
