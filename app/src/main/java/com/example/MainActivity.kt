package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AcademicViewModel
import com.example.ui.viewmodel.AppScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: AcademicViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                if (currentScreen == AppScreen.Onboarding) {
                    OnboardingScreen(
                        viewModel = viewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Home,
                                    onClick = { viewModel.navigateTo(AppScreen.Home) },
                                    label = { Text("Planner") },
                                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = "Daily Planner") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Academics,
                                    onClick = { viewModel.navigateTo(AppScreen.Academics) },
                                    label = { Text("Academics") },
                                    icon = { Icon(Icons.Default.School, contentDescription = "Academic Hub") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Tracker,
                                    onClick = { viewModel.navigateTo(AppScreen.Tracker) },
                                    label = { Text("Tracker") },
                                    icon = { Icon(Icons.Default.Analytics, contentDescription = "Trackers") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Community,
                                    onClick = { viewModel.navigateTo(AppScreen.Community) },
                                    label = { Text("Community") },
                                    icon = { Icon(Icons.Default.Forum, contentDescription = "Community Doubts") }
                                )
                                NavigationBarItem(
                                    selected = currentScreen == AppScreen.Profile,
                                    onClick = { viewModel.navigateTo(AppScreen.Profile) },
                                    label = { Text("Profile") },
                                    icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile Statistics") }
                                )
                            }
                        }
                    ) { innerPadding ->
                        val screenModifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)

                        when (currentScreen) {
                            AppScreen.Home -> HomeScreen(viewModel = viewModel, modifier = screenModifier)
                            AppScreen.Academics -> AcademicsScreen(viewModel = viewModel, modifier = screenModifier)
                            AppScreen.Tracker -> TrackerScreen(viewModel = viewModel, modifier = screenModifier)
                            AppScreen.Community -> CommunityScreen(viewModel = viewModel, modifier = screenModifier)
                            AppScreen.Profile -> ProfileScreen(viewModel = viewModel, modifier = screenModifier)
                            AppScreen.Planner -> PlannerScreen(viewModel = viewModel, modifier = screenModifier)
                            else -> HomeScreen(viewModel = viewModel, modifier = screenModifier)
                        }
                    }
                }
            }
        }
    }
}
