package com.example.cmpt395_w24borg.objects

import java.time.LocalDate

class Exception(day:LocalDate, time: ShiftTimes) {
    val day = day
    val time = time
    override fun equals(other: Any?): Boolean {
        if(other !is Exception)
        {
            return false
        }
        return ((other as Exception).day.equals(this.day) && (other as Exception).time.equals(this.time))
    }
}