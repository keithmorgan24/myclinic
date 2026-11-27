package com.keith.myclinic.models

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ActivityLog(
    val id: String = UUID.randomUUID().toString(),
    val recordId: String,
    val actorName: String,
    val actionType: ActionType,
    val quantityDelta: Int = 0,
    val resultingQuantity: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null,
    val syncSource: SyncSource = SyncSource.LOCAL_OFFLINE
)
