package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.ShiftTimes
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekdayAssignScreen(
    calendarDate: String,
    dayName: String,
    navController: NavController,
    staffList: List<StaffMember>
)
{
    val context = LocalContext.current
    val dbHelper = DatabaseHelper(context)
    var openingShift = loadShiftEmployeesFromDatabase(context, calendarDate, "open")
    var closingShift = loadShiftEmployeesFromDatabase(context, calendarDate, "close")
    var previousClosingIds by remember { mutableStateOf(mutableListOf<Int>(0, 0)) }
    var previousOpeningIds by remember { mutableStateOf(mutableListOf<Int>(0, 0)) }
    var duplicates by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if(openingShift[0] in closingShift && openingShift[0] != 0){ duplicates = true}
                            else if(openingShift[1] in closingShift && closingShift[0] != 0){ duplicates = true}
                            else{navController.navigateUp()}
                        }
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                title = {
                    FormatDateForDisplay(calendarDate)?.let {
                        Text(
                            text = it,
                            fontSize = 25.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            saveAssignedShift(openingShift, closingShift, previousOpeningIds, previousClosingIds, calendarDate, dbHelper)
                            navController.navigateUp()
                            saved = true
                            Toast.makeText(context, "Shift assignment(s) saved!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .padding(end = 25.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = "Save",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(30.dp)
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
            contentPadding = PaddingValues(vertical = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                AssignInstructionCard()
            }
            item {
                OpenTitleCard()
            }
            item {
                DropdownForStaff1(dbHelper, calendarDate, context, staffList, dayName, previousOpeningIds, openingShift)
            }
            item {
                DropdownForStaff2(dbHelper, calendarDate, context, staffList, dayName, previousOpeningIds, openingShift)
            }
            item {
                CloseTitleCard()
            }
            item {
                DropdownForStaff3(dbHelper, calendarDate, context, staffList, dayName, previousClosingIds, closingShift)
            }
            item {
                DropdownForStaff4(dbHelper, calendarDate, context, staffList, dayName, previousClosingIds, closingShift)
            }
        }

        if (duplicates && saved) {
            print("Hello")
            AlertDialog(
                onDismissRequest = { duplicates = false },
                title = {
                    Text("Double Shit")
                },
                text = {
                    Text(
                        "An employee is assigned to both shifts on this day. Are you Sure you wish to proceed?",
                        fontSize = 16.sp
                    )
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        onClick = { navController.navigateUp() }
                    ) {
                        Text("EXIT", color = MaterialTheme.colorScheme.tertiary)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        onClick = { duplicates = false }
                    ) {
                        Text("STAY", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            )
        }


    }
}

private fun saveAssignedShift(
    openingShift: IntArray, closingShift: IntArray,
    previousOpeningIds: MutableList<Int>, previousClosingIds: MutableList<Int>,
    calendarDate: String, dbHelper: DatabaseHelper
) {
    val db = dbHelper.writableDatabase

    // remove shifts if applicable
    if (previousOpeningIds[0] != 0) {
        dbHelper.removeShift(db, previousOpeningIds[0], calendarDate, "open")
        // reset the variable now that the shift is removed
        previousOpeningIds[0] = 0
    }
    if (previousOpeningIds[1] != 0) {
        dbHelper.removeShift(db, previousOpeningIds[1], calendarDate, "open")
        // reset the variable now that the shift is removed
        previousOpeningIds[1] = 0
    }
    if (previousClosingIds[0] != 0) {
        dbHelper.removeShift(db, previousClosingIds[0], calendarDate, "close")
        // reset the variable now that the shift is removed
        previousClosingIds[0] = 0
    }
    if (previousClosingIds[1] != 0) {
        dbHelper.removeShift(db, previousClosingIds[1], calendarDate, "close")
        // reset the variable now that the shift is removed
        previousClosingIds[1] = 0
    }

    // add shifts if applicable
    if (openingShift[0] != 0) {
        dbHelper.insertShift(db, openingShift[0], calendarDate,"open")
    }
    if (openingShift[1] != 0) {
        dbHelper.insertShift(db, openingShift[1], calendarDate,"open")
    }
    if (closingShift[0] != 0) {
        dbHelper.insertShift(db, closingShift[0], calendarDate, "close")
    }
    if (closingShift[1] != 0) {
        dbHelper.insertShift(db, closingShift[1], calendarDate,"close")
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
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Please assign staff to shifts by selecting from the dropdown menus. The staff member's training is indicated in the brackets after their name.",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
// this card holds the title "Open"
private fun OpenTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Opening Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day:String, previousOpeningShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter { (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    if(shiftMembers[0] > 0)
    {
        for (s:StaffMember in staffList)
        {
            if(s.id == shiftMembers[0])
            {
                selected = s
                break;
            }
        }
    }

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
            Text(if(selected == null) "Select Staff Member" else "Staff 1: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "Remove shift assignment (You must save afterwards!)") },
                onClick = {
                    selected = null
                    expanded = false
                    previousOpeningShiftIDs[0] = shiftMembers[0]
                    shiftMembers[0] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[0] == 0) {
                            shiftMembers[0] = staff.id
                        } else {
                            // update shift
                            previousOpeningShiftIDs[0] = shiftMembers[0]
                            shiftMembers[0] = staff.id
                        }
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff2(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day: String, previousOpeningShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift)  && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    if(shiftMembers[1] > 0)
    {
        for (s:StaffMember in staffList)
        {
            if(s.id == shiftMembers[1])
            {
                selected = s
                break;
            }
        }
    }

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
            Text(if(selected == null) "Select Staff Member" else "Staff 2: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "Remove shift assignment (You must save afterwards!)") },
                onClick = {
                    selected = null
                    expanded = false
                    previousOpeningShiftIDs[1] = shiftMembers[1]
                    shiftMembers[1] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[1] == 0) {
                            shiftMembers[1] = staff.id
                        } else {
                            // update shift
                            previousOpeningShiftIDs[1] = shiftMembers[1]
                            shiftMembers[1] = staff.id
                        }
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
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Closing Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff3(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day:String, previousClosingShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_CLOSE
        "TUESDAY" -> ShiftTimes.T_CLOSE
        "WEDNESDAY" -> ShiftTimes.W_CLOSE
        "THURSDAY" -> ShiftTimes.TH_CLOSE
        "FRIDAY" -> ShiftTimes.F_CLOSE
        else -> ShiftTimes.M_CLOSE
    }
    var filteredStaff: List<StaffMember> = staffList.filter { (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }

    if(shiftMembers[0] > 0)
    {
        for (s:StaffMember in staffList)
        {
            if(s.id == shiftMembers[0])
            {
                selected = s
                break;
            }
        }
    }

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
            Text(if(selected == null) "Select Staff Member" else "Staff 3: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "Remove shift assignment (You must save afterwards!)") },
                onClick = {
                    selected = null
                    expanded = false
                    previousClosingShiftIDs[0] = shiftMembers[0]
                    shiftMembers[0] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[0] == 0) {
                            shiftMembers[0] = staff.id
                        } else {
                            // update shift
                            previousClosingShiftIDs[0] = shiftMembers[0]
                            shiftMembers[0] = staff.id
                        }
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff4(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day: String, previousClosingShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_CLOSE
        "TUESDAY" -> ShiftTimes.T_CLOSE
        "WEDNESDAY" -> ShiftTimes.W_CLOSE
        "THURSDAY" -> ShiftTimes.TH_CLOSE
        "FRIDAY" -> ShiftTimes.F_CLOSE
        else -> ShiftTimes.M_CLOSE
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    if(shiftMembers[1] > 0)
    {
        for (s:StaffMember in staffList)
        {
            if(s.id == shiftMembers[1])
            {
                selected = s
                break;
            }
        }
    }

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
            Text(if(selected == null) "Select Staff Member" else "Staff 4: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {DropdownMenuItem(
            text = { Text(text = "Remove shift assignment (You must save afterwards!)") },
            onClick = {
                selected = null
                expanded = false
                previousClosingShiftIDs[1] = shiftMembers[1]
                shiftMembers[1] = 0
            }
        )

            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[1] == 0) {
                            shiftMembers[1] = staff.id
                        } else {
                            // update shift
                            previousClosingShiftIDs[1] = shiftMembers[1]
                            shiftMembers[1] = staff.id
                        }
                    }
                )
            }
        }
    }
}

private fun loadShiftEmployeesFromDatabase(context: Context, date:String, shift:String): IntArray {
    val dbHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    var workingStaff = IntArray(2)
    workingStaff.fill(0)

    val cursorForShift: Cursor = db.rawQuery("SELECT STAFF_ID FROM SHIFTS WHERE DATE = '$date' AND TIME = '$shift'", null)
    val staffIdIndex = cursorForShift.getColumnIndex("STAFF_ID")

    if(cursorForShift.moveToFirst())
    {
        workingStaff[0] = cursorForShift.getInt(staffIdIndex)
        if(cursorForShift.moveToNext())
        {
            workingStaff[1] = cursorForShift.getInt(staffIdIndex)
        }
    }
    cursorForShift.close()
    db.close()
    return workingStaff
}

@Composable
private fun AlertDialogForShifts (
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector
) {
    AlertDialog(
        icon = {
            Icon(icon, contentDescription = "Example Icon", tint = MaterialTheme.colorScheme.tertiary)
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Yes", color = MaterialTheme.colorScheme.tertiary)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("No", color = MaterialTheme.colorScheme.tertiary)
            }
        }
    )

}