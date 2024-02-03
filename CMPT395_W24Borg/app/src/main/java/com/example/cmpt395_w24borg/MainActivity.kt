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