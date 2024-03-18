package com.example.cmpt395_w24borg

import android.annotation.SuppressLint
import androidx.compose.material3.DatePicker
import androidx.compose.ui.unit.dp
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.util.Log
import android.widget.Toast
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.text.isDigitsOnly
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    staffId: Int? = null, // makes the passing of the staffId optional for if we're just adding a staff member instead
    navController: NavController
)
{
    val context = LocalContext.current
    val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    val dBHelper = DatabaseHelper(context)
    var staffList: List<StaffMember> = ArrayList<StaffMember>()
    staffList = dBHelper.readStaffTable()!! // Refreshes staff table so changes display without leaving the edit screen

    // Only for editing a staff member
    var changesMade by remember { mutableStateOf(false) } // checks if a change is made
    var staffToEdit: StaffMember? = null // will remain null if just adding a staff member
    if (staffId != null) {
        // If editing an existing staff member, get staff member whose details are to be edited/viewed
        for (s:StaffMember in staffList) {
            if(s.id == staffId) {
                staffToEdit = s

                break
            }
        }
    }

    // Pre-assigns variables and initializes states
    var firstName by remember { mutableStateOf(staffToEdit?.fName ?: "") }; var isFirstNameError by remember { mutableStateOf(false) }
    var prefName by remember { mutableStateOf(staffToEdit?.pName ?: "") }; var isPrefNameError by remember { mutableStateOf(false) }
    var lastName by remember { mutableStateOf(staffToEdit?.lName ?: "") }; var isLastNameError by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf(staffToEdit?.email ?: "") }; var isEmailError by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf(staffToEdit?.phone ?: "") }; var isPhoneError by remember { mutableStateOf(false) }
    val initialAvailability = AvailabilityFromDB(context, staffId)
    var availability by remember { mutableStateOf(initialAvailability) }
    var openTraining by rememberSaveable { mutableStateOf(when(staffToEdit?.training) {
        Training.BOTH -> true
        Training.OPENING -> true
        Training.CLOSING -> false
        else-> false} ?: false) }
    var closeTraining by rememberSaveable { mutableStateOf(when(staffToEdit?.training) {
        Training.BOTH -> true
        Training.OPENING -> false
        Training.CLOSING -> true
        else-> false} ?: false)}
    var isValid by remember { mutableStateOf(true) } // to check if all fields are valid
    var fieldsFilled by remember { mutableStateOf(false) } // to check if the required fields are filled
    var staffStatus = staffToEdit?.status == "active"
    var deactivateDialog by remember { mutableStateOf(false) }
    var reactivateDialog by remember { mutableStateOf(false) }
    var datePickerDialog by remember { mutableStateOf(false) }
    var exitDialog by remember { mutableStateOf(false) }
    // load data from database into initialTimeOffReqs
    val initialTimeOffReqs = getAvailabilityExceptions(context, staffId, today)
    var timeOffReqs by remember { mutableStateOf(initialTimeOffReqs.toMutableList()) }


    if (staffToEdit != null) {
        // Observe changes in state/input fields and update changesMade accordingly
        DisposableEffect(firstName, prefName, lastName, phone, email, openTraining, closeTraining, availability, timeOffReqs.toSet()) {

            changesMade = (firstName != staffToEdit.fName ||
                    prefName != staffToEdit.pName ||
                    lastName != staffToEdit.lName ||
                    phone != staffToEdit.phone ||
                    email != staffToEdit.email ||
                    openTraining != when(staffToEdit.training) {
                        Training.BOTH -> true
                        Training.OPENING -> true
                        Training.CLOSING -> false
                        else-> false} ||
                    closeTraining != when(staffToEdit.training) {
                        Training.BOTH -> true
                        Training.OPENING -> false
                        Training.CLOSING -> true
                        else-> false} ||
                    availability != initialAvailability ||
                    timeOffReqs.toSet() != initialTimeOffReqs.toSet())
            onDispose { }
        }
    }

    if (staffToEdit == null) {
        fieldsFilled = (firstName.isNotEmpty() || prefName.isNotEmpty() || lastName.isNotEmpty() ||
                email.isNotEmpty() || phone.isNotEmpty())
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if(changesMade)
                            {
                                exitDialog = true
                            }
                            else
                            {
                                navController.navigateUp()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                title = {
                    if (staffId != null) {
                        val staffName = GetStaffName(staffId, context)
                        Text(
                            text = "Edit Staff Member",
                            fontSize = 25.sp
                        )
                    } else {
                    Text(
                        text = "Add Staff Member",
                        fontSize = 25.sp
                    )
                } },
                actions = {
                    if (staffId != null) { ///////////////////////////////////////////////////////// EDITING A STAFF MEMBER
                        IconButton(
                            onClick = {
                                if (staffToEdit != null && changesMade) {
                                    if(!isFirstNameError && !isPrefNameError && !isLastNameError &&
                                        !isEmailError && !isPhoneError){
                                        saveStaffMemberEdits(context, staffId, firstName, prefName, lastName, email, phone,
                                            availability, openTraining, closeTraining, staffToEdit, timeOffReqs, initialTimeOffReqs)
                                        changesMade = false
                                        Toast.makeText(context, "$prefName has been updated.", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "Changes are invalid.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "No changes have been made.", Toast.LENGTH_LONG).show()
                                }},
                            modifier = Modifier
                                .padding(end = 25.dp),
                            enabled = changesMade, // Enabled only if changes have been made
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Save,
                                contentDescription = "Save",
                                tint = if (changesMade) MaterialTheme.colorScheme.onPrimaryContainer else Color.Gray,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    } else { /////////////////////////////////////////////////////////////////////// ADDING A STAFF MEMBER
                        IconButton(
                            onClick = {
                                if (firstName.isNotEmpty() && !isFirstNameError && prefName.isNotEmpty() && !isPrefNameError && lastName.isNotEmpty() &&
                                    !isLastNameError && email.isNotEmpty() && !isEmailError && phone.isNotEmpty() && !isPhoneError) {
                                    AddStaffMember(context, firstName, prefName, lastName, email, phone,
                                    availability, openTraining, closeTraining)
                                    navController.navigateUp()
                                    Toast.makeText(context, "$prefName $lastName has been added!", Toast.LENGTH_LONG).show()
                                }
                                      else { isValid = false } },
                            modifier = Modifier
                                .padding(end = 25.dp),
                            enabled = fieldsFilled
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddCircleOutline,
                                contentDescription = "Add",
                                tint = if (fieldsFilled) MaterialTheme.colorScheme.onPrimaryContainer else Color.Gray,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                InfoTitleCard()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                FirstNameField(
                    { value ->
                        firstName = value
                    },
                    onValidationError = { isError ->
                        isFirstNameError = isError
                    },
                    staffToEdit?.fName
                )
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PreferredNameField(
                    context, { value ->
                        prefName = value
                    },
                    onValidationError = { isError ->
                        isPrefNameError = isError
                    },
                    staffToEdit?.pName
                )
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                LastNameField(
                    { value ->
                        lastName = value
                    },
                    onValidationError = { isError ->
                        isLastNameError = isError
                    },
                    staffToEdit?.lName
                )
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                EmailField(
                    { value ->
                        email = value
                    },
                    onValidationError = { isError ->
                        isEmailError = isError
                    },
                    staffToEdit?.email
                )
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PhoneField(
                    { value ->
                        phone = value
                    },
                    onValidationError = { isError ->
                        isPhoneError = isError
                    },
                    staffToEdit?.phone
                )
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                AvailabilityTitleCard()
            }
            item {
                if (staffId != null) {
                    AvailabilityCard(staffId, context) { allAvailability ->
                        availability = allAvailability
                    }
                } ////////////////////////// AVAILABILITY CARD WHEN EDITING A STAFF MEMBER
                else {                        ////////////////////////// AVAILABILITY CARD WHEN ADDING A STAFF MEMBER
                    NewAvailabilityCard(context) { newAvailability ->
                        availability = newAvailability
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                TrainingTitleCard()
            }
            item {
                if (staffId != null) {
                    TrainingStatus(staffId, context, openTraining, closeTraining,
                        openTrain = { isChecked ->
                            openTraining = isChecked
                        },
                        closeTrain = { isChecked ->
                            closeTraining = isChecked
                        })
                } else {
                    NewTrainingStatus(
                        newOpenTrain = { isChecked ->
                            openTraining = isChecked
                        },
                        newCloseTrain = { isChecked ->
                            closeTraining = isChecked
                        }
                    )
                }
            }
            if (staffId != null) { ////////////////////////////////////////// AVAILABILITY EXCEPTIONS
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    TimeOffTitleCard()
                }
                item { Spacer(modifier = Modifier.height(5.dp)) } ///////////////////////////////////// DISPLAYS THE TIME OFF REQUESTS
                timeOffReqs.forEachIndexed { index, timeOffReq ->
                    item(key = timeOffReq.toString()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier
                                .height(50.dp)
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            shape = RectangleShape
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 10.dp)
                            ) {
                                Text(
                                    text = "${FormatDateForDisplay(timeOffReq.toString())}",
                                    textAlign = TextAlign.Start,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                //////////////////////////////////////////////////////////////////// BUTTON TO REMOVE TIME OFF
                                Button(
                                    onClick = {
                                        timeOffReqs = timeOffReqs.toMutableList().apply {
                                            removeAt(index)
                                        }
                                              },
                                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.secondaryContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Remove",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { datePickerDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RectangleShape
                    ) {
                        Text("Add Time Off", color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.width(5.dp))
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (staffId != null) { ///////////////////////////////////////////////////////////////// DEACTIVATE/REACTIVATE A STAFF MEMBER
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    if (staffStatus) {
                        Button(
                            onClick = { deactivateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RectangleShape
                        ) {
                            Text("DEACTIVATE")
                        }
                    } else {
                        Button(
                            onClick = { reactivateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RectangleShape
                        ) {
                            Text("ACTIVATE")
                        }
                    }
                }
            }
        }
    }

    if (!isValid) {
        ErrorDialogBox(onDismiss = { isValid = true })
    }

    if(exitDialog)
    {
        AlertDialog(
            onDismissRequest = { exitDialog = false },
            title = {
                Text("Unsaved Changes")
            },
            text = {
                Text("There are unsaved changes. Would you still like to exit?",
                    fontSize = 16.sp)
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = { navController.navigateUp() }
                ) {
                    Text("EXIT", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        exitDialog = false
                    }
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        )
    }
    if (datePickerDialog) { //////////////////////////////////////////////////////////////////////// INVOKES THE DATEPICKER WHEN ADD TIME OFF BUTTON IS PRESSED
        DatePickerCompose(  //////////////////////////////////////////////////////////////////////// THIS IS RESPONSIBLE FOR ADDING TIME OFF TO A LIST FOR UI TO DISPLAY
            onDismiss = { datePickerDialog = false },
            onStartDateSelect = { selectedStartDate ->
                if (!timeOffReqs.contains(selectedStartDate)) {
                    if (staffId != null) {
                        timeOffReqs.add(selectedStartDate)
                        timeOffReqs = timeOffReqs.toList().toMutableList()
                    }
                } else {
                    Toast.makeText(context, "You have already added that date.", Toast.LENGTH_LONG).show()
                }
                datePickerDialog = false
            },
            onEndDateSelect = { selectedEndDate ->
                if (!timeOffReqs.contains(selectedEndDate)) {
                    if (staffId != null) {
                        val selectedStartDate = timeOffReqs.lastOrNull()
                        if (selectedStartDate != null) {
                            // for each date from selectedStartDate + 1 to selectedEndDate, add the date
                            val dates = mutableListOf<LocalDate>()
                            var currentDate = selectedStartDate.plusDays(1)
                            while (currentDate <= selectedEndDate) {
                                dates.add(currentDate)
                                currentDate = currentDate.plusDays(1)
                            }
                            timeOffReqs.addAll(dates)
                            timeOffReqs = timeOffReqs.toList().toMutableList()
                        }
                    }
                }
            }
        )
    }

    if (deactivateDialog) { //////////////////////////////////////////////////////////////////////// DEACTIVATING STAFF MEMBER
        AlertDialog(
            onDismissRequest = { deactivateDialog = false },
            title = {
                Text("Confirm Deactivation")
            },
            text = {
                Text("Are you sure you want to deactivate this staff member? " +
                        "This will prevent you from assigning them to shifts and they will be removed from any shifts assigned to them.",
                    fontSize = 16.sp)
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        DeactivateStaff(staffId, context)
                        deactivateDialog = false
                        if (staffId != null && isScheduledUpcoming(context, staffId, today)) {
                            println("$prefName has shifts upcoming")
                            // Remove the upcoming shifts of this staff member
                            removeUpcomingShifts(context, staffId, today)
                        }
                        Toast.makeText(context, "$prefName $lastName has been deactivated.", Toast.LENGTH_LONG).show()
                        navController.navigateUp()
                    }
                ) {
                    Text("CONFIRM", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        deactivateDialog = false
                    }
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        )
    }
    if (reactivateDialog) { //////////////////////////////////////////////////////////////////////// REACTIVATING STAFF MEMBER
        AlertDialog(
            onDismissRequest = { deactivateDialog = false },
            title = {
                Text("Confirm Reactivation")
            },
            text = {
                Text("Would you like to reactivate this staff member? You will be able to assign them to shifts.",
                    fontSize = 16.sp)
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        ReactivateStaff(staffId, context)
                        deactivateDialog = false
                        Toast.makeText(context, "$prefName $lastName has been reactivated.", Toast.LENGTH_LONG).show()
                        navController.navigateUp()
                    }
                ) {
                    Text("CONFIRM", color = MaterialTheme.colorScheme.tertiary)
                }
            },
            dismissButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    onClick = {
                        deactivateDialog = false
                    }
                ) {
                    Text("CANCEL", color = MaterialTheme.colorScheme.tertiary)
                }
            }
        )
    }
}

@SuppressLint("Range")
private fun getAvailabilityExceptions(context: Context, staffId: Int?, today: String): List<LocalDate> {
    var availabilityExceptions = mutableListOf<LocalDate>()

    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursor: Cursor = db.rawQuery("SELECT ${DatabaseHelper.COLUMN_DATE} FROM ${DatabaseHelper.TABLE_AVAILABILITY_EXCEPTION} WHERE ${DatabaseHelper.COLUMN_STAFF_ID}='$staffId' AND ${DatabaseHelper.COLUMN_DATE}>='$today'", null)

    while (cursor.moveToNext()) {
        val dateString = cursor.getString(cursor.getColumnIndex(DatabaseHelper.COLUMN_DATE))
        val date = LocalDate.parse(dateString)
        if (!availabilityExceptions.contains(date)) {
            availabilityExceptions.add(date)
        }
    }
    cursor.close()
    db.close()

    return availabilityExceptions
}

// this function will add the new staff member to the database
private fun AddStaffMember(
    context: Context,
    firstName: String,
    prefName: String,
    lastName: String,
    email: String,
    phone: String,
    availability: List<Boolean>,
    canOpen: Boolean,
    canClose: Boolean
): String {
    val dbHelper = DatabaseHelper(context)
    val dbWrite = dbHelper.writableDatabase

    val trainStatus = when {
        canOpen && canClose -> "both"
        canOpen -> "opening"
        canClose -> "closing"
        else -> "none"
    }

    try {
/*        val staffMemberDetails = ContentValues().apply {
            put(DatabaseHelper.COLUMN_FIRST_NAME, sanitizedFirstName)
            put(DatabaseHelper.COLUMN_PREFERRED_NAME, sanitizedPrefName)
            put(DatabaseHelper.COLUMN_LAST_NAME, sanitizedLastName)
            put(DatabaseHelper.COLUMN_EMAIL, email)
            put(DatabaseHelper.COLUMN_PHONE, phone)
            put(DatabaseHelper.COLUMN_TRAINING, trainStatus)
            put(DatabaseHelper.COLUMN_STATUS, "active")
        }

        // the variable is newStaffId because inserting will auto-generate a new staff ID
        val newStaffId = dbWrite.insert(DatabaseHelper.TABLE_STAFF, null, staffMemberDetails)*/

        val sqlInsert = "INSERT INTO ${DatabaseHelper.TABLE_STAFF} " +
                "(${DatabaseHelper.COLUMN_FIRST_NAME}, ${DatabaseHelper.COLUMN_PREFERRED_NAME}, ${DatabaseHelper.COLUMN_LAST_NAME}, " +
                "${DatabaseHelper.COLUMN_EMAIL}, ${DatabaseHelper.COLUMN_PHONE}, ${DatabaseHelper.COLUMN_TRAINING}, ${DatabaseHelper.COLUMN_STATUS}) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'active')"
        val statementInsert = dbWrite.compileStatement(sqlInsert)
        statementInsert.bindString(1, firstName)
        statementInsert.bindString(2, prefName)
        statementInsert.bindString(3, lastName)
        statementInsert.bindString(4, email)
        statementInsert.bindString(5, phone)
        statementInsert.bindString(6, trainStatus)

        val newStaffId = statementInsert.executeInsert()

        val sqlAvailability = "INSERT INTO ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} " +
                "(${DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID}, ${DatabaseHelper.COLUMN_SUN}, ${DatabaseHelper.COLUMN_M_OPEN}, " +
                "${DatabaseHelper.COLUMN_M_CLOSE}, ${DatabaseHelper.COLUMN_T_OPEN}, ${DatabaseHelper.COLUMN_T_CLOSE}, " +
                "${DatabaseHelper.COLUMN_W_OPEN}, ${DatabaseHelper.COLUMN_W_CLOSE}, ${DatabaseHelper.COLUMN_TH_OPEN}, " +
                "${DatabaseHelper.COLUMN_TH_CLOSE}, ${DatabaseHelper.COLUMN_F_OPEN}, ${DatabaseHelper.COLUMN_F_CLOSE}, " +
                "${DatabaseHelper.COLUMN_SAT}) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)"
        val statementAvailability = dbWrite.compileStatement(sqlAvailability)
        statementAvailability.bindLong(1, newStaffId)
        statementAvailability.bindString(2, if (availability[10]) "yes" else "no")
        statementAvailability.bindString(3, if (availability[0]) "yes" else "no")
        statementAvailability.bindString(4, if (availability[5]) "yes" else "no")
        statementAvailability.bindString(5, if (availability[1]) "yes" else "no")
        statementAvailability.bindString(6, if (availability[6]) "yes" else "no")
        statementAvailability.bindString(7, if (availability[2]) "yes" else "no")
        statementAvailability.bindString(8, if (availability[7]) "yes" else "no")
        statementAvailability.bindString(9, if (availability[3]) "yes" else "no")
        statementAvailability.bindString(10, if (availability[8]) "yes" else "no")
        statementAvailability.bindString(11, if (availability[4]) "yes" else "no")
        statementAvailability.bindString(12, if (availability[9]) "yes" else "no")
        statementAvailability.bindString(13, if (availability[11]) "yes" else "no")

        statementAvailability.executeInsert()

/*        val staffAvailability = ContentValues().apply {
            put(DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID, newStaffId)
            put(DatabaseHelper.COLUMN_SUN, if (availability[10]) "yes" else "no")
            put(DatabaseHelper.COLUMN_M_OPEN, if (availability[0]) "yes" else "no")
            put(DatabaseHelper.COLUMN_M_CLOSE, if (availability[5]) "yes" else "no")
            put(DatabaseHelper.COLUMN_T_OPEN, if (availability[1]) "yes" else "no")
            put(DatabaseHelper.COLUMN_T_CLOSE, if (availability[6]) "yes" else "no")
            put(DatabaseHelper.COLUMN_W_OPEN, if (availability[2]) "yes" else "no")
            put(DatabaseHelper.COLUMN_W_CLOSE, if (availability[7]) "yes" else "no")
            put(DatabaseHelper.COLUMN_TH_OPEN, if (availability[3]) "yes" else "no")
            put(DatabaseHelper.COLUMN_TH_CLOSE, if (availability[8]) "yes" else "no")
            put(DatabaseHelper.COLUMN_F_OPEN, if (availability[4]) "yes" else "no")
            put(DatabaseHelper.COLUMN_F_CLOSE, if (availability[9]) "yes" else "no")
            put(DatabaseHelper.COLUMN_SAT, if (availability[11]) "yes" else "no")
        }
        dbWrite.insert(DatabaseHelper.TABLE_AVAILABILITY_DAYS, null, staffAvailability)*/
    } catch (e: Exception) {
        Log.e("AddStaffMember", "Error inserting staff member: ${e.message}")
    } finally {
        dbWrite.close()
    }
    return prefName
}

private fun saveStaffMemberEdits (
    context: Context,
    staffId: Int,
    firstName: String,
    prefName: String,
    lastName: String,
    email: String,
    phone: String,
    availability: List<Boolean>,
    canOpen: Boolean,
    canClose: Boolean,
    staffToEdit: StaffMember,
    timeOffReqs: List<LocalDate>,
    initialTimeOffReqs: List<LocalDate>
) {
    val dbHelper = DatabaseHelper(context)
    val dbWrite = dbHelper.writableDatabase

    val training = when
    {
        canOpen && canClose -> "both"
        canOpen && !canClose -> "opening"
        !canOpen && canClose -> "closing"
        else -> "none"
    }
    staffToEdit.fName = firstName
    staffToEdit.lName = lastName
    staffToEdit.pName = prefName
    staffToEdit.email = email
    staffToEdit.phone = phone
    staffToEdit.training = when(training) {
        "opening" -> Training.OPENING
        "closing" -> Training.CLOSING
        "both" -> Training.BOTH
        else -> Training.CLOSING
    }

    //full exec statements
    // Update staff table from fields
    //dbWrite.execSQL("UPDATE STAFF SET FIRST_NAME = '$firstName', LAST_NAME = '$lastName', PREFERRED_NAME = '$prefName', TRAINING = '$training', EMAIL = '$email', PHONE = '$phone' WHERE ID = '$staffId'")
    val updateStaffSql = "UPDATE STAFF SET FIRST_NAME = ?, LAST_NAME = ?, PREFERRED_NAME = ?, TRAINING = ?, EMAIL = ?, PHONE = ? WHERE ID = ?"
    val updateStaffStatement = dbWrite.compileStatement(updateStaffSql)
    updateStaffStatement.bindString(1, firstName)
    updateStaffStatement.bindString(2, lastName)
    updateStaffStatement.bindString(3, prefName)
    updateStaffStatement.bindString(4, training)
    updateStaffStatement.bindString(5, email)
    updateStaffStatement.bindString(6, phone)
    updateStaffStatement.bindLong(7, staffId.toLong())
    updateStaffStatement.executeUpdateDelete()

    // Update availability table
    dbWrite.execSQL("UPDATE AVAILABILITY_DAYS SET SUN = '${boolToYesNo(availability[10])}', M_OPEN = '${boolToYesNo(availability[0])}', M_CLOSE = '${boolToYesNo(availability[5])}', T_OPEN = '${boolToYesNo(availability[1])}', T_CLOSE = '${boolToYesNo(availability[6])}', W_OPEN = '${boolToYesNo(availability[2])}', W_CLOSE = '${boolToYesNo(availability[7])}', TH_OPEN = '${boolToYesNo(availability[3])}', TH_CLOSE = '${boolToYesNo(availability[8])}', F_OPEN = '${boolToYesNo(availability[4])}', F_CLOSE = '${boolToYesNo(availability[9])}', SAT = '${boolToYesNo(availability[11])}'  WHERE STAFF_ID = '$staffId'")

    // add each timeOff to db (db will check if it has already been added before adding it)
    timeOffReqs.forEach { timeOffReq ->
        dbHelper.insertAvailabilityException(
            dbHelper.writableDatabase,
            staffId,
            timeOffReq.toString()
        )
    }

    // remove any timeOffReqs that need to be removed (if date is in initial list but not in current list then remove it)
    initialTimeOffReqs.forEach { initialTimeOffReq ->
        if (!timeOffReqs.contains(initialTimeOffReq)) {
            dbHelper.removeAvailabilityException(
                dbHelper.writableDatabase,
                staffId,
                initialTimeOffReq.toString()
            )
        }
    }

    dbWrite.close()
}

// Converts a boolean to a yes (true) or no (false) string to aid in saving availability changes to the database
private fun boolToYesNo(tf:Boolean): String {
    return if(tf) { "yes" }
    else { "no" }
}

private fun DeactivateStaff(staffId: Int? = null, context: Context) {
    val dbHelper = DatabaseHelper(context)
    val dbWrite = dbHelper.writableDatabase

    dbWrite.execSQL("UPDATE STAFF SET STATUS = 'inactive' WHERE ID = '$staffId'")

    dbWrite.close()
}

private fun ReactivateStaff(staffId: Int? = null, context: Context) {
    val dbHelper = DatabaseHelper(context)
    val dbWrite = dbHelper.writableDatabase

    dbWrite.execSQL("UPDATE STAFF SET STATUS = 'active' WHERE ID = '$staffId'")

    dbWrite.close()
}

// this will pop up a dialog box for when the fields aren't all filled in
@Composable
private fun ErrorDialogBox(onDismiss: () -> Unit) {

    AlertDialog(
        title = {
            Text("Invalid Information")
        },
        text = {
            Text("Please fill out the fields with the required information.",
                fontSize = 16.sp)
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("OK", color = MaterialTheme.colorScheme.tertiary)
            }
        }
    )
}

@Composable
// this card holds the title "Contact Information"
private fun InfoTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Contact Information",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

// this function will check if the name is valid (doesn't contain special characters/symbols)
private fun nameIsValid(name: String): Boolean {
    val nameRegex = "[a-zA-Z]+(['-][a-zA-Z]+)*( [a-zA-Z]+(['-][a-zA-Z]+)*)*(\\.)?".toRegex()
    return name.matches(nameRegex)
}

@Composable
private fun FirstNameField(
    onValueChange: (String) -> Unit,
    onValidationError: (Boolean) -> Unit,
    currentFName: String?
) {
    var text by rememberSaveable { mutableStateOf(currentFName ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }
            isError = text.isEmpty() || !nameIsValid(text) || (text.length > 50)
            onValueChange(text)
            onValidationError(isError)
        },
        modifier = Modifier.width(280.dp),
        singleLine = false,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words),
        colors = TextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
            errorTextColor = MaterialTheme.colorScheme.error
        ),
        isError = isError,
        supportingText = {
            if (isError && text.isEmpty()) {
                Text("This field is required.", color = MaterialTheme.colorScheme.error)
            } else if (isError && !nameIsValid(text)) {
                Text("Name cannot contain special characters.", color = MaterialTheme.colorScheme.error)
            } else if (isError && (text.length > 50)) {
                Text("Name cannot exceed 50 characters.", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("First Name (required)", color = MaterialTheme.colorScheme.tertiary) }
    )
}

// this function checks whether or not a preferred name already exists in the staff list
private fun nameExists(name: String, context: Context): Boolean {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForPrefName: Cursor = db.rawQuery(
        "SELECT * FROM ${DatabaseHelper.TABLE_STAFF} WHERE ${DatabaseHelper.COLUMN_PREFERRED_NAME}='$name'",
        null
    )

    if (cursorForPrefName.moveToFirst()) {
        return true
    } else {
        return false
    }
}

@Composable
private fun PreferredNameField(context: Context, onValueChange: (String) -> Unit, onValidationError: (Boolean) -> Unit, currentPName: String?) {
    var text by rememberSaveable { mutableStateOf(currentPName ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }
            isError = text.isEmpty() || !nameIsValid(text) || nameExists(text.trim(), context) || (text.length > 50)
            onValueChange(text)
            onValidationError(isError)
        },
        modifier = Modifier.width(280.dp),
        singleLine = false,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words, keyboardType = KeyboardType.Ascii),
        colors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.tertiary,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
            errorTextColor = MaterialTheme.colorScheme.error
        ),
        isError = isError,
        supportingText = {
            if (isError && text.isEmpty()) {
                Text("This field is required.", color = MaterialTheme.colorScheme.error)
            } else if (isError && !nameIsValid(text)) {
                Text("Name cannot contain special characters.", color = MaterialTheme.colorScheme.error)
            } else if (isError && nameExists(text.trim(), context)) {
                Text("Another staff member already has this\npreferred name. Please select another\npreferred name.",
                    color = MaterialTheme.colorScheme.error)
            } else if (isError && (text.length > 50)) {
                Text("Name cannot exceed 50 characters.", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Preferred Name (required)", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
private fun LastNameField(onValueChange: (String) -> Unit, onValidationError: (Boolean) -> Unit, currentLName: String?) {
    var text by rememberSaveable { mutableStateOf(currentLName ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }
            isError = text.isEmpty() || !nameIsValid(text) || (text.length > 50)
            onValueChange(text)
            onValidationError(isError)
        },
        modifier = Modifier.width(280.dp),
        singleLine = false,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words),
        colors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.tertiary,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
            errorTextColor = MaterialTheme.colorScheme.error
        ),
        isError = isError,
        supportingText = {
            if (isError && text.isEmpty()) {
                Text("This field is required.", color = MaterialTheme.colorScheme.error)
            } else if (isError && !nameIsValid(text)) {
                Text("Name cannot contain special characters.", color = MaterialTheme.colorScheme.error)
            } else if (isError && (text.length > 50)) {
                Text("Name cannot exceed 50 characters.", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Last Name (required)", color = MaterialTheme.colorScheme.tertiary) }
    )
}

// function to check if the email address is valid
private fun isValidEmail(email: String): Boolean {
    val emailRegex = "[a-zA-Z0-9._-]{1,64}@[a-zA-Z]{1,255}(\\.[a-zA-Z]{2,})+".toRegex()
    return email.matches(emailRegex)
}

@Composable
private fun EmailField(onValueChange: (String) -> Unit, onValidationError: (Boolean) -> Unit, currentEmail: String?) {
    var text by rememberSaveable { mutableStateOf(currentEmail ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }
            isError = text.isNotEmpty() && !isValidEmail(text)
            onValueChange(text)
            onValidationError(isError)
        },
        modifier = Modifier.width(280.dp),
        singleLine = false,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        colors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.tertiary,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
            errorTextColor = MaterialTheme.colorScheme.error
        ),
        isError = isError,
        supportingText = {
            if (isError) {
                Text("Please follow the required email format.", color = MaterialTheme.colorScheme.error)
            } else {
                Text("Format: example@email.com")
            }
        },
        label = { Text("Email Address (required)", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
private fun PhoneField(onValueChange: (String) -> Unit, onValidationError: (Boolean) -> Unit, currentPhone: String?) {
    var text by rememberSaveable { mutableStateOf(currentPhone ?: "") }
    var isError by rememberSaveable { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }.trimEnd { it == ' ' } // disallows leading and trailing spaces
            if (text.length == 10 && text.isDigitsOnly()) { // length must be 10 and must be digits only
                isError = false
            } else {isError = true}
            onValueChange(text)
            onValidationError(isError)
        },
        modifier = Modifier.width(280.dp),
        singleLine = false,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.tertiary,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorContainerColor = MaterialTheme.colorScheme.errorContainer,
            errorTextColor = MaterialTheme.colorScheme.error
        ),
        isError = isError,
        supportingText = {
            if (isError) {
                Text("10 digits are required for a phone number.", color = MaterialTheme.colorScheme.error)
            }
            else {
                Text("Format: 1234567890")
            }
        },
        label = { Text("Phone Number (required)", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
// this card holds the title "General Availability"
private fun AvailabilityTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier
            .padding(bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "General Availability",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

@Composable
private fun TrainingTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Training Status",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

// EMPTY availability checkboxes if adding a new staff member
@Composable
private fun NewAvailabilityCard(context: Context, newAvailability: (List<Boolean>) -> Unit) {

    // creation of checkboxes
    val openCheckboxes = listOf("MondayOpen", "TuesdayOpen",
        "WednesdayOpen", "ThursdayOpen", "FridayOpen")
    val closeCheckboxes = listOf("MondayClose", "TuesdayClose",
        "WednesdayClose", "ThursdayClose", "FridayClose")
    val fullDayCheckboxes = listOf("Sunday", "Saturday")

    // allows for interaction with checkboxes
    val openCheckState = rememberSaveable { MutableList(openCheckboxes.size) { mutableStateOf(false) } }
    val closeCheckState = rememberSaveable { MutableList(closeCheckboxes.size) { mutableStateOf(false) } }
    val fullCheckState = rememberSaveable { MutableList(fullDayCheckboxes.size) { mutableStateOf(false) } }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = Modifier
            .padding(top = 1.dp, bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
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

    val availData = mutableListOf<Boolean>()
    availData.addAll(openCheckState.map { it.value })
    availData.addAll(closeCheckState.map { it.value })
    availData.addAll(fullCheckState.map { it.value })
    newAvailability(availData)
}

private fun AvailabilityFromDB(context: Context, staffId: Int?): List<Boolean> {
    var availability = ArrayList<Boolean>()
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForAvailability: Cursor = db.rawQuery(
        "SELECT * FROM ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} WHERE ${DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID}='$staffId'",
        null
    )
    if (cursorForAvailability.moveToFirst()) {
        // Get database column indices
        val sunColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_SUN)
        val mOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_M_OPEN)
        val mCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_M_CLOSE)
        val tueOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_T_OPEN)
        val tueCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_T_CLOSE)
        val wOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_W_OPEN)
        val wCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_W_CLOSE)
        val thuOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_TH_OPEN)
        val thuCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_TH_CLOSE)
        val fOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_F_OPEN)
        val fCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_F_CLOSE)
        val satColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_SAT)
        val sunIsAvailable = getBoolFromColumn(cursorForAvailability.getString(sunColIndex))
        val mOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mOpenColIndex))
        val mCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mCloseColIndex))
        val tueOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueOpenColIndex))
        val tueCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueCloseColIndex))
        val wOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wOpenColIndex))
        val wCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wCloseColIndex))
        val thuOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuOpenColIndex))
        val thuCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuCloseColIndex))
        val fOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fOpenColIndex))
        val fCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fCloseColIndex))
        val satIsAvailable = getBoolFromColumn(cursorForAvailability.getString(satColIndex))

        availability.add(0, mOpenIsAvailable)
        availability.add(1, tueOpenIsAvailable)
        availability.add(2, wOpenIsAvailable)
        availability.add(3, thuOpenIsAvailable)
        availability.add(4, fOpenIsAvailable)
        availability.add(5, mCloseIsAvailable)
        availability.add(6, tueCloseIsAvailable)
        availability.add(7, wCloseIsAvailable)
        availability.add(8, thuCloseIsAvailable)
        availability.add(9, fCloseIsAvailable)
        availability.add(10, sunIsAvailable)
        availability.add(11, satIsAvailable)
    }
    return availability
}

