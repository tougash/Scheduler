package com.example.cmpt395_w24borg

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun NavGraphSetup(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.StaffListScreen.route
    ) {
        composable(
            route = Screen.StaffListScreen.route
        ) {
            StaffListScreen(navController, LocalContext.current)
        }
        composable(
            route = "${Screen.EmployeeEditScreen.route}/{staffId}",
            arguments = listOf(
                navArgument("staffId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            // backStackEntry = the list of employees from StaffListScreen
            val arguments = backStackEntry.arguments
            val staffId: Int = if (arguments != null) {
                arguments.getInt("staffId") ?: -1
            }
            else {
                -1
            }
            EditScreen(staffId = staffId, navController = navController)
        }
    }
}