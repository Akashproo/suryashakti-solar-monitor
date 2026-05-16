package com.suryasakthi.solar.presentation.consumption

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConsumptionUiState(
    val gridUsage: String = "",
    val panelGenerated: String = "",
    val kitchenUsage: String = "",
    val hallUsage: String = "",
    val bedroomUsage: String = "",
    val outdoorUsage: String = "",
    val unitRate: String = "8.5",
    val batteryPercentage: String = "80",
    val weatherCondition: String = "Sunny",
    val netSavings: Double = 0.0,
    val showResult: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ConsumptionViewModel @Inject constructor(
    private val repository: SolarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsumptionUiState())
    val uiState = _uiState.asStateFlow()

    fun onGridUsageChange(value: String) { _uiState.value = _uiState.value.copy(gridUsage = value, errorMessage = null) }
    fun onPanelGeneratedChange(value: String) { _uiState.value = _uiState.value.copy(panelGenerated = value, errorMessage = null) }
    fun onKitchenUsageChange(value: String) { _uiState.value = _uiState.value.copy(kitchenUsage = value) }
    fun onHallUsageChange(value: String) { _uiState.value = _uiState.value.copy(hallUsage = value) }
    fun onBedroomUsageChange(value: String) { _uiState.value = _uiState.value.copy(bedroomUsage = value) }
    fun onOutdoorUsageChange(value: String) { _uiState.value = _uiState.value.copy(outdoorUsage = value) }
    fun onUnitRateChange(value: String) { _uiState.value = _uiState.value.copy(unitRate = value) }
    fun onBatteryChange(value: String) { _uiState.value = _uiState.value.copy(batteryPercentage = value) }
    fun onWeatherChange(value: String) { _uiState.value = _uiState.value.copy(weatherCondition = value) }

    fun calculateAndSave(onSuccess: () -> Unit) {
        val grid = _uiState.value.gridUsage.toDoubleOrNull() ?: 0.0
        val panel = _uiState.value.panelGenerated.toDoubleOrNull() ?: 0.0
        
        val kitchen = _uiState.value.kitchenUsage.toDoubleOrNull() ?: 0.0
        val hall = _uiState.value.hallUsage.toDoubleOrNull() ?: 0.0
        val bedroom = _uiState.value.bedroomUsage.toDoubleOrNull() ?: 0.0
        val outdoor = _uiState.value.outdoorUsage.toDoubleOrNull() ?: 0.0
        
        val rate = _uiState.value.unitRate.toDoubleOrNull() ?: 8.5
        val battery = _uiState.value.batteryPercentage.toIntOrNull() ?: 80

        if (_uiState.value.gridUsage.isBlank() || _uiState.value.panelGenerated.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Main readings are required")
            return
        }
        
        val totalCons = kitchen + hall + bedroom + outdoor
        if (totalCons == 0.0) {
            _uiState.value = _uiState.value.copy(errorMessage = "At least one room usage must be entered")
            return
        }

        val savings = panel * rate

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.insertSolarData(
                    SolarData(
                        timestamp = System.currentTimeMillis(),
                        powerGeneratedKw = panel / 5.0, 
                        energyKwh = panel, 
                        voltage = 230.0,
                        current = (panel + grid) / 230.0,
                        temperature = 30.0,
                        energyConsumedKwh = totalCons,
                        energyExportedKwh = if (panel > totalCons) panel - totalCons else 0.0,
                        batteryPercentage = battery,
                        weatherCondition = _uiState.value.weatherCondition,
                        kitchenUsageKwh = kitchen,
                        hallUsageKwh = hall,
                        bedroomUsageKwh = bedroom,
                        outdoorUsageKwh = outdoor
                    )
                )
                _uiState.value = _uiState.value.copy(
                    netSavings = savings,
                    showResult = true,
                    isLoading = false
                )
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = "Error saving: ${e.message}")
            }
        }
    }
}