@Composable
// this card holds the checkboxes for a staff member's availability
private fun AvailabilityCard(staffId: Int, context: Context, allAvailability: (List<Boolean>) -> Unit) {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForAvailability: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} WHERE ${DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID}='$staffId'", null)

    // creation of checkboxes
    val openCheckboxes = listOf("MondayOpen", "TuesdayOpen",
        "WednesdayOpen", "ThursdayOpen", "FridayOpen")
    val closeCheckboxes = listOf("MondayClose", "TuesdayClose",
        "WednesdayClose", "ThursdayClose", "FridayClose")
    val fullDayCheckboxes = listOf("Sunday", "Saturday")

    var sunIsAvailable: Boolean = false
    var satIsAvailable: Boolean = false
    var mOpenIsAvailable: Boolean = false
    var mCloseIsAvailable: Boolean = false
    var tueOpenIsAvailable: Boolean = false
    var tueCloseIsAvailable: Boolean = false
    var wOpenIsAvailable: Boolean = false
    var wCloseIsAvailable: Boolean = false
    var thuOpenIsAvailable: Boolean = false
    var thuCloseIsAvailable: Boolean = false
    var fOpenIsAvailable: Boolean = false
    var fCloseIsAvailable: Boolean = false

    if (cursorForAvailability.moveToFirst()) {
        // Get database column indices
        val sunColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_SUN)
        val mOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_M_OPEN)
        val mCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_M_CLOSE)
        val tueOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_T_OPEN)
        val tueCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_T_CLOSE)
        val wOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_W_OPEN)
        val wCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_W_CLOSE)
        val thuOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_TH_OPEN)
        val thuCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_TH_CLOSE)
        val fOpenColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_F_OPEN)
        val fCloseColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_F_CLOSE)
        val satColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_SAT)

        sunIsAvailable = getBoolFromColumn(cursorForAvailability.getString(sunColIndex))
        mOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mOpenColIndex))
        mCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mCloseColIndex))
        tueOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueOpenColIndex))
        tueCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueCloseColIndex))
        wOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wOpenColIndex))
        wCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wCloseColIndex))
        thuOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuOpenColIndex))
        thuCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuCloseColIndex))
        fOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fOpenColIndex))
        fCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fCloseColIndex))
        satIsAvailable = getBoolFromColumn(cursorForAvailability.getString(satColIndex))
    }

    // Set the states with availability boolean values
    val openCheckState: List<MutableState<Boolean>> = remember {
        listOf(
            mutableStateOf(mOpenIsAvailable),
            mutableStateOf(tueOpenIsAvailable),
            mutableStateOf(wOpenIsAvailable),
            mutableStateOf(thuOpenIsAvailable),
            mutableStateOf(fOpenIsAvailable),
        )
    }
    val closeCheckState: List<MutableState<Boolean>> = remember {
        listOf(
            mutableStateOf(mCloseIsAvailable),
            mutableStateOf(tueCloseIsAvailable),
            mutableStateOf(wCloseIsAvailable),
            mutableStateOf(thuCloseIsAvailable),
            mutableStateOf(fCloseIsAvailable)
        )
    }
    val fullCheckState: List<MutableState<Boolean>> = remember {
        listOf(
            mutableStateOf(sunIsAvailable),
            mutableStateOf(satIsAvailable)
        )
    }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = Modifier
            .padding(top = 1.dp, bottom = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape,
        //border = BorderStroke(0.1.dp, Color.Gray)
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

    val availData = mutableListOf<Boolean>()
    availData.addAll(openCheckState.map { it.value })
    availData.addAll(closeCheckState.map { it.value })
    availData.addAll(fullCheckState.map { it.value })
    allAvailability(availData)

    dbHelper.close()
    cursorForAvailability.close()
}

