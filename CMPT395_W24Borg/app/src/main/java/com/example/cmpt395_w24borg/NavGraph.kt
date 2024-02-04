package com.example.cmpt395_w24borg

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.cmpt395_w24borg.objects.StaffMember

@Composable
fun NavGraphSetup(
    navController: NavHostController,
    staffList:List<StaffMember>
) {
    NavHost(
        navController = navController,
        startDestination = Screen.CalendarScreen.route
    ) {
        composable(route = Screen.StaffListScreen.route)
        {
            StaffListScreen(navController, staffList)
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
            } else {
                -1
            }
            EditScreen(staffId = staffId, navController = navController)
        }
        composable(route = Screen.CalendarScreen.route)
        {
            CalendarScreen(navController)
        }
        composable(
            route = "${Screen.WeekendAssignScreen.route}/{calendarDate}",
            arguments = listOf(
                navArgument("calendarDate") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            // backStackEntry = the CalendarScreen
            val arguments = backStackEntry.arguments
            val calendarDate: String? = arguments?.getString("calendarDate")
            if (calendarDate != null) {
                WeekendAssignScreen(calendarDate = calendarDate, navController = navController)
            }
        }
        composable(
            route = "${Screen.WeekdayAssignScreen.route}/{calendarDate}",
            arguments = listOf(
                navArgument("calendarDate") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            // backStackEntry = the CalendarScreen
            val arguments = backStackEntry.arguments
            val calendarDate: String? = arguments?.getString("calendarDate")
            if (calendarDate != null) {
                WeekdayAssignScreen(calendarDate = calendarDate, navController = navController)
            }
        }
    }

}