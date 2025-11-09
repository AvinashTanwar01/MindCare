package com.example.mindcareapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mindcareapp.ui.theme.MindCareAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindCareAppTheme {
                AppRoot()
            }
        }
    }
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) } // keep as-is per your request
        composable("login") { LoginScreen(navController) }
        composable("signup") { SignupScreen(navController) }
        composable("chat") { AIChatScreen() }
        composable("doctors") { DoctorsScreen(navController) }
        composable("doctorChat/{docId}/{docName}") { backStackEntry ->
            val docId = backStackEntry.arguments?.getString("docId") ?: ""
            val docName = backStackEntry.arguments?.getString("docName") ?: "Doctor"
            DoctorChatScreen(docId = docId, docName = docName)
        }
        composable("mood") { MoodScreen() }
        composable("meditation") { MeditationScreen() }
        composable("journal") { JournalScreen() }
        composable("health") { HealthMetrics() }
    }
}