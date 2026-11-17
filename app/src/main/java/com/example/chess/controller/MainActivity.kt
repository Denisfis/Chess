package com.example.chess.controller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.chess.ui.theme.ChessTheme
import com.example.chess.view.GameScreen
import com.example.chess.view.MenuScreen
import com.example.chess.view.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChessTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "menu",
                    modifier = Modifier.fillMaxSize(),
                    enterTransition = { fadeIn(tween(1)) },
                    exitTransition = { fadeOut(tween(1)) },
                    popEnterTransition = { fadeIn(tween(1)) },
                    popExitTransition = { fadeOut(tween(1)) }
                ) {
                    composable(route = "menu") {
                        MenuScreen(
                            // При быстром старте передаем 5 минут по умолчанию
                            onNavigateToGame = { navController.navigate("game/5") },
                            onNavigateToSettings = { navController.navigate("settings") }
                        )
                    }

                    composable(route = "settings") {
                        SettingsScreen(
                            // Передаем выбранное время из настроек в маршрут
                            onNavigateToGame = { time -> navController.navigate("game/$time") },
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = "game/{time}",
                        arguments = listOf(navArgument("time") { type = NavType.IntType })
                    ) { backStackEntry ->
                        // Достаем время из аргументов маршрута
                        val time = backStackEntry.arguments?.getInt("time") ?: 5

                        GameScreen(
                            timeMinutes = time,
                            onNavigateBack = { navController.popBackStack("menu", inclusive = false) }
                        )
                    }
                }
            }
        }
    }
}