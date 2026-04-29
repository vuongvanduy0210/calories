package com.example.calories.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import calories.composeapp.generated.resources.Res
import calories.composeapp.generated.resources.month_april
import calories.composeapp.generated.resources.month_august
import calories.composeapp.generated.resources.month_december
import calories.composeapp.generated.resources.month_february
import calories.composeapp.generated.resources.month_january
import calories.composeapp.generated.resources.month_july
import calories.composeapp.generated.resources.month_june
import calories.composeapp.generated.resources.month_march
import calories.composeapp.generated.resources.month_may
import calories.composeapp.generated.resources.month_november
import calories.composeapp.generated.resources.month_october
import calories.composeapp.generated.resources.month_september
import com.example.calories.theme.AppTheme
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

/**
 * Localizable month-name provider. Resolved against the active locale via Compose
 * Resources by default (see [rememberDefaultMonthFormatter]).
 */
typealias MonthFormatter = (Month) -> String

@Composable
fun rememberDefaultMonthFormatter(): MonthFormatter {
    val january = stringResource(Res.string.month_january)
    val february = stringResource(Res.string.month_february)
    val march = stringResource(Res.string.month_march)
    val april = stringResource(Res.string.month_april)
    val may = stringResource(Res.string.month_may)
    val june = stringResource(Res.string.month_june)
    val july = stringResource(Res.string.month_july)
    val august = stringResource(Res.string.month_august)
    val september = stringResource(Res.string.month_september)
    val october = stringResource(Res.string.month_october)
    val november = stringResource(Res.string.month_november)
    val december = stringResource(Res.string.month_december)
    return remember(
        january, february, march, april, may, june,
        july, august, september, october, november, december,
    ) {
        { month: Month ->
            when (month) {
                Month.JANUARY -> january
                Month.FEBRUARY -> february
                Month.MARCH -> march
                Month.APRIL -> april
                Month.MAY -> may
                Month.JUNE -> june
                Month.JULY -> july
                Month.AUGUST -> august
                Month.SEPTEMBER -> september
                Month.OCTOBER -> october
                Month.NOVEMBER -> november
                Month.DECEMBER -> december
            }
        }
    }
}

@Composable
fun DateWheelPicker(
    selectedDate: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    minYear: Int = 1900,
    maxYear: Int = currentSystemYear(),
    monthFormatter: MonthFormatter = rememberDefaultMonthFormatter(),
    style: WheelPickerStyle = WheelPickerStyle(
        textStyle = AppTheme.typography.body14Regular.copy(
            fontSize = 26.sp,
            color = Color(0xFF6B7588),
        ),
        selectedTextStyle = AppTheme.typography.body14Medium.copy(
            fontSize = 28.sp,
            color = AppTheme.colorScheme.buttonBackground,
        ),
    ),
    dayStyle: WheelPickerStyle = style,
    monthStyle: WheelPickerStyle = style.copy(horizontalAlignment = Alignment.CenterStart),
    yearStyle: WheelPickerStyle = style,
    columnSpacing: Dp = 8.dp,
) {
    require(maxYear >= minYear) { "maxYear ($maxYear) must be >= minYear ($minYear)" }

    val clampedDate = remember(selectedDate, minYear, maxYear) {
        clampDateToYearRange(selectedDate, minYear, maxYear)
    }

    var currentYear by remember(clampedDate) { mutableIntStateOf(clampedDate.year) }
    var currentMonth by remember(clampedDate) { mutableStateOf(clampedDate.month) }
    var currentDay by remember(clampedDate) { mutableIntStateOf(clampedDate.day) }

    val daysInMonth = remember(currentYear, currentMonth) {
        daysInMonth(currentYear, currentMonth)
    }

    // 1. Generate the list of days dynamically based on the current month/year
    val dayItems = remember(daysInMonth) {
        (1..daysInMonth).toList()
    }

    val months = remember { Month.entries.toList() }
    val formattedMonths = remember(monthFormatter) {
        months.map(monthFormatter)
    }

    val yearItems = remember(minYear, maxYear) {
        (minYear..maxYear).toList()
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(columnSpacing, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 2. Day Column: Use the dynamically generated list of days.
        // REMOVED the key(daysInMonth) block.
        WheelPicker(
            items = dayItems,
            initialIndex = (currentDay - 1).coerceIn(0, dayItems.lastIndex),
            style = dayStyle,
            displayText = { it.toString() },
            onValueChange = { _, newDay ->
                currentDay = newDay
                emitDate(currentYear, currentMonth, newDay, onDateChange)
            },
        )

        // Month column
        WheelPicker(
            items = months,
            initialIndex = currentMonth.number - 1,
            style = monthStyle,
            modifier = Modifier.weight(1f),
            displayText = { formattedMonths[it.number - 1] },
            onValueChange = { _, newMonth ->
                if (newMonth != currentMonth) {
                    currentMonth = newMonth

                    // 3. Clamping logic: Only reduce the day if it exceeds the new month's max days.
                    val maxDay = daysInMonth(currentYear, newMonth)
                    if (currentDay > maxDay) {
                        currentDay = maxDay
                    }
                    // If going from Apr 30 -> May 31, currentDay remains 30.
                    emitDate(currentYear, newMonth, currentDay, onDateChange)
                }
            },
        )

        // Year column
        WheelPicker(
            items = yearItems,
            initialIndex = (currentYear - minYear).coerceIn(0, yearItems.lastIndex),
            style = yearStyle,
            displayText = { it.toString() },
            onValueChange = { _, newYear ->
                if (newYear != currentYear) {
                    currentYear = newYear

                    // 4. Clamping logic: Handle leap year transitions (Feb 29 -> Feb 28)
                    val maxDay = daysInMonth(newYear, currentMonth)
                    if (currentDay > maxDay) {
                        currentDay = maxDay
                    }
                    emitDate(newYear, currentMonth, currentDay, onDateChange)
                }
            },
        )
    }
}

// ─── Helpers ───

private fun daysInMonth(year: Int, month: Month): Int = when (month) {
    Month.JANUARY, Month.MARCH, Month.MAY, Month.JULY,
    Month.AUGUST, Month.OCTOBER, Month.DECEMBER -> 31

    Month.APRIL, Month.JUNE, Month.SEPTEMBER, Month.NOVEMBER -> 30
    Month.FEBRUARY -> if (isLeapYear(year)) 29 else 28
}

private fun isLeapYear(year: Int): Boolean =
    year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun emitDate(
    year: Int,
    month: Month,
    day: Int,
    onDateChange: (LocalDate) -> Unit,
) {
    onDateChange(LocalDate(year, month, day))
}

private fun clampDateToYearRange(date: LocalDate, minYear: Int, maxYear: Int): LocalDate {
    val year = date.year.coerceIn(minYear, maxYear)
    val maxDay = daysInMonth(year, date.month)
    val day = date.day.coerceAtMost(maxDay)
    return if (year == date.year && day == date.day) date
    else LocalDate(year, date.month, day)
}

private fun currentSystemYear(): Int =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).year

// ==================== PREVIEW ====================

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
fun DateWheelPickerPreview() {
    var date by remember {
        mutableStateOf(LocalDate(year = 2024, month = Month.FEBRUARY, day = 29)) // Test leap year
    }

    AppTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        color = Color(0xFFF0F1F5),
                        shape = RoundedCornerShape(12.dp),
                    ),
            )

            DateWheelPicker(
                selectedDate = date,
                onDateChange = { date = it },
                modifier = Modifier.fillMaxWidth(),
                columnSpacing = 24.dp,
            )
        }
    }
}