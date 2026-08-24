package com.aigirlfriend.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("ai_girlfriend_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_SETTINGS = "key_settings"
        private const val KEY_CUSTOM_PERSONAS = "key_custom_personas"
        private const val KEY_SELECTED_PERSONA_ID = "key_selected_persona_id"
        private const val KEY_CHAT_MESSAGES_PREFIX = "chat_msg_"
    }

    fun getSettings(): AppSettings {
        val json = prefs.getString(KEY_SETTINGS, null) ?: return AppSettings()
        return try {
            gson.fromJson(json, AppSettings::class.java) ?: AppSettings()
        } catch (e: Exception) {
            AppSettings()
        }
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit().putString(KEY_SETTINGS, gson.toJson(settings)).apply()
    }

    fun getCustomPersonas(): List<Persona> {
        val json = prefs.getString(KEY_CUSTOM_PERSONAS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<Persona>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomPersonas(personas: List<Persona>) {
        prefs.edit().putString(KEY_CUSTOM_PERSONAS, gson.toJson(personas)).apply()
    }

    fun getSelectedPersonaId(): String? {
        return prefs.getString(KEY_SELECTED_PERSONA_ID, null)
    }

    fun setSelectedPersonaId(id: String) {
        prefs.edit().putString(KEY_SELECTED_PERSONA_ID, id).apply()
    }

    fun getChatMessages(personaId: String): List<ChatMessage> {
        val json = prefs.getString(KEY_CHAT_MESSAGES_PREFIX + personaId, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ChatMessage>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveChatMessages(personaId: String, messages: List<ChatMessage>) {
        prefs.edit().putString(KEY_CHAT_MESSAGES_PREFIX + personaId, gson.toJson(messages)).apply()
    }

    fun clearChatMessages(personaId: String) {
        prefs.edit().remove(KEY_CHAT_MESSAGES_PREFIX + personaId).apply()
    }
}
