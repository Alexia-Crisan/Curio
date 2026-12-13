package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FeedAssemblerReviewTest {

    @Test
    fun reviewItemIsSeventhAndProgressIgnoresIt() {
        val dummySource = Source("src", "url", "lic", "attr")
        val discoveries = (1..10).map {
            Discovery(id = "d$it", themeId = "theme", subcategoryId = "t1", type = ContentType.FACT, title = "T$it", body = "B", mediaUrl = null, source = dummySource)
        }
        val reviewDisc = Discovery(id = "rev1", themeId = "theme", subcategoryId = "t2", type = ContentType.FACT, title = "Rev", body = "B", mediaUrl = null, source = dummySource)
        val reviewPick = ReviewPick("rev1", ReviewReason.WrongQuiz(1))

        val items = FeedAssembler.assemble(
            topicId = "t1",
            discoveries = discoveries,
            bonus = emptyList(),
            reviewPick = reviewPick,
            allDiscoveries = discoveries.associateBy { it.id } + mapOf("rev1" to reviewDisc),
        )

        assertEquals(7, items.size)
        assertEquals("rev1", items[6].discovery.id)
        assertEquals(ViewSource.REVIEW, items[6].source)

        val dayChoice = DayChoice(LocalDate.now(), "theme", "t1", DailyMode.GUIDED)
        val regularEvents = (0..5).map {
            ViewEvent("d${it + 1}", LocalDate.now(), 1000L, 2000L, completed = true, skipped = false, source = ViewSource.FEED, detailDwellMs = 0L)
        }
        val progressRegular = ProgressCalculator.dayProgress(dayChoice, regularEvents, TopicMembership.from(discoveries.take(DAILY_FEED_SIZE)))
        assertEquals(true, progressRegular.isComplete)

        val mixedEvents = (0..4).map {
            ViewEvent("d${it + 1}", LocalDate.now(), 1000L, 2000L, completed = true, skipped = false, source = ViewSource.FEED, detailDwellMs = 0L)
        } + listOf(
            ViewEvent("rev1", LocalDate.now(), 1000L, 2000L, completed = true, skipped = false, source = ViewSource.REVIEW, detailDwellMs = 0L)
        )
        val progressMixed = ProgressCalculator.dayProgress(dayChoice, mixedEvents, TopicMembership.from(discoveries.take(DAILY_FEED_SIZE) + reviewDisc))
        assertEquals(false, progressMixed.isComplete)
    }
}
