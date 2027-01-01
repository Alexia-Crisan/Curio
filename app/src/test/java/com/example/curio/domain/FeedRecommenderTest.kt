package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class FeedRecommenderTest {

    @Test
    fun explorationDayPicksNeverShownAndConsistent() {
        val topicIds = listOf("t1", "t2", "t3", "t4", "t5", "t6", "t7")
        val topics = topicIds.map { Topic(it, "theme", it) }
        val topicCards = topicIds.associateWith { tid ->
            listOf("${tid}_1")
        }

        var currentSignals = UserSignals()
        val day1 = LocalDate.of(2025, 1, 1)
        val pick1 = FeedRecommender.pickTopic(day1, topics, topicCards, currentSignals)
        val pick1Again = FeedRecommender.pickTopic(day1, topics, topicCards, currentSignals)
        assertEquals(pick1, pick1Again)

        val topicsSeen = mutableSetOf<String>()
        for (i in 0..6) {
            val day = day1.plusDays(i.toLong())
            val p = FeedRecommender.pickTopic(day, topics, topicCards, currentSignals)
            topicsSeen.add(p.topicId)
            currentSignals = currentSignals.copy(
                shownTopicsByDate = currentSignals.shownTopicsByDate + (day to p.topicId)
            )
        }
        assertEquals(7, topicsSeen.size)
    }

    @Test
    fun interestReasonCarriesSavedNotedRead() {
        val topics = listOf(Topic("t1", "theme", "Topic One"))
        val topicCards = mapOf("t1" to listOf("d1"))
        val signals = UserSignals(
            savedIds = setOf("d1"),
        )
        val pick = FeedRecommender.pickTopic(LocalDate.now(), topics, topicCards, signals)
        val reason = pick.reason as PickReason.Interest
        assertEquals(1, reason.saved)
        assertEquals("Topic One", reason.topicName)
    }

    @Test
    fun unfinishedTopicWins() {
        val topics = listOf(Topic("t1", "theme", "One"), Topic("t2", "theme", "Two"))
        val topicCards = mapOf("t1" to listOf("d1", "d2"), "t2" to listOf("d3"))
        val signals = UserSignals(completedIds = setOf("d1"))
        val pick = FeedRecommender.pickTopic(LocalDate.now(), topics, topicCards, signals)
        assertEquals("t1", pick.topicId)
        assertEquals(PickReason.Continue("One", "t1"), pick.reason)
    }

    @Test
    fun topicShownYesterdayIsNotPicked() {
        val topics = listOf(Topic("t1", "theme", "One"), Topic("t2", "theme", "Two"))
        val topicCards = mapOf("t1" to listOf("d1"), "t2" to listOf("d2"))
        val today = LocalDate.of(2025, 1, 2)
        val signals = UserSignals(shownTopicsByDate = mapOf(today.minusDays(1) to "t1"))
        val pick = FeedRecommender.pickTopic(today, topics, topicCards, signals)
        assertEquals("t2", pick.topicId)
    }
}
