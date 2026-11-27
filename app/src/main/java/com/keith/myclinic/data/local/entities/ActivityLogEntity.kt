package com.keith.myclinic.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.keith.myclinic.models.ActionType
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.SyncSource
import java.util.UUID

@Entity(
    tableName = "activity_logs",
    indices = [
        Index(value = ["recordId"]),
        Index(value = ["timestamp"])
    ]
)
data class ActivityLogEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val recordId: String,
    val actorName: String,
    val actionType: ActionType,
    val quantityDelta: Int = 0,
    val resultingQuantity: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null,
    val syncSource: SyncSource = SyncSource.LOCAL_OFFLINE
) {
    fun toDomain(): ActivityLog = ActivityLog(
        id = id,
        recordId = recordId,
        actorName = actorName,
        actionType = actionType,
        quantityDelta = quantityDelta,
        resultingQuantity = resultingQuantity,
        timestamp = timestamp,
        notes = notes,
        syncSource = syncSource
    )

    companion object {
        fun fromDomain(log: ActivityLog): ActivityLogEntity = ActivityLogEntity(
            id = log.id,
            recordId = log.recordId,
            actorName = log.actorName,
            actionType = log.actionType,
            quantityDelta = log.quantityDelta,
            resultingQuantity = log.resultingQuantity,
            timestamp = log.timestamp,
            notes = log.notes,
            syncSource = log.syncSource
        )
    }
}
