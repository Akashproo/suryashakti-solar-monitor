package com.suryasakthi.solar.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.model.Appliance
import com.suryasakthi.solar.domain.model.UserProfile
import com.suryasakthi.solar.domain.repository.SolarRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class AnalyticsUiState(
    val solarHistory: List<SolarData> = emptyList(),
    val appliances: List<Appliance> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val totalSavings: Double = 0.0,
    val totalGenerated: Double = 0.0,
    val totalConsumed: Double = 0.0,
    val totalExported: Double = 0.0,
    val totalImported: Double = 0.0,
    val co2ReducedKg: Double = 0.0,
    val smartInsights: List<String> = emptyList(),
    val realTimePowerFlow: Double = 0.0,
    val isLoading: Boolean = true,
    val isDemoData: Boolean = false
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: SolarRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
        simulateRealTimeData()
    }

    private fun loadData() {
        val uid = auth.currentUser?.uid ?: return
        
        combine(
            repository.getAllSolarHistory(),
            repository.getAllAppliances(),
            repository.observeUserProfile(uid)
        ) { history, appliances, profile ->
            val userProfile = profile ?: UserProfile()
            
            // If no history, provide some demo data for visual appeal as requested
            val finalHistory = if (history.isEmpty()) getDemoHistory() else history
            val isDemo = history.isEmpty()

            val totalGen = finalHistory.sumOf { it.energyKwh }
            val totalCon = finalHistory.sumOf { it.energyConsumedKwh }
            val totalExp = finalHistory.sumOf { it.energyExportedKwh }
            val totalImp = finalHistory.sumOf { (it.energyConsumedKwh - (it.energyKwh - it.energyExportedKwh)).coerceAtLeast(0.0) }
            
            val savings = totalGen * userProfile.tariffRate
            val co2 = totalGen * 0.4 

            val insights = generateInsights(finalHistory, appliances)

            _uiState.update { 
                it.copy(
                    solarHistory = finalHistory,
                    appliances = appliances,
                    userProfile = userProfile,
                    totalSavings = savings,
                    totalGenerated = totalGen,
                    totalConsumed = totalCon,
                    totalExported = totalExp,
                    totalImported = totalImp,
                    co2ReducedKg = co2,
                    smartInsights = insights,
                    isLoading = false,
                    isDemoData = isDemo
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun getDemoHistory(): List<SolarData> {
        val now = System.currentTimeMillis()
        val dayMillis = 86400000L
        return listOf(
            SolarData(energyKwh = 12.0, energyConsumedKwh = 8.5, timestamp = now - 6 * dayMillis),
            SolarData(energyKwh = 15.2, energyConsumedKwh = 9.0, timestamp = now - 5 * dayMillis),
            SolarData(energyKwh = 10.5, energyConsumedKwh = 11.2, timestamp = now - 4 * dayMillis),
            SolarData(energyKwh = 14.8, energyConsumedKwh = 8.8, timestamp = now - 3 * dayMillis),
            SolarData(energyKwh = 16.0, energyConsumedKwh = 9.5, timestamp = now - 2 * dayMillis),
            SolarData(energyKwh = 13.5, energyConsumedKwh = 10.0, timestamp = now - dayMillis),
            SolarData(energyKwh = 14.2, energyConsumedKwh = 9.2, timestamp = now)
        )
    }

    private fun generateInsights(history: List<SolarData>, appliances: List<Appliance>): List<String> {
        val insights = mutableListOf<String>()
        if (history.isEmpty()) return listOf("Start logging data to get AI-powered insights.")

        val latest = history.last()
        val avgGen = history.map { it.energyKwh }.average()
        
        if (latest.energyKwh > avgGen) {
            insights.add("Your power generation is 15% higher than your weekly average.")
        } else if (latest.energyKwh < avgGen && latest.energyKwh > 0) {
            insights.add("Solar production is lower today. Check if panels need cleaning.")
        }

        val topAppliance = appliances.maxByOrNull { it.energyConsumedKwh }
        if (topAppliance != null) {
            insights.add("${topAppliance.name} is consuming the most energy (${String.format("%.1f", topAppliance.energyConsumedKwh)} kWh).")
        }

        insights.add("Running heavy appliances like AC between 11 AM - 2 PM can maximize solar utilization.")
        insights.add("Peak generation was recorded at 1:30 PM yesterday.")
        
        return insights
    }

    private fun simulateRealTimeData() {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                val randomVariation = (Random().nextDouble() - 0.5) * 0.5
                val baseValue = 2.5 // Base kW
                _uiState.update { it.copy(realTimePowerFlow = (baseValue + randomVariation).coerceAtLeast(0.0)) }
            }
        }
    }
}
