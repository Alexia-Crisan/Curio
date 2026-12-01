package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ShakeBonusSelectorTest {
    private val date = LocalDate.of(2026, 10, 26)
    private val src = Source("n", "https://example.com", "CC0")

    private fun disc(id: String, theme: String, topic: String, type: ContentType = ContentType.FACT, bonus: Boolean = false) = Discovery(
        id = id, themeId = theme, subcategoryId = topic, type = type, title = id, source = src, bonus = bonus,
    )

    private val animalsT1 = (1..6).map { disc("a$it", "animals", "t1") }
    private val animalsT2 = (1..6).map { disc("b$it", "animals", "t2") }
    private val animalsT3 = (1..6).map { disc("c$it", "animals", "t3") }
    private val spaceU1 = (1..6).map { disc("s$it", "space", "u1") }

    private val animalsT1Bonus = (1..3).map { disc("a.b$it", "animals", "t1", bonus = true) }
    private val animalsT2Bonus = (1..3).map { disc("b.b$it", "animals", "t2", bonus = true) }

    private val content = animalsT1 + animalsT2 + animalsT3 + spaceU1 + animalsT1Bonus + animalsT2Bonus

    private fun ev(
        id: String,
        date: LocalDate = this.date,
        source: ViewSource = ViewSource.FEED,
        at: Long = 1_000,
    ) = ViewEvent(
        discoveryId = id,
        date = date,
        firstViewedAt = at,
        dwellMs = 3_000,
        completed = true,
        skipped = false,
        source = source,
        detailDwellMs = 0,
    )

    private fun select(
        events: Collection<ViewEvent> = emptyList(),
        maxPerDay: Int = 3,
        date: LocalDate = this.date,
        list: List<Discovery> = content,
        todayTopicId: String = "t1",
    ) = ShakeBonusSelector.select(date, "animals", todayTopicId, list, events, maxPerDay)

    @Test fun picksOnlySameTopicBonusCardsWhenPresent() {
        var d = date
        repeat(50) {
            val res = select(date = d, todayTopicId = "t1") as ShakeBonusSelector.Result.Found
            assertEquals("animals", res.discovery.themeId)
            assertEquals("t1", res.discovery.topicId)
            assertTrue(res.discovery.bonus)
            assertFalse(res.isRevisit)
            d = d.plusDays(1)
        }
    }

    @Test fun threeShakesGiveThreeDifferentSameTopicBonusCardsTheFourthReturnsCapReached() {
        val events = mutableListOf<ViewEvent>()
        val foundIds = mutableSetOf<String>()

        repeat(3) { i ->
            val res = select(events, todayTopicId = "t1") as ShakeBonusSelector.Result.Found
            foundIds.add(res.discovery.id)
            events.add(ev(res.discovery.id, date, source = ViewSource.BONUS, at = (i + 1) * 2000L))
        }

        assertEquals(3, foundIds.size)
        assertTrue(foundIds.all { it.startsWith("a.b") })

        val fourth = select(events, todayTopicId = "t1")
        assertTrue(fourth is ShakeBonusSelector.Result.CapReached)
    }

    @Test fun topicWithoutBonusCardsFallsBackToAnotherTopicOfTheSameThemeDailyCardsOnly() {
        val listWithoutT1Bonus = animalsT1 + animalsT2 + animalsT3 + animalsT2Bonus
        val res = select(list = listWithoutT1Bonus, todayTopicId = "t1") as ShakeBonusSelector.Result.Found

        assertEquals("animals", res.discovery.themeId)
        assertNotEquals("t1", res.discovery.topicId)
        assertFalse(res.discovery.bonus)
    }

    @Test fun sameTopicBonusCardsAllSeenOnEarlierDaysRevisitsOldestSameTopicOneNeverAnotherTopic() {
        val events = animalsT1Bonus.mapIndexed { idx, d -> ev(d.id, date.minusDays(5), at = (idx + 1) * 100L) }
        val res = select(events = events, todayTopicId = "t1") as ShakeBonusSelector.Result.Found

        assertEquals("a.b1", res.discovery.id)
        assertEquals("t1", res.discovery.topicId)
        assertTrue(res.discovery.bonus)
        assertTrue(res.isRevisit)
    }

    @Test fun sameInputsGiveTheSameCard() {
        val first = select()
        val second = select()
        assertEquals(first, second)
    }

    @Test fun defaultCapIsThree() {
        assertEquals(3, ShakeBonusSelector.MAX_BONUS_PER_DAY)
    }
}
