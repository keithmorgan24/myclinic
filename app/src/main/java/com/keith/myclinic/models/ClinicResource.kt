package com.keith.myclinic.models

import kotlinx.serialization.Serializable

@Serializable
data class ClinicResource(
    val id: String,
    val clinicId: String = "default-clinic",
    val name: String,
    val category: ResourceCategory,
    val customLabel: String? = null,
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
    val isLowStock: Boolean
        get() = quantity <= reorderThreshold
}
