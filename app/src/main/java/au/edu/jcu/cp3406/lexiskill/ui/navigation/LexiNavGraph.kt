package au.edu.jcu.cp3406.lexiskill.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import au.edu.jcu.cp3406.lexiskill.ui.screens.activity.ActivityScreen
import au.edu.jcu.cp3406.lexiskill.ui.screens.landing.LandingScreen
import au.edu.jcu.cp3406.lexiskill.ui.screens.settings.SettingsScreen
import au.edu.jcu.cp3406.lexiskill.ui.screens.stats.StatsScreen

object LexiRoutes {
    const val LANDING = "landing"
    const val ACTIVITY = "activity"
    const val SETTINGS = "settings"
    const val STATS = "stats"
}

@Composable
fun LexiNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = LexiRoutes.LANDING
    ) {
        composable(LexiRoutes.LANDING) {
            LandingScreen(
                onStartPractice = { navController.navigate(LexiRoutes.ACTIVITY) },
                onOpenStats = { navController.navigate(LexiRoutes.STATS) },
                onOpenSettings = { navController.navigate(LexiRoutes.SETTINGS) }
            )
        }
        composable(LexiRoutes.ACTIVITY) {
            ActivityScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenStats = {
                    navController.navigate(LexiRoutes.STATS) {
                        popUpTo(LexiRoutes.LANDING)
                    }
                }
            )
        }
        composable(LexiRoutes.SETTINGS) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(LexiRoutes.STATS) {
            StatsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}