package com.example.curio.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DayStreakTest {
    private val today = LocalDate.of(2026, 11, 30)

    @Test
    fun emptySetGivesZero() {
        assertEquals(0, DayStreak.current(emptySet(), today))
    }

    @Test
    fun onlyTodayGivesOne() {
        assertEquals(1, DayStreak.current(setOf(today), today))
    }

    @Test
    fun consecutiveDaysGiveThree() {
        assertEquals(3, DayStreak.current(setOf(today, today.minusDays(1), today.minusDays(2)), today))
    }

    @Test
    fun gapBreaksStreak() {
        assertEquals(1, DayStreak.current(setOf(today, today.minusDays(3)), today))
    }

    @Test
    fun yesterdayOnlyGivesZero() {
        assertEquals(0, DayStreak.current(setOf(today.minusDays(1)), today))
    }
}
