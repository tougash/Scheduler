package com.example.cmpt395_w24borg


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random
import com.example.cmpt395_w24borg.ui.theme.CMPT395_W24BorgTheme

class MainActivity : ComponentActivity() {
    val dBHelper = DatabaseHelper(this@MainActivity)
    override fun onCreate(savedInstanceState: Bundle?) {
        // add existing employees like this:
        // dBHelper.insertStaff("Sam Brown", "7805554545", "sam@email.com", "yes", "yes")

        super.onCreate(savedInstanceState)
        setContent {
            CMPT395_W24BorgTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    Column(horizontalAlignment = Alignment.CenterHorizontally) { // aligns the elements in the middle
                        // color UI
                        // button
                        // items declared like this ^ will appear on the emulator in that order
                        TopBanner()


                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }

            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBanner() {
    // hardcoded list of employee "names" to test out UI
    val staffList = mutableListOf("Employee 1", "Employee 2", "Employee 3", "Employee 4",
        "Employee 5", "Employee 6", "Employee 7", "Employee 8", "Employee 9")

    // the scaffolding aligns the top banner with the rest of the content that'll be on the screen
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text("Staff")
                }
            )
        },
    ) { innerPadding ->
        // main content goes here
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(5.dp)
        ) {
            // iterates through the names in staffList
            items (staffList.size) { index ->
                EmployeeCard(employeeName = staffList[index])
            }
        }
    }
}

//@Preview(showBackground = true)
@Composable
// displays an employee
private fun EmployeeCard(employeeName: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        shape = RectangleShape,
        border = BorderStroke(1.dp, Color.Gray)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        )

        {
            Text(
                text = employeeName,
                fontSize = 25.sp,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(16.dp),
                textAlign = TextAlign.Start
            )
            Button(
                onClick = { println("button") },
                modifier = Modifier
                    .padding(end = 16.dp)
            ) {
                Text(
                    text = "edit",
                    textAlign = TextAlign.End
                )
            }
        }
    }
}