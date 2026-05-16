package com.suryasakthi.solar.domain.repository

import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.model.UserProfile
import com.suryasakthi.solar.domain.model.ActivityLog
import com.suryasakthi.solar.data.remote.WeatherResponse
import com.suryasakthi.solar.data.remote.ForecastResponse
import kotlinx.coroutines.flow.Flow

interface SolarRepository {
    fun getLatestSolarData(): Flow<SolarData?>
    fun getRecentSolarHistory(): Flow<List<SolarData>>
    suspend fun refreshSolarData()
    suspend fun insertSolarData(data: SolarData)
    suspend fun deleteSolarData(data: SolarData)
    fun getAllSolarHistory(): Flow<List<SolarData>>
    fun observeUserProfile(uid: String): Flow<UserProfile?>
    suspend fun getUserProfile(uid: String): UserProfile?
    suspend fun updateUserProfile(profile: UserProfile)
    suspend fun getCurrentWeather(city: String): WeatherResponse?
    suspend fun getForecast(city: String): ForecastResponse?

    // Appliance Management
    suspend fun insertAppliance(appliance: com.suryasakthi.solar.domain.model.Appliance)
    suspend fun updateAppliance(appliance: com.suryasakthi.solar.domain.model.Appliance)
    fun getAllAppliances(): Flow<List<com.suryasakthi.solar.domain.model.Appliance>>
    suspend fun deleteAppliance(appliance: com.suryasakthi.solar.domain.model.Appliance)

    // Activity Logs
    suspend fun logActivity(action: String, type: com.suryasakthi.solar.domain.model.LogType = com.suryasakthi.solar.domain.model.LogType.INFO)
    fun getActivityLogs(): Flow<List<ActivityLog>>
}
