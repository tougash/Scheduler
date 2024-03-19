package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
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
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
                }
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
                            ) },
                        label = { Text(text = "Staff", color = MaterialTheme.colorScheme.secondary) },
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
                                color = Color(0xFF001D41)) },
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
            val coroutineScope = rememberCoroutineScope()
            val visibleMonth = rememberFirstMostVisibleMonth(state, viewportPercent = 90f)
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            val selection by remember { mutableStateOf<CalendarDay?>(null) }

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
            HorizontalCalendar(
                state = state,
                dayContent = {
                    day -> Day(
                        day = day,
                        isSelected = selection == day,
                        busyDays,
                        assignedShifts,
                        onClickedDay = { clickedDate ->
                        selectedDate = clickedDate.date
                        // Go to WeekdayAssignScreen with the selected date when a day is clicked
                        navController.navigate("${Screen.WeekdayAssignScreen.route}/${clickedDate.date}")
                        }
                    ) },
                monthHeader = {
                    DaysOfWeekTitle(daysOfWeek = daysOfWeek) // Use the title as month header
                },
                monthBody = { _, content ->
                    /*Row(modifier = Modifier.fillMaxHeight()) {
                        repeat(7) { index ->
                            // Create a dummy Day with a unique key to differentiate it from actual days
                            Day(
                                day = CalendarDay(LocalDate.MIN, DayPosition.OutDate),
                                isBusy = false,
                                isSelected = false,
                                assignedShifts,
                                onClickedDay = { *//* Handle click event if needed *//* })
                        }*/
                        Box(
                            modifier = Modifier.background(
                                Color.White
                            )
                        )
                        {
                            content()
                        }
                }
            )
        }
    }
}

@Composable
fun Day(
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
        || ((assignedTotal < 6 && isWeekday && busyDays.contains(day.date) && day.position == DayPosition.MonthDate))
    ) {
        missingShifts = true
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.9f) // This is important for square sizing!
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

        if (missingShifts) {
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
                tint = Color.Yellow,
                modifier = Modifier
                    .size(15.dp)
                    .padding(end = 2.dp)
                    .align(Alignment.TopStart)
            )
        }

        // draws the lines for the assigned shifts
        if ((day.position != DayPosition.OutDate) && (day.position != DayPosition.InDate)) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(vertical = 4.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (staff in assignedStaffOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .padding(horizontal = 8.dp)
                            .background(MaterialTheme.colorScheme.tertiary)
                    )
                }

                for (staff in assignedStaffClose) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .padding(horizontal = 8.dp)
                            .background(MaterialTheme.colorScheme.onTertiaryContainer)
                    )
                }

                for (staff in assignedStaffWknd) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .padding(horizontal = 8.dp)
                            .background(MaterialTheme.colorScheme.onTertiaryContainer)
                    )
                }
            }
        }
    }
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
    println("GetBusyDays function")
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