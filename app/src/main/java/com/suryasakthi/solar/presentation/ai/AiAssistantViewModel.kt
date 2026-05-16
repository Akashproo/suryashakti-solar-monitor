package com.suryasakthi.solar.presentation.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.suryasakthi.solar.domain.model.SolarData
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val time: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
)

@HiltViewModel
class AiAssistantViewModel @Inject constructor(
    private val generativeModel: GenerativeModel,
    private val repository: SolarRepository
) : ViewModel() {

    private val _messages = MutableStateFlow(listOf(
        ChatMessage(
            text = "Namaste Akash! I'm your Solar AI assistant. I can help you with bill forecasts, panel health, and usage tips. How can I help you today?",
            isUser = false
        )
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

        val userChat = ChatMessage(text = userMessage, isUser = true)
        _messages.update { it + userChat }
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val data = latestSolarData
                val solarContext = if (data != null) {
                    "Live Status: ${data.powerGeneratedKw}kW generation, ${data.energyKwh}kWh total today. "
                } else "Solar data currently unavailable. "

                val prompt = when {
                    userMessage.contains("Bill", ignoreCase = true) -> 
                        "System Context: $solarContext. The user is asking about bill forecasting. Based on current trends, provide a helpful estimate or tips to reduce the bill."
                    userMessage.contains("Health", ignoreCase = true) || userMessage.contains("Panel", ignoreCase = true) ->
                        "System Context: $solarContext. The user is asking about panel health. Check if generation is normal for typical Indian conditions."
                    else -> "System Context: $solarContext. User says: $userMessage. Respond helpfully as a Solar Expert for Indian homes."
                }

                val response = generativeModel.generateContent(
                    content {
                        text(prompt)
                    }
                )
                
                val aiResponse = response.text ?: "I'm sorry, I couldn't process that. Can you try again?"
                _messages.update { it + ChatMessage(text = aiResponse, isUser = false) }
            } catch (e: Exception) {
                e.printStackTrace()
                _messages.update { it + ChatMessage(text = "Error: ${e.localizedMessage}. Please check your network.", isUser = false) }
            } finally {
                _isLoading.value = false
            }
        }
    }
}