// This function will convert the string to bool for easy checkbox state setting
private fun getBoolFromColumn(isAvailable: String): Boolean {
    return "yes" in isAvailable
}

// this will retrieve the name of the staff member using their ID
private fun GetStaffName(
    staffId: Int ?= null,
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
private fun NewTrainingStatus(newOpenTrain: (Boolean) -> Unit, newCloseTrain: (Boolean) -> Unit) {
    val openCheckState = rememberSaveable { mutableStateOf(false) }
    val closeCheckState = rememberSaveable { mutableStateOf(false) }

    Card(
        // container for the availability
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = Modifier
            .padding(top = 1.dp)
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = openCheckState.value,
                onCheckedChange = { isChecked ->
                    openCheckState.value = isChecked
                    newOpenTrain(isChecked)
                }
            )
            Text("Able to Open")
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = closeCheckState.value,
                onCheckedChange = {
                    isChecked ->
                    closeCheckState.value = isChecked
                    newCloseTrain(isChecked)
                }
            )
            Text("Able to Close")
        }
    }
}
@Composable
private fun TrainingStatus(staffId: Int, context: Context, openTraining: Boolean, closeTraining: Boolean, openTrain: (Boolean) -> Unit, closeTrain: (Boolean) -> Unit) {
    val openCheckState = rememberSaveable { mutableStateOf(false) }
    val closeCheckState = rememberSaveable { mutableStateOf(false) }

    var queryExecuted by remember { mutableStateOf(false) }

    LaunchedEffect(staffId) {
        val dbHelper: DatabaseHelper = DatabaseHelper(context)
        val db = dbHelper.readableDatabase
        val cursorForTraining: Cursor = db.rawQuery(
            "SELECT * FROM ${DatabaseHelper.TABLE_STAFF} WHERE ${DatabaseHelper.COLUMN_ID}='$staffId'",
            null
        )
        if (cursorForTraining.moveToFirst()) {

            val trainingColIndex = cursorForTraining.getColumnIndex(DatabaseHelper.COLUMN_TRAINING)
            val isTrained = cursorForTraining.getString(trainingColIndex).lowercase()

            openCheckState.value = when (isTrained) {
                "opening" -> true
                "closing" -> false
                "both" -> true
                "neither" -> false
                else -> false
            }

            closeCheckState.value = when (isTrained) {
                "opening" -> false
                "closing" -> true
                "both" -> true
                "neither" -> false
                else -> false
            }
            queryExecuted = true
        }
    }

    if (queryExecuted) {
        Card(
            // container for the availability
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            modifier = Modifier
                .padding(top = 1.dp)
                .fillMaxWidth(),
            shape = RectangleShape,
            //border = BorderStroke(0.1.dp, Color.Gray)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = openTraining,
                    onCheckedChange = { isChecked ->
                        openCheckState.value = isChecked
                        openTrain(isChecked)
                    }
                )
                Text("Able to Open")
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = closeTraining,
                    onCheckedChange = { isChecked ->
                        closeCheckState.value = isChecked
                        closeTrain(isChecked)
                    }
                )
                Text("Able to Close")
            }
        }
    }
}

