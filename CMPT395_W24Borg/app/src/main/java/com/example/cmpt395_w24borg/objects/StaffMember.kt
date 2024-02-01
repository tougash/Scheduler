package com.example.cmpt395_w24borg.objects

import java.time.LocalDate

class StaffMember (fName:String, lName:String, pName:String, id:Int, training: Training, phone:String, email:String, status:String){

    var fName = fName
        set(value) {
            if(value !is String) {
                throw IllegalArgumentException("Name must be a String.")
            }
            field = value }
    var lName = lName
        set(value) {
            if(value !is String) {
                throw IllegalArgumentException("Name must be a String.")
            }
            field = value }
    var pName = pName
        set(value) {
            if(value !is String) {
                throw IllegalArgumentException("Name must be a String.")
            }
            field = value }

    var id = id
        set(value) {
            if(value !is Int) {
                throw IllegalArgumentException("Id must be an Integer.")
            }
            field = value }
    var training = training
        set(value) {
            if(value !is Training) {
                throw IllegalArgumentException("Training must be of type Training.")
            }
            field = value }
    var phone = phone
        set(value) {
            if(value !is String) {
                throw IllegalArgumentException("Phone must be a String.")
            }
            field = value }
    var email = email
        set(value) {
            if(value !is String) {
                throw IllegalArgumentException("Email must be a String.")
            }
            field = value }
    var status = status
    var availability = ArrayList<ShiftTimes>()
    var exceptions = ArrayList<Exception>()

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

    fun addException(exception: Exception)
    {
        if (exception !in exceptions)
        {
            exceptions.add(exception)
        }
    }

    fun removeException(exception: Exception)
    {
        if (exception in exceptions)
        {
            exceptions.remove(exception)
        }
    }
}