package com.example.mindcareapp

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.pow

private const val TAG = "HealthMetricsScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthMetrics() {
    var age by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("Male") }
    var activityLevel by remember { mutableStateOf("Moderate") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(

    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Body Metrics Calculator",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Enter your details to get personalized health metrics and recommendations.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Divider()

            // Age Field
            OutlinedTextField(
                value = age,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        age = newValue
                    }
                },
                label = { Text("Age (years)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            // Gender Selection
            Text(
                "Gender",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Male", "Female", "Other").forEach { gender ->
                    FilterChip(
                        selected = selectedGender == gender,
                        onClick = { selectedGender = gender },
                        label = { Text(gender) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Height Field
            OutlinedTextField(
                value = height,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '.' }) {
                        height = newValue
                    }
                },
                label = { Text("Height (cm)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Weight Field
            OutlinedTextField(
                value = weight,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '.' }) {
                        weight = newValue
                    }
                },
                label = { Text("Weight (kg)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            // Activity Level
            Text(
                "Activity Level",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )
            val activityLevels = listOf("Sedentary", "Light", "Moderate", "Active", "Very Active")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                activityLevels.forEach { level ->
                    FilterChip(
                        selected = activityLevel == level,
                        onClick = { activityLevel = level },
                        label = { Text(level) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Calculate Button
            Button(
                onClick = {
                    try {
                        isLoading = true
                        resultText = null

                        val ageInt = age.toIntOrNull()
                        if (ageInt == null || ageInt <= 0 || ageInt > 120) {
                            resultText = "Please enter a valid age (1–120)"
                            isLoading = false
                            return@Button
                        }

                        val metrics = calculateMetricsSafe(
                            age = ageInt,
                            gender = selectedGender,
                            activityLevel = activityLevel,
                            heightCm = height.toDoubleOrNull(),
                            weightKg = weight.toDoubleOrNull()
                        )

                        resultText = metrics
                        isLoading = false
                    } catch (e: Exception) {
                        Log.e(TAG, "Error in calculation", e)
                        resultText = "Error: ${e.localizedMessage ?: "Unknown error"}"
                        isLoading = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && age.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (isLoading) "Calculating..." else "Calculate")
            }

            // Result Card
            resultText?.let { result ->
                Divider()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        result,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

// ----------------- Calculation Logic -----------------

fun calculateMetricsSafe(
    age: Int,
    gender: String,
    activityLevel: String,
    heightCm: Double?,
    weightKg: Double?
): String {
    return try {
        // ✅ Validate height
        if (heightCm != null && (heightCm <= 0 || heightCm > 300)) {
            throw IllegalArgumentException("Invalid height: $heightCm cm")
        }

        // ✅ Validate weight
        if (weightKg != null && (weightKg <= 0 || weightKg > 500)) {
            throw IllegalArgumentException("Invalid weight: $weightKg kg")
        }

        // Average height/weight fallback
        val avgHeight = calculateAverageHeight(age, gender)
        val avgWeight = calculateAverageWeight(age, gender)

        val usedHeight = heightCm ?: avgHeight
        val usedWeight = weightKg ?: avgWeight

        val bmr = when (gender.lowercase()) {
            "male" -> 88.36 + (13.4 * usedWeight) + (4.8 * usedHeight) - (5.7 * age)
            "female" -> 447.6 + (9.2 * usedWeight) + (3.1 * usedHeight) - (4.3 * age)
            else -> 500.0 + (11.0 * usedWeight) + (3.5 * usedHeight) - (5.0 * age)
        }

        val activityMultiplier = when (activityLevel) {
            "Sedentary" -> 1.2
            "Light" -> 1.375
            "Moderate" -> 1.55
            "Active" -> 1.725
            "Very Active" -> 1.9
            else -> 1.2
        }

        val caloriesNeeded = bmr * activityMultiplier

        val bmi = usedWeight / (usedHeight / 100).pow(2)
        val bmiCategory = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25 -> "Normal"
            bmi < 30 -> "Overweight"
            else -> "Obese"
        }

        """
        ✅ Health Metrics Report
        -------------------------
        Age: $age years
        Gender: $gender
        Height: %.1f cm
        Weight: %.1f kg
        Activity: $activityLevel

        🔹 BMI: %.2f ($bmiCategory)
        🔹 BMR: %.2f kcal/day
        🔹 Calories Needed: %.2f kcal/day
        """.trimIndent().format(usedHeight, usedWeight, bmi, bmr, caloriesNeeded)

    } catch (e: Exception) {
        "Error: ${e.localizedMessage ?: "Unknown error"}"
    }
}

// ----------------- Helper Functions -----------------

fun calculateAverageHeight(age: Int, gender: String): Double {
    return when (gender.lowercase()) {
        "male" -> when (age) {
            in 1..5 -> 100.0
            in 6..12 -> 140.0
            in 13..19 -> 170.0
            in 20..60 -> 175.0
            else -> 165.0
        }
        "female" -> when (age) {
            in 1..5 -> 95.0
            in 6..12 -> 135.0
            in 13..19 -> 160.0
            in 20..60 -> 162.0
            else -> 155.0
        }
        else -> 165.0
    }
}

fun calculateAverageWeight(age: Int, gender: String): Double {
    return when (gender.lowercase()) {
        "male" -> when (age) {
            in 1..5 -> 15.0
            in 6..12 -> 30.0
            in 13..19 -> 60.0
            in 20..60 -> 70.0
            else -> 65.0
        }
        "female" -> when (age) {
            in 1..5 -> 14.0
            in 6..12 -> 28.0
            in 13..19 -> 55.0
            in 20..60 -> 60.0
            else -> 58.0
        }
        else -> 65.0
    }
}
