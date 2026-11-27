package com.keith.myclinic.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class SyncOperation(
    val operationId: String = UUID.randomUUID().toString(),
    val recordId: String,
    val operationType: OperationType,
    val payloadJson: String,
    val clientVersion: Long,
    val clientTimestamp: Long = System.currentTimeMillis(),
    val sequenceNumber: Long = 0,
    val status: SyncStatus = SyncStatus.PENDING,
    val retryCount: Int = 0,
    val lastError: String? = null
)
