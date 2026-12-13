package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReviewScheduleTest {

    @Test
    fun reviewDueScheduleAndRules() {
        val dummySource = Source("src", "url", "lic", "attr")
        val d1 = Discovery(
            id = "d1", themeId = "theme", subcategoryId = "t2", type = ContentType.QUIZ,
            title = "D1", body = "B", mediaUrl = null, source = dummySource
        )
        val d2 = Discovery(
            id = "d2", themeId = "theme", subcategoryId = "t2", type = ContentType.KNOWLEDGE,
            title = "D2", body = "B", mediaUrl = null, source = dummySource
        )
        val map = mapOf("d1" to d1, "d2" to d2)

        val wrongDate = LocalDate.of(2025, 1, 1)
        val signals = UserSignals(
            quizAnswers = listOf(QuizAnswer("d1", wrongDate, false, 1000L)),
            reviewShownDates = emptyMap(),
        )

        val pickDay1 = FeedRecommender.reviewCard(LocalDate.of(2025, 1, 2), "t1", signals, map)
        assertNotNull(pickDay1)
        assertEquals("d1", pickDay1?.discoveryId)

        val pickDay2 = FeedRecommender.reviewCard(LocalDate.of(2025, 1, 3), "t1", signals, map)
        assertNotNull(pickDay2)
        assertEquals("d1", pickDay2?.discoveryId)

        val signalsShown1 = signals.copy(
            reviewShownDates = mapOf("d1" to listOf(LocalDate.of(2025, 1, 2)))
        )
        val pickBeforeDay4 = FeedRecommender.reviewCard(LocalDate.of(2025, 1, 3), "t1", signalsShown1, map)
        assertNull(pickBeforeDay4)

        val pickDay4 = FeedRecommender.reviewCard(LocalDate.of(2025, 1, 4), "t1", signalsShown1, map)
        assertNotNull(pickDay4)
        assertEquals("d1", pickDay4?.discoveryId)
    }
}
