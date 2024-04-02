package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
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
    var shiftIDs by remember { mutableStateOf(mutableListOf<Int>(0, 0, 0)) }
    var previousShiftIDs by remember { mutableStateOf(mutableListOf<Int>(0, 0, 0)) }
    var trainingDialog by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf(false) }
    var busyDayCheckState by remember { mutableStateOf(dbHelper.hasBusyDay(dbHelper.readableDatabase, calendarDate)) } ////////////////////////////////// CHECKBOX FOR BUSY DAY
    var busyShiftNotRemoved by remember { mutableStateOf(true) }
    // Function to get staff member IDs working on this day
    if (shiftIDs.all { it == 0 }) {
        shiftIDs = isStaffWorking(context, calendarDate, staffList)
    }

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
                            // Nothing to save if all slots are empty and user tries to click save then just show toast msg
                            if (shiftIDs.all { it == 0 } && previousShiftIDs.all { it == 0 }) {
                                Toast.makeText(context, "No shift assignment(s) to save!", Toast.LENGTH_SHORT).show()
                            } else {
                                val trainingSatisfied =
                                    assessTrainingStatus(dbHelper, shiftIDs, previousShiftIDs)
                                if (trainingSatisfied) {
                                    saveAssignedShift(
                                        previousShiftIDs,
                                        shiftIDs,
                                        calendarDate,
                                        dbHelper,
                                        busyDayCheckState
                                    )
                                    Toast.makeText(
                                        context,
                                        "Shift assignment(s) saved!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    busyShiftNotRemoved = true
                                } else {
                                    trainingDialog = true
                                }
                            }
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
            item {////////////////////////////////////////////////////////////////// CHECKBOX FOR BUSY DAY
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = busyDayCheckState,
                            onCheckedChange = { isChecked ->
                                busyDayCheckState = isChecked
                                if (!isChecked) {
                                    if (busyShiftNotRemoved) {
                                        // move the id of the staff assigned to the busy day to the previous shift ids so that they get removed
                                        if (shiftIDs[2] != 0) {
                                            previousShiftIDs[2] = shiftIDs[2]
                                            busyShiftNotRemoved = false
                                            shiftIDs[2] = 0
                                        }
                                    } else {
                                        // when the id in the busy day dropdown was not saved, and the busy day is removed
                                        // then can just reset the id without trying to remove the shift assignment
                                        shiftIDs[2] = 0
                                    }
                                }
                            }
                        )
                        Text("Busy Day")
                    }
                    IconButton(onClick = { infoDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Info",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .size(35.dp)
                                .padding(end = 5.dp)
                        )
                    }
                }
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
            if (busyDayCheckState) {
                item {
                    DropdownForBusyStaff(dbHelper, calendarDate, context, shiftDay, staffList, previousShiftIDs, shiftIDs, selectedStaff1) {
                        selectedStaff2 = it
                    }
                }
            }
        }
    }

    if(trainingDialog) {
        AlertDialog(
            onDismissRequest = { trainingDialog = false },
            title = {
                Text("Insufficient Training")
            },
            text = {
                Text("Warning: The current shift assignments do not meet the minimum " +
                        "training requirements. Would you still like to save?",
                    fontSize = 16.sp)
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    ),
                    onClick = {
                        saveAssignedShift(previousShiftIDs, shiftIDs, calendarDate, dbHelper, busyDayCheckState)
                        Toast.makeText(context, "Shift assignment(s) saved!", Toast.LENGTH_SHORT).show()
                        busyShiftNotRemoved = true
                        trainingDialog = false
                    }
                ) {
                    Text("SAVE", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                androidx.compose.material3.Button(
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        trainingDialog = false
                    }
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        )
    }
    if (infoDialog) {
        InstructionDialog(onDismissRequest = { infoDialog = false }, onConfirmation = { infoDialog = false})
    }
}

