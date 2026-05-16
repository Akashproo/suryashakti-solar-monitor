package com.suryasakthi.solar.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SolarDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSolarData(data: SolarEntity)

    @Query("SELECT * FROM solar_data ORDER BY timestamp DESC LIMIT 1440")
    fun getRecentSolarData(): Flow<List<SolarEntity>>

    @Query("SELECT * FROM solar_data ORDER BY timestamp DESC LIMIT 1")
    fun getLatestSolarData(): Flow<SolarEntity?>

    @Query("SELECT * FROM solar_data ORDER BY timestamp DESC")
    fun getAllSolarData(): Flow<List<SolarEntity>>

    @Delete
    suspend fun deleteSolarData(data: SolarEntity)

    // Appliance Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppliance(appliance: ApplianceEntity)

    @Query("SELECT * FROM appliances")
    fun getAllAppliances(): Flow<List<ApplianceEntity>>

    @Delete
    suspend fun deleteAppliance(appliance: ApplianceEntity)

    // Activity Logs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLogEntity)

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 50")
    fun getAllActivityLogs(): Flow<List<ActivityLogEntity>>
}
