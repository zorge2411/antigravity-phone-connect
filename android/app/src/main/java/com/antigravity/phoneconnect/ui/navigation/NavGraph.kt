package com.antigravity.phoneconnect.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.antigravity.phoneconnect.ui.screens.chat.ChatScreen
import com.antigravity.phoneconnect.ui.screens.login.LoginScreen
import com.antigravity.phoneconnect.ui.screens.settings.SettingsScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink

/**
 * Navigation graph for the Antigravity Phone Connect app.
 * Defines all navigation routes and screens.
 */
@Composable
fun AntigravityNavGraph(
    navController: NavHostController,
    startDestination: String = "login"
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("chat") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "chat?initialMessage={initialMessage}",
            arguments = listOf(
                navArgument("initialMessage") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val initialMessage = backStackEntry.arguments?.getString("initialMessage")
            ChatScreen(
                initialMessage = initialMessage,
                onNavigateToSettings = {
                    navController.navigate("settings")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
