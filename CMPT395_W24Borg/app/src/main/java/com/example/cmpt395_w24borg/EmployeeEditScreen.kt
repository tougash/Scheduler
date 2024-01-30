package com.example.cmpt395_w24borg

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    employeeName: String,
    navController: NavController)
{
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { navController.navigateUp() }
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = "Edit $employeeName",
                        fontSize = 25.sp
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(5.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            // iterates through the names in staffList
            item {
                AvailabilityTitleCard()
            }
            item {
                AvailabilityCard()
            }
        }
    }
}

@Composable
// this card holds the title "General Availability"
private fun AvailabilityTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .padding(bottom = 5.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "General Availability",
            fontSize = 18.sp
        )
    }
}

@Composable
// this card holds the checkboxes for an Employee's availability
private fun AvailabilityCard() {
    // creation of checkboxes
    val openCheckboxes = listOf("Sunday Opening", "Monday Opening", "Tuesday Opening",
        "Wednesday Opening", "Thursday Opening", "Friday Opening", "Saturday Opening")
    val closeCheckboxes = listOf("Sunday Closing", "Monday Closing", "Tuesday Closing",
        "Wednesday Closing", "Thursday Closing", "Friday Closing", "Saturday Closing")

    // allows for interaction with checkboxes
    val openCheckState = remember { MutableList(openCheckboxes.size) { mutableStateOf(false) } }
    val closeCheckState = remember { MutableList(closeCheckboxes.size) { mutableStateOf(false) } }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(0.3.dp, Color.Gray)
    ) {
        Spacer(modifier = Modifier.height(5.dp))

        // this row is for displaying the days of the week
        Row(
            modifier = Modifier
                .padding(horizontal = 1.dp, vertical = 1.dp)
                .fillMaxWidth()
        ) {
            // used manual spacing in between the weekdays as there is weird behavior when using
            // horizontalArrangement = Arrangement.SpaceBetween
            Spacer(modifier = Modifier.width(63.dp))
            Text("S")
            Spacer(modifier = Modifier.width(37.dp))
            Text("M")
            Spacer(modifier = Modifier.width(35.dp))
            Text("T")
            Spacer(modifier = Modifier.width(35.dp))
            Text("W")
            Spacer(modifier = Modifier.width(32.dp))
            Text("Th")
            Spacer(modifier = Modifier.width(32.dp))
            Text("F")
            Spacer(modifier = Modifier.width(31.dp))
            Text("S")
            Spacer(modifier = Modifier.width(10.dp))
        }
        // the columns here are for "Open" and "Close"
        Column(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // this row is for the checkboxes for "Open" availability
                Text("Open ")
                for (i in openCheckboxes.indices) {
                    Checkbox(
                        checked = openCheckState[i].value,
                        onCheckedChange = { isChecked -> openCheckState[i].value = isChecked },
                        enabled = true
                    )
                }
            }

            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // this row is for the checkboxes for "Close" availability
                Text("Close")
                Spacer(
                    modifier = Modifier.width(2.dp)
                )
                for (i in closeCheckboxes.indices) {
                    Checkbox(
                        checked = closeCheckState[i].value,
                        onCheckedChange = { isChecked -> closeCheckState[i].value = isChecked },
                        enabled = true
                    )
                }
            }
        }
    }
}
