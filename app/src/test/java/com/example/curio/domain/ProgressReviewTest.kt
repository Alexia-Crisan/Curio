package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ProgressReviewTest {

    @Test
    fun sixRegularDoneMakesDayCompleteAndReviewDoesNot() {
        val dummySource = Source("src", "url", "lic", "attr")
        val discoveries = (1..6).map {
            Discovery(id = "d$it", themeId = "theme", subcategoryId = "t1", type = ContentType.FACT, title = "T$it", body = "B", mediaUrl = null, source = dummySource)
        }
        val reviewDisc = Discovery(id = "rev1", themeId = "theme", subcategoryId = "t2", type = ContentType.FACT, title = "Rev", body = "B", mediaUrl = null, source = dummySource)

        val dayChoice = DayChoice(LocalDate.now(), "theme", "t1", DailyMode.GUIDED)
        val membership = TopicMembership.from(discoveries + reviewDisc)

        val regularEvents = discoveries.map {
            ViewEvent(it.id, LocalDate.now(), 1000L, 2000L, completed = true, skipped = false, source = ViewSource.FEED, detailDwellMs = 0L)
        }
        val progress6 = ProgressCalculator.dayProgress(dayChoice, regularEvents, membership)
        assertEquals(true, progress6.isComplete)

        val reviewEvent = ViewEvent("rev1", LocalDate.now(), 1000L, 2000L, completed = true, skipped = false, source = ViewSource.REVIEW, detailDwellMs = 0L)
        val progress5And1Review = ProgressCalculator.dayProgress(dayChoice, regularEvents.take(5) + reviewEvent, membership)
        assertEquals(false, progress5And1Review.isComplete)
    }
}
