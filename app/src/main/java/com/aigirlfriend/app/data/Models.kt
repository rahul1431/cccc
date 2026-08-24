package com.aigirlfriend.app.data

import java.util.UUID

data class Persona(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val avatarEmoji: String,
    val language: String, // e.g. "Hinglish (Hindi + English)" or "Telglish (Telugu + English)"
    val bio: String,
    val systemPrompt: String,
    val traits: List<String>,
    val isCustom: Boolean = false
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val personaId: String,
    val sender: String, // "user" or "assistant"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class AppSettings(
    val apiKey: String = "",
    val baseUrl: String = "https://openrouter.ai/api/v1",
    val modelName: String = "gryphe/mythomax-l2-13b",
    val temperature: Double = 0.85,
    val maxTokens: Int = 1000
)

data class ApiChatMessage(
    val role: String,
    val content: String
)

data class ChatCompletionRequest(
    val model: String,
    val messages: List<ApiChatMessage>,
    val temperature: Double,
    val max_tokens: Int
)

data class ChatCompletionChoice(
    val message: ApiChatMessage?
)

data class ChatCompletionResponse(
    val choices: List<ChatCompletionChoice>?,
    val error: ApiError?
)

data class ApiError(
    val message: String?
)
