package com.suryasakthi.solar.data.repository

import com.suryasakthi.solar.data.local.*
import com.suryasakthi.solar.data.remote.WeatherApi
import com.suryasakthi.solar.data.remote.WeatherResponse
import com.suryasakthi.solar.data.remote.ForecastResponse
import com.suryasakthi.solar.domain.model.*
import com.suryasakthi.solar.domain.repository.SolarRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class SolarRepositoryImpl @Inject constructor(
    private val solarDao: SolarDao,
    private val firestore: FirebaseFirestore,
    private val weatherApi: WeatherApi
) : SolarRepository {

    private val WEATHER_API_KEY = "886705b4c1182eb1c69f288251f88588" 

    override fun getLatestSolarData(): Flow<SolarData?> {
        return solarDao.getLatestSolarData().map { it?.toDomain() }
    }

    override fun getRecentSolarHistory(): Flow<List<SolarData>> {
        return solarDao.getRecentSolarData().map { list -> list.map { it.toDomain() } }
    }

    override fun getAllSolarHistory(): Flow<List<SolarData>> {
        return solarDao.getAllSolarData().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun deleteSolarData(data: SolarData) {
        solarDao.deleteSolarData(data.toEntity())
    }

    override fun observeUserProfile(uid: String): Flow<UserProfile?> {
        return firestore.collection("users").document(uid).snapshots().map { 
            it.toObject(UserProfile::class.java) 
        }
    }

    override suspend fun refreshSolarData() { }

    override suspend fun insertSolarData(data: SolarData) {
        solarDao.insertSolarData(data.toEntity())
        logActivity("Logged new energy reading: ${data.energyKwh}kWh", LogType.SUCCESS)
    }

    override suspend fun getUserProfile(uid: String): UserProfile? {
        return try {
            firestore.collection("users").document(uid).get().await().toObject(UserProfile::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun updateUserProfile(profile: UserProfile) {
        if (profile.uid.isEmpty()) return
        firestore.collection("users").document(profile.uid).set(profile).await()
        logActivity("Updated user profile", LogType.INFO)
    }

    override suspend fun getCurrentWeather(city: String): WeatherResponse? {
        return try {
            weatherApi.getCurrentWeather(city, WEATHER_API_KEY)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getForecast(city: String): ForecastResponse? {
        return try {
            weatherApi.getForecast(city, WEATHER_API_KEY)
        } catch (e: Exception) {
            null
        }
    }

    // Appliance Management
    override suspend fun insertAppliance(appliance: Appliance) {
        solarDao.insertAppliance(appliance.toEntity())
        logActivity("Added appliance: ${appliance.name}", LogType.INFO)
    }

    override suspend fun updateAppliance(appliance: Appliance) {
        solarDao.insertAppliance(appliance.toEntity())
        logActivity("${if(appliance.isOn) "Enabled" else "Disabled"} ${appliance.name}", LogType.INFO)
    }

    override fun getAllAppliances(): Flow<List<Appliance>> {
        return solarDao.getAllAppliances().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun deleteAppliance(appliance: Appliance) {
        solarDao.deleteAppliance(appliance.toEntity())
        logActivity("Deleted appliance: ${appliance.name}", LogType.WARNING)
    }

    // Activity Logs
    override suspend fun logActivity(action: String, type: LogType) {
        solarDao.insertActivityLog(ActivityLog(action = action, type = type).toEntity())
    }

    override fun getActivityLogs(): Flow<List<ActivityLog>> {
        return solarDao.getAllActivityLogs().map { list -> list.map { it.toDomain() } }
    }

    private fun SolarData.toEntity() = SolarEntity(
        id = if (id.isEmpty()) 0 else id.toInt(),
        timestamp = timestamp,
        powerGeneratedKw = powerGeneratedKw,
        energyKwh = energyKwh,
        voltage = voltage,
        current = current,
        temperature = temperature,
        energyConsumedKwh = energyConsumedKwh,
        energyExportedKwh = energyExportedKwh,
        batteryPercentage = batteryPercentage,
        weatherCondition = weatherCondition,
        kitchenUsageKwh = kitchenUsageKwh,
        hallUsageKwh = hallUsageKwh,
        bedroomUsageKwh = bedroomUsageKwh,
        outdoorUsageKwh = outdoorUsageKwh
    )

    private fun SolarEntity.toDomain() = SolarData(
        id = id.toString(),
        timestamp = timestamp,
        powerGeneratedKw = powerGeneratedKw,
        energyKwh = energyKwh,
        voltage = voltage,
        current = current,
        temperature = temperature,
        energyConsumedKwh = energyConsumedKwh,
        energyExportedKwh = energyExportedKwh,
        batteryPercentage = batteryPercentage,
        weatherCondition = weatherCondition,
        kitchenUsageKwh = kitchenUsageKwh,
        hallUsageKwh = hallUsageKwh,
        bedroomUsageKwh = bedroomUsageKwh,
        outdoorUsageKwh = outdoorUsageKwh
    )
}