// Checks if a staff id is scheduled for any shifts on or after today's date
private fun isScheduledUpcoming(context: Context, staffId: Int?, today: String): Boolean {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForShifts: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_SHIFTS} WHERE ${DatabaseHelper.COLUMN_STAFF_ID}='$staffId' AND ${DatabaseHelper.COLUMN_SHIFT_DATE}>='$today'", null)

    val isScheduled: Boolean = cursorForShifts.count > 0 // True if there are more than 0 shifts upcoming
    cursorForShifts.close()
    db.close()
    return isScheduled
}


// Removes shifts on or after today's date for a staff member (upon being deactivated)
private fun removeUpcomingShifts(context: Context, staffId: Int, today: String) {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForShifts: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_SHIFTS} WHERE ${DatabaseHelper.COLUMN_STAFF_ID}='$staffId' AND ${DatabaseHelper.COLUMN_SHIFT_DATE}>='$today'", null)

    // Query results contain all shifts for today or in the future
    if (cursorForShifts.moveToFirst()) {
        do {
            val dateColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_DATE)
            val timeColIndex = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_TIME)
            val date = cursorForShifts.getString(dateColIndex)
            val time = cursorForShifts.getString(timeColIndex)
            // For each shift on today's date or in the future, remove from shifts table
            dbHelper.removeShift(db, staffId, date, time)
        } while (cursorForShifts.moveToNext()) // Moves cursor to next row
    }

    cursorForShifts.close()
    db.close()
}

