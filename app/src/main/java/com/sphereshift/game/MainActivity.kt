package com.sphereshift.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sphereshift.game.ui.theme.SphereShiftTheme
import com.sphereshift.game.views.ContentView
import com.sphereshift.game.views.GameView
import com.sphereshift.game.views.LeaderboardView
import com.sphereshift.game.views.OnboardingView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SphereShiftTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SphereShiftApp()
                }
            }
        }
    }
}

@Composable
fun SphereShiftApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "main_menu"
    ) {
        composable("main_menu") {
            ContentView(
                onNavigateToGame = {
                    navController.navigate("game")
                },
                onNavigateToLeaderboard = {
                    navController.navigate("leaderboard")
                },
                onNavigateToOnboarding = {
                    navController.navigate("onboarding")
                }
            )
        }

        composable("game") {
            GameView(
                onNavigateToMenu = {
                    navController.popBackStack("main_menu", inclusive = false)
                }
            )
        }

        composable("leaderboard") {
            LeaderboardView(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("onboarding") {
            OnboardingView(
                onCompleteOnboarding = {
                    navController.popBackStack("main_menu", inclusive = false)
                }
            )
        }
    }
}
