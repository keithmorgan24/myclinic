package com.keith.myclinic.data.remote

import com.keith.myclinic.data.remote.dto.AuthResponse
import com.keith.myclinic.data.remote.dto.LoginRequest
import com.keith.myclinic.data.remote.dto.RecoverPasswordRequest
import com.keith.myclinic.data.remote.dto.SignUpRequest
import com.keith.myclinic.data.remote.dto.SupabaseResourceDto
import com.keith.myclinic.data.remote.dto.SyncMutationRequest
import com.keith.myclinic.data.remote.dto.SyncMutationResponse
import com.keith.myclinic.models.Clinic
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApiService {

    // Clinics Tenant Endpoints
    @GET("rest/v1/clinics?select=*")
    suspend fun fetchAllClinics(): Response<List<Clinic>>

    @POST("rest/v1/clinics")
    suspend fun createClinic(
        @Body clinic: Clinic
    ): Response<Unit>

    // Profiles check & management
    @GET("rest/v1/profiles")
    suspend fun checkEmailExists(
        @Query("email") emailFilter: String,
        @Query("select") select: String = "email"
    ): Response<List<Map<String, String>>>

    @POST("rest/v1/profiles")
    suspend fun insertProfile(
        @Body profileMap: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Unit>

    @GET("rest/v1/profiles")
    suspend fun fetchProfile(
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): Response<List<Map<String, Any?>>>

    // Clinic Inventory Sync & RPC
    @POST("rest/v1/rpc/sync_resource_mutation")
    suspend fun syncResourceMutation(
        @Body request: SyncMutationRequest
    ): Response<SyncMutationResponse>

    @GET("rest/v1/clinic_resources?order=updated_at.desc")
    suspend fun fetchAllResources(): Response<List<SupabaseResourceDto>>

    @GET("rest/v1/clinic_resources?limit=1")
    suspend fun pingHealth(): Response<List<SupabaseResourceDto>>

    // Supabase Auth Endpoints
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body request: SignUpRequest
    ): Response<AuthResponse>

    @POST("auth/v1/recover")
    suspend fun recoverPassword(
        @Body request: RecoverPasswordRequest
    ): Response<Unit>
}
