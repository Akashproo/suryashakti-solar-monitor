package com.suryasakthi.solar.presentation.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ReportsUiState(
    val totalEnergyGenerated: Double = 0.0,
    val generationTargetMet: Float = 0f,
    val history: List<SolarData> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: SolarRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val uid = auth.currentUser?.uid ?: ""
        
        repository.getRecentSolarHistory()
            .onStart { _uiState.update { it.copy(isLoading = true) } }
            .onEach { list ->
                val total = list.sumOf { it.energyKwh }
                // Target can be dynamic based on capacity if needed
                val targetMet = (total / 1000.0).coerceIn(0.0, 1.0).toFloat()
                
                _uiState.update { it.copy(
                    totalEnergyGenerated = total,
                    generationTargetMet = targetMet,
                    history = list,
                    isLoading = false
                ) }
            }
            .launchIn(viewModelScope)
    }
}
