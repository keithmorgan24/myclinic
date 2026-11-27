package com.keith.myclinic.dsa

import com.keith.myclinic.data.local.dao.SyncQueueDao
import com.keith.myclinic.data.local.entities.SyncQueueEntity
import com.keith.myclinic.models.SyncOperation
import com.keith.myclinic.models.SyncStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.atomic.AtomicLong

/**
 * DSA Component 2: Durable FIFO Pending-Operation Queue
 *
 * Space Complexity: O(p) where p is the number of pending operations.
 * Time Complexity:
 *   - Enqueue: O(1) amortized
 *   - Peek Head: O(1)
 *   - Acknowledge & Dequeue: O(1)
 *
 * Invariant: Strict chronological FIFO processing. If an operation at the queue head fails,
 * it is NEVER silently skipped to process dependent operations; it remains at the head and
 * is retried with the exact same operationId.
 */
class DurableFifoQueue(private val queueDao: SyncQueueDao) {

    private val sequenceCounter = AtomicLong(0)

    /**
     * Initializes the sequence counter from disk on application startup
     */
    suspend fun initializeSequence() {
        val maxSeq = queueDao.getMaxSequenceNumber() ?: 0L
        sequenceCounter.set(maxSeq)
    }

    /**
     * O(1) Enqueue: Appends a mutation operation to the tail of the FIFO queue.
     * Generates a strictly monotonically increasing sequence number.
     */
    suspend fun enqueue(operation: SyncOperation): SyncOperation {
        val nextSeq = sequenceCounter.incrementAndGet()
        val sequencedOp = operation.copy(sequenceNumber = nextSeq, status = SyncStatus.PENDING)
        queueDao.enqueue(SyncQueueEntity.fromDomain(sequencedOp))
        return sequencedOp
    }

    /**
     * O(1) Peek Head: Retrieves the next operation to process without removing it.
     */
    suspend fun peekHead(): SyncOperation? {
        return queueDao.getNextPendingOperation()?.toDomain()
    }

    /**
     * Marks the queue head as actively transmitting
     */
    suspend fun markHeadSyncing(operationId: String) {
        queueDao.updateOperationStatus(
            operationId = operationId,
            status = SyncStatus.SYNCING,
            lastError = null,
            retryCount = 0
        )
    }

    /**
     * O(1) Dequeue: Removes the operation from the queue ONLY AFTER confirmed
     * server acknowledgment.
     */
    suspend fun acknowledgeAndDequeue(operationId: String) {
        queueDao.deleteOperation(operationId)
    }

    /**
     * Handles network failure or server error:
     * Retains the operation at the queue head with the EXACT SAME operationId,
     * incrementing retryCount and recording lastError.
     */
    suspend fun recordRetryFailure(operationId: String, currentRetryCount: Int, errorMessage: String) {
        queueDao.updateOperationStatus(
            operationId = operationId,
            status = SyncStatus.FAILED,
            lastError = errorMessage,
            retryCount = currentRetryCount + 1
        )
    }

    /**
     * Live observable flow of pending operations count for UI status badge
     */
    val pendingCountFlow: Flow<Int> = queueDao.countPendingFlow()

    /**
     * Live observable flow of all operations currently queued
     */
    val queueFlow: Flow<List<SyncOperation>> = queueDao.getAllPendingFlow().map { list ->
        list.map { it.toDomain() }
    }
}
