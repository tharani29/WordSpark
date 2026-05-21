package com.wordspark

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wordspark.ui.screens.DailyWordsScreen
import com.wordspark.ui.screens.HomeScreen
import com.wordspark.ui.screens.StatsScreen

@Composable
fun NavGraph(viewModel: MainViewModel) {
    val navController = rememberNavController()
    
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onStartLearning = { navController.navigate("daily_words") },
                onViewStats = { navController.navigate("stats") }
            )
        }
        composable("daily_words") {
            DailyWordsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("stats") {
            StatsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
