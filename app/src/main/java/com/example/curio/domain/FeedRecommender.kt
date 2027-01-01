package com.example.curio.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.min

sealed interface PickReason {
    data class Interest(val saved: Int, val noted: Int, val read: Int, val topicName: String, val topicId: String? = null) : PickReason
    data class Continue(val topicName: String, val topicId: String? = null) : PickReason
    data object NewTopic : PickReason
    data object Rotation : PickReason
}

data class TopicPick(
    val topicId: String,
    val reason: PickReason,
)

sealed interface ReviewReason {
    data class WrongQuiz(val daysAgo: Int) : ReviewReason
    data class DetailRead(val daysAgo: Int) : ReviewReason
}

data class ReviewPick(
    val discoveryId: String,
    val reason: ReviewReason,
)

object FeedRecommender {

    fun fnv1aHash(str: String): Long {
        var hash = -3750763034367655515L
        val bytes = str.encodeToByteArray()
        for (b in bytes) {
            hash = hash xor (b.toLong() and 0xff)
            hash *= 1099511628211L
        }
        return hash
    }

    fun pickTopic(
        date: LocalDate,
        topics: List<Topic>,
        topicCards: Map<String, List<String>>,
        signals: UserSignals,
    ): TopicPick {
        if (topics.isEmpty()) return TopicPick("", PickReason.Rotation)

        val isExploration = Math.floorMod(date.toEpochDay(), 7) == 0
        val shownTopics = signals.shownTopicsByDate.values.toSet()
        val neverShownTopics = topics.filter { it.id !in shownTopics }

        val candidateTopics = if (isExploration && neverShownTopics.isNotEmpty()) {
            neverShownTopics
        } else {
            topics
        }

        val previousThreeDates = listOf(date.minusDays(1), date.minusDays(2), date.minusDays(3))
        val recentTopicIds = previousThreeDates.mapNotNull { signals.shownTopicsByDate[it] }.toSet()

        val scored = candidateTopics.map { topic ->
            val topicId = topic.id
            val topicName = topic.title
            val cardIds = topicCards[topicId].orEmpty()

            val completedCount = cardIds.count { it in signals.completedIds }
            val unfinished = completedCount > 0 && completedCount < cardIds.size
            val unfinishedScore = if (unfinished) 3 else 0

            val saved = cardIds.count { it in signals.savedIds }
            val noted = cardIds.count { it in signals.notedIds }
            val read = cardIds.count { signals.detailReadDates.containsKey(it) }
            val interestScore = min(6, 2 * saved + 2 * noted + 1 * read)

            val neverShown = topicId !in shownTopics
            val noveltyScore = if (neverShown) 2 else 0

            val recent = topicId in recentTopicIds
            val recentScore = if (recent) -5 else 0

            val totalScore = unfinishedScore + interestScore + noveltyScore + recentScore
            val tieHash = fnv1aHash("${date.toEpochDay()}:$topicId")

            val reason = when {
                unfinished -> PickReason.Continue(topicName, topicId)
                interestScore > 0 -> PickReason.Interest(saved, noted, read, topicName, topicId)
                neverShown -> PickReason.NewTopic
                else -> PickReason.Rotation
            }

            Triple(topic, totalScore, tieHash to reason)
        }

        val maxScore = scored.maxOf { it.second }
        val topCandidates = scored.filter { it.second == maxScore }
        val best = topCandidates.maxWithOrNull(compareBy({ it.third.first }, { it.first.id })) ?: scored.first()

        return TopicPick(best.first.id, best.third.second)
    }

    fun reviewCard(
        date: LocalDate,
        todaysTopicId: String,
        signals: UserSignals,
        cards: Map<String, Discovery>,
    ): ReviewPick? {
        val candidates = mutableListOf<Triple<String, LocalDate, ReviewReason>>().apply {
            // 1. Quizzes
            val quizByDiscovery = signals.quizAnswers.filter { it.date.isBefore(date) }.groupBy { it.discoveryId }
            for ((discoveryId, answers) in quizByDiscovery) {
                val card = cards[discoveryId] ?: continue
                if (card.topicId == todaysTopicId) continue
                if (card.type != ContentType.QUIZ) continue

                val sorted = answers.sortedBy { it.answeredAt }
                val lastWrong = sorted.lastOrNull { !it.correct } ?: continue
                val lastCorrect = sorted.lastOrNull { it.correct }
                if (lastCorrect != null && lastCorrect.answeredAt > lastWrong.answeredAt) {
                    continue
                }

                val wrongDate = lastWrong.date
                val steps = listOf(1L, 3L, 7L)
                var dueTodayDate: LocalDate? = null
                var isDone7 = false

                for (step in steps) {
                    val dueDate = wrongDate.plusDays(step)
                    val reviewDates = signals.reviewShownDates[discoveryId].orEmpty().filter { it.isBefore(date) }
                    val done = reviewDates.any { !it.isBefore(dueDate) }
                    if (step == 7L && done) {
                        isDone7 = true
                        break
                    }
                    if (!done) {
                        if (dueDate <= date) {
                            dueTodayDate = dueDate
                        }
                        break
                    }
                }

                if (isDone7) continue
                if (dueTodayDate != null) {
                    val daysAgo = ChronoUnit.DAYS.between(wrongDate, date).toInt()
                    add(Triple(discoveryId, dueTodayDate, ReviewReason.WrongQuiz(daysAgo)))
                }
            }

            // 2. Knowledge card read in detail
            for ((discoveryId, firstReadDate) in signals.detailReadDates) {
                val card = cards[discoveryId] ?: continue
                if (card.topicId == todaysTopicId) continue
                if (card.type != ContentType.KNOWLEDGE) continue

                val reviewDates = signals.reviewShownDates[discoveryId].orEmpty().filter { it.isBefore(date) }
                if (reviewDates.isNotEmpty()) continue

                val dueDate = firstReadDate.plusDays(7)
                if (dueDate <= date) {
                    val daysAgo = ChronoUnit.DAYS.between(firstReadDate, date).toInt()
                    add(Triple(discoveryId, dueDate, ReviewReason.DetailRead(daysAgo)))
                }
            }
        }

        // Most overdue first (oldest due date = earliest due date), ties by discoveryId (ascending)
        val best = candidates.sortedWith(compareBy<Triple<String, LocalDate, ReviewReason>> { it.second }.thenBy { it.first }).firstOrNull() ?: return null
        return ReviewPick(best.first, best.third)
    }
}
