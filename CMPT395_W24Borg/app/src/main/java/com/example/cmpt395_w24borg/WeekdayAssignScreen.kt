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
    var showAlertDialog by remember { mutableStateOf(false)}
    // Initialize the array elements to be 0

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (openingShift[0] == 0 || openingShift[1] == 0 || closingShift[0] == 0 || closingShift[1] == 0)
                                showAlertDialog = true
                            else
                                navController.navigateUp() }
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
                OpenTitleCard()
            }
            item {
                DropdownForStaff1(context, staffList, dayName, openingShift)
            }
            item {
                DropdownForStaff2(context, staffList, dayName, openingShift)
            }
            item {
                CloseTitleCard()
            }
            item {
                DropdownForStaff3(context, staffList, dayName, closingShift)
            }
            item {
                DropdownForStaff4(context, staffList, dayName, closingShift)
            }
            item {
                Button(
                    onClick = {
                        if (openingShift[0] == 0 && openingShift[1] == 0 && closingShift[0] == 0 && closingShift[1] == 0) { //set default IDs to 0?
                            Toast.makeText(context, "Please select at least one staff", Toast.LENGTH_SHORT).show()
                        } else {
                            saveAssignedShift(openingShift[0], openingShift[1], closingShift[0], closingShift[1], calendarDate, dbHelper)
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
}

private fun saveAssignedShift(
    openingShift1: Int,
    openingShift2: Int,
    closingShift1: Int,
    closingShift2: Int,
    calendarDate: String,
    dbHelper: DatabaseHelper
) {
    // can see these print statements in Logcat for testing
    println("Opening IDs: " + openingShift1 + ", " + openingShift2)
    println("Closing IDs: " + closingShift1 + ", " + closingShift2)
    println(calendarDate)

    // Not finished testing:
    val db = dbHelper.writableDatabase
    if (openingShift1 != 0) {
        dbHelper.insertShift(db, openingShift1, calendarDate,"open")
    }
    if (openingShift2 != 0) {
        dbHelper.insertShift(db, openingShift2, calendarDate,"open")
    }
    if (closingShift1 != 0) {
        dbHelper.insertShift(db, closingShift1, calendarDate, "close")
    }
    if (closingShift2 != 0) {
        dbHelper.insertShift(db, closingShift2, calendarDate,"close")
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
            color = MaterialTheme.colorScheme.tertiary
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
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Opening Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff1(context: Context, staffList: List<StaffMember>, day:String, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter { it.training != Training.CLOSING && it.training != Training.NONE && (it.availability).contains(shift) && it.id !in shiftMembers}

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
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftMembers[0] = staff.id
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff2(context: Context, staffList: List<StaffMember>, day: String, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_OPEN
        "TUESDAY" -> ShiftTimes.T_OPEN
        "WEDNESDAY" -> ShiftTimes.W_OPEN
        "THURSDAY" -> ShiftTimes.TH_OPEN
        "FRIDAY" -> ShiftTimes.F_OPEN
        else -> ShiftTimes.M_OPEN
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift) && it.id !in shiftMembers}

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
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftMembers[1] = staff.id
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
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Closing Shift",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.tertiary
        )
    }
}

@Composable
// this holds the dropdown to assign the first staff member
private fun DropdownForStaff3(context: Context, staffList: List<StaffMember>, day:String, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_CLOSE
        "TUESDAY" -> ShiftTimes.T_CLOSE
        "WEDNESDAY" -> ShiftTimes.W_CLOSE
        "THURSDAY" -> ShiftTimes.TH_CLOSE
        "FRIDAY" -> ShiftTimes.F_CLOSE
        else -> ShiftTimes.M_CLOSE
    }
    var filteredStaff: List<StaffMember> = staffList.filter { it.training != Training.OPENING && it.training != Training.NONE && (it.availability).contains(shift) && it.id !in shiftMembers}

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
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftMembers[0] = staff.id
                    }
                )
            }
        }
    }
}

@Composable
// this holds the dropdown to assign the second staff member
private fun DropdownForStaff4(context: Context, staffList: List<StaffMember>, day: String, shiftMembers:IntArray) {
    val shift = when(day)
    {
        "MONDAY" -> ShiftTimes.M_CLOSE
        "TUESDAY" -> ShiftTimes.T_CLOSE
        "WEDNESDAY" -> ShiftTimes.W_CLOSE
        "THURSDAY" -> ShiftTimes.TH_CLOSE
        "FRIDAY" -> ShiftTimes.F_CLOSE
        else -> ShiftTimes.M_CLOSE
    }
    var filteredStaff: List<StaffMember> = staffList.filter {(it.availability).contains(shift) && it.id !in shiftMembers}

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
        ) {
            filteredStaff.forEachIndexed { index, staff ->
                DropdownMenuItem(
                    text = { Text(text = "${staff.fName} \"${staff.pName}\" ${staff.lName} (${staff.training})") },
                    onClick = {
                        selected = staff
                        expanded = false
                        shiftMembers[1] = staff.id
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