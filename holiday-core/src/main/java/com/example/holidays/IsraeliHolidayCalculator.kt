package com.example.holidays

import com.kosherjava.zmanim.hebrewcalendar.JewishCalendar
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Year
import java.time.temporal.ChronoUnit

class IsraeliHolidayCalculator(
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    fun opportunitiesForNextTwoYears(options: HolidayOptions = HolidayOptions()): List<HolidayOpportunity> {
        val start = LocalDate.now(clock)
        return opportunitiesBetween(start, start.plusYears(2), options)
    }

    fun opportunitiesForYear(
        year: Int = Year.now(clock).value,
        options: HolidayOptions = HolidayOptions(),
    ): List<HolidayOpportunity> {
        return opportunitiesBetween(
            start = LocalDate.of(year, 1, 1),
            endInclusive = LocalDate.of(year, 12, 31),
            options = options,
        )
    }

    fun opportunitiesBetween(
        start: LocalDate,
        endInclusive: LocalDate,
        options: HolidayOptions = HolidayOptions(),
    ): List<HolidayOpportunity> {
        val holidayDays = holidayDaysBetween(
            start = start.minusDays(3),
            endInclusive = endInclusive.plusDays(3),
            includeCholHamoed = options.countCholHamoed,
        )

        return holidayDays.values
            .sortedBy { it.date }
            .chunkedByConsecutiveDate()
            .map { days -> days.withNearbyWeekends(options) }
            .filter { days -> days.any { it.date.isIsraeliWeekend() } }
            .map { days -> days.sortedBy { it.date }.toOpportunity() }
            .filter { !it.endDate.isBefore(start) && !it.startDate.isAfter(endInclusive) }
            .distinctBy { it.id }
    }

    private fun holidayDaysBetween(
        start: LocalDate,
        endInclusive: LocalDate,
        includeCholHamoed: Boolean,
    ): Map<LocalDate, CalendarDay> {
        val days = mutableMapOf<LocalDate, CalendarDay>()
        var date = start
        while (!date.isAfter(endInclusive)) {
            val jewishCalendar = jewishCalendarFor(date)
            val holidayName = jewishCalendar.nonWorkingHolidayName()

            if (holidayName != null) {
                days.putWithPriority(date, CalendarDay(date, holidayName, DayKind.Holiday))
            } else if (includeCholHamoed && jewishCalendar.isCholHamoed()) {
                days.putWithPriority(date, CalendarDay(date, jewishCalendar.holidayName(), DayKind.CholHamoed))
            }

            val tomorrowHolidayName = jewishCalendarFor(date.plusDays(1)).nonWorkingHolidayName()
            if (tomorrowHolidayName != null) {
                days.putWithPriority(date, CalendarDay(date, "ערב $tomorrowHolidayName", DayKind.HolidayEve))
            }

            date = date.plusDays(1)
        }
        return days
    }

    private fun List<CalendarDay>.withNearbyWeekends(options: HolidayOptions): List<CalendarDay> {
        val activeDays = associateByTo(linkedMapOf()) { it.date }
        val firstHolidayDate = first().date
        val lastHolidayDate = last().date
        val searchBridgeDays = if (options.countTwoDayBridge) 2 else if (options.countOneDayBridge) 1 else 0

        var date = firstHolidayDate.minusDays((searchBridgeDays + 3).toLong())
        val end = lastHolidayDate.plusDays((searchBridgeDays + 3).toLong())
        while (!date.isAfter(end)) {
            if (date.dayOfWeek == DayOfWeek.FRIDAY) {
                activeDays.addWeekendBlockIfCloseToHoliday(
                    weekendStart = date,
                    holidayStart = firstHolidayDate,
                    holidayEnd = lastHolidayDate,
                    options = options,
                )
            }
            date = date.plusDays(1)
        }

        return activeDays.values.toList()
    }

    private fun MutableMap<LocalDate, CalendarDay>.addWeekendBlockIfCloseToHoliday(
        weekendStart: LocalDate,
        holidayStart: LocalDate,
        holidayEnd: LocalDate,
        options: HolidayOptions,
    ) {
        val weekendEnd = weekendStart.plusDays(1)
        val gapSize = when {
            weekendEnd.isBefore(holidayStart) -> ChronoUnit.DAYS.between(weekendEnd, holidayStart).toInt() - 1
            weekendStart.isAfter(holidayEnd) -> ChronoUnit.DAYS.between(holidayEnd, weekendStart).toInt() - 1
            else -> 0
        }
        val shouldInclude = gapSize == 0 ||
            (gapSize == 1 && options.countOneDayBridge) ||
            (gapSize == 2 && options.countTwoDayBridge)

        if (!shouldInclude) return

        putIfAbsent(weekendStart, CalendarDay(weekendStart, "סוף שבוע", DayKind.Weekend))
        putIfAbsent(weekendEnd, CalendarDay(weekendEnd, "סוף שבוע", DayKind.Weekend))

        if (weekendEnd.isBefore(holidayStart)) {
            addBridgeRange(weekendEnd.plusDays(1), holidayStart.minusDays(1))
        } else if (weekendStart.isAfter(holidayEnd)) {
            addBridgeRange(holidayEnd.plusDays(1), weekendStart.minusDays(1))
        }
    }

    private fun MutableMap<LocalDate, CalendarDay>.addBridgeRange(start: LocalDate, endInclusive: LocalDate) {
        var date = start
        while (!date.isAfter(endInclusive)) {
            putIfAbsent(date, CalendarDay(date, "יום גשר", DayKind.Bridge))
            date = date.plusDays(1)
        }
    }

    private fun List<CalendarDay>.toOpportunity(): HolidayOpportunity {
        val start = first().date
        val end = last().date
        val title = asSequence()
            .filter { it.kind == DayKind.Holiday || it.kind == DayKind.CholHamoed }
            .map { it.label }
            .distinct()
            .joinToString(" + ")
            .ifBlank {
                first { it.kind == DayKind.HolidayEve }.label.removePrefix("ערב ")
            }

        return HolidayOpportunity(
            id = "${start}_$end",
            title = title,
            startDate = start,
            endDate = end,
            possibleVacationDays = size,
            days = this,
        )
    }

    private fun jewishCalendarFor(date: LocalDate): JewishCalendar {
        return JewishCalendar().apply {
            setInIsrael(true)
            setUseModernHolidays(true)
            setGregorianDate(date.year, date.monthValue - 1, date.dayOfMonth)
        }
    }
}

