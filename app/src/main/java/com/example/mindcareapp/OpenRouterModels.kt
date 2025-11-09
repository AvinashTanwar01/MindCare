// OpenRouterRequest.kt
package com.example.mindcareapp.data

data class OpenRouterMessage(
    val role: String,
    val content: String
)

data class OpenRouterRequest(
    val model: String = "deepseek/deepseek-chat", // Using a more reliable model
    val messages: List<OpenRouterMessage>,
    val max_tokens: Int = 1000
)

data class OpenRouterChoice(
    val index: Int = 0,
    val message: OpenRouterMessage,
    val finish_reason: String? = null
)

data class OpenRouterResponse(
    val id: String? = null,
    val choices: List<OpenRouterChoice>,
    val usage: Map<String, Int>? = null
)
// Make sure this data class exists
data class ChatMessage(val text: String, val isUser: Boolean)