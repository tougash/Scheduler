package com.example.cmpt395_w24borg

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.cmpt395_w24borg.objects.ShiftTimes
import com.example.cmpt395_w24borg.objects.StaffMember
import com.example.cmpt395_w24borg.objects.Training
import java.time.LocalDate

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "STAFF_SCHEDULING"
        const val DATABASE_VERSION = 27

        // STAFF table columns
        const val TABLE_STAFF = "STAFF"
        const val COLUMN_ID = "ID"
        const val COLUMN_LAST_NAME = "LAST_NAME"
        const val COLUMN_FIRST_NAME = "FIRST_NAME"
        const val COLUMN_PREFERRED_NAME = "PREFERRED_NAME"
        const val COLUMN_PHONE = "PHONE"
        const val COLUMN_EMAIL = "EMAIL"
        const val COLUMN_TRAINING = "TRAINING"
        const val COLUMN_STATUS = "STATUS"

        // SHIFTS table columns
        const val TABLE_SHIFTS = "SHIFTS"
        const val COLUMN_SHIFT_ID = "ID"
        const val COLUMN_STAFF_ID = "STAFF_ID"
        const val COLUMN_SHIFT_DATE = "DATE"
        const val COLUMN_SHIFT_TIME = "TIME"

        // AVAILABILITY_DAYS table columns
        const val TABLE_AVAILABILITY_DAYS = "AVAILABILITY_DAYS"
        const val COLUMN_AVAILABILITY_ID = "ID"
        const val COLUMN_AVAILABILITY_STAFF_ID = "STAFF_ID"
        const val COLUMN_SUN = "SUN"
        const val COLUMN_M_OPEN = "M_OPEN"
        const val COLUMN_M_CLOSE = "M_CLOSE"
        const val COLUMN_T_OPEN = "T_OPEN"
        const val COLUMN_T_CLOSE = "T_CLOSE"
        const val COLUMN_W_OPEN = "W_OPEN"
        const val COLUMN_W_CLOSE = "W_CLOSE"
        const val COLUMN_TH_OPEN = "TH_OPEN"
        const val COLUMN_TH_CLOSE = "TH_CLOSE"
        const val COLUMN_F_OPEN = "F_OPEN"
        const val COLUMN_F_CLOSE = "F_CLOSE"
        const val COLUMN_SAT = "SAT"

        // AVAILABILITY_EXCEPTION table columns
        const val TABLE_AVAILABILITY_EXCEPTION = "AVAILABILITY_EXCEPTION"
        const val COLUMN_EXCEPTION_ID = "ID"
        const val COLUMN_EXCEPTION_STAFF_ID = "STAFF_ID"
        const val COLUMN_DATE = "DATE"

        // BUSY_DAYS table columns
        const val TABLE_BUSY_DAYS = "BUSY_DAYS"
        const val COLUMN_DAY_ID = "ID"
        const val COLUMN_BUSY_DATE = "BUSY_DATE"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val CREATE_STAFF_TABLE = (
                "CREATE TABLE $TABLE_STAFF ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$COLUMN_LAST_NAME TEXT, $COLUMN_FIRST_NAME TEXT, " +
                        "$COLUMN_PREFERRED_NAME TEXT, $COLUMN_PHONE TEXT, " +
                        "$COLUMN_EMAIL TEXT, $COLUMN_TRAINING TEXT, $COLUMN_STATUS TEXT)"
                )

        val CREATE_SHIFTS_TABLE = (
                "CREATE TABLE $TABLE_SHIFTS ($COLUMN_SHIFT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "$COLUMN_STAFF_ID INTEGER, $COLUMN_SHIFT_DATE TEXT, $COLUMN_SHIFT_TIME " +
                        "TEXT)"
                )

        val CREATE_AVAILABILITY_DAYS_TABLE = (
                "CREATE TABLE $TABLE_AVAILABILITY_DAYS ($COLUMN_AVAILABILITY_ID INTEGER PRIMARY" +
                        " KEY AUTOINCREMENT, $COLUMN_AVAILABILITY_STAFF_ID INTEGER, $COLUMN_SUN " +
                        "TEXT, $COLUMN_M_OPEN TEXT, $COLUMN_M_CLOSE TEXT, $COLUMN_T_OPEN TEXT, " +
                        "$COLUMN_T_CLOSE TEXT, $COLUMN_W_OPEN TEXT, $COLUMN_W_CLOSE TEXT, " +
                        "$COLUMN_TH_OPEN TEXT, $COLUMN_TH_CLOSE TEXT, $COLUMN_F_OPEN TEXT, " +
                        "$COLUMN_F_CLOSE TEXT, $COLUMN_SAT TEXT)"
                )

        val CREATE_AVAILABILITY_EXCEPTION_TABLE = (
                "CREATE TABLE $TABLE_AVAILABILITY_EXCEPTION ($COLUMN_EXCEPTION_ID INTEGER " +
                        "PRIMARY KEY AUTOINCREMENT, $COLUMN_EXCEPTION_STAFF_ID INTEGER, " +
                        "$COLUMN_DATE TEXT)"
                )

        val CREATE_BUSY_DAY_TABLE = (
                "CREATE TABLE $TABLE_BUSY_DAYS ($COLUMN_DAY_ID INTEGER " +
                        "PRIMARY KEY AUTOINCREMENT, $COLUMN_BUSY_DATE TEXT)"
                )

        // Execute the queries to create the tables
        db.execSQL(CREATE_STAFF_TABLE)
        db.execSQL(CREATE_SHIFTS_TABLE)
        db.execSQL(CREATE_AVAILABILITY_DAYS_TABLE)
        db.execSQL(CREATE_AVAILABILITY_EXCEPTION_TABLE)
        db.execSQL(CREATE_BUSY_DAY_TABLE)

        // Use a separate database instance for inserting initial data
        insertInitialData(db)
    }

    private fun insertInitialData(db: SQLiteDatabase) {
        // add employees for testing
        insertStaff(db, "Brown", "Sam", "Sam", "7805554545", "sam@email.com", "both", "active")
        insertStaff(db, "White","Emily", "Emily", "7807891234", "emily@email.com", "closing", "active")
        insertStaff(db, "Davis", "John", "Johnny", "7805556789", "john@email.com", "closing", "active")
        insertStaff(db, "Turner", "Alexander", "Alex", "7803339876", "alex@email.com", "opening", "active")
        insertStaff(db, "Robinson", "Mia", "Mia", "7808765432", "mia@email.com", "opening", "active")
        insertStaff(db, "Rodriguez", "Carlos", "Carlos", "7804441122", "carlos@email.com", "both", "active")
        insertStaff(db, "Smith", "Olivia", "Olivia", "7806668899", "olivia@email.com", "both", "active")
        insertStaff(db, "Lee", "Benjamin", "Benjamin","7808887777", "ben@email.com", "both", "active")
        insertStaff(db, "Johnson", "Sophie", "Sophie", "7805551234", "sophie@email.com", "none", "active")
        insertStaff(db, "Castle", "Adelaide", "Addie", "7806463669", "a_castle@email.web", "opening", "active")
        insertStaff(db, "Flay", "Susan", "Sue", "7808722056", "sueflay@email.net", "closing", "active")
        insertStaff(db, "Graves", "Doug", "Douglas", "7808401636", "d.graves@email.com", "opening", "inactive")
        insertStaff(db, "Pepper", "Zoltan", "Z", "7803760085", "zoltnpepper@email.web", "both", "inactive")
        insertStaff(db, "Anderson", "Michael", "Mike", "5551234567", "mike.anderson@email.com", "none", "active");
        insertStaff(db, "Gomez", "Maria", "Maria", "9876543210", "mia.gomez@email.org", "none", "active");
        insertStaff(db, "Walker", "Christopher", "Chris", "1239876543", "chris.walker@email.com", "both", "active");
        insertStaff(db, "Nguyen", "Jennifer", "Jen", "8765432109", "jen.nguyen@email.com", "both", "active");
        insertStaff(db, "Baker", "Jonathan", "Jon", "6547890123", "jon.baker@email.org", "both", "active");
        insertStaff(db, "Thompson", "Linda", "Linda", "7890123456", "lin.thompson@email.net", "both", "active");

        // add employee availability for testing
        insertAvailabilityDay(db, 1, "yes", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes")
        insertAvailabilityDay(db, 2, "no", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no")
        insertAvailabilityDay(db, 3, "no", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no")
        insertAvailabilityDay(db, 4, "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "no")
        insertAvailabilityDay(db, 5, "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "no")
        insertAvailabilityDay(db, 6, "no", "no", "no", "no", "no", "yes", "no", "yes", "yes", "yes", "yes", "no")
        insertAvailabilityDay(db, 7, "yes", "no", "yes", "yes", "no", "yes", "no", "no", "no", "yes", "no", "yes")
        insertAvailabilityDay(db, 8, "yes", "no", "yes", "no", "yes", "no", "no", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 9, "yes", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes")
        insertAvailabilityDay(db, 10, "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "no", "yes", "yes")
        insertAvailabilityDay(db, 11, "yes", "yes", "no", "yes", "yes", "yes", "no", "yes", "no", "yes", "no", "yes")
        insertAvailabilityDay(db, 12, "no", "no", "no", "no", "no", "no", "no", "no", "no", "no", "no", "no")
        insertAvailabilityDay(db, 13, "no", "no", "no", "no", "no", "no", "no", "no", "no", "no", "no", "no")
        insertAvailabilityDay(db, 14, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 15, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 16, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 17, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 18, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")
        insertAvailabilityDay(db, 19, "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes", "yes")

        insertBusyDay(db, "2024-03-14")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STAFF")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SHIFTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_AVAILABILITY_DAYS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_AVAILABILITY_EXCEPTION")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BUSY_DAYS")

        onCreate(db)
    }

    fun insertStaff(db: SQLiteDatabase, lastName: String, firstName: String, preferredName: String, phone:
    String, email: String, training: String, status: String) {
        val values = ContentValues().apply {
            put(COLUMN_LAST_NAME, lastName)
            put(COLUMN_FIRST_NAME, firstName)
            put(COLUMN_PREFERRED_NAME, preferredName)
            put(COLUMN_PHONE, phone)
            put(COLUMN_EMAIL, email)
            put(COLUMN_TRAINING, training)
            put(COLUMN_STATUS, status)
        }

        db.insert(TABLE_STAFF, null, values)
    }

    fun insertShift(db: SQLiteDatabase, staffId: Int, date: String, time: String) {
        // Only insert shift if it doesn't already exists
        if (!shiftExists(db, staffId, date, time)) {
            val values = ContentValues().apply {
                put(COLUMN_STAFF_ID, staffId)
                put(COLUMN_SHIFT_DATE, date)
                put(COLUMN_SHIFT_TIME, time)
            }
            db.insert(TABLE_SHIFTS, null, values)
        }
    }

    fun removeShift(db: SQLiteDatabase, staffId: Int, date: String, time: String) {
        // Only remove shift if it exists
        if (shiftExists(db, staffId, date, time)) {
            val whereClause = "$COLUMN_STAFF_ID = ? AND $COLUMN_SHIFT_DATE = ? AND $COLUMN_SHIFT_TIME = ?"
            val whereArgs = arrayOf(staffId.toString(), date, time)
            db.delete(TABLE_SHIFTS, whereClause, whereArgs)
        }
    }

    private fun shiftExists(db: SQLiteDatabase, staffId: Int, date: String, time: String): Boolean {
        val query = ("SELECT $COLUMN_SHIFT_ID FROM $TABLE_SHIFTS WHERE " +
                "$COLUMN_STAFF_ID = ? AND $COLUMN_SHIFT_DATE = ? AND $COLUMN_SHIFT_TIME = ?")

        val cursor = db.rawQuery(query, arrayOf(staffId.toString(), date, time))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // true if staff has an availability exception for the specified date
    fun hasAvailabilityException(db: SQLiteDatabase, staffId: String, selectedDate: String): Boolean {
        val query = ("SELECT * FROM $TABLE_AVAILABILITY_EXCEPTION WHERE $COLUMN_STAFF_ID = ? AND $COLUMN_DATE = ?")
        val cursor = db.rawQuery(query, arrayOf(staffId, selectedDate))
        val hasException = cursor.count > 0
        cursor.close()
        return hasException
    }

    // true if busy day has already been added for the specified date
    fun hasBusyDay(db: SQLiteDatabase, selectedDate: String): Boolean {
        val query = ("SELECT * FROM $TABLE_BUSY_DAYS WHERE $COLUMN_BUSY_DATE = ?")
        val cursor = db.rawQuery(query, arrayOf(selectedDate))
        val hasBusy = cursor.count > 0
        cursor.close()
        return hasBusy
    }

    fun insertBusyDay(db: SQLiteDatabase, date: String) {
        // check that the busy day has not already been added
        if (!hasBusyDay(db, date)) {
            val values = ContentValues().apply {
                put(COLUMN_BUSY_DATE, date)
            }
            db.insert(TABLE_BUSY_DAYS, null, values)
        }
    }

    fun removeBusyDay(db: SQLiteDatabase, date: String) {
        if (hasBusyDay(db, date)) {
            val whereClause = "$COLUMN_BUSY_DATE = ?"
            val whereArgs = arrayOf(date)
            db.delete(TABLE_BUSY_DAYS, whereClause, whereArgs)
        }
    }
    fun insertAvailabilityDay(db: SQLiteDatabase, staffId: Int, sun: String, mOpen: String, mClose: String, tOpen:
    String, tClose: String, wOpen: String, wClose: String, thOpen: String, thClose: String, fOpen:
                              String, fClose: String, sat: String) {
        val values = ContentValues().apply {
            put(COLUMN_AVAILABILITY_STAFF_ID, staffId)
            put(COLUMN_SUN, sun)
            put(COLUMN_M_OPEN, mOpen)
            put(COLUMN_M_CLOSE, mClose)
            put(COLUMN_T_OPEN, tOpen)
            put(COLUMN_T_CLOSE, tClose)
            put(COLUMN_W_OPEN, wOpen)
            put(COLUMN_W_CLOSE, wClose)
            put(COLUMN_TH_OPEN, thOpen)
            put(COLUMN_TH_CLOSE, thClose)
            put(COLUMN_F_OPEN, fOpen)
            put(COLUMN_F_CLOSE, fClose)
            put(COLUMN_SAT, sat)
        }

        db.insert(TABLE_AVAILABILITY_DAYS, null, values)
    }

    fun insertAvailabilityException(db: SQLiteDatabase, staffId: Int, date: String) {
        // check that the exception has not already been added
        if (!hasAvailabilityException(db, staffId.toString(), date)) {
            val values = ContentValues().apply {
                put(COLUMN_EXCEPTION_STAFF_ID, staffId)
                put(COLUMN_DATE, date)
            }
            db.insert(TABLE_AVAILABILITY_EXCEPTION, null, values)
        }
    }

    fun removeAvailabilityException(db: SQLiteDatabase, staffId: Int, date: String) {
        // check that row exists before removing it
        if (hasAvailabilityException(db, staffId.toString(), date)) {
            val whereClause = "$COLUMN_STAFF_ID = ? AND $COLUMN_SHIFT_DATE = ?"
            val whereArgs = arrayOf(staffId.toString(), date)
            db.delete(TABLE_AVAILABILITY_EXCEPTION, whereClause, whereArgs)
        }
    }

    fun readStaffTable(): List<StaffMember>? {
        val db = this.readableDatabase
        val cursorForStaff: Cursor = db.rawQuery("SELECT * FROM $TABLE_STAFF", null)
        var staffList: ArrayList<StaffMember> = ArrayList()

        // Get column index values
        val idColIndex = cursorForStaff.getColumnIndex(COLUMN_ID)
        val lastNameColIndex = cursorForStaff.getColumnIndex(COLUMN_LAST_NAME)
        val firstNameColIndex = cursorForStaff.getColumnIndex(COLUMN_FIRST_NAME)
        val preferredNameColIndex = cursorForStaff.getColumnIndex(COLUMN_PREFERRED_NAME)
        val phoneColIndex = cursorForStaff.getColumnIndex(COLUMN_PHONE)
        val emailColIndex = cursorForStaff.getColumnIndex(COLUMN_EMAIL)
        val trainingColIndex = cursorForStaff.getColumnIndex(COLUMN_TRAINING)
        val statusColIndex = cursorForStaff.getColumnIndex(COLUMN_STATUS)

        // Use the cursor to add data to the array list
        if (cursorForStaff.moveToFirst()) {
            do {
                val trainingString = cursorForStaff.getString(trainingColIndex)
                val trainingEnum: Training = when (trainingString) {
                    "none" -> Training.NONE
                    "opening" -> Training.OPENING
                    "closing" -> Training.CLOSING
                    "both" -> Training.BOTH
                    else -> Training.NONE // not sure what to put here
                }

                staffList.add(
                    StaffMember(
                        // Reads all columns and gets all details
                        cursorForStaff.getString(firstNameColIndex),
                        cursorForStaff.getString(lastNameColIndex),
                        cursorForStaff.getString(preferredNameColIndex),
                        cursorForStaff.getInt(idColIndex),
                        trainingEnum,
                        cursorForStaff.getString(phoneColIndex),
                        cursorForStaff.getString(emailColIndex),
                        cursorForStaff.getString(statusColIndex)
                    )
                )
                setAvailability(cursorForStaff.getInt(idColIndex), staffList)
            } while (cursorForStaff.moveToNext()) // Moves cursor to next row
        }
        cursorForStaff.close()
        db.close()

        var sortedStaffList: List<StaffMember> = ArrayList<StaffMember>()
        // Sort the staff list alphabetically starting with active staff
        val sortedActiveStaff = staffList.filter { it.status == "active" }
            .sortedBy { it.fName }
        val sortedInactiveStaff = staffList.filter { it.status == "inactive" }
            .sortedBy { it.fName }
        sortedStaffList = sortedActiveStaff + sortedInactiveStaff // Keep inactive staff at the end of the list

        return sortedStaffList
    }

    // Add staff member object availability
    fun setAvailability(staffId: Int, staffList: ArrayList<StaffMember>) {
        val db = this.readableDatabase
        val cursorForAvailability: Cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE_AVAILABILITY_DAYS} WHERE ${DatabaseHelper.COLUMN_AVAILABILITY_STAFF_ID}='$staffId'", null)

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

            val staffMemberToSet: StaffMember? = staffList.find { it.id == staffId }
            if (staffMemberToSet != null) {
                if (cursorForAvailability.getString(sunColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.SUN)
                }
                if (cursorForAvailability.getString(mOpenColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.M_OPEN)
                }
                if (cursorForAvailability.getString(mCloseColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.M_CLOSE)
                }
                if (cursorForAvailability.getString(tueOpenColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.T_OPEN)
                }
                if (cursorForAvailability.getString(tueCloseColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.T_CLOSE)
                }
                if (cursorForAvailability.getString(wOpenColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.W_OPEN)
                }
                if (cursorForAvailability.getString(wCloseColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.W_CLOSE)
                }
                if (cursorForAvailability.getString(thuOpenColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.TH_OPEN)
                }
                if (cursorForAvailability.getString(thuCloseColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.TH_CLOSE)
                }
                if (cursorForAvailability.getString(fOpenColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.F_OPEN)
                }
                if (cursorForAvailability.getString(fCloseColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.F_CLOSE)
                }
                if (cursorForAvailability.getString(satColIndex) == "yes") {
                    staffMemberToSet.addAvailability(ShiftTimes.SAT)
                }
            }
        }
        cursorForAvailability.close()
        db.close()
    }
}