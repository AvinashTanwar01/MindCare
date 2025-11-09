package com.example.mindcareapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MeditationScreen() {
    var running by remember { mutableStateOf(false) }
    var seconds by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Guided Breathing", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("Inhale 4s • Hold 2s • Exhale 6s")
        Spacer(Modifier.height(20.dp))

        Button(onClick = {
            if (!running) {
                running = true
                scope.launch {
                    seconds = 0
                    repeat(30) {
                        delay(1000)
                        seconds++
                    }
                    running = false
                }
            }
        }) {
            Text(if (running) "Running..." else "Start Exercise")
        }

        Spacer(Modifier.height(12.dp))
        if (running) CircularProgressIndicator()
        Spacer(Modifier.height(12.dp))
        Text("Seconds: $seconds")
    }
}