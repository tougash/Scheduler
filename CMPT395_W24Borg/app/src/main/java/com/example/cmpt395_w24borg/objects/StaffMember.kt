package com.example.cmpt395_w24borg.objects

import java.time.LocalDate

class StaffMember (fName:String, lName:String, id:Int, training: Training, phone:String, email:String){

    var availability = ArrayList<ShiftTimes>()
    var exception = ArrayList<LocalDate>()

    fun addAvailability(shift:ShiftTimes)
    {
        if(shift !in availability)
        {
            availability.add(shift)
        }
    }

    fun removeAvailability(shift: ShiftTimes)
    {
        if(shift in availability)
        {
            availability.remove(shift)
        }
    }
}