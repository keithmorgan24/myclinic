package com.keith.myclinic.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Clinic(
    val id: String,
    val name: String,
    val location: String,
    val type: String, // e.g. "General Hospital", "Community Dispensary", "Specialist Clinic"
    @SerialName("admin_email")
    val adminEmail: String? = null,
    @SerialName("access_code")
    val accessCode: String? = null
)
