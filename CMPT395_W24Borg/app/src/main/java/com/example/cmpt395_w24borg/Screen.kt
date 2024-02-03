package com.example.cmpt395_w24borg

sealed class Screen (val route: String) {
    object StaffListScreen: Screen(route = "staff_screen")
    object EmployeeEditScreen: Screen(route = "edit_screen")
    object CalendarScreen: Screen(route = "calendar_screen")
    object WeekendAssignScreen: Screen(route = "weekend_assign_screen")
    object WeekdayAssignScreen: Screen(route = "weekday_assign_screen")
}