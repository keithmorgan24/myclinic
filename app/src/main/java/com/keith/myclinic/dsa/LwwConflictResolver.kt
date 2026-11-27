package com.keith.myclinic.dsa

import com.keith.myclinic.models.ClinicResource
import com.keith.myclinic.models.ConflictEntry
import java.util.UUID

/**
 * DSA Component 4: Conflict Resolution Engine (Last-Write-Wins + Tie-Breaker)
 *
 * Evaluates concurrent mutations across disconnected devices or remote servers.
 * Invariant: If a conflict is detected, both winning and rejected values are preserved
 * in a ConflictEntry and displayed to clinic staff rather than silently discarding work.
 */
object LwwConflictResolver {

    sealed class Result {
        data class Accepted(val updatedResource: ClinicResource) : Result()
        data class Conflict(
            val winningResource: ClinicResource,
            val rejectedResource: ClinicResource,
            val conflictEntry: ConflictEntry
        ) : Result()
    }

    /**
     * Evaluates incoming mutation against current local/server state.
     * Rule:
     * 1. Higher updatedAt timestamp wins.
     * 2. If timestamps are equal, lexicographical comparison of clientId acts as deterministic tie-breaker.
     */
    fun resolve(
        current: ClinicResource,
        incoming: ClinicResource,
        operationId: String = UUID.randomUUID().toString()
    ): Result {
        val incomingWins = when {
            incoming.updatedAt > current.updatedAt -> true
            incoming.updatedAt < current.updatedAt -> false
            else -> incoming.clientId > current.clientId // Deterministic tie-breaker
        }

        return if (incomingWins) {
            Result.Accepted(incoming)
        } else {
            val conflictEntry = ConflictEntry(
                id = UUID.randomUUID().toString(),
                recordId = current.id,
                operationId = operationId,
                winningVersion = current.version,
                rejectedVersion = incoming.version,
                winningPayload = "Quantity: ${current.quantity}, UpdatedBy: ${current.updatedBy}, Time: ${current.updatedAt}",
                rejectedPayload = "Quantity: ${incoming.quantity}, UpdatedBy: ${incoming.updatedBy}, Time: ${incoming.updatedAt}",
                detectedAt = System.currentTimeMillis()
            )
            Result.Conflict(
                winningResource = current,
                rejectedResource = incoming,
                conflictEntry = conflictEntry
            )
        }
    }
}
