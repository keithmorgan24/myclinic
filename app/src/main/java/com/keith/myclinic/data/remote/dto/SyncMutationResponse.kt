package com.keith.myclinic.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SyncMutationResponse(
    @SerialName("status") val status: String,
    @SerialName("acknowledged") val acknowledged: Boolean,
    @SerialName("conflict") val conflict: Boolean = false,
    @SerialName("server_record") val serverRecord: SupabaseResourceDto? = null
)
