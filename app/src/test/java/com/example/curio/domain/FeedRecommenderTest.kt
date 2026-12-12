package com.example.curio.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FeedRecommenderTest {
    private val date = LocalDate.of(2026, 11, 19) // 2026-11-19 is divisible by 7 (20776)
    private val topics = listOf(
        Topic("t1", "space", "Mars"),
        Topic("t2", "space", "Moon"),
        Topic("t3", "space", "Sun"),
        Topic("t4", "space", "Venus"),
        Topic("t5", "space", "Jupiter"),
        Topic("t6", "space", "Saturn"),
        Topic("t7", "space", "Comets"),
    )
    private val topicCards = topics.associate { it.id to listOf("${it.id}.1", "${it.id}.2") }

    @Test
    fun unfinishedTopicWins() {
        val signals = UserSignals(
            completedIds = setOf("t1.1"),
            savedIds = emptySet(),
        )
        val pick = FeedRecommender.pickTopic(date, "space", topics, topicCards, signals)
        assertEquals("t1", pick.topicId)
        assertTrue(pick.reason is PickReason.Continue)
    }

    @Test
    fun interestRaisesTopic() {
        val signals = UserSignals(
            savedIds = setOf("t3.1", "t3.2"),
        )
        val pick = FeedRecommender.pickTopic(date, "space", topics, topicCards, signals)
        assertEquals("t3", pick.topicId)
    }

    @Test
    fun recentTopicIsPenalized() {
        val signals = UserSignals(
            shownTopicsByDate = mapOf(date.minusDays(1) to "t1"),
            savedIds = setOf("t1.1", "t1.2"),
        )
        val pick = FeedRecommender.pickTopic(date, "space", topics, topicCards, signals)
        assertNotEquals("t1", pick.topicId)
    }

    @Test
    fun reviewCardDueSchedule() {
        val quizDiscoveryId = "q1"
        val cards = mapOf(quizDiscoveryId to Discovery(quizDiscoveryId, "space", "t1", ContentType.QUIZ, "Q", null, null, null, Source("N", "", "", "")))

        val signals1 = UserSignals(
            quizAnswers = listOf(QuizAnswer(quizDiscoveryId, date.minusDays(1), false, 1000L))
        )
        val rev1 = FeedRecommender.reviewCard(date, signals1, cards, todaysTopicId = "t2")
        assertNotNull(rev1)
        assertEquals(quizDiscoveryId, rev1?.discoveryId)

        val signals2 = UserSignals(
            quizAnswers = listOf(
                QuizAnswer(quizDiscoveryId, date.minusDays(1), false, 1000L),
                QuizAnswer(quizDiscoveryId, date, true, 2000L)
            )
        )
        val rev2 = FeedRecommender.reviewCard(date, signals2, cards, todaysTopicId = "t2")
        assertNull(rev2)
    }
}