private fun assessTrainingStatus(dbHelper: DatabaseHelper, shiftIDs: MutableList<Int>, previousShiftIDs: MutableList<Int>): Boolean {
    val fullShiftTraining = mutableListOf<Training?>()
    var trainingSatisfied: Boolean = false

    // No staff have been selected and the change is from a removal
    if (shiftIDs.all { it == 0 } && !previousShiftIDs.contains(0)) return true

    // training is satisfied if there is one staff trained for both
    for (staffId in shiftIDs) {
        if (staffId != 0) { // Ensure id is not zero
            fullShiftTraining.add(getTrainingFromID(dbHelper, staffId))
        }
    }
    if (fullShiftTraining.contains(Training.BOTH)) {
        trainingSatisfied = true
    }

    // training is also satisfied if there is one staff trained for opening as well as one staff trained for closing
    if (!trainingSatisfied) {
        var openSufficient: Boolean = false
        var closeSufficient: Boolean = false
        for (staffId in shiftIDs) {
            val training = getTrainingFromID(dbHelper, staffId)
            if (training == Training.OPENING) {
                openSufficient = true
                break
            }
        }
        for (staffId in shiftIDs) {
            val training = getTrainingFromID(dbHelper, staffId)
            if (training == Training.CLOSING) {
                closeSufficient = true
                break
            }
        }

        if (openSufficient && closeSufficient) {
            trainingSatisfied = true
        }
    }

    return trainingSatisfied
}

