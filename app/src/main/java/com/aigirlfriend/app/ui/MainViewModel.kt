package com.aigirlfriend.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aigirlfriend.app.data.ApiClient
import com.aigirlfriend.app.data.AppSettings
import com.aigirlfriend.app.data.ChatMessage
import com.aigirlfriend.app.data.LocalStorage
import com.aigirlfriend.app.data.Persona
import com.aigirlfriend.app.data.PersonaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalStorage(application.applicationContext)
    private val apiClient = ApiClient()

    private val _settings = MutableStateFlow(storage.getSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _personas = MutableStateFlow<List<Persona>>(emptyList())
    val personas: StateFlow<List<Persona>> = _personas.asStateFlow()

    private val _selectedPersona = MutableStateFlow<Persona?>(null)
    val selectedPersona: StateFlow<Persona?> = _selectedPersona.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadPersonas()
    }

    private fun loadPersonas() {
        val customPersonas = storage.getCustomPersonas()
        val allPersonas = PersonaRepository.defaultPersonas + customPersonas
        _personas.value = allPersonas

        val savedId = storage.getSelectedPersonaId()
        val selected = allPersonas.find { it.id == savedId } ?: allPersonas.firstOrNull()
        selected?.let { selectPersona(it) }
    }

    fun selectPersona(persona: Persona) {
        _selectedPersona.value = persona
        storage.setSelectedPersonaId(persona.id)
        loadMessages(persona.id)
    }

    private fun loadMessages(personaId: String) {
        _messages.value = storage.getChatMessages(personaId)
    }

    fun sendMessage(userText: String) {
        val currentPersona = _selectedPersona.value ?: return
        if (userText.isBlank() || _isLoading.value) return

        val userMsg = ChatMessage(
            personaId = currentPersona.id,
            sender = "user",
            content = userText.trim()
        )

        val updatedList = _messages.value + userMsg
        _messages.value = updatedList
        storage.saveChatMessages(currentPersona.id, updatedList)

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val result = apiClient.sendMessage(
                settings = _settings.value,
                systemPrompt = currentPersona.systemPrompt,
                chatHistory = updatedList
            )

            _isLoading.value = false

            result.onSuccess { replyText ->
                val assistantMsg = ChatMessage(
                    personaId = currentPersona.id,
                    sender = "assistant",
                    content = replyText
                )
                val newMessages = _messages.value + assistantMsg
                _messages.value = newMessages
                storage.saveChatMessages(currentPersona.id, newMessages)
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Failed to get AI response."
            }
        }
    }

    fun clearChatHistory() {
        val currentPersona = _selectedPersona.value ?: return
        storage.clearChatMessages(currentPersona.id)
        _messages.value = emptyList()
    }

    fun updateSettings(newSettings: AppSettings) {
        _settings.value = newSettings
        storage.saveSettings(newSettings)
    }

    fun addCustomPersona(persona: Persona) {
        val customList = storage.getCustomPersonas() + persona
        storage.saveCustomPersonas(customList)
        loadPersonas()
        selectPersona(persona)
    }

    fun updatePersona(persona: Persona) {
        if (!persona.isCustom) return
        val customList = storage.getCustomPersonas().map {
            if (it.id == persona.id) persona else it
        }
        storage.saveCustomPersonas(customList)
        loadPersonas()
        if (_selectedPersona.value?.id == persona.id) {
            _selectedPersona.value = persona
        }
    }

    fun deletePersona(personaId: String) {
        val customList = storage.getCustomPersonas().filter { it.id != personaId }
        storage.saveCustomPersonas(customList)
        storage.clearChatMessages(personaId)
        loadPersonas()
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
