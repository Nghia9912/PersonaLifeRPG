package com.personaliferpg.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class DayPeriod(
    val p5Label: String,
    val viLabel: String
) {
    MORNING("MORNING", "Buổi sáng"),
    AFTERNOON("AFTERNOON", "Buổi chiều"),
    EVENING("EVENING", "Buổi tối"),
    LATE_NIGHT("LATE NIGHT", "Đêm khuya");

    companion object {
        fun fromHour(hour: Int): DayPeriod = when (hour) {
            in 5..11 -> MORNING
            in 12..17 -> AFTERNOON
            in 18..21 -> EVENING
            else -> LATE_NIGHT
        }
    }
}

data class CalendarDisplayState(
    val monthNumber: Int,
    val dayOfMonth: Int,
    val weekdayShort: String,
    val weekdayVi: String,
    val isWeekend: Boolean,
    val period: DayPeriod,
    val daysUntilDeadline: Int? = null,
    val activePalaceName: String? = null
) {
    companion object {
        fun fromDateTime(
            now: LocalDateTime = LocalDateTime.now(),
            daysUntilDeadline: Int? = null,
            activePalaceName: String? = null
        ): CalendarDisplayState {
            val dow = now.dayOfWeek
            val shortEn = when (dow) {
                DayOfWeek.MONDAY -> "MON"
                DayOfWeek.TUESDAY -> "TUE"
                DayOfWeek.WEDNESDAY -> "WED"
                DayOfWeek.THURSDAY -> "THU"
                DayOfWeek.FRIDAY -> "FRI"
                DayOfWeek.SATURDAY -> "SAT"
                DayOfWeek.SUNDAY -> "SUN"
            }
            val viDow = when (dow) {
                DayOfWeek.MONDAY -> "Thứ 2"
                DayOfWeek.TUESDAY -> "Thứ 3"
                DayOfWeek.WEDNESDAY -> "Thứ 4"
                DayOfWeek.THURSDAY -> "Thứ 5"
                DayOfWeek.FRIDAY -> "Thứ 6"
                DayOfWeek.SATURDAY -> "Thứ 7"
                DayOfWeek.SUNDAY -> "Chủ nhật"
            }
            return CalendarDisplayState(
                monthNumber = now.monthValue,
                dayOfMonth = now.dayOfMonth,
                weekdayShort = shortEn,
                weekdayVi = viDow,
                isWeekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY,
                period = DayPeriod.fromHour(now.hour),
                daysUntilDeadline = daysUntilDeadline,
                activePalaceName = activePalaceName
            )
        }
    }
}
