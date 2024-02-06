package com.example.cmpt395_w24borg

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekdayAssignScreen(
    calendarDate: String,
    dayName: String,
    navController: NavController)
{
    val context = LocalContext.current
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val staffList = dbHelper.readStaffTable()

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
                        text = "$calendarDate $dayName",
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
                AssignInstructionCard()
            }
            item {
                OpenTitleCard()
            }
            item {
                DropdownForStaff1(context, staffList)
            }
            item {
                DropdownForStaff2(context, staffList)
            }
            item {
                CloseTitleCard()
            }
            item {
                DropdownForStaff3(context, staffList)
            }
            item {
                DropdownForStaff4(context, staffList)
            }
        }
    }
}

@Composable
// this card holds the instruction telling the user to assign staff
private fun AssignInstructionCard() {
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
            text = "Please assign staff by selecting from the dropdown fields.",
            fontSize = 18.sp
        )
    }
}

@Composable
// this card holds the title "Open"
private fun OpenTitleCard() {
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
            text = "Open",
            fontSize = 18.sp
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(context: Context, staffList: List<StaffMember>?) {
    val staff = ArrayList<String>() // replace with staff
    staff.add("")
    for (s:StaffMember in staffList!!)
    {
        staff.add(s.fName + " \"" + s.pName + " \" " + s.lName)
    }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
    ) {
        Text("Select Staff 1: ${staff[selectedIndex]}")
        IconButton(
            onClick = { expanded = true } // when dropdown is clicked, expand list
        ) {
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                ClickableText(
                    text = AnnotatedString(staff[index]),
                    onClick = {
                        selectedIndex = index
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff2(context: Context, staffList: List<StaffMember>?) {
    val staff = ArrayList<String>() // replace with staff
    staff.add("")
    for (s:StaffMember in staffList!!)
    {
        staff.add(s.fName + " \"" + s.pName + " \" " + s.lName)
    }
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
    ) {
        Text("Select Staff 2: ${staff[selectedIndex]}")
        IconButton(
            onClick = { expanded = true } // when dropdown is clicked, expand list
        ) {
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                ClickableText(
                    text = AnnotatedString(staff[index]),
                    onClick = {
                        selectedIndex = index
                        expanded = false
                    }
                )
            }

        }
    }
}

@Composable
// this card holds the title "Close"
private fun CloseTitleCard() {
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
            text = "Close",
            fontSize = 18.sp
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff3(context: Context, staffList: List<StaffMember>?) {
    val staff = ArrayList<String>() // replace with staff
    staff.add("")
    for (s:StaffMember in staffList!!)
    {
        staff.add(s.fName + " \"" + s.pName + " \" " + s.lName)
    }
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
    ) {
        Text("Select Staff 3: ${staff[selectedIndex]}")
        IconButton(
            onClick = { expanded = true } // when dropdown is clicked, expand list
        ) {
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                ClickableText(
                    text = AnnotatedString(staff[index]),
                    onClick = {
                        selectedIndex = index
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff4(context: Context, staffList: List<StaffMember>?) {
    val staff = ArrayList<String>() // replace with staff
    staff.add("")
    for (s:StaffMember in staffList!!)
    {
        staff.add(s.fName + " \"" + s.pName + " \" " + s.lName)
    }
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
    ) {
        Text("Select Staff 4: ${staff[selectedIndex]}")
        IconButton(
            onClick = { expanded = true } // when dropdown is clicked, expand list
        ) {
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                ClickableText(
                    text = AnnotatedString(staff[index]),
                    onClick = {
                        selectedIndex = index
                        expanded = false
                    }
                )
            }
        }
    }
}
