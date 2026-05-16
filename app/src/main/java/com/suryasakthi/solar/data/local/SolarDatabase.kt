package com.suryasakthi.solar.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [SolarEntity::class, ApplianceEntity::class, ActivityLogEntity::class], version = 5, exportSchema = false)
abstract class SolarDatabase : RoomDatabase() {
    abstract val solarDao: SolarDao
}
