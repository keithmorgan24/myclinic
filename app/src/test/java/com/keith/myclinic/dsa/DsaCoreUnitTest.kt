package com.keith.myclinic.dsa

import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class DsaCoreUnitTest {

    @Test
    fun recordHashMap_crudAndTombstones_preservesState() {
        val map = RecordHashMap()
        val item = ClinicResource(
            id = "res-101",
            name = "Amoxicillin 500mg",
            category = ResourceCategory.MEDICINE,
            quantity = 100,
            reorderThreshold = 20,
            location = "Shelf A",
            version = 1
        )

        // 1. Insert O(1)
        map.put(item)
        assertEquals(1, map.size)
        assertEquals(100, map.get("res-101")?.quantity)

        // 2. Update O(1)
        map.update("res-101") { it.copy(quantity = 85) }
        assertEquals(85, map.get("res-101")?.quantity)

        // 3. Tombstone O(1)
        map.markTombstone("res-101", timestamp = 1700000000L, updatedBy = "Nurse Mary")
        val tombstone = map.get("res-101")
        assertNotNull(tombstone)
        assertTrue(tombstone!!.isDeleted)
        assertEquals(2, tombstone.version)

        // Active list must exclude tombstone, but map must retain it
        assertEquals(0, map.getActiveRecords().size)
        assertEquals(1, map.getTombstones().size)
    }

    @Test
    fun lwwConflictResolver_newerTimestampWins_olderLogsConflict() {
        val serverRecord = ClinicResource(
            id = "res-202",
            name = "Paracetamol 500mg",
            category = ResourceCategory.MEDICINE,
            quantity = 50,
            reorderThreshold = 10,
            location = "Cabinet B",
            version = 3,
            updatedAt = 2000L,
            clientId = "device-A"
        )

        val incomingNewer = serverRecord.copy(
            quantity = 40,
            version = 4,
            updatedAt = 3000L,
            clientId = "device-B"
        )

        val resultAccepted = LwwConflictResolver.resolve(serverRecord, incomingNewer)
        assertTrue(resultAccepted is LwwConflictResolver.Result.Accepted)
        assertEquals(40, (resultAccepted as LwwConflictResolver.Result.Accepted).updatedResource.quantity)

        // Stale incoming mutation (timestamp 1000L < 2000L)
        val incomingStale = serverRecord.copy(
            quantity = 60,
            version = 2,
            updatedAt = 1000L,
            clientId = "device-C"
        )

        val resultConflict = LwwConflictResolver.resolve(serverRecord, incomingStale)
        assertTrue(resultConflict is LwwConflictResolver.Result.Conflict)
        val conflict = resultConflict as LwwConflictResolver.Result.Conflict
        assertEquals(50, conflict.winningResource.quantity)
        assertEquals(60, conflict.rejectedResource.quantity)
        assertEquals(3L, conflict.conflictEntry.winningVersion)
        assertEquals(2L, conflict.conflictEntry.rejectedVersion)
    }

    @Test
    fun lwwConflictResolver_equalTimestamp_usesDeterministicTieBreaker() {
        val recordA = ClinicResource(
            id = "res-303",
            name = "Rapid Malaria Test",
            category = ResourceCategory.DIAGNOSTIC,
            quantity = 25,
            reorderThreshold = 10,
            location = "Bay 1",
            updatedAt = 5000L,
            clientId = "client-alpha"
        )

        val recordB = recordA.copy(
            quantity = 30,
            updatedAt = 5000L,
            clientId = "client-beta" // "client-beta" > "client-alpha" lexicographically
        )

        // Incoming is recordB ("client-beta"), which wins tie-breaker
        val result = LwwConflictResolver.resolve(recordA, recordB)
        assertTrue(result is LwwConflictResolver.Result.Accepted)
        assertEquals(30, (result as LwwConflictResolver.Result.Accepted).updatedResource.quantity)
    }
}
