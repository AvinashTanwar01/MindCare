package com.example.mindcareapp

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.mindcareapp.data.ChatMessage
import com.example.mindcareapp.repository.OpenRouterRepository

@Composable
fun AIChatScreen() {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isTyping by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val repository = remember { OpenRouterRepository() }
    val apiKey = BuildConfig.OPENROUTER_API_KEY

    // Show error dialog if there's an error
    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text("Error") },
            text = { Text(errorMessage!!) },
            confirmButton = {
                Button(onClick = { errorMessage = null }) {
                    Text("OK")
                }
            }
        )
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFEAEAEA),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(text = "AI is typing...", color = Color.Gray)
                        }
                    }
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
                placeholder = { Text("Type your message") },
                singleLine = false
            )

            Button(
                onClick = {
                    if (inputText.isBlank()) return@Button

                    val userMessage = ChatMessage(inputText, true)
                    messages = messages + userMessage
                    val prompt = inputText
                    inputText = ""
                    isTyping = true
                    errorMessage = null

                    CoroutineScope(Dispatchers.IO).launch {
                        val result = repository.sendMessage(prompt, apiKey)

                        CoroutineScope(Dispatchers.Main).launch {
                            isTyping = false
                            when {
                                result.isSuccess -> {
                                    val aiMessage = result.getOrNull() ?: "No response"
                                    messages = messages + ChatMessage(aiMessage, false)
                                }
                                result.isFailure -> {
                                    val error = result.exceptionOrNull()?.message ?: "Unknown error"
                                    errorMessage = error
                                    Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                },
                enabled = !isTyping
            ) {
                Text(if (isTyping) "Sending..." else "Send")
            }
        }
    }
}