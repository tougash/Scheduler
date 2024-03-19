package com.example.cmpt395_w24borg

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.cmpt395_w24borg.objects.StaffMember
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun NavGraphSetup(
    navController: NavHostController
) {
    val context = LocalContext.current
    val dBHelper = DatabaseHelper(context)
    var staffList: List<StaffMember> = ArrayList<StaffMember>()
    staffList = dBHelper.readStaffTable()!! // Retrieve list of staff sorted already

    NavHost(
        navController = navController,
        startDestination = Screen.CalendarScreen.route
    ) {
        composable(route = Screen.StaffListScreen.route)
        {
            StaffListScreen(navController, staffList)
        }
        composable(
            route = "${Screen.StaffEditScreen.route}/{staffId}",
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
            staffList = dBHelper.readStaffTable()!! // Each time the edit screen is accessed the staff list is "refreshed"
        }
        composable(route = Screen.StaffEditScreen.route)
        {
            EditScreen(navController = navController)
            staffList = dBHelper.readStaffTable()!! // Each time the edit screen is accessed the staff list is "refreshed"
        }
        composable(route = Screen.CalendarScreen.route)
        {
            CalendarScreen(navController)
        }
        composable(
            route = "${Screen.WeekdayAssignScreen.route}/{calendarDate}",
            arguments = listOf(
                navArgument("calendarDate") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val arguments = backStackEntry.arguments
            val calendarDate: String? = arguments?.getString("calendarDate")

            if (calendarDate != null) {
                // Parse the selected date string into a LocalDate
                val selectedLocalDate = LocalDate.parse(calendarDate, DateTimeFormatter.ofPattern("yyyy-MM-dd"))

                // Determine if the selected date is a weekday
                val isWeekday = selectedLocalDate.dayOfWeek.name in setOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY")

                // Take user to the appropriate assign screen
                if (isWeekday) {
                    WeekdayAssignScreen(calendarDate = calendarDate, selectedLocalDate.dayOfWeek.name, navController = navController, staffList)
                } else {
                    WeekendAssignScreen(calendarDate = calendarDate, selectedLocalDate.dayOfWeek.name, navController = navController, staffList)
                }
            }
        }
    }
}