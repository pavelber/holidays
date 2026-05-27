package com.example.holidays

import java.time.LocalDate

data class HolidayOptions(
    val countCholHamoed: Boolean = true,
    val countOneDayBridge: Boolean = true,
    val countTwoDayBridge: Boolean = false,
)

enum class DayKind {
    Holiday,
    HolidayEve,
    CholHamoed,
    Weekend,
    Bridge,
}

data class CalendarDay(
    val date: LocalDate,
    val label: String,
    val kind: DayKind,
)

data class HolidayOpportunity(
    val id: String,
    val title: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val possibleVacationDays: Int,
    val days: List<CalendarDay>,
)
