package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.ShiftTimes
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekendAssignScreen(
    calendarDate: String,
    dayName: String,
    navController: NavController,
    staffList: List<StaffMember>
)
{
    val context = LocalContext.current
    val dbHelper = DatabaseHelper(context)

    // Get shiftTimes based on day
    val shiftDay: ShiftTimes = when(dayName) {
        "SATURDAY" -> ShiftTimes.SAT
        else -> ShiftTimes.SUN
    }

    // State variables representing staff
    var selectedStaff1 by remember { mutableStateOf<StaffMember?>(null) }
    var selectedStaff2 by remember { mutableStateOf<StaffMember?>(null) }
    // Staff IDs assigned to the day
    var shiftIDs by remember { mutableStateOf(mutableListOf<Int>(0, 0)) }
    var previousShiftIDs by remember { mutableStateOf(mutableListOf<Int>(0, 0)) }

    // Function to get staff member IDs working on this day
    shiftIDs = isStaffWorking(context, calendarDate, staffList)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.navigateUp()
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
                            saveAssignedShift(previousShiftIDs, shiftIDs, calendarDate, dbHelper)
                            navController.navigateUp()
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
                FullTitleCard()
            }
            item {
                DropdownForStaff1(dbHelper, calendarDate, context, shiftDay, staffList, previousShiftIDs, shiftIDs) {
                    selectedStaff1 = it
                }
            }
            item {
                DropdownForStaff2(dbHelper, calendarDate, context, shiftDay, staffList, previousShiftIDs, shiftIDs, selectedStaff1) {
                    selectedStaff2 = it
                }
            }
        }
    }
}

private fun saveAssignedShift(
    previousShiftIDs: MutableList<Int>, shiftIDs: MutableList<Int>,
    calendarDate: String, dbHelper: DatabaseHelper
) {
    val db = dbHelper.writableDatabase
    // remove shifts if id is 0 and there is a previous shift id
    if (previousShiftIDs[0] != 0) {
        dbHelper.removeShift(db, previousShiftIDs[0], calendarDate, "full")
        // reset the variable now that the shift is removed
        previousShiftIDs[0] = 0
    }
     if (previousShiftIDs[1] != 0) {
         dbHelper.removeShift(db, previousShiftIDs[1], calendarDate, "full")
         // reset the variable now that the shift is removed
         previousShiftIDs[1] = 0
     }
    // add shifts if id is not 0, dbHelper will ensure shift exists first
    if (shiftIDs[0] != 0) {
        dbHelper.insertShift(db, shiftIDs[0], calendarDate,"full")
    }
    if (shiftIDs[1] != 0) {
        dbHelper.insertShift(db, shiftIDs[1], calendarDate,"full")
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
            .padding(bottom = 2.dp)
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
// this card holds the instruction telling the user to assign staff
private fun FullTitleCard() {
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
            text = "Full Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(dbHelper: DatabaseHelper, calendarDate: String, context: Context, shift: ShiftTimes, staffList: List<StaffMember>, previousShiftIDs: MutableList<Int>, shiftIDs: MutableList<Int>, onSelectionChange: (StaffMember?) -> Unit) {
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }

    // Filter based on availability
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // Check if current scheduled employees is zero and staff members have already been scheduled
    if (shiftIDs[0] > 0) {
        for (s:StaffMember in staffList) {
            if(s.id == shiftIDs[0]) {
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
            Text(if (selected == null) "Select Staff Member" else "Staff 1: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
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
                    previousShiftIDs[0] = shiftIDs[0]
                    shiftIDs[0] = 0
                    onSelectionChange(null)
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftIDs[0] == 0) {
                            shiftIDs[0] = staff.id
                        } else {
                            // update shift
                            previousShiftIDs[0] = shiftIDs[0]
                            shiftIDs[0] = staff.id
                        }
                        onSelectionChange(staff) // This saves the selection in the state (see brackets code in function call)
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff2(dbHelper: DatabaseHelper, calendarDate: String, context: Context, shift: ShiftTimes, staffList: List<StaffMember>, previousShiftIDs: MutableList<Int>, shiftIDs: MutableList<Int>, selectedStaff1: StaffMember?, onSelectionChange: (StaffMember?) -> Unit) {
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }

    // Filter based on availability
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // Check if staff members have already been scheduled
    if (shiftIDs[1] > 0) {
        for (s:StaffMember in staffList) {
            if(s.id == shiftIDs[1]) {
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
            Text(if (selected == null) "Select Staff Member" else "Staff 2: ${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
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
                    previousShiftIDs[1] = shiftIDs[1]
                    shiftIDs[1] = 0
                    onSelectionChange(null) // not sure this line is needed?
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftIDs[1] == 0) {
                            shiftIDs[1] = staff.id
                        } else {
                            // update shift
                            previousShiftIDs[1] = shiftIDs[1]
                            shiftIDs[1] = staff.id
                        }
                        onSelectionChange(staff) // This saves the selection in the state (see brackets code in function call)
                    }
                )
            }
        }
    }
}

// This function checks if shifts are scheduled for this date already and adds the staff members already working
fun isStaffWorking (context: Context, calendarDate: String, staffList: List<StaffMember>): MutableList<Int> {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForShifts: Cursor = db.rawQuery("SELECT STAFF_ID FROM SHIFTS WHERE DATE = '$calendarDate'", null)
    val workingStaff = mutableListOf<Int>(0, 0)
    val idColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID)

    // Use the cursor to add data to the array list
    if(cursorForShifts.moveToFirst()) {
        workingStaff[0] = cursorForShifts.getInt(idColIndex)
        if(cursorForShifts.moveToNext()) {
            workingStaff[1] = cursorForShifts.getInt(idColIndex)
        }
    }
    cursorForShifts.close()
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