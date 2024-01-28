package com.example.cmpt395_w24borg


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.cmpt395_w24borg.ui.theme.CMPT395_W24BorgTheme

class MainActivity : ComponentActivity() {
    lateinit var navController: NavHostController
    val dBHelper = DatabaseHelper(this@MainActivity)
    override fun onCreate(savedInstanceState: Bundle?) {
        // add existing employees like this:
        // dBHelper.insertStaff("Sam Brown", "7805554545", "sam@email.com", "yes", "yes")
        super.onCreate(savedInstanceState)
        setContent {
            CMPT395_W24BorgTheme {

                navController = rememberNavController()
                NavGraphSetup(navController = navController)

            }
        }
    }
}