package com.example.mindcareapp

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url

// Data classes for Retrofit
data class ChatRequest(
    val model: String,
    val messages: List<Message>,
    val max_tokens: Int = 1000
)

data class Message(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)

interface OpenRouterApiService {
    @POST("chat/completions")
    suspend fun chatCompletions(
        @Header("Authorization") authorization: String,
        @Header("HTTP-Referer") httpReferer: String,
        @Header("X-Title") xTitle: String,
        @Body request: ChatRequest
    ): ChatResponse
}

// Your existing data class
data class ChatMessage(val text: String, val isUser: Boolean)
Complete AIChatScreen with Retrofit (with all imports):
kotlin
package com.example.mindcareapp

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@Composable
fun AIChatScreen() {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isTyping by remember { mutableStateOf(false) }

    val apiService = remember {
        Retrofit.Builder()
            .baseUrl("https://openrouter.ai/api/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(OkHttpClient.Builder().build())
            .build()
            .create(OpenRouterApiService::class.java)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false
        ) {
            items(messages) { msg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (msg.isUser) Color(0xFFDCF8C6) else Color(0xFFEAEAEA),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(text = msg.text, color = Color.Black)
                    }
                }
            }

            if (isTyping) {
                item {
                    Text(
                        text = "AI is typing...",
                        modifier = Modifier.padding(8.dp),
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type your message") }
            )

            Button(
                onClick = {
                    if (inputText.isBlank()) return@Button

                    val userMessage = ChatMessage(inputText, true)
                    messages = messages + userMessage
                    val prompt = inputText
                    inputText = ""
                    isTyping = true

                    // Use coroutines for Retrofit call
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val response = apiService.chatCompletions(
                                authorization = "Bearer ${BuildConfig.OPENROUTER_API_KEY}",
                                httpReferer = "https://mindcareapp.com",
                                xTitle = "MindCare App",
                                request = ChatRequest(
                                    model = "deepseek/deepseek-chat",
                                    messages = listOf(Message("user", prompt))
                                )
                            )

                            withContext(Dispatchers.Main) {
                                isTyping = false
                                val aiMessage = response.choices.first().message.content
                                messages = messages + ChatMessage(aiMessage, false)
                            }
                        } catch (e: Exception) {
                            withContext(Dispatchers.Main) {
                                isTyping = false
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            ) {
                Text("Send")
            }
        }
    }
}
