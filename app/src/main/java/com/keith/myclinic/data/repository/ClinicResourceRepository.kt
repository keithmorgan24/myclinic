package com.keith.myclinic.data.repository

import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConflictEntry
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.SyncOperation
import kotlinx.coroutines.flow.Flow

interface ClinicResourceRepository {
    val resourcesFlow: Flow<List<ClinicResource>>
    val connectivityFlow: Flow<ConnectivityState>
    val pendingCountFlow: Flow<Int>
    val conflictsFlow: Flow<List<ConflictEntry>>
    val queueFlow: Flow<List<SyncOperation>>

    fun getResourceById(id: String): Flow<ClinicResource?>
    fun getActivityLogs(resourceId: String): Flow<List<ActivityLog>>

    suspend fun initialize()
    suspend fun createResource(resource: ClinicResource, actorName: String)
    suspend fun updateResource(resource: ClinicResource, actorName: String)
    suspend fun dispenseStock(resourceId: String, quantityToTake: Int, actorName: String, notes: String?)
    suspend fun addStock(resourceId: String, quantityToAdd: Int, actorName: String, notes: String?)
    suspend fun deleteResource(resourceId: String, actorName: String)

    suspend fun synchronizePendingQueue(): Boolean
    suspend fun fetchRemoteInitialData()
}
