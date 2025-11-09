package com.example.mindcareapp.repository

import com.example.blueguard.data.OpenRouterClient
import com.example.mindcareapp.data.OpenRouterMessage
import com.example.mindcareapp.data.OpenRouterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException

class OpenRouterRepository {

    suspend fun sendMessage(
        message: String,
        apiKey: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            println("🔄 Starting API call with message: $message")

            // Create the request object
            val request = OpenRouterRequest(
                model = "deepseek/deepseek-chat",
                messages = listOf(
                    OpenRouterMessage(
                        role = "user",
                        content = message
                    )
                ),
                max_tokens = 1000
            )

            println("📤 Request: $request")

            // Make the API call
            val response: Response<com.example.mindcareapp.data.OpenRouterResponse> =
                OpenRouterClient.api.getChatCompletion(
                    token = "Bearer $apiKey",
                    referer = "https://mindcareapp.com",
                    title = "MindCare App",
                    request = request
                ).execute()

            println("📥 Response code: ${response.code()}")
            println("📥 Response message: ${response.message()}")

            if (response.isSuccessful) {
                val body = response.body()
                println("✅ Success! Response body: $body")

                if (body != null && body.choices.isNotEmpty()) {
                    val content = body.choices[0].message.content
                    println("📝 Extracted content: $content")
                    Result.success(content)
                } else {
                    println("❌ Empty response or no choices")
                    Result.failure(Exception("Empty response from API"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                println("❌ Error response: $errorBody")

                val errorMessage = when (response.code()) {
                    400 -> "Bad Request: $errorBody"
                    401 -> "Unauthorized - Check your API key"
                    403 -> "Forbidden - API key may be invalid"
                    404 -> "Not Found - Endpoint not found"
                    429 -> "Rate Limited - Too many requests"
                    else -> "HTTP ${response.code()}: ${response.message()}"
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            println("💥 Exception: ${e.javaClass.simpleName} - ${e.message}")
            e.printStackTrace()

            val detailedMessage = when (e) {
                is UnknownHostException -> "No internet connection"
                is SSLHandshakeException -> "SSL certificate error"
                else -> "Network error: ${e.message}"
            }
            Result.failure(Exception(detailedMessage))
        }
    }
}