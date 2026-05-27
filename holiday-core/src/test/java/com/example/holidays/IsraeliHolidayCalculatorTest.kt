package com.example.holidays

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IsraeliHolidayCalculatorTest {
    @Test
    fun `includes sukkot chol hamoed opportunity`() {
        val opportunities = IsraeliHolidayCalculator().opportunitiesForYear(2026)

        assertTrue(
            actual = opportunities.any { it.title.contains("סוכות") || it.title.contains("חול המועד סוכות") },
            message = opportunities.joinToString(separator = "\n") { "${it.title}: ${it.startDate} - ${it.endDate}" },
        )
    }

    @Test
    fun `sukkot opportunity includes chol hamoed and shemini atzeret`() {
        val sukkot = IsraeliHolidayCalculator()
            .opportunitiesForYear(2026)
            .first { it.title.contains("סוכות") || it.title.contains("חול המועד סוכות") }

        assertTrue(sukkot.days.any { it.date == LocalDate.of(2026, 9, 27) && it.kind == DayKind.CholHamoed })
        assertTrue(sukkot.days.any { it.date == LocalDate.of(2026, 10, 3) && it.label == "שמיני עצרת" })
    }

    @Test
    fun `chol hamoed option does not change yom haatzmaut opportunity`() {
        for (year in 2026..2035) {
            val withCholHamoed = IsraeliHolidayCalculator()
                .opportunitiesForYear(year, HolidayOptions(countCholHamoed = true))
                .singleOrNull { it.title.contains("יום העצמאות") }
            val withoutCholHamoed = IsraeliHolidayCalculator()
                .opportunitiesForYear(year, HolidayOptions(countCholHamoed = false))
                .singleOrNull { it.title.contains("יום העצמאות") }

            assertEquals(
                expected = withoutCholHamoed?.days?.map { it.date to it.kind },
                actual = withCholHamoed?.days?.map { it.date to it.kind },
                message = "Unexpected Yom HaAtzmaut change in $year",
            )
        }
    }

    @Test
    fun `chol hamoed option does not change yom haatzmaut opportunity in two year range`() {
        val start = LocalDate.of(2026, 5, 25)
        val end = start.plusYears(2)
        val bridgeOptions = listOf(
            HolidayOptions(countOneDayBridge = false, countTwoDayBridge = false),
            HolidayOptions(countOneDayBridge = true, countTwoDayBridge = false),
            HolidayOptions(countOneDayBridge = false, countTwoDayBridge = true),
            HolidayOptions(countOneDayBridge = true, countTwoDayBridge = true),
        )

        for (options in bridgeOptions) {
            val withCholHamoed = IsraeliHolidayCalculator()
                .opportunitiesBetween(start, end, options.copy(countCholHamoed = true))
                .filter { it.title.contains("יום העצמאות") }
            val withoutCholHamoed = IsraeliHolidayCalculator()
                .opportunitiesBetween(start, end, options.copy(countCholHamoed = false))
                .filter { it.title.contains("יום העצמאות") }

            assertEquals(
                expected = withoutCholHamoed.map { it.days.map { day -> day.date to day.kind } },
                actual = withCholHamoed.map { it.days.map { day -> day.date to day.kind } },
                message = "Unexpected Yom HaAtzmaut change for $options",
            )
        }
    }
}
