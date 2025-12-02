package com.example.goldfish.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.goldfish.ui.control.ControlScreen
import com.example.goldfish.ui.screens.LoginScreen
import com.example.goldfish.ui.screens.RegisterScreen
import com.example.goldfish.ui.dashboard.DashboardScreen
import com.example.goldfish.ui.screens.ForgotPasswordScreen
import com.example.goldfish.ui.history.HistoryScreen
import com.example.goldfish.ui.history.HistoryDetailScreen
import com.example.goldfish.ui.notification.NotificationScreen
import com.example.goldfish.ui.screens.ProfileScreen
import com.example.goldfish.ui.screens.SplashScreen
import com.example.goldfish.ui.settings.SettingsScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String
) {

    NavHost(navController = navController, startDestination = startDestination) {
        composable("splash") { SplashScreen(navController = navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("forgot_password") { ForgotPasswordScreen(navController) }
        composable("history") { HistoryScreen(navController) }
        composable("control") { ControlScreen(navController) }
        composable("profile") { ProfileScreen(navController) }
        composable("notification") { NotificationScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
        composable(
            route = "history_detail/{startDate}/{endDate}",
            arguments = listOf(
                navArgument("startDate") { type = NavType.LongType },
                navArgument("endDate") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            // Mengambil argumen dari rute
            val startDate = backStackEntry.arguments?.getLong("startDate") ?: -1L
            val endDate = backStackEntry.arguments?.getLong("endDate") ?: -1L

            // Memanggil layar detail dengan argumen yang diterima
            HistoryDetailScreen(
                navController = navController,
                startDateMillis = startDate,
                endDateMillis = endDate
            )
        }
    }
}



