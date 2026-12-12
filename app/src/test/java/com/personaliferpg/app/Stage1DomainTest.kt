package com.personaliferpg.app

import com.personaliferpg.app.domain.engine.StarterCatalog
import com.personaliferpg.app.domain.engine.PalaceProgressEngine
import com.personaliferpg.app.domain.engine.StatFormula
import com.personaliferpg.app.domain.engine.TimeSlotValidator
import com.personaliferpg.app.domain.model.CalendarDisplayState
import com.personaliferpg.app.domain.model.DayPeriod
import com.personaliferpg.app.domain.model.SocialStatType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class Stage1DomainTest {

    @Test
    fun palaceProgress_isBasedOnCompletedSafeRoomsAndClamped() {
        assertEquals(0f, PalaceProgressEngine.progressPercent(0, 3), 0.0001f)
        assertEquals(50f, PalaceProgressEngine.progressPercent(1, 2), 0.0001f)
        assertEquals(100f, PalaceProgressEngine.progressPercent(8, 4), 0.0001f)
        assertEquals(0f, PalaceProgressEngine.progressPercent(1, 0), 0.0001f)
        assertEquals(0f, PalaceProgressEngine.progressPercent(-1, 4), 0.0001f)
    }

    @Test
    fun timeSlotValidator_requiresOneObjectiveAndPassCriteria() {
        assertEquals(
            "Objective chưa được nhập.",
            TimeSlotValidator.validate(1000, 2000, "", "Hoàn thành", 0)
        )
        assertEquals(
            "Pass Criteria chưa được công bố.",
            TimeSlotValidator.validate(1000, 2000, "Viết code", "", 0)
        )
    }

    @Test
    fun timeSlotValidator_rejectsInvalidTimeAndOverlap() {
        assertEquals(
            "Thời gian kết thúc phải sau thời gian bắt đầu.",
            TimeSlotValidator.validate(2000, 1000, "Viết code", "Build pass", 0)
        )
        assertEquals(
            "Khung giờ này chồng lên Time Slot đã có.",
            TimeSlotValidator.validate(1000, 2000, "Viết code", "Build pass", 1)
        )
        assertEquals(
            null,
            TimeSlotValidator.validate(1000, 2000, "Viết code", "Build pass", 0)
        )
    }

    @Test
    fun growthMultiplier_followsLinearHiddenMathFormula() {
        assertEquals(1.0, StatFormula.growthMultiplier(0.0), 0.0001)
        assertEquals(1.68, StatFormula.growthMultiplier(68.0), 0.0001)
        assertEquals(2.5, StatFormula.growthMultiplier(150.0), 0.0001)
        assertEquals(5.0, StatFormula.growthMultiplier(400.0), 0.0001)
    }

    @Test
    fun xpToVisualRank_clampsBetween1And5() {
        assertEquals(1.0f, StatFormula.xpToVisualRank(-20.0), 0.0001f)
        assertEquals(1.0f, StatFormula.xpToVisualRank(0.0), 0.0001f)
        assertEquals(3.25f, StatFormula.xpToVisualRank(225.0), 0.0001f)
        assertEquals(5.0f, StatFormula.xpToVisualRank(600.0), 0.0001f)
    }

    @Test
    fun visualToRankInt_resolvesExactThresholds() {
        assertEquals(1, StatFormula.visualToRankInt(1.0f))
        assertEquals(1, StatFormula.visualToRankInt(1.99f))
        assertEquals(2, StatFormula.visualToRankInt(2.0f))
        assertEquals(4, StatFormula.visualToRankInt(4.5f))
        assertEquals(5, StatFormula.visualToRankInt(5.0f))
    }

    @Test
    fun computeQuestDeltaXp_respectsBoundsAndMultipliers() {
        val delta = StatFormula.computeQuestDeltaXp(
            basePoints = 20.0,
            difficultyFactor = 1.5,
            qualityScore = 1.2,
            diminishingFactor = 0.8
        )
        assertEquals(28.8, delta, 0.0001)
    }

    @Test
    fun dayPeriod_mapsHoursCorrectly() {
        assertEquals(DayPeriod.MORNING, DayPeriod.fromHour(6))
        assertEquals(DayPeriod.AFTERNOON, DayPeriod.fromHour(14))
        assertEquals(DayPeriod.EVENING, DayPeriod.fromHour(19))
        assertEquals(DayPeriod.LATE_NIGHT, DayPeriod.fromHour(23))
        assertEquals(DayPeriod.LATE_NIGHT, DayPeriod.fromHour(2))
    }

    @Test
    fun calendarDisplayState_detectsWeekendAndFormatsWeekday() {
        val thursday = LocalDateTime.of(2026, 11, 26, 13, 15)
        val thursState = CalendarDisplayState.fromDateTime(thursday, daysUntilDeadline = 12, activePalaceName = "Test")
        assertEquals(11, thursState.monthNumber)
        assertEquals(26, thursState.dayOfMonth)
        assertEquals("THU", thursState.weekdayShort)
        assertFalse(thursState.isWeekend)
        assertEquals(DayPeriod.AFTERNOON, thursState.period)
        assertEquals(12, thursState.daysUntilDeadline)

        val sunday = LocalDateTime.of(2026, 11, 29, 20, 0)
        val sunState = CalendarDisplayState.fromDateTime(sunday)
        assertEquals("SUN", sunState.weekdayShort)
        assertTrue(sunState.isWeekend)
        assertEquals(DayPeriod.EVENING, sunState.period)
    }

    @Test
    fun starterCatalog_coversAllFiveSocialStats() {
        val coveredStats = StarterCatalog.starterActivities.map { it.primaryStat }.toSet()
        assertEquals(SocialStatType.entries.toSet(), coveredStats)
    }

    @Test
    fun starterCatalog_hasTwentyUniqueMementos() {
        val activities = StarterCatalog.starterActivities
        assertEquals(20, activities.size)
        assertEquals(activities.size, activities.map { it.id }.toSet().size)
    }
}
