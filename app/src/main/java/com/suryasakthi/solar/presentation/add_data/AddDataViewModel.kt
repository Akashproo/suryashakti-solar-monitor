package com.suryasakthi.solar.presentation.add_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddDataViewModel @Inject constructor(
    private val repository: SolarRepository
) : ViewModel() {

    private val _isSaved = MutableStateFlow(false)
    val isSaved = _isSaved.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun saveDataDirectly(data: SolarData) {
        viewModelScope.launch {
            try {
                repository.insertSolarData(data)
                _isSaved.value = true
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to save: ${e.message}"
            }
        }
    }

    fun saveData(units: String, note: String) {
        val energyValue = units.toDoubleOrNull()
        if (energyValue == null) {
            _error.value = "Please enter a valid number for units"
            return
        }
        
        viewModelScope.launch {
            try {
                val newData = SolarData(
                    energyKwh = energyValue,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertSolarData(newData)
                _isSaved.value = true
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to save: ${e.message}"
            }
        }
    }

    fun resetSavedState() {
        _isSaved.value = false
    }
}
