package com.keith.myclinic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncMutationRequest(
    @SerialName("p_operation_id") val operationId: String,
    @SerialName("p_record_id") val recordId: String,
    @SerialName("p_operation_type") val operationType: String,
    @SerialName("p_name") val name: String,
    @SerialName("p_category") val category: String,
    @SerialName("p_quantity") val quantity: Int,
    @SerialName("p_reorder_threshold") val reorderThreshold: Int,
    @SerialName("p_location") val location: String,
    @SerialName("p_notes") val notes: String?,
    @SerialName("p_client_version") val clientVersion: Long,
    @SerialName("p_client_timestamp") val clientTimestamp: String,
    @SerialName("p_actor_name") val actorName: String,
    @SerialName("p_client_id") val clientId: String
)
