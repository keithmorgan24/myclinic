package com.keith.myclinic.dsa

import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.SyncStatus
import java.util.concurrent.ConcurrentHashMap

/**
 * DSA Component 1: Record Hash Map
 *
 * Space Complexity: O(r) where r is the number of active records plus retained tombstones.
 * Time Complexity: O(1) average case lookup, insertion, update, and tombstone marking.
 *
 * Provides immediate in-memory access to local clinic resource state, decoupling UI responsiveness
 * from disk and network latency while preserving tombstone markers for offline deletions.
 */
class RecordHashMap(initialCapacity: Int = 128) {

    // Internal hash table mapping stable recordId (UUID string) -> ClinicResource
    private val map = ConcurrentHashMap<String, ClinicResource>(initialCapacity)

    /**
     * O(1) Average: Retrieve record by stable recordId
     */
    fun get(recordId: String): ClinicResource? = map[recordId]

    /**
     * O(1) Average: Insert or overwrite full record state
     */
    fun put(resource: ClinicResource) {
        map[resource.id] = resource
    }

    /**
     * O(1) Average: Atomic mutation of existing record state
     */
    fun update(recordId: String, transform: (ClinicResource) -> ClinicResource): ClinicResource? {
        return map.computeIfPresent(recordId) { _, existing ->
            transform(existing)
        }
    }

    /**
     * O(1) Average: Mark record as tombstoned without purging the hash node,
     * ensuring stale sync packets cannot resurrect a deleted record.
     */
    fun markTombstone(
        recordId: String,
        timestamp: Long = System.currentTimeMillis(),
        updatedBy: String = "Clinic Staff"
    ): ClinicResource? {
        return map.computeIfPresent(recordId) { _, existing ->
            existing.copy(
                isDeleted = true,
                version = existing.version + 1,
                updatedAt = timestamp,
                updatedBy = updatedBy,
                syncStatus = SyncStatus.PENDING
            )
        }
    }

    /**
     * Load initial snapshot from persistent Room storage
     */
    fun populate(records: Collection<ClinicResource>) {
        records.forEach { map[it.id] = it }
    }

    /**
     * Returns all non-deleted resources
     */
    fun getActiveRecords(): List<ClinicResource> = map.values.filter { !it.isDeleted }

    /**
     * Returns all retained tombstone nodes
     */
    fun getTombstones(): List<ClinicResource> = map.values.filter { it.isDeleted }

    /**
     * Returns total stored count (records + tombstones)
     */
    val size: Int get() = map.size

    fun containsKey(recordId: String): Boolean = map.containsKey(recordId)

    fun clear() {
        map.clear()
    }
}
