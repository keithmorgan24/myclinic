package com.keith.myclinic.data.local.converters

import androidx.room.TypeConverter
import com.keith.myclinic.models.ActionType
import com.keith.myclinic.models.OperationType
import com.keith.myclinic.models.ResourceCategory
import com.keith.myclinic.models.SyncSource
import com.keith.myclinic.models.SyncStatus

class Converters {
    @TypeConverter
    fun fromCategory(category: ResourceCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): ResourceCategory = runCatching {
        ResourceCategory.valueOf(value)
    }.getOrDefault(ResourceCategory.MEDICINE)

    @TypeConverter
    fun fromSyncStatus(status: SyncStatus): String = status.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = runCatching {
        SyncStatus.valueOf(value)
    }.getOrDefault(SyncStatus.SYNCED)

    @TypeConverter
    fun fromOperationType(type: OperationType): String = type.name

    @TypeConverter
    fun toOperationType(value: String): OperationType = runCatching {
        OperationType.valueOf(value)
    }.getOrDefault(OperationType.UPDATE)

    @TypeConverter
    fun fromActionType(action: ActionType): String = action.name

    @TypeConverter
    fun toActionType(value: String): ActionType = runCatching {
        ActionType.valueOf(value)
    }.getOrDefault(ActionType.UPDATED)

    @TypeConverter
    fun fromSyncSource(source: SyncSource): String = source.name

    @TypeConverter
    fun toSyncSource(value: String): SyncSource = runCatching {
        SyncSource.valueOf(value)
    }.getOrDefault(SyncSource.LOCAL_OFFLINE)
}