private fun MutableMap<LocalDate, CalendarDay>.putWithPriority(date: LocalDate, day: CalendarDay) {
    val existing = this[date]
    if (existing == null || day.kind.priority >= existing.kind.priority) {
        this[date] = day
    }
}

private val DayKind.priority: Int
    get() = when (this) {
        DayKind.Holiday -> 5
        DayKind.HolidayEve -> 4
        DayKind.CholHamoed -> 3
        DayKind.Weekend -> 2
        DayKind.Bridge -> 1
    }

private fun List<CalendarDay>.chunkedByConsecutiveDate(): List<List<CalendarDay>> {
    if (isEmpty()) return emptyList()

    val chunks = mutableListOf<MutableList<CalendarDay>>()
    for (day in this) {
        val currentChunk = chunks.lastOrNull()
        if (currentChunk == null || currentChunk.last().date.plusDays(1) != day.date) {
            chunks += mutableListOf(day)
        } else {
            currentChunk += day
        }
    }
    return chunks
}

private fun JewishCalendar.nonWorkingHolidayName(): String? {
    return when {
        isYomTovAssurBemelacha() -> holidayName()
        getYomTovIndex() == JewishCalendar.YOM_HAATZMAUT -> "יום העצמאות"
        else -> null
    }
}

private fun JewishCalendar.holidayName(): String {
    return when (getYomTovIndex()) {
        JewishCalendar.PESACH -> "פסח"
        JewishCalendar.CHOL_HAMOED_PESACH -> "חול המועד פסח"
        JewishCalendar.SHAVUOS -> "שבועות"
        JewishCalendar.ROSH_HASHANA -> "ראש השנה"
        JewishCalendar.YOM_KIPPUR -> "יום כיפור"
        JewishCalendar.SUCCOS -> "סוכות"
        JewishCalendar.CHOL_HAMOED_SUCCOS -> "חול המועד סוכות"
        JewishCalendar.HOSHANA_RABBA -> "הושענא רבה"
        JewishCalendar.SHEMINI_ATZERES -> "שמיני עצרת"
        JewishCalendar.SIMCHAS_TORAH -> "שמחת תורה"
        JewishCalendar.YOM_HAATZMAUT -> "יום העצמאות"
        else -> "חג"
    }
}

private fun LocalDate.isIsraeliWeekend(): Boolean {
    return dayOfWeek == DayOfWeek.FRIDAY || dayOfWeek == DayOfWeek.SATURDAY
}
