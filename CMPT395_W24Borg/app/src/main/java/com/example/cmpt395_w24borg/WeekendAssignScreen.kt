package com.example.cmpt395_w24borg

import android.R
import android.content.Context
import android.database.Cursor
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekendAssignScreen(
    calendarDate: String,
    dayName: String,
    navController: NavController)
{
    val context = LocalContext.current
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
                    FormatDateForDisplay(calendarDate)?.let {
                        Text(
                            text = it,
                            fontSize = 25.sp
                        )
                    }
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
                FullTitleCard()
            }
            item {
                DropdownForStaff1(context, dayName)
            }
            item {
                DropdownForStaff2(context, dayName)
            }
        }
    }
}

private fun FormatDateForDisplay(calendarDate: String): String? {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
    val outputFormat = SimpleDateFormat("EEEE MMM d, yyyy", Locale.CANADA)

    val date = inputFormat.parse(calendarDate)
    return date?.let { outputFormat.format(it) }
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
            text = "Please assign staff to shifts by selecting from the dropdown menus. The staff member's training is indicated in the brackets after their name.",
            fontSize = 18.sp
        )
    }
}

@Composable
// this card holds the instruction telling the user to assign staff
private fun FullTitleCard() {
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
            text = "Full Shift",
            fontSize = 18.sp
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(context: Context, dayName: String) {
    //val staff = arrayOf("Option 1", "Option 2", "Option 3") // replace with staff
    // Store column name based on day of the week
    val colName = when(dayName) {
        "SATURDAY" -> DatabaseHelper.COLUMN_SAT
        "SUNDAY" -> DatabaseHelper.COLUMN_SUN
        else -> null
    }

    // Get staff members available for that day
    var staff = ArrayList<String>()
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForStaff: Cursor = db.rawQuery(
        "SELECT * FROM ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} WHERE $colName ='yes'", null
    )

    if(cursorForStaff.moveToFirst())
    {
        do { // For each row of results
            val idColIndex = cursorForStaff.getColumnIndex(DatabaseHelper.COLUMN_ID)
            val foundStaffMember = dbHelper.getStaffMemberById(cursorForStaff.getInt(idColIndex))

            val displayText = "${foundStaffMember?.fName} \"${foundStaffMember?.pName}\" ${foundStaffMember?.lName} (${foundStaffMember?.training})"
            staff.add(displayText)
        } while (cursorForStaff.moveToNext()) // Moves cursor to next row
    }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.TopStart),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(16.dp)
        ) {
            Text("Staff 1: ${staff[selectedIndex]}")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                DropdownMenuItem(
                    text = { Text(text = staff[index]) },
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
private fun DropdownForStaff2(context: Context, dayName: String) {
    val staff = arrayOf("Option 1", "Option 2", "Option 3") // replace with staff
    // TODO: for mikayla - get employee list dynamically based on first choice

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list

    Box( // container
        modifier = Modifier
            .fillMaxSize()
            .wrapContentSize(Alignment.TopStart),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(16.dp)
        ) {
            Text("Staff 2: ${staff[selectedIndex]}")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            for (index in staff.indices) {
                DropdownMenuItem(
                    text = { Text(text = staff[index]) },
                    onClick = {
                        selectedIndex = index
                        expanded = false
                    }
                )
            }
        }
    }
}
