package com.example.cmpt395_w24borg

import androidx.compose.material3.SelectableDates
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

// referenced from: https://stackoverflow.com/questions/77676317/how-to-disable-future-dates-in-android-compose-material3-datepicker
@androidx.compose.material3.ExperimentalMaterial3Api
object PastOrPresentSelectableDates: SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val selectedDate = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
        val currentMonth = YearMonth.now()
        return (selectedDate.year == currentMonth.year && selectedDate.month == currentMonth.month) &&
                !selectedDate.isBefore(LocalDate.now())
    }

    override fun isSelectableYear(year: Int): Boolean {
        return year <= LocalDate.now().year
    }
}