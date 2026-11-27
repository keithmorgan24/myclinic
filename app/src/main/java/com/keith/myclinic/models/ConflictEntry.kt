package com.keith.myclinic.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ConflictEntry(
    val id: String = UUID.randomUUID().toString(),
    val recordId: String,
    val operationId: String,
    val winningVersion: Long,
    val rejectedVersion: Long,
    val winningPayload: String,
    val rejectedPayload: String,
    val detectedAt: Long = System.currentTimeMillis()
)
