package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.os.Bundle
import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.ShiftTimes
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.text.SimpleDateFormat
import java.time.LocalDate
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
    var openingShift by remember { mutableStateOf(intArrayOf(0, 0, 0)) }
    var closingShift by remember { mutableStateOf(intArrayOf(0, 0, 0)) }
    if (openingShift.all { it == 0 } && closingShift.all { it == 0 }) {
        openingShift = loadShiftEmployeesFromDatabase(context, calendarDate, "open")
        closingShift = loadShiftEmployeesFromDatabase(context, calendarDate, "close")
    }
    var previousClosingIds by remember { mutableStateOf(mutableListOf<Int>(0, 0, 0)) }
    var previousOpeningIds by remember { mutableStateOf(mutableListOf<Int>(0, 0, 0)) }
    var duplicatesDialog by remember { mutableStateOf(false) }
    var saveConfirmed by remember { mutableStateOf(false) }
    var trainingDialog by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf(false) }
    var busyDayCheckState by remember { mutableStateOf(dbHelper.hasBusyDay(dbHelper.readableDatabase, calendarDate)) } ////////////////////////////////// CHECKBOX FOR BUSY DAY
    var busyShiftNotRemoved by remember { mutableStateOf(true) }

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
                        onClick = { //////////////////////////////////////////////////////////////// SAVE BUTTON
                            // Nothing to save if all slots are empty (not from shift removals)
                            if (openingShift.all { it == 0 } &&
                                closingShift.all { it == 0 } &&
                                previousClosingIds.all { it == 0 } &&
                                previousOpeningIds.all { it == 0 }
                            ) {
                                Toast.makeText(
                                    context,
                                    "No shift assignment(s) to save!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                val trainingSatisfied = assessTrainingStatus(
                                    dbHelper,
                                    openingShift,
                                    closingShift,
                                    previousOpeningIds,
                                    previousClosingIds
                                )
                                val duplicates =
                                    (openingShift[0] in closingShift && openingShift[0] != 0) || (openingShift[1] in closingShift && openingShift[1] != 0)
                                if (duplicates) {
                                    duplicatesDialog = true
                                }
                                if (!trainingSatisfied) {
                                    trainingDialog = true
                                }
                                if (trainingSatisfied && !duplicates) {
                                    // Save shift right away if there are no duplicates and training is satisfied
                                    saveAssignedShift(
                                        openingShift,
                                        closingShift,
                                        previousOpeningIds,
                                        previousClosingIds,
                                        calendarDate,
                                        dbHelper,
                                        busyDayCheckState
                                    )
                                    Toast.makeText(
                                        context,
                                        "Shift assignment(s) saved!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    if (busyDayCheckState) {
                                        println("Busy day, date: $calendarDate")
                                    }
                                    busyShiftNotRemoved = true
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
            //horizontalAlignment = Alignment.CenterHorizontally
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
                                        if (openingShift[2] != 0) {
                                            previousOpeningIds[2] = openingShift[2]
                                            openingShift[2] = 0
                                        }
                                        if (closingShift[2] != 0) {
                                            previousClosingIds[2] = closingShift[2]
                                            closingShift[2] = 0
                                        }
                                        busyShiftNotRemoved = false
                                    } else {
                                        // when the id in the busy day dropdown was not saved, and the busy day is removed
                                        // then can just reset the id without trying to remove the shift assignment
                                        openingShift[2] = 0
                                        closingShift[2] = 0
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
                OpenTitleCard()
            }
            item {
                DropdownForStaff1(dbHelper, calendarDate, context, staffList, dayName, previousOpeningIds, openingShift)
            }
            item {
                DropdownForStaff2(dbHelper, calendarDate, context, staffList, dayName, previousOpeningIds, openingShift)
            }
            if (busyDayCheckState) {
                item {
                    DropdownForBusyStaff1(dbHelper, calendarDate, context, staffList, dayName, previousOpeningIds, openingShift)
                }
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
            if (busyDayCheckState) {
                item {
                    DropdownForBusyStaff2(dbHelper, calendarDate, context, staffList, dayName, previousClosingIds, closingShift)
                }
            }
        }
    }

    if (duplicatesDialog) {
        if (trainingDialog) {
            AlertDialog(
                onDismissRequest = { trainingDialog = false },
                title = {
                    Text("Insufficient Training and Double Shift")
                },
                text = {
                    Text("Warning: The current shift assignments do not meet the minimum " +
                            "training requirements and a staff member is assigned to both shifts " +
                            "on this day. Would you still like to save?",
                        fontSize = 16.sp)
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        onClick = {
                            saveConfirmed = true
                            trainingDialog = false
                            duplicatesDialog = false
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
                            duplicatesDialog = false
                        }
                    ) {
                        Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { duplicatesDialog = false },
                title = {
                    Text("Double Shift")
                },
                text = {
                    Text(
                        "Warning: A staff member is assigned to both shifts on this day. Would you still like to save?",
                        fontSize = 16.sp
                    )
                },
                confirmButton = {
                    androidx.compose.material3.Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        onClick = {
                            saveConfirmed = true
                            duplicatesDialog = false
                        }
                    ) {
                        Text("SAVE", color = MaterialTheme.colorScheme.tertiary)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.Button(
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        onClick = {
                            duplicatesDialog = false
                        }
                    ) {
                        Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            )
        }
    } else if (trainingDialog) {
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
                        saveConfirmed = true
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


    if (saveConfirmed){
        saveAssignedShift(openingShift, closingShift, previousOpeningIds, previousClosingIds, calendarDate, dbHelper, busyDayCheckState)
        Toast.makeText(context, "Shift assignment(s) saved!", Toast.LENGTH_SHORT).show()
        busyShiftNotRemoved = true
        saveConfirmed = false
    }
    
    if (infoDialog) {
        InstructionDialog(onDismissRequest = { infoDialog = false }, onConfirmation = { infoDialog = false})
    }
}

private fun assessTrainingStatus(dbHelper: DatabaseHelper, openingShift: IntArray, closingShift: IntArray, previousOpeningShiftIDs: MutableList<Int>, previousClosingShiftIDs: MutableList<Int>): Boolean {
    val openingShiftTraining = mutableListOf<Training?>()
    val closingShiftTraining = mutableListOf<Training?>()
    var openingSatisfied: Boolean = false
    var closingSatisfied: Boolean = false

    // Nothing to save if all slots are empty (not from shift removals)
    if (openingShift.all { it == 0 } &&
        closingShift.all { it == 0 } &&
        previousOpeningShiftIDs.all { it == 0 } &&
        previousClosingShiftIDs.all { it == 0 }
        ) return false

    // OPENING SHIFT CHECKS
    // No staff have been selected in this section
    if (openingShift.all { it == 0 }) {
        openingSatisfied = true
    }
    // At least one staff has been selected
    else {
        // Get trainings for opening shift
        for (staffId in openingShift) {
            if (staffId != 0) { // Ensure id is not zero
                openingShiftTraining.add(getTrainingFromID(dbHelper, staffId))
            }
        }
        if (openingShiftTraining.contains(Training.OPENING) || openingShiftTraining.contains(Training.BOTH)) {
            openingSatisfied = true
        }
    }

    // CLOSING SHIFT CHECKS
    // No staff have been selected in this section
    if (closingShift.all { it == 0 }) {
        closingSatisfied = true
    }
    // At least one staff has been selected
    else {
        // Get trainings for closing shift
        for (staffId in closingShift) {
            if (staffId != 0) { // Ensure id is not zero
                closingShiftTraining.add(getTrainingFromID(dbHelper, staffId))
            }
        }
        if (closingShiftTraining.contains(Training.CLOSING) || closingShiftTraining.contains(Training.BOTH)) {
            closingSatisfied = true
        }
    }
    println(openingShiftTraining)
    println(closingShiftTraining)
    return openingSatisfied && closingSatisfied
}

private fun saveAssignedShift(
    openingShift: IntArray, closingShift: IntArray,
    previousOpeningIds: MutableList<Int>, previousClosingIds: MutableList<Int>,
    calendarDate: String, dbHelper: DatabaseHelper, busyDayCheckState: Boolean
) {
    val db = dbHelper.writableDatabase

    // remove opening shift(s) if applicable
    for (i in 0..2) {
        if (previousOpeningIds[i] != 0) {
            dbHelper.removeShift(db, previousOpeningIds[i], calendarDate, "open")
            // reset the variable now that the shift is removed
            previousOpeningIds[i] = 0
        }
    }

    // remove closing shift(s) if applicable
    for (i in 0..2) {
        if (previousClosingIds[i] != 0) {
            dbHelper.removeShift(db, previousClosingIds[i], calendarDate, "close")
            // reset the variable now that the shift is removed
            previousClosingIds[i] = 0
        }
    }

    // add opening shift assignment(s) if applicable
    for (i in 0..2) {
        if (openingShift[i] != 0) {
            dbHelper.insertShift(db, openingShift[i], calendarDate,"open")
        }
    }

    // add closing shift assignment(s) if applicable
    for (i in 0..2) {
        if (closingShift[i] != 0) {
            dbHelper.insertShift(db, closingShift[i], calendarDate,"close")
        }
    }

    // update busy day status for this calendar date
    if (busyDayCheckState) {
        dbHelper.insertBusyDay(db, calendarDate)
    } else {
        dbHelper.removeBusyDay(db, calendarDate)
        if (openingShift[2] != 0) {
            // remove extra assigned staff as they are no longer needed if its not a busy day anymore
            dbHelper.removeShift(db, openingShift[2], calendarDate, "open")
            // reset the variable now that the shift is removed
            openingShift[2] = 0
        }
        if (closingShift[2] != 0) {
            // remove extra assigned staff as they are no longer needed if its not a busy day anymore
            dbHelper.removeShift(db, closingShift[2], calendarDate, "close")
            // reset the variable now that the shift is removed
            closingShift[2] = 0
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
private fun DropdownForStaff1(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day:String, previousOpeningShiftIDs: MutableList<Int>, shiftMembers: IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter { (it.availability).contains(shift) && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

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
            Text(if(selected == null) "Select Staff Member" else "Staff 1: ${selected?.pName} (${selected?.training})")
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
                        if (shiftMembers[0] != 0) {
                            previousOpeningShiftIDs[0] = shiftMembers[0]
                            shiftNotChanged = false
                        }
                    }
                    shiftMembers[0] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[0] == 0) {
                            shiftMembers[0] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[0] != 0) {
                                    previousOpeningShiftIDs[0] = shiftMembers[0]
                                    shiftNotChanged = false
                                }
                            }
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
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift)  && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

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
            Text(if(selected == null) "Select Staff Member" else "Staff 2: ${selected?.pName} (${selected?.training})")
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
                        if (shiftMembers[1] != 0) {
                            previousOpeningShiftIDs[1] = shiftMembers[1]
                            shiftNotChanged = false
                        }
                    }
                    shiftMembers[1] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[1] == 0) {
                            shiftMembers[1] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[1] != 0) {
                                    previousOpeningShiftIDs[1] = shiftMembers[1]
                                    shiftNotChanged = false
                                }
                            }
                            shiftMembers[1] = staff.id
                        }
                    }
                )
            }

        }
    }
    dbHelper.close()
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForBusyStaff1(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day: String, previousOpeningShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift)  && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

    if(shiftMembers[2] > 0) {
        for (s:StaffMember in staffList) {
            if(s.id == shiftMembers[2]) {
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
            Text(if(selected == null) "Select Staff Member" else "Extra Staff: ${selected?.pName} (${selected?.training})")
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
                        if (shiftMembers[2] != 0) {
                            previousOpeningShiftIDs[2] = shiftMembers[2]
                            shiftNotChanged = false
                        }
                    }
                    shiftMembers[2] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[2] == 0) {
                            shiftMembers[2] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[2] != 0) {
                                    previousOpeningShiftIDs[2] = shiftMembers[2]
                                    shiftNotChanged = false
                                }
                            }
                            shiftMembers[2] = staff.id
                        }
                    }
                )
            }

        }
    }
    dbHelper.close()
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
    var filteredStaff: List<StaffMember> = staffList.filter { (it.availability).contains(shift) && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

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
            Text(if(selected == null) "Select Staff Member" else "Staff 3: ${selected?.pName} (${selected?.training})")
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
                        if (shiftMembers[0] != 0) {
                            previousClosingShiftIDs[0] = shiftMembers[0]
                            shiftNotChanged = false
                        }
                    }
                    shiftMembers[0] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[0] == 0) {
                            shiftMembers[0] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[0] != 0) {
                                    previousClosingShiftIDs[0] = shiftMembers[0] // so that only previously saved shift assignment is stored in previousClosingShiftIDs
                                    shiftNotChanged = false
                                }
                            }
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
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift) && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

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
            Text(if(selected == null) "Select Staff Member" else "Staff 4: ${selected?.pName} (${selected?.training})")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {DropdownMenuItem(
            text = { Text(text = "<Remove shift assignment>", fontSize = 20.sp) },
            onClick = {
                selected = null
                expanded = false
                if (shiftNotChanged) {
                    // only save previously saved shift id, not all changes to shift id
                    if (shiftMembers[1] != 0) {
                        previousClosingShiftIDs[1] = shiftMembers[1]
                        shiftNotChanged = false
                    }
                }
                shiftMembers[1] = 0
            }
        )

            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[1] == 0) {
                            shiftMembers[1] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[1] != 0) {
                                    previousClosingShiftIDs[1] = shiftMembers[1] // so that only previously saved shift assignment is stored in previousClosingShiftIDs
                                    shiftNotChanged = false
                                }
                            }
                            shiftMembers[1] = staff.id
                        }
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second busy staff member
private fun DropdownForBusyStaff2(dbHelper: DatabaseHelper, calendarDate: String, context: Context, staffList: List<StaffMember>, day: String, previousClosingShiftIDs: MutableList<Int>, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift)  && it.status == "active" && !shiftMembers.contains(it.id)
            && !dbHelper.hasAvailabilityException(dbHelper.readableDatabase, it.id.toString(), calendarDate) }

    // DropdownMenu
    var expanded by remember { mutableStateOf(false) } // whether the dropdown menu is currently expanded or not
    var selectedIndex by remember { mutableStateOf(0) } // keeps track of the index of the selected item in the staff list
    var selected by remember { mutableStateOf<StaffMember?>(null) }
    var shiftNotChanged by remember { mutableStateOf(true) } // for updating shifts so that multiple changes don't overwrite shift that needs to be saved

    if(shiftMembers[2] > 0) {
        for (s:StaffMember in staffList) {
            if(s.id == shiftMembers[2]) {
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
            Text(if(selected == null) "Select Staff Member" else "Extra Staff: ${selected?.pName} (${selected?.training})")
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
                        if (shiftMembers[2] != 0) {
                            previousClosingShiftIDs[2] = shiftMembers[2]
                            shiftNotChanged = false
                        }
                    }
                    shiftMembers[2] = 0
                }
            )
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.pName} (${staff.training})", fontSize = 20.sp) },
                    onClick = {
                        selected = staff
                        expanded = false
                        if (shiftMembers[2] == 0) {
                            shiftMembers[2] = staff.id
                        } else {
                            // update shift
                            if (shiftNotChanged) {
                                // only save previously saved shift id, not all changes to shift id
                                if (shiftMembers[2] != 0) {
                                    previousClosingShiftIDs[2] = shiftMembers[2]
                                    shiftNotChanged = false
                                }
                            }
                            shiftMembers[2] = staff.id
                        }
                    }
                )
            }

        }
    }
    dbHelper.close()
}

private fun loadShiftEmployeesFromDatabase(context: Context, date:String, shift:String): IntArray {
    val dbHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    var workingStaff = IntArray(3)
    workingStaff.fill(0)

    val cursorForShift: Cursor = db.rawQuery("SELECT STAFF_ID FROM SHIFTS WHERE DATE = '$date' AND TIME = '$shift'", null)
    val staffIdIndex = cursorForShift.getColumnIndex("STAFF_ID")

    // Use the cursor to add data to the array list
    var currentIndex = 0
    while (cursorForShift.moveToNext() && currentIndex < 3) {
        workingStaff[currentIndex] = cursorForShift.getInt(staffIdIndex)
        currentIndex++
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