private fun saveAssignedShift(
    previousShiftIDs: MutableList<Int>, shiftIDs: MutableList<Int>,
    calendarDate: String, dbHelper: DatabaseHelper, busyDayCheckState: Boolean
) {
    val db = dbHelper.writableDatabase

    // remove shifts if there is a previous shift id
    for (i in 0..2) {
        if (previousShiftIDs[i] != 0) {
            dbHelper.removeShift(db, previousShiftIDs[i], calendarDate, "full")
            // reset the variable now that the shift is removed
            previousShiftIDs[i] = 0
        }
    }

    // add shifts if id is not 0, dbHelper will ensure shift exists first
    for (i in 0..2) {
        if (shiftIDs[i] != 0) {
            dbHelper.insertShift(db, shiftIDs[i], calendarDate,"full")
        }
    }

    // update busy day status for this calendar date
    if (busyDayCheckState) {
        dbHelper.insertBusyDay(db, calendarDate)
    } else {
        dbHelper.removeBusyDay(db, calendarDate)
        if (shiftIDs[2] != 0) {
            // remove third assigned staff as they are no longer needed if its not a busy day anymore
            dbHelper.removeShift(db, shiftIDs[2], calendarDate, "full")
            // reset the variable now that the shift is removed
            shiftIDs[2] = 0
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
private fun InstructionDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit) {

    AlertDialog(
        icon = {
            Icon(Icons.Outlined.Info, contentDescription = "Example Icon") },
        text = {
            Text("Please assign staff to shifts by selecting from the dropdown menus." +
                    "\n\nThe staff member's training is indicated in the brackets after their name.",
                fontSize = 18.sp)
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
                Text("OK", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    )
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
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

    // Filter based on availability
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) && !shiftIDs.contains(it.id) }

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
            Text(if (selected == null) "Select Staff Member" else "Staff 1: ${selected?.pName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "<Remove shift assignment>", fontSize = 20.sp) },
                onClick = {
                    selected = null
                    expanded = false
                    previousShiftIDs[0] = shiftIDs[0]
                    if (shiftNotChanged) {
                        // only save previously saved shift id, not all changes to shift id
                        if (shiftIDs[0] != 0) {
                            previousShiftIDs[0] = shiftIDs[0]
                            shiftNotChanged = false
                        }
                    }
                    shiftIDs[0] = 0
                    onSelectionChange(null)
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftIDs[0] == 0) {
                            shiftIDs[0] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftIDs[0] != 0) {
                                    previousShiftIDs[0] = shiftIDs[0]
                                    shiftNotChanged = false
                                }
                            }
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
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

    // Filter based on availability
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) && !shiftIDs.contains(it.id) }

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
            Text(if (selected == null) "Select Staff Member" else "Staff 2: ${selected?.pName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "<Remove shift assignment>", fontSize = 20.sp) },
                onClick = {
                    selected = null
                    expanded = false
                    if (shiftNotChanged) {
                        // only save previously saved shift id, not all changes to shift id
                        if (shiftIDs[1] != 0) {
                            previousShiftIDs[1] = shiftIDs[1]
                            shiftNotChanged = false
                        }
                    }
                    shiftIDs[1] = 0
                    onSelectionChange(null) // not sure this line is needed?
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftIDs[1] == 0) {
                            shiftIDs[1] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftIDs[1] != 0) {
                                    previousShiftIDs[1] = shiftIDs[1]
                                    shiftNotChanged = false
                                }
                            }
                            shiftIDs[1] = staff.id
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
private fun DropdownForBusyStaff(dbHelper: DatabaseHelper, calendarDate: String, context: Context, shift: ShiftTimes, staffList: List<StaffMember>, previousShiftIDs: MutableList<Int>, shiftIDs: MutableList<Int>, selectedStaff1: StaffMember?, onSelectionChange: (StaffMember?) -> Unit) {
    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

    // Filter based on availability
    val filteredStaff: List<StaffMember> = staffList.filter { it.id !in shiftIDs && (it.availability).contains(shift) && it.status == "active"
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) && !shiftIDs.contains(it.id) }

    // Check if staff members have already been scheduled
    if (shiftIDs[2] > 0) {
        for (s:StaffMember in staffList) {
            if(s.id == shiftIDs[2]) {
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
            Text(if (selected == null) "Select Staff Member" else "Extra Staff: ${selected?.pName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text(text = "<Remove shift assignment>", fontSize = 20.sp) },
                onClick = {
                    selected = null
                    expanded = false
                    if (shiftNotChanged) {
                        // only save previously saved shift id, not all changes to shift id
                        if (shiftIDs[2] != 0) {
                            previousShiftIDs[2] = shiftIDs[2]
                            shiftNotChanged = false
                        }
                    }
                    shiftIDs[2] = 0
                    onSelectionChange(null) // not sure this line is needed?
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftIDs[2] == 0) {
                            shiftIDs[2] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftIDs[2] != 0) {
                                    previousShiftIDs[2] = shiftIDs[2]
                                    shiftNotChanged = false
                                }
                            }
                            shiftIDs[2] = staff.id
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
    val dbHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForShifts: Cursor = db.rawQuery("SELECT STAFF_ID FROM SHIFTS WHERE DATE = '$calendarDate'", null)
    val workingStaff = mutableListOf<Int>(0, 0, 0)
    val idColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID)

    // Use the cursor to add data to the array list
    var currentIndex = 0
    while (cursorForShifts.moveToNext() && currentIndex < 3) {
        workingStaff[currentIndex] = cursorForShifts.getInt(idColIndex)
        currentIndex++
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

private fun getTrainingFromID (dbHelper: DatabaseHelper, staffId: Int): Training {
    val db = dbHelper.readableDatabase
    val cursorForTraining: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_STAFF} WHERE ${DatabaseHelper.COLUMN_ID}='$staffId'", null)
    var trainedFor: Training = Training.NONE

    if (cursorForTraining.moveToFirst()) {

        val trainingColIndex = cursorForTraining.getColumnIndex(DatabaseHelper.COLUMN_TRAINING)
        val trainingString = cursorForTraining.getString(trainingColIndex).lowercase()

        trainedFor = when (trainingString) {
            "opening" -> Training.OPENING
            "closing" -> Training.CLOSING
            "both" -> Training.BOTH
            else -> Training.NONE
        }
    }

    cursorForTraining.close()
    return trainedFor
}

