package com.example.cmpt395_w24borg

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    staffId: Int,
    navController: NavController)
{
    val context = LocalContext.current
    val staffName = GetStaffName(staffId, context)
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
                        text = "Edit $staffName",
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
                .padding(3.dp),
            contentPadding = PaddingValues(vertical = 1.dp)
        ) {
            item {
                AvailabilityTitleCard()
            }
            item {
                AvailabilityCard()
            }
            item {
                TrainingTitleCard()
            }
            item {
                TrainingStatus()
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
            .padding(bottom = 1.dp)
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
private fun TrainingTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
/*            .padding(bottom = 5.dp)*/
            .fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(1.dp, Color.LightGray)
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Training Status",
            fontSize = 18.sp
        )
    }
}

@Composable
// this card holds the checkboxes for an Employee's availability
private fun AvailabilityCard() {
    // creation of checkboxes
    val openCheckboxes = listOf("MondayOpen", "TuesdayOpen",
        "WednesdayOpen", "ThursdayOpen", "FridayOpen")
    val closeCheckboxes = listOf("MondayClose", "TuesdayClose",
        "WednesdayClose", "ThursdayClose", "FridayClose")
    val fullDayCheckboxes = listOf("Sunday", "Saturday")

    // allows for interaction with checkboxes
    val openCheckState = remember { MutableList(openCheckboxes.size) { mutableStateOf(false) } }
    val closeCheckState = remember { MutableList(closeCheckboxes.size) { mutableStateOf(false) } }
    val fullCheckState = remember { MutableList(fullDayCheckboxes.size) { mutableStateOf(false) } }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(0.1.dp, Color.Gray)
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
            Spacer(modifier = Modifier.width(63.dp)); Text("S")
            Spacer(modifier = Modifier.width(37.dp)); Text("M")
            Spacer(modifier = Modifier.width(35.dp)); Text("T")
            Spacer(modifier = Modifier.width(35.dp)); Text("W")
            Spacer(modifier = Modifier.width(32.dp)); Text("Th")
            Spacer(modifier = Modifier.width(32.dp)); Text("F")
            Spacer(modifier = Modifier.width(31.dp)); Text("S")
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
                Text("Open"); Spacer(modifier = Modifier.width(51.dp))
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
                Text("Close"); Spacer(modifier = Modifier.width(49.dp))
                for (i in closeCheckboxes.indices) {
                    Checkbox(
                        checked = closeCheckState[i].value,
                        onCheckedChange = { isChecked -> closeCheckState[i].value = isChecked },
                        enabled = true
                    )
                }
            }
            Row (
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // this row is for the checkboxes for "Full" availability
                Text("Full"); Spacer(modifier = Modifier.width(15.dp))
                for (i in fullDayCheckboxes.indices) {
                    Checkbox(
                        checked = fullCheckState[i].value,
                        onCheckedChange = { isChecked -> fullCheckState[i].value = isChecked },
                        enabled = true
                    )
                    Spacer(modifier = Modifier.width(235.dp))
                }
            }
        }
    }

    // this gets the Boolean values of whether a checkbox is checked or not
    // availability for Open
    val mondayOpen = openCheckboxes.indexOf("MondayOpen"); val mondayOpenAvail = openCheckState[mondayOpen].value
    val tuesdayOpen = openCheckboxes.indexOf("TuesdayOpen"); val tuesdayOpenAvail = openCheckState[tuesdayOpen].value
    val wedOpen = openCheckboxes.indexOf("WednesdayOpen"); val wedOpenAvail = openCheckState[wedOpen].value
    val thursOpen = openCheckboxes.indexOf("ThursdayOpen"); val thursOpenAvail = openCheckState[thursOpen].value
    val fridayOpen = openCheckboxes.indexOf("FridayOpen"); val fridayOpenAvail = openCheckState[fridayOpen].value

    // availability for Close
    val mondayClose = closeCheckboxes.indexOf("MondayClose"); val mondayCloseAvail = closeCheckState[mondayClose].value
    val tuesdayClose = closeCheckboxes.indexOf("TuesdayClose"); val tuesdayCloseAvail = closeCheckState[tuesdayClose].value
    val wedClose = closeCheckboxes.indexOf("WednesdayClose"); val wedCloseAvail = closeCheckState[wedClose].value
    val thursClose = closeCheckboxes.indexOf("ThursdayClose"); val thursCloseAvail = closeCheckState[thursClose].value
    val fridayClose = closeCheckboxes.indexOf("FridayClose"); val fridayCloseAvail = closeCheckState[fridayClose].value

    // availability for Full
    val fullSaturday = fullDayCheckboxes.indexOf("Saturday"); val fullSaturdayAvail = fullCheckState[fullSaturday].value
    val fullSunday = fullDayCheckboxes.indexOf("Sunday"); val fullSundayAvail = fullCheckState[fullSunday].value
}

// this will retrieve the name of the staff member using their ID
private fun GetStaffName(
    staffId: Int,
    context: Context
): String? {
    lateinit var staffList: List<StaffMember>
    staffList = ArrayList<StaffMember>()
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    staffList = dbHelper.readStaffTable()!!

    val staffMember = staffList.find { staffMember ->
        staffMember.id == staffId }
    val staffName = staffMember?.fName

    return staffName
}

@Composable
private fun TrainingStatus() {
    val openCheckState = remember { mutableStateOf(false) }
    val closeCheckState = remember { mutableStateOf(false) }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        modifier = Modifier
            .padding(2.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
        border = BorderStroke(0.1.dp, Color.Gray)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = openCheckState.value,
                onCheckedChange = { isChecked -> openCheckState.value = isChecked }
            )
            Text("Able to Open")
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = closeCheckState.value,
                onCheckedChange = { isChecked -> closeCheckState.value = isChecked }
            )
            Text("Able to Close")
        }
    }
}

