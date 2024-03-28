package com.example.cmpt395_w24borg

import android.content.Context
import android.database.Cursor
import android.os.Environment
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.style.TextAlign
import com.example.cmpt395_w24borg.DatabaseHelper
import com.example.cmpt395_w24borg.objects.StaffMember
import com.itextpdf.text.BaseColor
import com.itextpdf.text.Document
import com.itextpdf.text.Element
import com.itextpdf.text.Font
import com.itextpdf.text.FontFactory
import com.itextpdf.text.Paragraph
import com.itextpdf.text.PageSize
import com.itextpdf.text.Phrase
import com.itextpdf.text.pdf.*
import java.io.File
import java.io.FileOutputStream
import java.time.YearMonth

class PDFMaker {

    companion object {
        fun makePdf(context: Context, month: YearMonth?){
            if (month == null) {return}
            val shifts = formatShifts(context, month)
            val name = month.month.toString().lowercase().replaceFirstChar { it.uppercase() } + "_Schedule_" + month.year.toString() + ".pdf"
            val newFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),name)
            val result = newFile.createNewFile()
            if (result) {
                val pdfDoc = Document(PageSize.LETTER.rotate())
                PdfWriter.getInstance(pdfDoc, FileOutputStream(newFile))
                pdfDoc.open()
                var line = month.month.toString().lowercase().replaceFirstChar { it.uppercase() } + " " + month.year.toString()
                var text = Paragraph(Phrase(0f, line, FontFactory.getFont(FontFactory.TIMES_ROMAN, 20f, Font.BOLD, BaseColor(70, 130, 180))))
                line = "                                                    Training: Opening = O, Closing = C, Both = B, None = N\n"
                val legend = Paragraph(Phrase(0f, line, FontFactory.getFont(FontFactory.TIMES_ROMAN, 14f)))
                legend.alignment = Element.ALIGN_RIGHT
                val buffer = Paragraph(Phrase(10f, " "))
                pdfDoc.add(text)
                pdfDoc.add(legend)
                pdfDoc.add(buffer)
                text.leading = 10f
                text.alignment = Element.ALIGN_LEFT
                val calendar = PdfPTable(7)
                calendar.widthPercentage = 100f
                for (i in 1..(7*5)) {
                    if (i <= month.lengthOfMonth()){
                        text = Paragraph(Phrase(10f, "                       $i\n", FontFactory.getFont(FontFactory.TIMES_ROMAN, 14f, Font.BOLD, BaseColor(70, 130, 180))))
                        text.add(Phrase(10f, shifts[i], FontFactory.getFont(FontFactory.TIMES_ROMAN, 14f,BaseColor(0, 0, 0))))
                        calendar.addCell(text)
                    }
                    else{calendar.addCell("")}
                }
                pdfDoc.add(calendar)
                pdfDoc.close()
            }
        }

        fun formatShifts(context: Context, month: YearMonth): Array<String> {
            var days = Array<String>(month.lengthOfMonth() + 1){"Opening:\n"}
            for (i in days.indices)
            {
                if (i%7 == 0 || i == 6 || i == 13 || i == 20 || i == 27){days[i] = "Full:\n"}
            }
            val monthString = when {
                month.monthValue < 10 -> month.year.toString() + "-0" + month.monthValue.toString()
                else -> {month.year.toString() + "-" + month.monthValue.toString()}
            }
            val dbHelper: DatabaseHelper = DatabaseHelper(context)
            val staff = dbHelper.readStaffTable() ?: return days
            val cursorForMonth: Cursor =  dbHelper.readableDatabase.rawQuery("SELECT * FROM ${"SHIFTS"} WHERE ${"DATE"} LIKE '$monthString%' AND ${"TIME"} = '${"open"}'", null)
            val staffIdColIndex = cursorForMonth.getColumnIndex(DatabaseHelper.COLUMN_STAFF_ID)
            val dayColIndex = cursorForMonth.getColumnIndex(DatabaseHelper.COLUMN_SHIFT_DATE)
            var staffMember = staff[0]
            if(cursorForMonth.moveToFirst())
            {
                do {
                    var temp = ""
                    val staffId = cursorForMonth.getInt(staffIdColIndex)
                    for (member in staff)
                    {
                        if (member.id == staffId)
                        {
                            staffMember = member
                            break
                        }
                    }
                    temp += " - " + staffMember.pName + " (" + staffMember.training.toString().first() + ")\n"
                    val day = cursorForMonth.getString(dayColIndex).split("-")[2].toInt()
                    days[day] += temp
                } while (cursorForMonth.moveToNext())
            }
            cursorForMonth.close()
            val cursorForMonthClosing = dbHelper.readableDatabase.rawQuery("SELECT * FROM ${"SHIFTS"} WHERE ${"DATE"} LIKE '$monthString%' AND ${"TIME"} = '${"close"}'", null)

            for(i in days.indices){
                if (days[i] == "Opening:\n"){days[i] += "\n\n"}
                if (days[i] != "Full:\n"){days[i] += "Closing:\n"}
            }

            if(cursorForMonthClosing.moveToFirst())
            {
                do {
                    var temp = ""
                    val staffId = cursorForMonthClosing.getInt(staffIdColIndex)
                    for (member in staff)
                    {
                        if (member.id == staffId)
                        { staffMember = member
                            break
                        }
                    }
                    temp += " - " + staffMember.pName + " (" + staffMember.training.toString().first() + ")\n"
                    val day = cursorForMonthClosing.getString(dayColIndex).split("-")[2].toInt()
                    days[day] += temp
                } while (cursorForMonthClosing.moveToNext())
            }
            for(i in days.indices){
                if (days[i].endsWith("Closing:\n")){days[i] += "\n\n"}
            }

            cursorForMonthClosing.close()

            val cursorForMonthFull = dbHelper.readableDatabase.rawQuery("SELECT * FROM ${"SHIFTS"} WHERE ${"DATE"} LIKE '$monthString%' AND ${"TIME"} = '${"full"}'", null)
            if(cursorForMonthFull.moveToFirst())
            {
                do {
                    var temp = ""
                    val staffId = cursorForMonthFull.getInt(staffIdColIndex)
                    for (member in staff)
                    {
                        if (member.id == staffId)
                        { staffMember = member
                            break
                        }
                    }
                    temp += " - " + staffMember.pName + " (" + staffMember.training.toString().first() + ")\n"
                    val day = cursorForMonthFull.getString(dayColIndex).split("-")[2].toInt()
                    days[day] += temp
                } while (cursorForMonthFull.moveToNext())
            }
            cursorForMonthFull.close()

            return days
        }
    }
}