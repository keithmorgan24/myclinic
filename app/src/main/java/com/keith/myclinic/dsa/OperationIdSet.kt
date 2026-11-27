package com.keith.myclinic.dsa

import com.keith.myclinic.data.local.dao.ProcessedOpIdDao
import com.keith.myclinic.data.local.entities.ProcessedOpIdEntity
import java.util.concurrent.ConcurrentHashMap

/**
 * DSA Component 3: Operation-ID Set
 *
 * Space Complexity: O(d) where d is the count of acknowledged / processed operation IDs.
 * Time Complexity: O(1) average lookup and insertion.
 *
 * Ensures idempotency: duplicate retries or packets received repeatedly over local Wi-Fi / hotspot
 * are never executed more than once.
 */
class OperationIdSet(private val processedDao: ProcessedOpIdDao) {

    // Concurrent in-memory set (backed by ConcurrentHashMap keys) for instant O(1) checks
    private val memorySet = ConcurrentHashMap.newKeySet<String>()

    /**
     * Initializes the in-memory set from persistent Room storage on app startup
     */
    suspend fun initialize() {
        val existingIds = processedDao.getAllProcessedIds()
        memorySet.addAll(existingIds)
    }

    /**
     * O(1) Average: Checks if an operationId has already been applied
     */
    fun contains(operationId: String): Boolean {
        return memorySet.contains(operationId)
    }

    /**
     * O(1) Average: Records an operationId into both in-memory set and durable Room storage
     */
    suspend fun add(operationId: String) {
        if (memorySet.add(operationId)) {
            processedDao.insert(ProcessedOpIdEntity(operationId = operationId))
        }
    }

    /**
     * Returns total count of tracked operation IDs
     */
    val size: Int get() = memorySet.size

    fun clear() {
        memorySet.clear()
    }
}
