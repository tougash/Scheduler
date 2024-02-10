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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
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
    var showAlertDialog by remember { mutableStateOf(false)}

    // Get shiftTimes based on day
    val shiftDay: ShiftTimes = when(dayName) {
        "SATURDAY" -> ShiftTimes.SAT
        else -> ShiftTimes.SUN
    }

    // State for staff members already scheduled to work
    var existingStaff by remember(calendarDate) { mutableStateOf<List<StaffMember>>(emptyList()) }
    // Function to get staff members working on this day
    LaunchedEffect(calendarDate) {
        existingStaff = isStaffWorking(context, calendarDate, staffList)
    }

    // State variables representing staff
    var selectedStaff1 by remember { mutableStateOf<StaffMember?>(null) }
    var selectedStaff2 by remember { mutableStateOf<StaffMember?>(null) }
    // Staff IDs assigned to the day will be stored here to ensure duplicate employees are not shown
    var shiftIDs by remember { mutableStateOf(mutableListOf<Int>(0, 0)) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (shiftIDs[0] == 0 || shiftIDs[1] == 0) showAlertDialog = true else navController.navigateUp()
                        }
                    ) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.tertiary,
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
                DropdownForStaff1(context, shiftDay, staffList, existingStaff, shiftIDs) {
                    selectedStaff1 = it
                }
            }
            item {
                DropdownForStaff2(context, shiftDay, staffList, existingStaff, shiftIDs, selectedStaff1) {
                    selectedStaff2 = it
                }
            }
            item {
                Button(
                    onClick = {
                        if (shiftIDs[0] == 0 && shiftIDs[1] == 0) {
                            Toast.makeText(context, "Please select at least one staff", Toast.LENGTH_SHORT).show()
                        } else {
                            saveAssignedShift(shiftIDs[0], shiftIDs[1], calendarDate, dbHelper)
                            Toast.makeText(context, "Shift assignment(s) saved!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .wrapContentSize()
                        .padding(16.dp),
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = "Save",
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }

    // Dialog box shows when showAlertDialog is true (which is when there is an empty shift)
    if (showAlertDialog){
        AlertDialogForShifts(
            onDismissRequest = { showAlertDialog = false },
            onConfirmation = {
                showAlertDialog = false
                navController.navigateUp()
                             },
            dialogTitle = "Assignment Incomplete",
            dialogText = "Shift(s) missing an assigned staff member.\nAre you sure you want to exit?",
            icon = Icons.Filled.Warning,
        )
    }
    // To access employees, go to screen, select both dropdowns and check logcat for output:
//    println(selectedStaff1?.fName + " " + selectedStaff1?.id)
//    println(selectedStaff2?.fName + " " + selectedStaff2?.id)
}

private fun saveAssignedShift(
    shiftID0: Int,
    shiftID1: Int,
    calendarDate: String,
    dbHelper: DatabaseHelper
) {
    println(shiftID0) // this is correct!
    println(shiftID1) // this is correct!
    println(calendarDate) // this is correct!

    // Not finished testing:
//    val db = dbHelper.writableDatabase
//    if (shiftID0 == 0) {
//        dbHelper.insertShift(db, shiftID1, calendarDate,"full")
//    } else if (shiftID1 == 0) {
//        dbHelper.insertShift(db, shiftID0, calendarDate,"full")
//    } else {
//        dbHelper.insertShift(db, shiftID0, calendarDate,"full")
//        dbHelper.insertShift(db, shiftID1, calendarDate,"full")
//    }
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
            .border(width = 2.dp, color = MaterialTheme.colorScheme.primary)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Please assign staff to shifts by selecting from the dropdown menus. The staff member's training is indicated in the brackets after their name.",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.tertiary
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
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Full Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(context: Context, shift: ShiftTimes, staffList: List<StaffMember>, existingStaff: List<StaffMember>, shiftIDs: MutableList<Int>, onSelectionChange: (StaffMember) -> Unit) {
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }

    // Filter based on availability and training statuses
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && it.training != Training.NONE && (it.availability).contains(shift) }

    // Check if current scheduled employees is zero and staff members have already been scheduled
    if (shiftIDs[1] == 0 && existingStaff.isNotEmpty()) {
        selected = existingStaff[0]
        shiftIDs[0] = existingStaff[0].id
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
            Text(if (selected == null) "Select Staff 1" else "${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftIDs[0] = staff.id
                        onSelectionChange(staff) // This saves the selection in the state (see brackets code in function call)
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff2(context: Context, shift: ShiftTimes, staffList: List<StaffMember>, existingStaff: List<StaffMember>, shiftIDs: MutableList<Int>, selectedStaff1: StaffMember?, onSelectionChange: (StaffMember) -> Unit) {
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }

    // Check if staff members have already been scheduled
    if (shiftIDs[1] == 0 && existingStaff.isNotEmpty() && existingStaff.size > 1) {
        selected = existingStaff[1]
        shiftIDs[1] = existingStaff[1].id
    }

    // Filter based on availability and training statuses
    val filteredStaff = when(selectedStaff1?.training) {
        Training.OPENING -> staffList.filter {
            it.id !in shiftIDs && it.training == Training.CLOSING && (it.availability).contains(shift)
        }
        Training.CLOSING -> staffList.filter {
            it.id !in shiftIDs && (it.training == Training.OPENING) && (it.availability).contains(shift)
        }
        else -> staffList.filter {
            it.id !in shiftIDs && (it.availability).contains(shift)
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
            Text(if (selected == null) "Select Staff 2" else "${selected?.fName} \"${selected?.pName}\" ${selected?.lName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftIDs[1] = staff.id
                        onSelectionChange(staff) // This saves the selection in the state (see brackets code in function call)
                    }
                )
            }
        }
    }
}

// This function checks if shifts are scheduled for this date already and adds the staff members already working
fun isStaffWorking (context: Context, calendarDate: String, staffList: List<StaffMember>): ArrayList<StaffMember> {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForShifts: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_SHIFTS}", null)
    val existingStaff: ArrayList<StaffMember> = ArrayList()

    // Get column index values
    val idColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID)
    val dateColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_DATE)

    // Use the cursor to add data to the array list
    if (cursorForShifts.moveToFirst()) {
        do {
            val staffId = cursorForShifts.getInt(idColIndex)
            val dateValue = cursorForShifts.getString(dateColIndex)
            val formattedDate = LocalDate.parse(dateValue, DateTimeFormatter.ofPattern("yyyy-MM-dd"))

            // If a shift exists for this day, add the staff member who is working
            if (formattedDate.toString() == calendarDate) {
                val staffMemberToAdd: StaffMember? = staffList.find { it.id == staffId }
                if (staffMemberToAdd != null) {
                    existingStaff.add(staffMemberToAdd)
                }
            }
        } while (cursorForShifts.moveToNext()) // Moves cursor to next row
    }
    cursorForShifts.close()
    db.close()
    return existingStaff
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