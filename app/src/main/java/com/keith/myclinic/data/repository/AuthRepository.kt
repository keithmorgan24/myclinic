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

    // Staff roster populated strictly from registered Supabase user accounts
    private val _staffRoster = MutableStateFlow<List<UserProfile>>(emptyList())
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

    suspend fun login(email: String, password: String): Result<UserProfile> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()

        // 1. Check if email exists in database profiles table
        val emailCheck = runCatching {
            ApiClient.apiService.checkEmailExists("eq.$cleanEmail")
        }.getOrNull()

        if (emailCheck != null && emailCheck.isSuccessful) {
            val foundUsers = emailCheck.body() ?: emptyList()
            if (foundUsers.isEmpty()) {
                return@withContext Result.failure(Exception("EMAIL_NOT_REGISTERED"))
            }
        }

        // 2. Authenticate strictly with Supabase Auth cloud backend
        val remoteResult = runCatching {
            ApiClient.apiService.login(LoginRequest(cleanEmail, password))
        }

        if (remoteResult.isSuccess && remoteResult.getOrNull()?.isSuccessful == true) {
            val body = remoteResult.getOrNull()?.body()
            val userDto = body?.user
            val userId = userDto?.id ?: UUID.randomUUID().toString()

            // Fetch profile details from public.profiles table in Supabase if available
            val profileFetch = runCatching {
                ApiClient.apiService.fetchProfile("eq.$userId")
            }.getOrNull()

            var role = UserRole.NURSE
            var fullName = cleanEmail.substringBefore("@")

            if (profileFetch != null && profileFetch.isSuccessful) {
                val profiles = profileFetch.body() ?: emptyList()
                if (profiles.isNotEmpty()) {
                    val p = profiles.first()
                    val roleStr = p["role"]?.toString() ?: "NURSE"
                    fullName = p["full_name"]?.toString() ?: fullName
                    role = runCatching { UserRole.valueOf(roleStr) }.getOrDefault(UserRole.NURSE)
                }
            } else {
                val roleStr = userDto?.userMetadata?.get("role") ?: "NURSE"
                fullName = userDto?.userMetadata?.get("fullName") ?: fullName
                role = runCatching { UserRole.valueOf(roleStr) }.getOrDefault(UserRole.NURSE)
            }

            val profile = UserProfile(
                id = userId,
                email = cleanEmail,
                fullName = fullName,
                role = role
            )
            saveCachedUser(profile)
            return@withContext Result.success(profile)
        }

        return@withContext Result.failure(Exception("INCORRECT_PASSWORD"))
    }

    suspend fun signUp(email: String, password: String, fullName: String, role: UserRole, clinicId: String? = null): Result<UserProfile> = withContext(Dispatchers.IO) {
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

        if (remoteResult.isSuccess && remoteResult.getOrNull()?.isSuccessful == true) {
            val body = remoteResult.getOrNull()?.body()
            val userDto = body?.user
            val userId = userDto?.id ?: UUID.randomUUID().toString()

            val profile = UserProfile(
                id = userId,
                email = cleanEmail,
                fullName = cleanName,
                role = role
            )

            _staffRoster.value = _staffRoster.value + profile
            saveCachedUser(profile)
            return@withContext Result.success(profile)
        }

        val errBody = remoteResult.getOrNull()?.errorBody()?.string()
        val err = errBody ?: remoteResult.exceptionOrNull()?.message ?: "Registration failed via Supabase Auth."
        return@withContext Result.failure(Exception(err))
    }

    suspend fun recoverPassword(email: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val remoteResult = runCatching {
            ApiClient.apiService.recoverPassword(RecoverPasswordRequest(cleanEmail))
        }

        if (remoteResult.isSuccess && remoteResult.getOrNull()?.isSuccessful == true) {
            return@withContext Result.success("Password reset instructions dispatched to $cleanEmail via Supabase Auth.")
        } else {
            val err = remoteResult.getOrNull()?.errorBody()?.string() ?: "Failed to send recovery email."
            return@withContext Result.failure(Exception(err))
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
            val errorMsg = response?.errorBody()?.string() ?: "Supabase rejection. Ensure columns exist in clinics table."
            Result.failure(Exception(errorMsg))
        }
    }
}
