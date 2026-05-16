package com.suryasakthi.solar.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.suryasakthi.solar.domain.model.UserProfile
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.model.LogType
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userProfile: UserProfile = UserProfile(),
    val totalEnergyGenerated: Double = 0.0,
    val totalMoneySaved: Double = 0.0,
    val totalCo2Reduced: Double = 0.0,
    val applianceCount: Int = 0,
    val energyIndependenceScore: Int = 0,
    val systemStatus: String = "Monitoring",
    val batteryHealth: Int = 92,
    val isUpdating: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: SolarRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val uid = auth.currentUser?.uid
        if (uid != null) {
            combine(
                repository.observeUserProfile(uid),
                repository.getAllSolarHistory(),
                repository.getAllAppliances()
            ) { profile, history, appliances ->
                val totalGen = history.sumOf { it.energyKwh }
                val tariff = profile?.tariffRate ?: 8.5
                val savings = totalGen * tariff
                val co2 = totalGen * 0.4
                
                val latest = history.firstOrNull()
                val score = if (latest != null && latest.energyConsumedKwh > 0) {
                    ((latest.energyKwh.coerceAtMost(latest.energyConsumedKwh) / latest.energyConsumedKwh) * 100).toInt()
                } else 0

                ProfileUiState(
                    userProfile = profile ?: UserProfile(uid = uid),
                    totalEnergyGenerated = totalGen,
                    totalMoneySaved = savings,
                    totalCo2Reduced = co2,
                    applianceCount = appliances.size,
                    energyIndependenceScore = score
                )
            }.onEach { _uiState.value = it }
            .launchIn(viewModelScope)
        }
    }

    fun updateProfile(name: String, location: String, capacity: Double, tariff: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isUpdating = true) }
            val current = _uiState.value.userProfile
            val updated = current.copy(
                name = name,
                location = location,
                panelCapacityKwp = capacity,
                tariffRate = tariff
            )
            repository.updateUserProfile(updated)
            repository.logActivity("Updated Profile Information", LogType.SUCCESS)
            _uiState.update { it.copy(isUpdating = false) }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.logActivity("Toggled Dark Mode", LogType.INFO)
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            repository.logActivity("Toggled Notifications", LogType.INFO)
        }
    }

    fun signOut() {
        auth.signOut()
    }
}
