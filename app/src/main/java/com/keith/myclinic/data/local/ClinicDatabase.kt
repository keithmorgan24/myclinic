package com.keith.myclinic.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.keith.myclinic.data.local.converters.Converters
import com.keith.myclinic.data.local.dao.ActivityLogDao
import com.keith.myclinic.data.local.dao.ConflictLogDao
import com.keith.myclinic.data.local.dao.ProcessedOpIdDao
import com.keith.myclinic.data.local.dao.ResourceDao
import com.keith.myclinic.data.local.dao.SyncQueueDao
import com.keith.myclinic.data.local.entities.ActivityLogEntity
import com.keith.myclinic.data.local.entities.ConflictLogEntity
import com.keith.myclinic.data.local.entities.ProcessedOpIdEntity
import com.keith.myclinic.data.local.entities.ResourceEntity
import com.keith.myclinic.data.local.entities.SyncQueueEntity

@Database(
    entities = [
        ResourceEntity::class,
        SyncQueueEntity::class,
        ActivityLogEntity::class,
        ConflictLogEntity::class,
        ProcessedOpIdEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ClinicDatabase : RoomDatabase() {

    abstract fun resourceDao(): ResourceDao
    abstract fun syncQueueDao(): SyncQueueDao
    abstract fun activityLogDao(): ActivityLogDao
    abstract fun conflictLogDao(): ConflictLogDao
    abstract fun processedOpIdDao(): ProcessedOpIdDao

    companion object {
        @Volatile
        private var INSTANCE: ClinicDatabase? = null

        fun getInstance(context: Context): ClinicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClinicDatabase::class.java,
                    "myclinic.db"
                ).fallbackToDestructiveMigration()
                 .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
