package com.example.holidays

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HolidayApp()
                }
            }
        }
    }
}

@Composable
private fun HolidayApp() {
    val calculator = remember { IsraeliHolidayCalculator() }
    var options by remember { mutableStateOf(HolidayOptions()) }
    var selectedHoliday by remember { mutableStateOf<HolidayOpportunity?>(null) }
    val holidays = remember(options) { calculator.opportunitiesForNextTwoYears(options) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF8F6F1)) {
        if (selectedHoliday == null) {
            HolidayListScreen(
                holidays = holidays,
                options = options,
                onOptionsChange = { options = it },
                onHolidayClick = { selectedHoliday = it },
            )
        } else {
            HolidayCalendarScreen(
                holiday = selectedHoliday!!,
                onBack = { selectedHoliday = null },
            )
        }
    }
}

@Composable
private fun HolidayListScreen(
    holidays: List<HolidayOpportunity>,
    options: HolidayOptions,
    onOptionsChange: (HolidayOptions) -> Unit,
    onHolidayClick: (HolidayOpportunity) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "חופשות ליד סופי שבוע",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "מוצגים רק השנתיים הקרובות",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF666666),
            )
        }

        item {
            ControlsCard(options = options, onOptionsChange = onOptionsChange)
        }

        if (holidays.isEmpty()) {
            item {
                Text(
                    text = "לא נמצאו חגים מתאימים לפי ההגדרות הנוכחיות",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(top = 24.dp),
                )
            }
        } else {
            items(holidays, key = { it.id }) { holiday ->
                HolidayRow(holiday = holiday, onClick = { onHolidayClick(holiday) })
            }
        }
    }
}

@Composable
private fun ControlsCard(
    options: HolidayOptions,
    onOptionsChange: (HolidayOptions) -> Unit,
) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "אפשרויות חישוב",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            ToggleRow(
                text = "לספור חול המועד",
                checked = options.countCholHamoed,
                onCheckedChange = { onOptionsChange(options.copy(countCholHamoed = it)) },
            )
            ToggleRow(
                text = "לספור יום גשר אחד",
                checked = options.countOneDayBridge,
                onCheckedChange = { onOptionsChange(options.copy(countOneDayBridge = it)) },
            )
            ToggleRow(
                text = "לספור שני ימי גשר",
                checked = options.countTwoDayBridge,
                onCheckedChange = { onOptionsChange(options.copy(countTwoDayBridge = it)) },
            )
        }
    }
}

@Composable
private fun ToggleRow(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HolidayRow(
    holiday: HolidayOpportunity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = holiday.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = holiday.dateRangeText(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF666666),
                )
            }
            Text(
                text = "${holiday.possibleVacationDays} ימים",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF126B46),
            )
        }
    }
}

@Composable
private fun HolidayCalendarScreen(
    holiday: HolidayOpportunity,
    onBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(onClick = onBack) {
                Text("חזרה לרשימה")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = holiday.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${holiday.dateRangeText()} · ${holiday.possibleVacationDays} ימים",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF555555),
            )
        }

        item {
            Legend()
        }

        items(holiday.monthsInRange()) { month ->
            MonthCalendar(month = month, holiday = holiday)
        }
    }
}

@Composable
private fun Legend() {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(text = "מקרא", fontWeight = FontWeight.Bold)
            LegendItem("חג", DayKind.Holiday.color)
            LegendItem("ערב חג", DayKind.HolidayEve.color)
            LegendItem("חול המועד", DayKind.CholHamoed.color)
            LegendItem("סוף שבוע", DayKind.Weekend.color)
            LegendItem("יום גשר", DayKind.Bridge.color)
        }
    }
}

@Composable
private fun LegendItem(text: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .height(16.dp)
                .aspectRatio(1f)
                .background(color, RoundedCornerShape(4.dp)),
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun MonthCalendar(
    month: YearMonth,
    holiday: HolidayOpportunity,
) {
    val dayMap = holiday.days.associateBy { it.date }
    val firstDay = month.atDay(1)
    val leadingEmptyCells = firstDay.dayOfWeek.value % 7
    val cells = List<LocalDate?>(leadingEmptyCells) { null } +
        (1..month.lengthOfMonth()).map { month.atDay(it) }

    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${month.month.hebrewName()} ${month.year}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            WeekHeader()
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        CalendarCell(
                            date = date,
                            day = date?.let { dayMap[it] ?: weekendDay(it) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(7 - week.size) {
                        CalendarCell(date = null, day = null, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekHeader() {
    Row(modifier = Modifier.fillMaxWidth()) {
        listOf("א", "ב", "ג", "ד", "ה", "ו", "ש").forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF555555),
            )
        }
    }
}

@Composable
private fun CalendarCell(
    date: LocalDate?,
    day: CalendarDay?,
    modifier: Modifier = Modifier,
) {
    val background = day?.kind?.color ?: Color.Transparent
    val textColor = if (day == null) Color(0xFF222222) else Color.White

    Box(
        modifier = modifier
            .padding(2.dp)
            .aspectRatio(1f)
            .background(background, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (date != null) {
            Text(
                text = date.dayOfMonth.toString(),
                color = textColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (day != null) FontWeight.Bold else FontWeight.Normal,
            )
        }
    }
}

private fun weekendDay(date: LocalDate): CalendarDay? {
    return if (date.dayOfWeek == DayOfWeek.FRIDAY || date.dayOfWeek == DayOfWeek.SATURDAY) {
        CalendarDay(date, "סוף שבוע", DayKind.Weekend)
    } else {
        null
    }
}

private val DayKind.color: Color
    get() = when (this) {
        DayKind.Holiday -> Color(0xFFD84315)
        DayKind.HolidayEve -> Color(0xFFF9A825)
        DayKind.CholHamoed -> Color(0xFF7B1FA2)
        DayKind.Weekend -> Color(0xFF1976D2)
        DayKind.Bridge -> Color(0xFF607D8B)
    }

private fun HolidayOpportunity.dateRangeText(): String {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    return "${startDate.format(formatter)} - ${endDate.format(formatter)}"
}

private fun HolidayOpportunity.monthsInRange(): List<YearMonth> {
    val months = mutableListOf<YearMonth>()
    var month = YearMonth.from(startDate)
    val lastMonth = YearMonth.from(endDate)
    while (!month.isAfter(lastMonth)) {
        months += month
        month = month.plusMonths(1)
    }
    return months
}

private fun java.time.Month.hebrewName(): String {
    return when (this) {
        java.time.Month.JANUARY -> "ינואר"
        java.time.Month.FEBRUARY -> "פברואר"
        java.time.Month.MARCH -> "מרץ"
        java.time.Month.APRIL -> "אפריל"
        java.time.Month.MAY -> "מאי"
        java.time.Month.JUNE -> "יוני"
        java.time.Month.JULY -> "יולי"
        java.time.Month.AUGUST -> "אוגוסט"
        java.time.Month.SEPTEMBER -> "ספטמבר"
        java.time.Month.OCTOBER -> "אוקטובר"
        java.time.Month.NOVEMBER -> "נובמבר"
        java.time.Month.DECEMBER -> "דצמבר"
    }
}
