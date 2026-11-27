package com.keith.myclinic.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: ResourceCategory,
    val quantity: Int,
    val reorderThreshold: Int,
    val location: String,
    val notes: String? = null,
    val version: Long = 1,
    val isDeleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedBy: String = "Clinic Staff",
    val clientId: String = "local-device",
    val syncStatus: SyncStatus = SyncStatus.SYNCED
) {
    fun toDomain(): ClinicResource = ClinicResource(
        id = id,
        name = name,
        category = category,
        quantity = quantity,
        reorderThreshold = reorderThreshold,
        location = location,
        notes = notes,
        version = version,
        isDeleted = isDeleted,
        updatedAt = updatedAt,
        updatedBy = updatedBy,
        clientId = clientId,
        syncStatus = syncStatus
    )

    companion object {
        fun fromDomain(resource: ClinicResource): ResourceEntity = ResourceEntity(
            id = resource.id,
            name = resource.name,
            category = resource.category,
            quantity = resource.quantity,
            reorderThreshold = resource.reorderThreshold,
            location = resource.location,
            notes = resource.notes,
            version = resource.version,
            isDeleted = resource.isDeleted,
            updatedAt = resource.updatedAt,
            updatedBy = resource.updatedBy,
            clientId = resource.clientId,
            syncStatus = resource.syncStatus
        )
    }
}
