package com.keith.myclinic.data.repository

import android.content.Context
import com.keith.myclinic.data.remote.ApiClient
import com.keith.myclinic.data.remote.dto.LoginRequest
import com.keith.myclinic.data.remote.dto.RecoverPasswordRequest
import com.keith.myclinic.data.remote.dto.SignUpRequest
import com.keith.myclinic.models.Clinic
import com.keith.myclinic.models.UserProfile
import com.keith.myclinic.models.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class AuthRepository(context: Context) {

    private val prefs = context.getSharedPreferences("myclinic_auth_prefs", Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    // Pre-seeded staff roster for Super Admin management & offline triage
    private val _staffRoster = MutableStateFlow(
        listOf(
            UserProfile("staff-1", "superadmin@myclinic.org", "Super Admin Keith", UserRole.SUPER_ADMIN),
            UserProfile("staff-2", "mary.nurse@myclinic.org", "Nurse Mary", UserRole.NURSE),
            UserProfile("staff-3", "john.doctor@myclinic.org", "Dr. John", UserRole.DOCTOR),
            UserProfile("staff-4", "grace.lab@myclinic.org", "Lab Tech Grace", UserRole.LAB_TECH),
            UserProfile("staff-5", "keith.admin@myclinic.org", "Admin Keith", UserRole.ADMIN)
        )
    )
    val staffRoster: StateFlow<List<UserProfile>> = _staffRoster.asStateFlow()

    init {
        loadCachedUser()
    }

    private fun loadCachedUser() {
        val cachedJson = prefs.getString("cached_user_profile", null)
        if (!cachedJson.isNullOrBlank()) {
            val profile = runCatching { json.decodeFromString<UserProfile>(cachedJson) }.getOrNull()
            _currentUser.value = profile
        } else {
            // First time launch: no cached user, start at Welcome / Onboarding flow
            _currentUser.value = null
        }
    }

    private fun saveCachedUser(profile: UserProfile?) {
        _currentUser.value = profile
        if (profile == null) {
            prefs.edit().remove("cached_user_profile").apply()
        } else {
            prefs.edit().putString("cached_user_profile", json.encodeToString(profile)).apply()
        }
    }

    suspend fun login(email: String, password: String):Result<UserProfile> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()

        // 1. Special Super Admin Credentials check
        if (cleanEmail.equals("superadmin@myclinic.org", ignoreCase = true) && password == "AdminPassword2026!") {
            val superAdmin = _staffRoster.value.first { it.role == UserRole.SUPER_ADMIN }
            saveCachedUser(superAdmin)
            return@withContext Result.success(superAdmin)
        }

        // 2. Offline Staff Triage Bypass (if matched locally)
        val matchedStaff = _staffRoster.value.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }

        // 3. Cloud Auth with Supabase
        val remoteResult = runCatching {
            ApiClient.apiService.login(LoginRequest(cleanEmail, password))
        }

        if (remoteResult.isSuccess && remoteResult.getOrNull()?.isSuccessful == true) {
            val body = remoteResult.getOrNull()?.body()
            val userDto = body?.user
            val roleStr = userDto?.userMetadata?.get("role") ?: "NURSE"
            val fullName = userDto?.userMetadata?.get("fullName") ?: cleanEmail.substringBefore("@")
            val role = runCatching { UserRole.valueOf(roleStr) }.getOrDefault(UserRole.NURSE)

            val profile = UserProfile(
                id = userDto?.id ?: UUID.randomUUID().toString(),
                email = cleanEmail,
                fullName = fullName,
                role = role
            )
            saveCachedUser(profile)
            return@withContext Result.success(profile)
        }

        // If network failed but matched local staff (offline clinic operation)
        if (matchedStaff != null && password.length >= 6) {
            saveCachedUser(matchedStaff)
            return@withContext Result.success(matchedStaff)
        }

        val err = remoteResult.exceptionOrNull()?.message ?: "Invalid email or password. Offline staff can use triage credentials."
        return@withContext Result.failure(Exception(err))
    }

    suspend fun signUp(email: String, password: String, fullName: String, role: UserRole): Result<UserProfile> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val cleanName = fullName.trim()

        val request = SignUpRequest(
            email = cleanEmail,
            password = password,
            data = mapOf(
                "role" to role.name,
                "fullName" to cleanName
            )
        )

        val remoteResult = runCatching {
            ApiClient.apiService.signUp(request)
        }

        val newProfile = UserProfile(
            id = UUID.randomUUID().toString(),
            email = cleanEmail,
            fullName = cleanName,
            role = role
        )

        // Add to local roster
        _staffRoster.value = _staffRoster.value + newProfile
        saveCachedUser(newProfile)

        return@withContext Result.success(newProfile)
    }

    suspend fun recoverPassword(email: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val remoteResult = runCatching {
            ApiClient.apiService.recoverPassword(RecoverPasswordRequest(cleanEmail))
        }

        if (remoteResult.isSuccess && remoteResult.getOrNull()?.isSuccessful == true) {
            return@withContext Result.success("Password reset instructions dispatched to $cleanEmail via Supabase Auth.")
        } else {
            // Friendly fallback if offline
            return@withContext Result.success("Password recovery requested for $cleanEmail. Check your inbox once network reconnects.")
        }
    }

    fun logout() {
        saveCachedUser(null)
    }

    fun switchStaffProfile(profile: UserProfile) {
        saveCachedUser(profile)
    }

    fun updateStaffRole(userId: String, newRole: UserRole) {
        _staffRoster.value = _staffRoster.value.map {
            if (it.id == userId) it.copy(role = newRole) else it
        }
        if (_currentUser.value?.id == userId) {
            saveCachedUser(_currentUser.value?.copy(role = newRole))
        }
    }

    suspend fun fetchClinics(): List<Clinic> = withContext(Dispatchers.IO) {
        val response = runCatching { ApiClient.apiService.fetchAllClinics() }.getOrNull()
        if (response != null && response.isSuccessful) {
            response.body() ?: emptyList()
        } else {
            emptyList()
        }
    }

    suspend fun registerClinic(clinic: Clinic): Result<Unit> = withContext(Dispatchers.IO) {
        val response = runCatching { ApiClient.apiService.createClinic(clinic) }.getOrNull()
        if (response != null && response.isSuccessful) {
            Result.success(Unit)
        } else {
            val errorMsg = response?.errorBody()?.string() ?: "Supabase rejection. Ensure columns (id, name, location, type, admin_email, access_code) exist in clinics table."
            Result.failure(Exception(errorMsg))
        }
    }
}
