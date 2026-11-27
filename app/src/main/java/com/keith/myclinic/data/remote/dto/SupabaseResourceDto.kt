package com.keith.myclinic.data.remote.dto

import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SupabaseResourceDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("category") val category: String,
    @SerialName("quantity") val quantity: Int,
    @SerialName("reorder_threshold") val reorderThreshold: Int = 10,
    @SerialName("location") val location: String = "Main Clinic Dispensary",
    @SerialName("notes") val notes: String? = null,
    @SerialName("version") val version: Long = 1,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null,
    @SerialName("updated_by") val updatedBy: String = "Clinic Staff",
    @SerialName("client_id") val clientId: String = "server"
) {
    fun toDomain(): ClinicResource {
        val categoryEnum = runCatching { ResourceCategory.valueOf(category) }.getOrDefault(ResourceCategory.MEDICINE)
        return ClinicResource(
            id = id,
            name = name,
            category = categoryEnum,
            quantity = quantity,
            reorderThreshold = reorderThreshold,
            location = location,
            notes = notes,
            version = version,
            isDeleted = isDeleted,
            updatedAt = parseIsoTimestamp(updatedAt),
            updatedBy = updatedBy,
            clientId = clientId,
            syncStatus = SyncStatus.SYNCED
        )
    }

    private fun parseIsoTimestamp(isoString: String?): Long {
        if (isoString.isNullOrBlank()) return System.currentTimeMillis()
        return runCatching {
            val format = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.US)
            format.timeZone = java.util.TimeZone.getTimeZone("UTC")
            val cleanDate = if (isoString.length >= 19) isoString.substring(0, 19) else isoString
            format.parse(cleanDate)?.time ?: System.currentTimeMillis()
        }.getOrDefault(System.currentTimeMillis())
    }
}
