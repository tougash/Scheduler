package com.example.cmpt395_w24borg.objects

import java.time.LocalDate

class Shift (shift:ShiftTimes, worker1:StaffMember, worker2:StaffMember, time:LocalDate) {
    var worker3 = null
        set(value) {
            if (value !is StaffMember) {
                throw IllegalArgumentException("Worker must be of type StaffMember")
            }
            field = value
        }

    var shift = shift
        set(value) {
            if (value !is ShiftTimes) {
                throw IllegalArgumentException("Shift must be of type ShiftTime")
            }
            field = value
        }

    var worker1 = worker1
        set(value) {
            if (value !is StaffMember) {
                throw IllegalArgumentException("Worker must be of type StaffMember")
            }
            field = value
        }

    var worker2 = worker2
        set(value) {
            if (value !is StaffMember) {
                throw IllegalArgumentException("Worker must be of type StaffMember")
            }
            field = value
        }
    var time = time
}