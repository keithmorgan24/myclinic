package com.keith.myclinic.data.remote

import com.keith.myclinic.data.remote.dto.SupabaseResourceDto
import com.keith.myclinic.data.remote.dto.SyncMutationRequest
import com.keith.myclinic.data.remote.dto.SyncMutationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SupabaseApiService {

    @POST("rest/v1/rpc/sync_resource_mutation")
    suspend fun syncResourceMutation(
        @Body request: SyncMutationRequest
    ): Response<SyncMutationResponse>

    @GET("rest/v1/clinic_resources?order=updated_at.desc")
    suspend fun fetchAllResources(): Response<List<SupabaseResourceDto>>

    @GET("rest/v1/clinic_resources?limit=1")
    suspend fun pingHealth(): Response<List<SupabaseResourceDto>>
}
