package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    staffId: Int? = null, // makes the passing of the staffId optional for if we're just adding a staff member instead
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
                            text = "Edit $staffName",
                            fontSize = 25.sp
                        )
                    } else {
                    Text(
                        text = "Add Staff Member",
                        fontSize = 25.sp
                    )
                } },
                actions = {
                    IconButton(
                        onClick = { /*TODO*/ },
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
                .background(MaterialTheme.colorScheme.background),
                //.padding(vertical = 1.dp),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item{
                InfoTitleCard()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text("All fields are required.", fontSize = 18.sp)
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                FirstNameField()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PreferredNameField()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                LastNameField()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                EmailField()
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                PhoneField()
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                AvailabilityTitleCard()
            }
            item {
                if (staffId != null) {AvailabilityCard(staffId, context)}
                else {NewAvailabilityCard(context)}
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                TrainingTitleCard()
            }
            item {
                if (staffId != null) {TrainingStatus(staffId, context)}
                else {NewTrainingStatus(context)}
            }
        }
    }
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

@Composable
private fun FirstNameField() {
    var text by rememberSaveable { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }.trimEnd { it == ' ' } // disallows leading and trailing spaces
            isError = !text.isNotEmpty()
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words),
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = Color.Gray,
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
                Text("This field is required", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("First Name", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
private fun PreferredNameField() {
    var text by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }.trimEnd { it == ' ' } // disallows leading and trailing spaces
            isError = !text.isNotEmpty()
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words, keyboardType = KeyboardType.Ascii),
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = Color.Gray,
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
                Text("This field is required", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Preferred Name", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
private fun LastNameField() {
    var text by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }.trimEnd { it == ' ' } // disallows leading and trailing spaces
            isError = !text.isNotEmpty()
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.Words),
        colors = TextFieldDefaults.colors(
            unfocusedTextColor = Color.Gray,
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
                Text("This field is required", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Last Name", color = MaterialTheme.colorScheme.tertiary) }
    )
}

// function to check if the email address is valid
fun isValidEmail(email: String): Boolean {
    val emailRegex = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+".toRegex()
    return email.matches(emailRegex)
}
@Composable
private fun EmailField() {
    var text by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' } // disallows leading and trailing spaces
            isError = !(text.isNotEmpty() && isValidEmail(text))
        },
        singleLine = true,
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
                Text("Format must follow example@email.com", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Email Address", color = MaterialTheme.colorScheme.tertiary) }
    )
}