@Composable
private fun TimeOffTitleCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth(),
        shape = RectangleShape
    ) {
        Text(
            modifier = Modifier.padding(10.dp),
            text = "Time Off",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onTertiaryContainer
        )
    }
}

// referenced from: https://github.com/MariaLuiza-CS/DateAndTimePicker/blob/main/app/src/main/java/com/example/dateandtimepicker/MainActivity.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerCompose(onDismiss: () -> Unit, onStartDateSelect: (LocalDate) -> Unit, onEndDateSelect: ((LocalDate) -> Unit)? = null) {
    // this disables any dates outside of the current month AND the days before the current date
    val state = rememberDateRangePickerState(selectableDates = PresentSelectableDates)

    val dateColors = DatePickerDefaults.colors(
        selectedDayContainerColor = MaterialTheme.colorScheme.primary,
        selectedDayContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        todayContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        todayDateBorderColor = MaterialTheme.colorScheme.onTertiaryContainer
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {

            DateRangePicker(
                state = state,
                colors = dateColors,
                showModeToggle = false,
                title = {}
            )
            FloatingActionButton( ////////////////////////////////////////////////////////////////// CANCEL BUTTON
                onClick = {
                    onDismiss()
                },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Clear, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }

            FloatingActionButton( ////////////////////////////////////////////////////////////////// CONFIRM BUTTON
                onClick = {
                    onDismiss()
                    // if user doesn't select a date but presses OK, it will default to today's date
                    // if user selects a date, it will add 86400000 milliseconds = 1 day (the conversion is a day off for some reason)
                    val selectedStartDate = (state.selectedStartDateMillis?.plus(86_400_000L) ?: System.currentTimeMillis())?.let { ConvertMillisToDate(it) }
                    if (selectedStartDate != null) {
                        onStartDateSelect(selectedStartDate)
                    }

                    val selectedEndDate = (state.selectedEndDateMillis?.plus(86_400_000L) ?: System.currentTimeMillis())?.let { ConvertMillisToDate(it) }
                    if (selectedEndDate != null && onEndDateSelect != null) {
                        onEndDateSelect(selectedEndDate)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = "Save", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

private fun ConvertMillisToDate(millis: Long): LocalDate {
    return Instant.ofEpochMilli(millis)
        .atZone(ZoneId.of("America/Edmonton"))
        .toLocalDate()
}

private fun FormatDateForDisplay(calendarDate: String): String? {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
    val outputFormat = SimpleDateFormat("EEEE MMM d, yyyy", Locale.CANADA)

    val date = inputFormat.parse(calendarDate)
    return date?.let { outputFormat.format(it) }
}

