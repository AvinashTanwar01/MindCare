package com.example.mindcareapp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun JournalScreen() {
    var entry by remember { mutableStateOf("") }
    val entries = remember { mutableStateListOf<Pair<String, String>>() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Journal", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = entry,
            onValueChange = { entry = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Write your thoughts") }
        )

        Spacer(Modifier.height(8.dp))

        Button(onClick = {
            if (entry.isNotBlank()) {
                val ts = SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault()).format(Date())
                entries.add(0, ts to entry)
                entry = ""
            }
        }) { Text("Save Entry") }

        Spacer(Modifier.height(12.dp))

        LazyColumn {
            itemsIndexed(entries) { _, e ->
                Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(e.first, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        Text(e.second)
                    }
                }
            }
        }
    }
}