@Composable
private fun PhoneField() {
    var text by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    TextField(
        value = text,
        onValueChange = { newText ->
            text = newText.trimStart { it == ' ' }.trimEnd { it == ' ' } // disallows leading and trailing spaces
            if (text.length == 10) {
                isError = false
            } else {isError = true}
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        colors = TextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.tertiary,
            cursorColor = MaterialTheme.colorScheme.tertiary,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = MaterialTheme.colorScheme.primary,
            disabledTextColor = Color.Gray,
            errorTextColor = Color.Red
        ),
        isError = isError,
        supportingText = {
            if (isError) {
                Text("10 digits required for Phone Number", color = MaterialTheme.colorScheme.error)
            }
        },
        label = { Text("Phone Number", color = MaterialTheme.colorScheme.tertiary) }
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
        shape = RectangleShape,
        //border = BorderStroke(1.dp, Color.LightGray)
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
private fun NewAvailabilityCard(context: Context) {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase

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

    // Check if any changes are made to the availability checkboxes, then update database if needed
    // For later: the update database code can go here when we get to editing availability. Use the variables above to get updated states
    // For later: save button once we can change availability
    dbHelper.close()
}

@Composable
// this card holds the checkboxes for an Employee's availability
private fun AvailabilityCard(staffId: Int, context: Context) {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForAvailability: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} WHERE ${DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID}='$staffId'", null)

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

        // Get value of column as boolean
        val sunIsAvailable = getBoolFromColumn(cursorForAvailability.getString(sunColIndex))
        // Get index of checkbox in UI
        val fullSundayIndex = fullDayCheckboxes.indexOf("Sunday")
        //val fullSundayBox = fullCheckState[fullSundayIndex].value
        // Set checkbox value to match column value
        fullCheckState[fullSundayIndex].value = sunIsAvailable

        val mOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mOpenColIndex))
        val mOpenIndex = openCheckboxes.indexOf("MondayOpen")
        openCheckState[mOpenIndex].value = mOpenIsAvailable

        val mCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(mCloseColIndex))
        val mCloseIndex = closeCheckboxes.indexOf("MondayClose")
        closeCheckState[mCloseIndex].value = mCloseIsAvailable

        val tueOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueOpenColIndex))
        val tueOpenIndex = openCheckboxes.indexOf("TuesdayOpen")
        openCheckState[tueOpenIndex].value = tueOpenIsAvailable

        val tueCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(tueCloseColIndex))
        val tueCloseIndex = closeCheckboxes.indexOf("TuesdayClose")
        closeCheckState[tueCloseIndex].value = tueCloseIsAvailable

        val wOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wOpenColIndex))
        val wOpenIndex = openCheckboxes.indexOf("WednesdayOpen")
        openCheckState[wOpenIndex].value = wOpenIsAvailable

        val wCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(wCloseColIndex))
        val wCloseIndex = closeCheckboxes.indexOf("WednesdayClose")
        closeCheckState[wCloseIndex].value = wCloseIsAvailable

        val thuOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuOpenColIndex))
        val thuOpenIndex = openCheckboxes.indexOf("ThursdayOpen")
        openCheckState[thuOpenIndex].value = thuOpenIsAvailable

        val thuCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(thuCloseColIndex))
        val thuCloseIndex = closeCheckboxes.indexOf("ThursdayClose")
        closeCheckState[thuCloseIndex].value = thuCloseIsAvailable

        val fOpenIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fOpenColIndex))
        val fOpenIndex = openCheckboxes.indexOf("FridayOpen")
        openCheckState[fOpenIndex].value = fOpenIsAvailable

        val fCloseIsAvailable = getBoolFromColumn(cursorForAvailability.getString(fCloseColIndex))
        val fCloseIndex = closeCheckboxes.indexOf("FridayClose")
        closeCheckState[fCloseIndex].value = fCloseIsAvailable

        val satIsAvailable = getBoolFromColumn(cursorForAvailability.getString(satColIndex))
        val fullSaturdayIndex = fullDayCheckboxes.indexOf("Saturday")
        fullCheckState[fullSaturdayIndex].value = satIsAvailable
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

    // Check if any changes are made to the availability checkboxes, then update database if needed
    // For later: the update database code can go here when we get to editing availability. Use the variables above to get updated states
    // For later: save button once we can change availability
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
private fun NewTrainingStatus(context: Context) {
    val openCheckState = remember { mutableStateOf(false) }
    val closeCheckState = remember { mutableStateOf(false) }
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase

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

@Composable
private fun TrainingStatus(staffId: Int, context: Context) {
    val openCheckState = remember { mutableStateOf(false) }
    val closeCheckState = remember { mutableStateOf(false) }
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val cursorForAvailability: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_STAFF} WHERE ${DatabaseHelper.COLUMN_ID}='$staffId'", null)

    if(cursorForAvailability.moveToFirst())
    {
        val trainingColIndex = cursorForAvailability.getColumnIndex(DatabaseHelper.COLUMN_TRAINING)
        val isTrained = cursorForAvailability.getString(trainingColIndex).lowercase()

        openCheckState.value = when(isTrained)
        {
            "opening" -> true
            "closing" -> false
            "both" -> true
            "neither" -> false
            else -> false
        }

        closeCheckState.value = when(isTrained)
        {
            "opening" -> false
            "closing" -> true
            "both" -> true
            "neither" -> false
            else -> false
        }
    }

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

