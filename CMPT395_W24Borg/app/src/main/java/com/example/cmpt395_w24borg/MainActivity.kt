package com.example.cmpt395_w24borg


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CMPT395_W24BorgTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    var currentColor: Color by remember { mutableStateOf(Color.Black) } // gives the ability to change the variable
                    // starts the box as black and redraws the color

                    Column(horizontalAlignment = Alignment.CenterHorizontally) { // aligns the elements in the middle
                        // color UI
                        // button
                        // items declared like this ^ will appear on the emulator in that order
                        TopBanner()

                        /*Spacer(
                            modifier = Modifier
                                .height(30.dp)
                        ) // adds a space above the color box*/

                        Spacer(modifier = Modifier.height(32.dp))

                        /*   Button(onClick = { currentColor = generateRandomColor() }) {
                               Text(text = "Generate new color")*/
                    }
                }

            }
        }
    }
}

private fun generateRandomColor(): Color {
    return Color(
        red = Random.nextInt(0, 255),
        blue = Random.nextInt(0, 255),
        green = Random.nextInt(0, 255)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBanner() {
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
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )
        {
            EmployeeNameCard()
        }
    }
}


@Preview(showBackground = true)
@Composable
// displays an employee
fun EmployeeNameCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Text(
            text = "Collette Patalinghog",
            fontSize = 24.sp,
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            textAlign = TextAlign.Start
        )
    }
}