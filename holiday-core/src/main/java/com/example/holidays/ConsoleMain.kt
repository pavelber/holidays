package com.example.holidays

import java.time.Year
import java.time.format.DateTimeFormatter

fun main() {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    val year = Year.now().value
    val holidays = IsraeliHolidayCalculator().opportunitiesForYear(year)

    println("חגים סמוכים לסופי שבוע בשנת $year")
    holidays.forEach { holiday ->
        println(
            "${holiday.title}: " +
                "${holiday.startDate.format(formatter)} - ${holiday.endDate.format(formatter)}, " +
                "${holiday.possibleVacationDays} ימים",
        )
    }
}
