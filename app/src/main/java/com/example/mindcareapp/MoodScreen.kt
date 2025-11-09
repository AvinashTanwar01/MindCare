package com.example.mindcareapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MoodScreen() {
    var mood by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Mood Tracker", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("How are you feeling today?")
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 1..5) {
                Button(onClick = { mood = i }) { Text(i.toString()) }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (mood > 0) {
            Text("You selected: $mood")
            when (mood) {
                1, 2 -> Text("Sorry you're having a tough day. Consider reaching out to someone you trust.")
                3 -> Text("You're okay — small self-care may help.")
                4, 5 -> Text("Glad you're feeling good — keep it up!")
            }
        }
    }
}