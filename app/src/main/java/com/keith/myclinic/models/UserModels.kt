package com.keith.myclinic.models

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole(val title: String) {
    NURSE("Clinic Nurse"),
    DOCTOR("Medical Officer / Doctor"),
    LAB_TECH("Laboratory Technologist"),
    PHARMACIST("Dispensary Pharmacist"),
    ADMIN("Clinic Administrator"),
    SUPER_ADMIN("System Super Admin")
}

@Serializable
data class UserProfile(
    val id: String,
    val email: String,
    val fullName: String,
    val role: UserRole,
    val lastActive: Long = System.currentTimeMillis()
) {
    val isSuperAdmin: Boolean
        get() = role == UserRole.SUPER_ADMIN

    val canManageInventory: Boolean
        get() = true // All logged-in staff have full inventory CRUD management permissions
}
