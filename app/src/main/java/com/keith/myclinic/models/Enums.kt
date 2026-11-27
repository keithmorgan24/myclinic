package com.keith.myclinic.models

enum class ResourceCategory {
    MEDICINE,
    PPE,
    EQUIPMENT,
    DIAGNOSTIC
}

enum class SyncStatus {
    SYNCED,    // Confirmed acknowledged by remote server
    PENDING,   // Queued locally in FIFO queue, waiting for reachability
    SYNCING,   // Currently transmitting head of FIFO queue
    FAILED,    // Network error / timeout (will retry with identical operationId)
    CONFLICT   // Rejected by server LWW evaluation (logged in visible conflict log)
}

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE
}

enum class ConnectivityState {
    ONLINE,        // Active upstream internet verified to Supabase backend
    OFFLINE,       // No network connection available
    UNREACHABLE,   // Wi-Fi or hotspot active, but backend endpoint does not reply
    LOCAL_HOTSPOT  // Peer device(s) discovered on local subnet without upstream internet
}

enum class ActionType {
    CREATED,
    STOCK_ADDED,
    STOCK_DISPENSED,
    UPDATED,
    DELETED
}

enum class SyncSource {
    CLOUD_SUPABASE,
    LOCAL_HOTSPOT,
    LOCAL_OFFLINE
}
