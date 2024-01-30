package com.example.cmpt395_w24borg.objects

import java.time.LocalDate

class StaffMember (name:String, id:Int, training: Training, phone:String, email:String, status:String){

    var name = name
    var id = id
    var training = training
    var phone = phone
    var email = email
    var status = status
    var availability = ArrayList<ShiftTimes>()
    var exceptions = ArrayList<LocalDate>()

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

    fun addException(day:LocalDate)
    {
        if (day !in exceptions)
        {
            exceptions.add(day)
        }
    }
}