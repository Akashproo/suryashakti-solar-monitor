package com.suryasakthi.solar.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(val text: String, val isUser: Boolean)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val generativeModel: GenerativeModel,
    private val repository: SolarRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Namaste! Main aapka Surya-Shakti Assistant hoon. Main aapke system ka live data dekh sakta hoon. Poochiye kya madad kar sakta hoon?", false)
    ))
    val messages = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private var latestSolarData: SolarData? = null

    init {
        repository.getLatestSolarData()
            .onEach { latestSolarData = it }
            .launchIn(viewModelScope)
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        _messages.value = _messages.value + ChatMessage(userMessage, true)
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val data = latestSolarData
                val solarContext = if (data != null) {
                    "Live Status: ${data.powerGeneratedKw}kW generation, ${data.energyKwh}kWh total today. "
                } else "Data unavailable. "

                val response = generativeModel.generateContent(
                    content {
                        text("System Context: $solarContext. User says: $userMessage. Respond helpfully as a Solar Expert for Indian homes.")
                    }
                )
                _messages.value = _messages.value + ChatMessage(response.text ?: "Maaf kijiye, main abhi samajh nahi paa raha hoon.", false)
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage("Network issue. Please check your internet.", false)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
