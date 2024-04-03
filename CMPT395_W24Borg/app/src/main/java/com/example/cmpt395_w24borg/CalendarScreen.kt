package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.font.FontWeight.Companion.Medium
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.Training
import com.kizitonwose.calendar.compose.CalendarLayoutInfo
import com.kizitonwose.calendar.compose.CalendarState
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.nextMonth
import com.kizitonwose.calendar.core.previousMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeParseException
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(navController: NavController) {

    val context = LocalContext.current
    var infoDialog by remember { mutableStateOf(false) }
    var missingStaffDialog by remember { mutableStateOf(false) }
    var weekOf: Pair<MutableList<LocalDate>, List<Int>>? by remember { mutableStateOf(null) }
    var monthToPrint: YearMonth? by remember { mutableStateOf(null)}

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color(0xFF001D41)
                ),
                title = {
                    Text(
                        text = "Schedule",
                        fontSize = 30.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            infoDialog = true
                        },
                        modifier = Modifier.padding(start = 5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = "Info",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .size(30.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val pdf = PDFMaker.makePdf(context,monthToPrint)
                            if(pdf) {Toast.makeText(context, "Schedule has been downloaded", Toast.LENGTH_LONG).show()}
                            else{Toast.makeText(context, "Error downloading Schedule", Toast.LENGTH_LONG).show()}
                        },
                        modifier = Modifier.padding(end = 5.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Download,
                            contentDescription = "Download",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .size(30.dp)
                        )
                    }
                },
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .height(55.dp)
            ) {
                BottomNavigation(
                    backgroundColor = Color.Transparent,
                    elevation = 0.dp
                ) {
                    BottomNavigationItem( // navigation to STAFF
                        icon = {
                            Icon(
                                Icons.Outlined.Groups,
                                contentDescription = "Staff",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        label = {
                            Text(
                                text = "Staff",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        },
                        selected = navController.currentDestination?.route == Screen.StaffListScreen.route,
                        enabled = true,
                        onClick = {
                            navController.navigate(Screen.StaffListScreen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!)
                                launchSingleTop = true
                            }
                        },
                        selectedContentColor = Color.Black
                    )
                    BottomNavigationItem( // navigation to SCHEDULE
                        icon = {
                            Icon(
                                Icons.Filled.CalendarMonth,
                                contentDescription = "Calendar",
                                tint = Color(0xFF001D41)
                            )
                        },
                        label = {
                            Text(
                                text = "Schedule",
                                color = Color(0xFF001D41)
                            )
                        },
                        selected = true,
                        enabled = false,
                        onClick = {
                            navController.navigate(Screen.CalendarScreen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding -> // shows the CALENDAR
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val currentMonth = remember { YearMonth.now() }
            val startMonth = remember { currentMonth.minusMonths(100) }
            val endMonth = remember { currentMonth.plusMonths(100) }
            val daysOfWeek = remember { daysOfWeek(firstDayOfWeek = DayOfWeek.SUNDAY) }

            val state = rememberCalendarState(
                startMonth = startMonth,
                endMonth = endMonth,
                firstVisibleMonth = currentMonth,
                firstDayOfWeek = daysOfWeek.first()
            )
            monthToPrint = state.firstVisibleMonth.yearMonth
            val coroutineScope = rememberCoroutineScope()
            val visibleMonth = rememberFirstMostVisibleMonth(state, viewportPercent = 90f)
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            val selection by remember { mutableStateOf<CalendarDay?>(null) }

            // A map with the format of: Map<MutableList<LocalDate>, List<Int>>
            // Each entry: [start date of that week/row, end date of that week/row], [staff ids who are not scheduled that week]
            val weeksAndUnscheduledStaff = notScheduledInWeeks(context, visibleMonth)
            // Prints the map for testing purposes/to see what it looks like
            weeksAndUnscheduledStaff.forEach { entry ->
                println("${entry.key} : ${entry.value}")
            }

            var assignedShifts = GetAssignedShifts(context)
            var busyDays = GetBusyDays(context)

            LaunchedEffect(Unit) {
                assignedShifts = withContext(Dispatchers.IO) {
                    GetAssignedShifts(context)
                }
                busyDays = withContext(Dispatchers.IO) {
                    GetBusyDays(context)
                }
            }

            // displays the current Month and Year and allows the user to change months
            SimpleCalendarTitle(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                currentMonth = visibleMonth.yearMonth,
                goToPrevious = {
                    coroutineScope.launch {
                        state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.previousMonth)
                    }
                },
                goToNext = {
                    coroutineScope.launch {
                        state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.nextMonth)
                    }
                },
            )
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // column for left side boxes
                    Box(
                        modifier = Modifier.width(48.dp)
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(24.dp))
                            weeksAndUnscheduledStaff.entries.forEach { (week, unscheduledStaff) ->
                                // displays a box on the left for each week
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .border(width = 1.dp, color = Color.White)
                                        .clickable(
                                            enabled = unscheduledStaff.isNotEmpty(),
                                            onClick = {
                                                weekOf = week to unscheduledStaff
                                                missingStaffDialog = true
                                            }
                                        )
                                ) {
                                    Column(modifier = Modifier.align(Alignment.Center)) {
                                        // displays red staff icon if unscheduled staff list is not empty
                                        if (unscheduledStaff.isNotEmpty()) {
                                            Icon(
                                                imageVector = Icons.Outlined.GroupAdd,
                                                contentDescription = "Staff",
                                                tint = Color.Red,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // HorizontalCalendar
                    HorizontalCalendar(
                        state = state,
                        dayContent = { day ->
                            Day(
                                context,
                                day = day,
                                isSelected = selection == day,
                                busyDays,
                                assignedShifts,
                                onClickedDay = { clickedDate ->
                                    selectedDate = clickedDate.date
                                    // Go to WeekdayAssignScreen with the selected date when a day is clicked
                                    navController.navigate("${Screen.WeekdayAssignScreen.route}/${clickedDate.date}")
                                }
                            )
                        },
                        monthHeader = {
                            DaysOfWeekTitle(daysOfWeek = daysOfWeek) // Use the title as month header
                        },
                        monthBody = { _, content ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                            ) {
                                content()
                            }
                        }
                    )
                }
            }
        }
        if (infoDialog) {
            InstructionDialog(
                onDismissRequest = { infoDialog = false },
                onConfirmation = { infoDialog = false })
        }

        if (missingStaffDialog) {
            Dialog(
                onDismissRequest = { missingStaffDialog = false }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(25.dp)
                    ) {
                        Text("Unscheduled Staff", fontWeight = Medium, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        weekOf?.let { (week, unscheduledStaff) ->
                            Text(
                                "${FormatDateForDisplay(week.first().toString())} to ${FormatDateForDisplay(week.last().toString())}",
                                fontSize = 18.sp,
                                fontWeight = Medium
                            )

                            // sorts the names alphabetically
                            val sortedStaffNames = unscheduledStaff.map { staffId ->
                                GetStaffNames(context, staffId)
                            }.sorted()

                            sortedStaffNames.forEach { prefName ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(prefName, fontSize = 16.sp)
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Please ensure these staff members are scheduled for at least one shift this week.", fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                missingStaffDialog = false
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Transparent
                                )
                            ) {
                            Text("OK", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Day(
    context: Context,
    day: CalendarDay,
    isSelected: Boolean = false,
    busyDays: Set<LocalDate>,
    assignedShifts: Map<LocalDate, List <Pair<Int, String>>>,
    onClickedDay: (CalendarDay) -> Unit
) {
    val shiftsForDay = assignedShifts[day.date] ?: emptyList()
    val assignedStaffOpen = shiftsForDay.filter { it.second == "open" }.map { it.first }
    val assignedStaffClose = shiftsForDay.filter { it.second == "close" }.map { it.first }
    val assignedStaffWknd = shiftsForDay.filter { it.second == "full" }.map { it.first }

    val assignedTotal = assignedStaffOpen.size + assignedStaffClose.size
    val assignedTotalWknd = assignedStaffWknd.size

    val isWeekday = day.date.dayOfWeek in DayOfWeek.MONDAY..DayOfWeek.FRIDAY
    val isWeekend =
        day.date.dayOfWeek == DayOfWeek.SATURDAY || day.date.dayOfWeek == DayOfWeek.SUNDAY

    var missingShifts = false

    // if it's a weekday and there are less than 4 employees assigned
    // OR if it's a weekend and there are less than 2 employees assigned
    if ((assignedTotal < 4 && isWeekday && day.position == DayPosition.MonthDate)
        || (assignedTotalWknd < 2 && isWeekend && day.position == DayPosition.MonthDate)
        || ((assignedTotal < 6 && isWeekday && busyDays.contains(day.date) && day.position == DayPosition.MonthDate)) ||
        ((assignedTotalWknd < 3 && isWeekend && busyDays.contains(day.date) && day.position == DayPosition.MonthDate))
    ) {
        missingShifts = true
    }

    // check for sufficient training for the day
    var openSufficient: Boolean = false
    var closeSufficient: Boolean = false
    var trainingSufficient:Boolean = false
    val dbHelper = DatabaseHelper(context)
    if (isWeekday) {

            for (staffId in assignedStaffOpen) {
                val training = getTrainingFromID(dbHelper, staffId)
                if (training == Training.OPENING || training == Training.BOTH) {
                    openSufficient = true
                    break
                }
            }

            for (staffId in assignedStaffClose) {
                val training = getTrainingFromID(dbHelper, staffId)
                if (training == Training.CLOSING || training == Training.BOTH) {
                    closeSufficient = true
                    break
                }
            }

            if (openSufficient && closeSufficient){
                trainingSufficient = true
            }
    } else if (isWeekend) {
            for (staffId in assignedStaffWknd) {
                val training = getTrainingFromID(dbHelper, staffId)
                if (training == Training.BOTH) {
                    trainingSufficient = true
                    break
                }
            }

            // check for 1 trained for opening and 1 trained for closing
            for (staffId in assignedStaffWknd) {
                val training = getTrainingFromID(dbHelper, staffId)
                if (training == Training.OPENING) {
                    openSufficient = true
                } else if (training == Training.CLOSING) {
                    closeSufficient = true
                }
            }

            if (openSufficient && closeSufficient) {
                trainingSufficient = true
            }
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.8f) // This is important for square sizing!
            .height(70.dp)
            .padding(1.dp)
            .background(
                color = if (day.position == DayPosition.MonthDate) MaterialTheme.colorScheme.tertiaryContainer else Color.LightGray
            )
            .clickable(
                enabled = day.position == DayPosition.MonthDate,
                onClick = { onClickedDay(day) },
            )
    ) {
        val textColor = when (day.position) {
            DayPosition.MonthDate -> Color.Black
            DayPosition.InDate, DayPosition.OutDate -> Color.DarkGray
        }
        Text(
            text = day.date.dayOfMonth.toString(),
            color = textColor,
            fontSize = 12.sp,
            modifier = Modifier
                .padding(top = 3.dp)
                .align(Alignment.TopCenter)
        )

        if ((missingShifts || !trainingSufficient) && day.position == DayPosition.MonthDate) {
            Icon(
                Icons.Filled.ErrorOutline,
                contentDescription = "Error",
                tint = Color.Red,
                modifier = Modifier
                    .size(15.dp)
                    .padding(end = 2.dp)
                    .align(Alignment.TopEnd)
                )
            }

        if (busyDays.contains(day.date) && day.position == DayPosition.MonthDate) {
            Icon(
                Icons.Filled.Star,
                contentDescription = "Busy Day",
                tint = Color(0xFFFF9800),
                modifier = Modifier
                    .size(15.dp)
                    .padding(end = 2.dp)
                    .align(Alignment.TopStart)
            )
        }

        // draws the assigned shifts
        if ((day.position != DayPosition.OutDate) && (day.position != DayPosition.InDate)) {
            Box(
                modifier = Modifier
                    .aspectRatio(0.8f) // This is important for square sizing!
                    .height(70.dp)
                    .padding(5.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (staff in assignedStaffOpen) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(Color(0xFFE8C04B))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (staff in assignedStaffClose) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(Color(0xFF000080))
                            )
                        }

                        for (staff in assignedStaffWknd) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(MaterialTheme.colorScheme.onTertiaryContainer)
                            )
                        }
                    }
                }
            }
        }
    }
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

@Composable
private fun InstructionDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit) {

    val iconError = "inlineContentError"
    val iconStar = "inlineContentStar"

    val iconText = buildAnnotatedString {
        append("Days marked with a red alert (")
        appendInlineContent(iconError, "[iconError]")
        append(") indicate missing assigned shifts or insufficient training.")
        append("\n\nDays marked with a star (")
        appendInlineContent(iconStar, "[iconStar]")
        append(") indicate busy days.\n\nThe boxes on the left of the calendar will indicate if a staff member hasn't been assigned for the week.")
    }

    val inlineContent = mapOf(
        iconError to InlineTextContent(Placeholder(
            width = 18.sp,
            height = 18.sp,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom
        )
        ) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = "", tint = Color.Red)
        },
        iconStar to InlineTextContent(Placeholder(
            width = 18.sp,
            height = 18.sp,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextBottom
        )
        ) {
            Icon(Icons.Filled.Star, contentDescription = "", tint = Color(0xFFFF9800))
        }
    )

    AlertDialog(
        icon = {
            Icon(Icons.Outlined.Info, contentDescription = "Example Icon") },
        text = {
            Text(text = iconText,
                inlineContent = inlineContent,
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

// retrieves the busy days from the database
fun GetBusyDays(context: Context): Set<LocalDate> {
    val busyDays = mutableSetOf<LocalDate>()
    val dbHelper = DatabaseHelper(context)

    try {
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery(
            "SELECT ${DatabaseHelper.COLUMN_BUSY_DATE} FROM ${DatabaseHelper.TABLE_BUSY_DAYS}",
            null
        )

        if (cursor.moveToFirst()) {
            val columnIndexDate = cursor.getColumnIndex(DatabaseHelper.COLUMN_BUSY_DATE)
            while (!cursor.isAfterLast) {
                val dateString = cursor.getString(columnIndexDate)
                try {
                    val date = LocalDate.parse(dateString)
                    busyDays.add(date)
                } catch (e: DateTimeParseException) {
                    Log.e("GetBusyDays", "Error parsing date: $dateString", e)
                }
                cursor.moveToNext()
            }
        }

        cursor.close()
        db.close()
    } catch (e: SQLiteException) {
        Log.e("GetBusyDays", "Error retrieving busy days from database", e)
    }
    return busyDays
}

// retrieves the assigned shifts from the database
fun GetAssignedShifts(context: Context): Map<LocalDate, List<Pair<Int, String>>> {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase
    val shifts: MutableMap<LocalDate, MutableList<Pair<Int, String>>> = mutableMapOf()

    val cursorForShifts: Cursor = db.rawQuery(
        "SELECT ${DatabaseHelper.COLUMN_STAFF_ID}, ${DatabaseHelper.COLUMN_SHIFT_TIME}, ${DatabaseHelper.COLUMN_SHIFT_DATE} " +
                "FROM ${DatabaseHelper.TABLE_SHIFTS}",
        null
    )

    if (cursorForShifts.moveToFirst()) {
        val columnIndexStaffId = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID)
        val columnIndexShiftTime = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_TIME)
        val columnIndexShiftDate = cursorForShifts.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_DATE)

        while (!cursorForShifts.isAfterLast) {
            val staffId = cursorForShifts.getInt(columnIndexStaffId)
            val shiftTime = cursorForShifts.getString(columnIndexShiftTime)
            val dateString = cursorForShifts.getString(columnIndexShiftDate)
            val date = LocalDate.parse(dateString)

            // adds the staff ID and shift time to the list for the current date
            val pair = Pair(staffId, shiftTime)
            val shiftList = shifts.getOrPut(date) { mutableListOf() }
            shiftList.add(pair)

            cursorForShifts.moveToNext()
        }
    }

    cursorForShifts.close()

    return shifts
}

fun GetStaffNames(context: Context, staffId: Int): String {
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    val db = dbHelper.readableDatabase

    val cursor: Cursor = db.rawQuery(
        "SELECT ${DatabaseHelper.COLUMN_FIRST_NAME}, ${DatabaseHelper.COLUMN_PREFERRED_NAME}, ${DatabaseHelper.COLUMN_LAST_NAME} " +
                "FROM ${DatabaseHelper.TABLE_STAFF} WHERE ${DatabaseHelper.COLUMN_ID} = $staffId",
        null
    )

    var staffName = ""

    if (cursor.moveToFirst()) {
        val columnIndexFirstName = cursor.getColumnIndex(DatabaseHelper.COLUMN_FIRST_NAME)
        val columnIndexPreferredName = cursor.getColumnIndex(DatabaseHelper.COLUMN_PREFERRED_NAME)
        val columnIndexLastName = cursor.getColumnIndex(DatabaseHelper.COLUMN_LAST_NAME)

        val firstName = cursor.getString(columnIndexFirstName)
        val preferredName = cursor.getString(columnIndexPreferredName)
        val lastName = cursor.getString(columnIndexLastName)

        staffName = "$preferredName"
    }

    cursor.close()
    db.close()

    return staffName
}

@Composable
fun DaysOfWeekTitle(daysOfWeek: List<DayOfWeek>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                text = dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun SimpleCalendarTitle(
    modifier: Modifier,
    currentMonth: YearMonth,
    goToPrevious: () -> Unit,
    goToNext: () -> Unit,
) {
    Row(
        modifier = modifier.height(40.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarNavigationIcon(
            icon = painterResource(id = R.drawable.ic_chevron_left),
            contentDescription = "Previous",
            onClick = goToPrevious,
        )
        Text(
            modifier = Modifier
                .weight(1f)
                .testTag("MonthTitle"),
            text = currentMonth.displayText(),
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
        )
        CalendarNavigationIcon(
            icon = painterResource(id = R.drawable.ic_chevron_right),
            contentDescription = "Next",
            onClick = goToNext,
        )
    }
}

fun Month.displayText(short: Boolean = true): String {
    val style = if (short) TextStyle.SHORT else TextStyle.FULL
    return getDisplayName(style, Locale.ENGLISH)
}

fun YearMonth.displayText(short: Boolean = false): String {
    return "${this.month.displayText(short = short)} ${this.year}"
}

@Composable
private fun CalendarNavigationIcon(
    icon: Painter,
    contentDescription: String,
    onClick: () -> Unit,
) = Box(
    modifier = Modifier
        .fillMaxHeight()
        .aspectRatio(1f)
        .clip(shape = CircleShape)
        .clickable(role = Role.Button, onClick = onClick),
) {
    Icon(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp)
            .align(Alignment.Center),
        painter = icon,
        contentDescription = contentDescription,
    )
}

@Composable
fun rememberFirstMostVisibleMonth(
    state: CalendarState,
    viewportPercent: Float = 50f,
): CalendarMonth {
    val visibleMonth = remember(state) { mutableStateOf(state.firstVisibleMonth) }
    LaunchedEffect(state) {
        snapshotFlow { state.layoutInfo.firstMostVisibleMonth(viewportPercent) }
            .filterNotNull()
            .collect { month -> visibleMonth.value = month }
    }
    return visibleMonth.value
}

private fun CalendarLayoutInfo.firstMostVisibleMonth(viewportPercent: Float = 50f): CalendarMonth? {
    return if (visibleMonthsInfo.isEmpty()) {
        null
    } else {
        val viewportSize = (viewportEndOffset + viewportStartOffset) * viewportPercent / 100f
        visibleMonthsInfo.firstOrNull { itemInfo ->
            if (itemInfo.offset < 0) {
                itemInfo.offset + itemInfo.size >= viewportSize
            } else {
                itemInfo.size - itemInfo.offset >= viewportSize
            }
        }?.month
    }
}

private fun notScheduledInWeeks(context: Context, visibleMonth: CalendarMonth): Map<MutableList<LocalDate>, List<Int>> {
    val dbHelper = DatabaseHelper(context)
    val weeksAndUnscheduledStaff = mutableMapOf<MutableList<LocalDate>, List<Int>>()
    val db = dbHelper.readableDatabase
    // Separate month into rows (Sunday-Saturday)
    for (week in visibleMonth.weekDays) {
        val firstAndLastDayOfWeek = mutableListOf(week.first().date, week.last().date)
        val staffNotScheduled = mutableListOf<Int>()

        // Query to get staff members not scheduled in each week
        val cursor: Cursor = db.rawQuery(
            "SELECT * " +
                    "FROM ${DatabaseHelper.TABLE_STAFF} " +
                    "WHERE ${DatabaseHelper.COLUMN_STATUS} = 'active' AND " +
                    "${DatabaseHelper.COLUMN_ID} NOT IN " +
                    "(SELECT ${DatabaseHelper.COLUMN_STAFF_ID} FROM ${DatabaseHelper.TABLE_SHIFTS} WHERE ${DatabaseHelper.COLUMN_SHIFT_DATE}>='${week.first().date}' AND ${DatabaseHelper.COLUMN_SHIFT_DATE}<='${week.last().date}')",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val idColIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID)
                val id = cursor.getInt(idColIndex)
                staffNotScheduled.add(id)

            } while (cursor.moveToNext()) // Moves cursor to next row
        }

        // Add day range and unscheduled staff ids to Map
        weeksAndUnscheduledStaff.put(firstAndLastDayOfWeek, staffNotScheduled)
        cursor.close()
    }
    db.close()
    return weeksAndUnscheduledStaff
}

private fun FormatDateForDisplay(calendarDate: String): String? {
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.CANADA)
    val outputFormat = SimpleDateFormat("MMM d", Locale.CANADA)

    val date = inputFormat.parse(calendarDate)
    return date?.let { outputFormat.format(it) }
}