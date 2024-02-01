package com.example.cmpt395_w24borg


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.ui.theme.CMPT395_W24BorgTheme

class MainActivity : ComponentActivity() {
    lateinit var navController: NavHostController
    val dBHelper = DatabaseHelper(this@MainActivity)
    var staffList = ArrayList<StaffMember>()


    override fun onCreate(savedInstanceState: Bundle?) {
        // add employees for testing
        dBHelper.insertStaff("Brown", "Sam", "Sam", "7805554545", "sam@email.com", "both", "active")
        dBHelper.insertStaff("White","Emily", "Emily", "7807891234", "emily@email.com", "opening", "active")
        dBHelper.insertStaff("Davis", "John", "John", "7805556789", "john@email.com", "closing", "active")
        dBHelper.insertStaff("Turner", "Alex", "Alex", "7803339876", "alex@email.com", "opening", "active")
        dBHelper.insertStaff("Robinson", "Mia", "Mia", "7808765432", "mia@email.com", "closing", "active")
        dBHelper.insertStaff("Rodriguez", "Carlos", "Carlos", "7804441122", "carlos@email.com", "both", "active")
        dBHelper.insertStaff("Smith", "Olivia", "Olivia", "7806668899", "olivia@email.com", "both", "active")
        dBHelper.insertStaff("Lee", "Benjamin", "Benjamin","7808887777", "ben@email.com", "both", "active")
        dBHelper.insertStaff("Johnson", "Sophie", "Sophie", "7805551234", "sophie@email.com", "none", "active")

        // add employee availability for testing
        dBHelper.insertAvailabilityDay(1, "yes", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes")
        dBHelper.insertAvailabilityDay(2, "no", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no")
        dBHelper.insertAvailabilityDay(3, "no", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no")
        dBHelper.insertAvailabilityDay(4, "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "no")
        dBHelper.insertAvailabilityDay(5, "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "no")
        dBHelper.insertAvailabilityDay(6, "no", "no", "no", "no", "no", "yes", "no", "yes", "yes", "yes", "yes", "no")
        dBHelper.insertAvailabilityDay(7, "yes", "no", "yes", "yes", "no", "yes", "no", "no", "no", "yes", "no", "yes")
        dBHelper.insertAvailabilityDay(8, "yes", "no", "yes", "no", "yes", "no", "no", "yes", "yes", "yes", "yes", "yes")
        dBHelper.insertAvailabilityDay(9, "yes", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes")

        super.onCreate(savedInstanceState)
        staffList = dBHelper.readStaffTable()!!
        setContent {
            CMPT395_W24BorgTheme {

                navController = rememberNavController()
                NavGraphSetup(navController = navController, staffList)

            }
        }
    }
}