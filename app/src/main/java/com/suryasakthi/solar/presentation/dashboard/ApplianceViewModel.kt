package com.suryasakthi.solar.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryasakthi.solar.domain.model.Appliance
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ApplianceUiState(
    val appliances: List<Appliance> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ApplianceViewModel @Inject constructor(
    private val repository: SolarRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApplianceUiState())
    val uiState = _uiState.asStateFlow()

    init {
        repository.getAllAppliances()
            .onEach { list -> 
                if (list.isEmpty()) {
                    addDefaultAppliances()
                }
                _uiState.update { it.copy(appliances = list) } 
            }
            .launchIn(viewModelScope)
    }

    private fun addDefaultAppliances() {
        viewModelScope.launch {
            repository.insertAppliance(Appliance(name = "Living Room Fan", powerRatingWatts = 75.0, usageHours = 12.0, category = "Living Room", iconName = "fan", isOn = true))
            repository.insertAppliance(Appliance(name = "Kitchen Fridge", powerRatingWatts = 250.0, usageHours = 24.0, category = "Kitchen", iconName = "fridge", isOn = true))
            repository.insertAppliance(Appliance(name = "Bedroom AC", powerRatingWatts = 1500.0, usageHours = 6.0, category = "Bedroom", iconName = "ac", isOn = false))
        }
    }

    fun toggleAppliance(appliance: Appliance) {
        viewModelScope.launch {
            repository.updateAppliance(appliance.copy(isOn = !appliance.isOn))
        }
    }

    fun addAppliance(name: String, watts: Double, hours: Double, category: String, icon: String) {
        viewModelScope.launch {
            repository.insertAppliance(
                Appliance(
                    name = name,
                    powerRatingWatts = watts,
                    usageHours = hours,
                    category = category,
                    iconName = icon,
                    isOn = false
                )
            )
        }
    }

    fun deleteAppliance(appliance: Appliance) {
        viewModelScope.launch {
            repository.deleteAppliance(appliance)
        }
    }
}
