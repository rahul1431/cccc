package com.aigirlfriend.app.data

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    suspend fun sendMessage(
        settings: AppSettings,
        systemPrompt: String,
        chatHistory: List<ChatMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val messages = mutableListOf<ApiChatMessage>()
            if (systemPrompt.isNotBlank()) {
                messages.add(ApiChatMessage(role = "system", content = systemPrompt))
            }

            // Include recent context history
            val recentHistory = chatHistory.takeLast(10)
            for (msg in recentHistory) {
                messages.add(ApiChatMessage(role = msg.sender, content = msg.content))
            }

            val payload = ChatCompletionRequest(
                model = settings.modelName.ifBlank { "gryphe/mythomax-l2-13b" },
                messages = messages,
                temperature = settings.temperature,
                max_tokens = settings.maxTokens
            )

            val jsonBody = gson.toJson(payload)
            val requestBuilder = Request.Builder()
                .url("${settings.baseUrl.removeSuffix("/")}/chat/completions")
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .addHeader("HTTP-Referer", "https://github.com/aigirlfriend/app")
                .addHeader("X-Title", "Desi AI Girlfriend App")

            if (settings.apiKey.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer ${settings.apiKey}")
            }

            val request = requestBuilder.build()
            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("HTTP ${response.code}: ${responseBody.ifBlank { response.message }}")
                    )
                }

                val parsed = gson.fromJson(responseBody, ChatCompletionResponse::class.java)
                if (parsed.error != null && !parsed.error.message.isNullOrBlank()) {
                    return@withContext Result.failure(Exception("API Error: ${parsed.error.message}"))
                }

                val reply = parsed?.choices?.firstOrNull()?.message?.content
                if (reply != null) {
                    Result.success(reply.trim())
                } else {
                    Result.failure(Exception("Received empty response from AI model."))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
