package com.example.curio.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewCardRulesTest {
    private val source = Source("s", "https://example.org/a", "PD")
    private val today = LocalDate.of(2026, 12, 30)

    private fun card(id: String, topic: String, type: ContentType) =
        Discovery(id, "art", topic, type, id, body = "b", source = source)

    private val cards = (1..6).map { card("a$it", "A", if (it == 6) ContentType.QUIZ else ContentType.FACT) } +
        (1..6).map { card("b$it", "B", if (it == 6) ContentType.QUIZ else ContentType.FACT) } +
        card("bk", "B", ContentType.KNOWLEDGE)
    private val byId = cards.associateBy { it.id }

    private fun wrong(daysAgo: Long) = listOf(QuizAnswer("b6", today.minusDays(daysAgo), false, 1L))

    @Test
    fun wrongQuizCountsDaysFromTheAnswer() {
        val signals = UserSignals(quizAnswers = wrong(3), reviewShownDates = mapOf("b6" to listOf(today.minusDays(2))))
        assertEquals(ReviewReason.WrongQuiz(3), FeedRecommender.reviewCard(today, "A", signals, byId)?.reason)
    }

    @Test
    fun detailReadCountsDaysFromTheReading() {
        val signals = UserSignals(detailReadDates = mapOf("bk" to today.minusDays(7)))
        assertEquals(ReviewReason.DetailRead(7), FeedRecommender.reviewCard(today, "A", signals, byId)?.reason)
    }

    @Test
    fun todaysReviewCardStaysAfterItWasSeen() {
        val before = UserSignals(quizAnswers = wrong(1))
        val after = before.copy(reviewShownDates = mapOf("b6" to listOf(today)))
        assertEquals(
            FeedRecommender.reviewCard(today, "A", before, byId),
            FeedRecommender.reviewCard(today, "A", after, byId),
        )
    }

    @Test
    fun todaysReviewCardStaysAfterItWasAnswered() {
        val before = UserSignals(quizAnswers = wrong(1))
        for (correct in listOf(true, false)) {
            val after = before.copy(
                quizAnswers = before.quizAnswers + QuizAnswer("b6", today, correct, 2L),
                reviewShownDates = mapOf("b6" to listOf(today)),
            )
            assertEquals(
                FeedRecommender.reviewCard(today, "A", before, byId),
                FeedRecommender.reviewCard(today, "A", after, byId),
            )
        }
    }

    @Test
    fun aReviewCardOfTodaysTopicIsNotRepeated() {
        val items = FeedAssembler.assemble("B", cards.filter { it.id != "bk" }, reviewPick = ReviewPick("b6", ReviewReason.WrongQuiz(1)))
        assertEquals(listOf("b1", "b2", "b3", "b4", "b5", "b6"), items.map { it.discovery.id })
    }

    @Test
    fun aBonusEqualToTheReviewCardIsNotRepeated() {
        val items = FeedAssembler.assemble(
            "A", cards, bonus = listOf(byId.getValue("b6")), reviewPick = ReviewPick("b6", ReviewReason.WrongQuiz(1)),
        )
        assertEquals(1, items.count { it.discovery.id == "b6" })
    }
}
