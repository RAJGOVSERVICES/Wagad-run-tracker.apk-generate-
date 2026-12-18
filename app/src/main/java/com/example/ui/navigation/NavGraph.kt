package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.viewmodel.MainViewModel

@Composable
fun NavGraph(viewModel: MainViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onStartRun = { navController.navigate("tracking") },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
        composable("tracking") {
            LiveTrackingScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("routine") {
            RoutineScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("alarms") {
            AlarmScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("music") {
            MusicScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("health") {
            HealthScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
