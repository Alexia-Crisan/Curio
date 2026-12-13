package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TopicSelectorPlaceholderTest {
    private val date = LocalDate.of(2026, 11, 12)
    private val ids = listOf("moon", "mars", "sun")

    @Test
    fun guidedCanReturnTopicsOtherThanMars() {
        val result = TopicSelector.select(DailyMode.GUIDED, date, "space", ids)
        assertNotEquals("mars", result)
        assertEquals(TopicSelector.guided(date, ids), result)
    }

    @Test
    fun surpriseCanReturnTopicsOtherThanMars() {
        val result = TopicSelector.select(DailyMode.SURPRISE, date, "space", ids)
        assertNotEquals("mars", result)
        assertEquals(TopicSelector.surprise(date, "space", ids), result)
    }

    @Test
    fun chooseModeReturnsStoredChoice() {
        assertEquals("sun", TopicSelector.select(DailyMode.CHOOSE, date, "space", ids, storedChoice = "sun"))
        assertNull(TopicSelector.select(DailyMode.CHOOSE, date, "space", ids, storedChoice = null))
    }

    @Test
    fun anEmptyTopicListStillGivesNull() {
        assertNull(TopicSelector.select(DailyMode.GUIDED, date, "space", emptyList()))
    }
}
