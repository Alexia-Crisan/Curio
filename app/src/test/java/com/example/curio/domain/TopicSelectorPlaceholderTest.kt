package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TopicSelectorPlaceholderTest {
    private val date = LocalDate.of(2026, 11, 12)
    private val ids = listOf("moon", "mars", "sun")

    @Test
    fun chooseModeWorks() {
        assertEquals("sun", TopicSelector.select(DailyMode.CHOOSE, date, "space", ids, storedChoice = "sun"))
        assertNull(TopicSelector.select(DailyMode.CHOOSE, date, "space", ids, storedChoice = null))
    }

    @Test
    fun guidedModeWorks() {
        assertEquals(TopicSelector.guided(date, ids), TopicSelector.select(DailyMode.GUIDED, date, "space", ids))
    }

    @Test
    fun surpriseModeWorks() {
        assertEquals(TopicSelector.surprise(date, "space", ids), TopicSelector.select(DailyMode.SURPRISE, date, "space", ids))
    }
}
