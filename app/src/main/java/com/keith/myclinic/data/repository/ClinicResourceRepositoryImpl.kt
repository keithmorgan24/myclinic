package com.keith.myclinic.data.repository

import android.content.Context
import android.util.Log
import com.keith.myclinic.data.local.ClinicDatabase
import com.keith.myclinic.data.local.entities.ActivityLogEntity
import com.keith.myclinic.data.local.entities.ConflictLogEntity
import com.keith.myclinic.data.local.entities.ResourceEntity
import com.keith.myclinic.data.p2p.HotspotPeerSyncManager
import com.keith.myclinic.data.remote.ApiClient
import com.keith.myclinic.data.remote.dto.SyncMutationRequest
import com.keith.myclinic.dsa.DurableFifoQueue
import com.keith.myclinic.dsa.LwwConflictResolver
import com.keith.myclinic.dsa.OperationIdSet
import com.keith.myclinic.dsa.RecordHashMap
import com.keith.myclinic.models.ActionType
import com.keith.myclinic.models.ActivityLog
import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConflictEntry
import com.keith.myclinic.models.ConnectivityState
import com.keith.myclinic.models.OperationType
import com.keith.myclinic.models.SyncOperation
import com.keith.myclinic.models.SyncSource
import com.keith.myclinic.models.SyncStatus
import com.keith.myclinic.utils.ReachabilityEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class ClinicResourceRepositoryImpl(
    context: Context,
    private val database: ClinicDatabase = ClinicDatabase.getInstance(context),
    val reachabilityEngine: ReachabilityEngine = ReachabilityEngine(context)
) : ClinicResourceRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val resourceDao = database.resourceDao()
    private val queueDao = database.syncQueueDao()
    private val activityLogDao = database.activityLogDao()
    private val conflictLogDao = database.conflictLogDao()
    private val processedOpIdDao = database.processedOpIdDao()

    // Core DSA instances
    val recordHashMap = RecordHashMap()
    val fifoQueue = DurableFifoQueue(queueDao)
    val operationIdSet = OperationIdSet(processedOpIdDao)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val peerSyncManager = HotspotPeerSyncManager(
        context = context,
        reachabilityEngine = reachabilityEngine,
        onPeerOperationReceived = { op -> handleIncomingPeerOperation(op) }
    )

    override val resourcesFlow: Flow<List<ClinicResource>> =
        resourceDao.getAllActive().map { list -> list.map { it.toDomain() } }

    override val connectivityFlow: Flow<ConnectivityState> = reachabilityEngine.state
    override val pendingCountFlow: Flow<Int> = fifoQueue.pendingCountFlow
    override val conflictsFlow: Flow<List<ConflictEntry>> =
        conflictLogDao.getAllConflicts().map { list -> list.map { it.toDomain() } }
    override val queueFlow: Flow<List<SyncOperation>> = fifoQueue.queueFlow

    override fun getResourceById(id: String): Flow<ClinicResource?> =
        resourceDao.getByIdFlow(id).map { it?.toDomain() }

    override fun getActivityLogs(resourceId: String): Flow<List<ActivityLog>> =
        activityLogDao.getLogsForResource(resourceId).map { list -> list.map { it.toDomain() } }

    override suspend fun initialize() = withContext(Dispatchers.IO) {
        fifoQueue.initializeSequence()
        operationIdSet.initialize()

        // Populate in-memory RecordHashMap from local Room persistence (O(r) initialization)
        val initialSnap = resourceDao.getAllActiveSnapshot().map { it.toDomain() }
        recordHashMap.populate(initialSnap)

        peerSyncManager.start()

        // Automatically trigger synchronization when network is available
        scope.launch {
            reachabilityEngine.state.collect { state ->
                if (state == ConnectivityState.ONLINE) {
                    synchronizePendingQueue()
                    fetchRemoteInitialData()
                }
            }
        }
        Unit
    }

    override suspend fun createResource(resource: ClinicResource, actorName: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val createdResource = resource.copy(
            updatedAt = now,
            updatedBy = actorName,
            syncStatus = SyncStatus.PENDING
        )

        // 1. Update in-memory RecordHashMap (O(1))
        recordHashMap.put(createdResource)

        // 2. Persist in local Room database
        resourceDao.upsert(ResourceEntity.fromDomain(createdResource))

        // 3. Log Activity History
        val activity = ActivityLog(
            recordId = createdResource.id,
            actorName = actorName,
            actionType = ActionType.CREATED,
            quantityDelta = createdResource.quantity,
            resultingQuantity = createdResource.quantity,
            timestamp = now,
            notes = createdResource.notes,
            syncSource = SyncSource.LOCAL_OFFLINE
        )
        activityLogDao.insert(ActivityLogEntity.fromDomain(activity))

        // 4. Enqueue into Durable FIFO Queue
        val operation = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            recordId = createdResource.id,
            operationType = OperationType.CREATE,
            payloadJson = json.encodeToString(createdResource),
            clientVersion = createdResource.version,
            clientTimestamp = now,
            status = SyncStatus.PENDING
        )
        fifoQueue.enqueue(operation)

        // 5. Broadcast to Local Wi-Fi / Hotspot Peers
        peerSyncManager.broadcastOperation(operation)

        // 6. Attempt immediate sync if online
        if (reachabilityEngine.state.value == ConnectivityState.ONLINE) {
            synchronizePendingQueue()
        }
    }

    override suspend fun updateResource(resource: ClinicResource, actorName: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = recordHashMap.get(resource.id) ?: resourceDao.getById(resource.id)?.toDomain()
        val prevQty = existing?.quantity ?: resource.quantity
        val delta = resource.quantity - prevQty
        val nextVersion = (existing?.version ?: resource.version) + 1

        val updated = resource.copy(
            version = nextVersion,
            updatedAt = now,
            updatedBy = actorName,
            syncStatus = SyncStatus.PENDING
        )

        recordHashMap.put(updated)
        resourceDao.upsert(ResourceEntity.fromDomain(updated))

        val action = when {
            delta > 0 -> ActionType.STOCK_ADDED
            delta < 0 -> ActionType.STOCK_DISPENSED
            else -> ActionType.UPDATED
        }

        val activity = ActivityLog(
            recordId = updated.id,
            actorName = actorName,
            actionType = action,
            quantityDelta = delta,
            resultingQuantity = updated.quantity,
            timestamp = now,
            notes = updated.notes,
            syncSource = SyncSource.LOCAL_OFFLINE
        )
        activityLogDao.insert(ActivityLogEntity.fromDomain(activity))

        val operation = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            recordId = updated.id,
            operationType = OperationType.UPDATE,
            payloadJson = json.encodeToString(updated),
            clientVersion = updated.version,
            clientTimestamp = now,
            status = SyncStatus.PENDING
        )
        fifoQueue.enqueue(operation)
        peerSyncManager.broadcastOperation(operation)

        if (reachabilityEngine.state.value == ConnectivityState.ONLINE) {
            synchronizePendingQueue()
        }
    }

    override suspend fun dispenseStock(
        resourceId: String,
        quantityToTake: Int,
        actorName: String,
        notes: String?
    ) = withContext(Dispatchers.IO) {
        val existing = recordHashMap.get(resourceId) ?: resourceDao.getById(resourceId)?.toDomain() ?: return@withContext
        val newQty = (existing.quantity - quantityToTake).coerceAtLeast(0)

        updateResource(
            existing.copy(quantity = newQty, notes = notes ?: existing.notes),
            actorName = actorName
        )
    }

    override suspend fun addStock(
        resourceId: String,
        quantityToAdd: Int,
        actorName: String,
        notes: String?
    ) = withContext(Dispatchers.IO) {
        val existing = recordHashMap.get(resourceId) ?: resourceDao.getById(resourceId)?.toDomain() ?: return@withContext
        val newQty = existing.quantity + quantityToAdd

        updateResource(
            existing.copy(quantity = newQty, notes = notes ?: existing.notes),
            actorName = actorName
        )
    }

    override suspend fun deleteResource(resourceId: String, actorName: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = recordHashMap.get(resourceId) ?: resourceDao.getById(resourceId)?.toDomain() ?: return@withContext
        val tombstone = existing.copy(
            isDeleted = true,
            version = existing.version + 1,
            updatedAt = now,
            updatedBy = actorName,
            syncStatus = SyncStatus.PENDING
        )

        recordHashMap.markTombstone(resourceId, now, actorName)
        resourceDao.upsert(ResourceEntity.fromDomain(tombstone))

        val activity = ActivityLog(
            recordId = resourceId,
            actorName = actorName,
            actionType = ActionType.DELETED,
            quantityDelta = 0,
            resultingQuantity = 0,
            timestamp = now,
            notes = "Marked as deleted (tombstone)",
            syncSource = SyncSource.LOCAL_OFFLINE
        )
        activityLogDao.insert(ActivityLogEntity.fromDomain(activity))

        val operation = SyncOperation(
            operationId = UUID.randomUUID().toString(),
            recordId = resourceId,
            operationType = OperationType.DELETE,
            payloadJson = json.encodeToString(tombstone),
            clientVersion = tombstone.version,
            clientTimestamp = now,
            status = SyncStatus.PENDING
        )
        fifoQueue.enqueue(operation)
        peerSyncManager.broadcastOperation(operation)

        if (reachabilityEngine.state.value == ConnectivityState.ONLINE) {
            synchronizePendingQueue()
        }
    }

    /**
     * Strict FIFO Queue Synchronization:
     * - Processes head of queue strictly in order of monotonic sequenceNumber.
     * - If request fails or times out, keeps operation at head with identical operationId and stops.
     * - Never skips head to push dependent operations.
     */
    override suspend fun synchronizePendingQueue(): Boolean = withContext(Dispatchers.IO) {
        if (reachabilityEngine.state.value != ConnectivityState.ONLINE) {
            return@withContext false
        }

        while (true) {
            val head = fifoQueue.peekHead() ?: break
            fifoQueue.markHeadSyncing(head.operationId)

            val parsedResource = runCatching {
                json.decodeFromString<ClinicResource>(head.payloadJson)
            }.getOrNull()

            if (parsedResource == null) {
                // Corrupt payload; dequeue to prevent blocking
                fifoQueue.acknowledgeAndDequeue(head.operationId)
                continue
            }

            val isoTimestamp = formatIsoTimestamp(head.clientTimestamp)

            val request = SyncMutationRequest(
                operationId = head.operationId,
                recordId = head.recordId,
                operationType = head.operationType.name,
                name = parsedResource.name,
                category = parsedResource.category.name,
                quantity = parsedResource.quantity,
                reorderThreshold = parsedResource.reorderThreshold,
                location = parsedResource.location,
                notes = parsedResource.notes,
                clientVersion = head.clientVersion,
                clientTimestamp = isoTimestamp,
                actorName = parsedResource.updatedBy,
                clientId = parsedResource.clientId
            )

            val networkResult = runCatching {
                ApiClient.apiService.syncResourceMutation(request)
            }

            if (networkResult.isFailure) {
                val errorMsg = networkResult.exceptionOrNull()?.message ?: "Network unreachable"
                Log.w("SyncEngine", "FIFO Head failed at op ${head.operationId}: $errorMsg")
                fifoQueue.recordRetryFailure(head.operationId, head.retryCount, errorMsg)
                // Strict FIFO: Stop processing so dependent mutations do not jump ahead!
                return@withContext false
            }

            val response = networkResult.getOrNull()
            if (response == null || !response.isSuccessful || response.body() == null) {
                val code = response?.code() ?: -1
                Log.w("SyncEngine", "Server error HTTP $code for op ${head.operationId}")
                fifoQueue.recordRetryFailure(head.operationId, head.retryCount, "Server error HTTP $code")
                return@withContext false
            }

            val body = response.body()!!
            if (body.conflict) {
                // Conflict detected and logged on server
                val serverRecord = body.serverRecord?.toDomain()
                if (serverRecord != null) {
                    recordHashMap.put(serverRecord)
                    resourceDao.upsert(ResourceEntity.fromDomain(serverRecord))
                }
            } else {
                // Confirmed server ACK
                resourceDao.updateSyncStatus(head.recordId, SyncStatus.SYNCED)
            }

            // Record acknowledged operation ID in local set
            operationIdSet.add(head.operationId)

            // Dequeue head ONLY after confirmed processing
            fifoQueue.acknowledgeAndDequeue(head.operationId)
        }

        return@withContext true
    }

    override suspend fun fetchRemoteInitialData() = withContext(Dispatchers.IO) {
        val remoteResult = runCatching { ApiClient.apiService.fetchAllResources() }.getOrNull()
        if (remoteResult != null && remoteResult.isSuccessful) {
            val dtoList = remoteResult.body() ?: emptyList()
            dtoList.forEach { dto ->
                val remoteResource = dto.toDomain()
                val localExisting = recordHashMap.get(remoteResource.id)
                if (localExisting == null || remoteResource.updatedAt >= localExisting.updatedAt) {
                    recordHashMap.put(remoteResource)
                    resourceDao.upsert(ResourceEntity.fromDomain(remoteResource))
                }
            }
        }
    }

    private suspend fun handleIncomingPeerOperation(op: SyncOperation) {
        if (operationIdSet.contains(op.operationId)) return
        operationIdSet.add(op.operationId)

        val incomingResource = runCatching {
            json.decodeFromString<ClinicResource>(op.payloadJson)
        }.getOrNull() ?: return

        val existing = recordHashMap.get(incomingResource.id)
        if (existing == null) {
            recordHashMap.put(incomingResource)
            resourceDao.upsert(ResourceEntity.fromDomain(incomingResource))
        } else {
            when (val resolution = LwwConflictResolver.resolve(existing, incomingResource, op.operationId)) {
                is LwwConflictResolver.Result.Accepted -> {
                    recordHashMap.put(resolution.updatedResource)
                    resourceDao.upsert(ResourceEntity.fromDomain(resolution.updatedResource))
                }
                is LwwConflictResolver.Result.Conflict -> {
                    conflictLogDao.insert(ConflictLogEntity.fromDomain(resolution.conflictEntry))
                }
            }
        }

        val peerActivity = ActivityLog(
            recordId = incomingResource.id,
            actorName = incomingResource.updatedBy,
            actionType = when (op.operationType) {
                OperationType.CREATE -> ActionType.CREATED
                OperationType.DELETE -> ActionType.DELETED
                OperationType.UPDATE -> ActionType.UPDATED
            },
            resultingQuantity = incomingResource.quantity,
            timestamp = op.clientTimestamp,
            notes = "Synced via Local Hotspot",
            syncSource = SyncSource.LOCAL_HOTSPOT
        )
        activityLogDao.insert(ActivityLogEntity.fromDomain(peerActivity))
    }

    private fun formatIsoTimestamp(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(epochMillis))
    }
}
