package com.suryasakthi.solar.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.model.UserProfile
import com.suryasakthi.solar.domain.model.ActivityLog
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val latestData: SolarData? = null,
    val solarHistory: List<SolarData> = emptyList(),
    val activityLogs: List<ActivityLog> = emptyList(),
    val energyIndependence: Int = 0,
    val batteryLevel: Int = 0,
    val todayEnergyKwh: Double = 0.0,
    val energyConsumedKwh: Double = 0.0,
    val netStatusMessage: String = "Waiting for data...",
    val netStatusColor: String = "Gray",
    val smartTip: String = "Please log your energy data to see analysis.",
    val dailySavings: Double = 0.0,
    val weeklySavings: Double = 0.0,
    val monthlySavings: Double = 0.0,
    val annualEstimatedSavings: Double = 0.0,
    val isSetupComplete: Boolean = false,
    val hasData: Boolean = false,
    val location: String = "Home",
    val weatherCondition: String = "Sunny",
    val temperature: Double = 30.0,
    val panelCapacity: Double = 1.0,
    val gridUsagePercentage: Int = 0,
    val co2Saved: Double = 0.0,
    val solarUsedKwh: Double = 0.0,
    val gridUsedKwh: Double = 0.0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: SolarRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            combine(
                repository.observeUserProfile(uid),
                repository.getLatestSolarData(),
                repository.getAllSolarHistory(),
                repository.getActivityLogs()
            ) { profile, latestData, history, logs ->
                if (profile == null || profile.panelCapacityKwp <= 0.0) {
                    return@combine DashboardUiState(isSetupComplete = false)
                }

                if (latestData == null) {
                    return@combine DashboardUiState(
                        isSetupComplete = true,
                        hasData = false,
                        location = profile.location.ifEmpty { "My Home" },
                        activityLogs = logs
                    )
                }

                // Logic Calculations for Latest Data
                val gen = latestData.energyKwh
                val cons = latestData.energyConsumedKwh
                val battery = latestData.batteryPercentage
                val tariff = profile.tariffRate

                val solarUsed = if (gen > cons) cons else gen
                val gridUsed = (cons - gen).coerceAtLeast(0.0)
                
                val solarPercentage = if (cons > 0) ((solarUsed / cons) * 100).toInt() else 0
                val gridPercentage = 100 - solarPercentage

                val (status, color) = if (gen >= cons) {
                    "Extra Energy Exported to Grid ✅" to "Green"
                } else {
                    "Using Grid Power ⚡" to "Yellow"
                }

                val dailySavings = gen * tariff
                val totalHistoryEnergy = history.sumOf { it.energyKwh }
                val monthlySavings = totalHistoryEnergy * tariff
                
                val co2 = totalHistoryEnergy * 0.4

                val tip = when {
                    battery < 20 -> "⚠️ Battery low! Reduce load."
                    cons > (gen * 1.5) -> "⚡ High consumption detected!"
                    latestData.weatherCondition == "Sunny" && battery > 80 -> "☀️ Best time for heavy appliances"
                    else -> {
                        val maxRoom = mapOf(
                            "Kitchen" to latestData.kitchenUsageKwh,
                            "Hall" to latestData.hallUsageKwh,
                            "Bedroom" to latestData.bedroomUsageKwh,
                            "Outdoor" to latestData.outdoorUsageKwh
                        ).maxByOrNull { it.value }
                        if (maxRoom != null && maxRoom.value > 0) {
                            "🏠 ${maxRoom.key} consumed highest power today"
                        } else "System is running optimally."
                    }
                }

                DashboardUiState(
                    latestData = latestData,
                    solarHistory = history,
                    activityLogs = logs,
                    isSetupComplete = true,
                    hasData = true,
                    todayEnergyKwh = gen,
                    energyConsumedKwh = cons,
                    batteryLevel = battery,
                    energyIndependence = solarPercentage,
                    netStatusMessage = status,
                    netStatusColor = color,
                    dailySavings = dailySavings,
                    monthlySavings = monthlySavings,
                    annualEstimatedSavings = monthlySavings * 12,
                    smartTip = tip,
                    location = profile.location.ifEmpty { "My Home" },
                    panelCapacity = profile.panelCapacityKwp,
                    gridUsagePercentage = gridPercentage,
                    co2Saved = co2,
                    weatherCondition = latestData.weatherCondition,
                    temperature = latestData.temperature,
                    solarUsedKwh = solarUsed,
                    gridUsedKwh = gridUsed
                )
            }.onEach { newState ->
                _uiState.value = newState
            }.launchIn(viewModelScope)
        }
    }

    fun deleteRecord(data: SolarData) {
        viewModelScope.launch {
            repository.deleteSolarData(data)
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            repository.logActivity("Dashboard Refreshed", com.suryasakthi.solar.domain.model.LogType.INFO)
        }
    }
}
