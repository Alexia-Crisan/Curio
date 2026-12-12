package com.example.curio.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Objects

sealed interface PickReason {
    data class Interest(val count: Int, val topicName: String) : PickReason
    data class Continue(val topicName: String) : PickReason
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

    fun pickTopic(
        date: LocalDate,
        themeId: String,
        topics: List<Topic>,
        topicCards: Map<String, List<String>>,
        signals: UserSignals,
    ): TopicPick {
        if (topics.isEmpty()) {
            return TopicPick("", PickReason.Rotation)
        }

        val isExploration = Math.floorMod(date.toEpochDay(), 7L) == 0L
        val candidateTopics = if (isExploration) {
            val neverShown = topics.filter { t -> !signals.shownTopicsByDate.values.contains(t.id) }
            neverShown.ifEmpty { topics }
        } else {
            topics
        }

        data class ScoredTopic(val topic: Topic, val score: Int, val reason: PickReason)

        val scored = candidateTopics.map { topic ->
            val topicId = topic.id
            val cards = topicCards[topicId].orEmpty()
            val started = cards.any { it in signals.completedIds }
            val allCompleted = cards.isNotEmpty() && cards.all { it in signals.completedIds }
            val unfinishedScore = if (started && !allCompleted) 3 else 0

            val savedCount = cards.count { it in signals.savedIds }
            val notedCount = cards.count { it in signals.notedIds }
            val detailCount = cards.count { it in signals.detailReadIds }
            val interestScore = minOf(6, 2 * savedCount + 2 * notedCount + 1 * detailCount)

            val neverShown = !signals.shownTopicsByDate.values.contains(topicId)
            val noveltyScore = if (neverShown) 2 else 0

            val isRecent = (1..3).any { d -> signals.shownTopicsByDate[date.minusDays(d.toLong())] == topicId }
            val recentScore = if (isRecent) -5 else 0

            val score = unfinishedScore + interestScore + noveltyScore + recentScore

            val reason = when {
                unfinishedScore > 0 -> PickReason.Continue(topic.title)
                interestScore > 0 -> PickReason.Interest(savedCount, topic.title)
                neverShown || noveltyScore > 0 -> PickReason.NewTopic
                else -> PickReason.Rotation
            }

            ScoredTopic(topic, score, reason)
        }

        val best = scored.maxWithOrNull(
            compareBy<ScoredTopic> { it.score }
                .thenBy { Objects.hash(date.toEpochDay(), it.topic.id) }
        ) ?: ScoredTopic(topics.first(), 0, PickReason.Rotation)

        return TopicPick(best.topic.id, best.reason)
    }

    fun reviewCard(
        date: LocalDate,
        signals: UserSignals,
        cards: Map<String, Discovery>,
        todaysTopicId: String? = null,
    ): ReviewPick? {
        val candidates = mutableListOf<ReviewPick>()

        val latestQuizzes = signals.quizAnswers.groupBy { it.discoveryId }
        for ((discoveryId, answers) in latestQuizzes) {
            val discovery = cards[discoveryId] ?: continue
            if (todaysTopicId != null && discovery.topicId == todaysTopicId) continue

            val incorrectAnswers = answers.filter { !it.correct }
            for (inc in incorrectAnswers) {
                val days = ChronoUnit.DAYS.between(inc.date, date)
                if (days == 1L || days == 3L || days == 7L) {
                    val answeredCorrectlyAfter = answers.any { it.correct && it.answeredAt > inc.answeredAt }
                    if (!answeredCorrectlyAfter) {
                        candidates.add(ReviewPick(discoveryId, ReviewReason.WrongQuiz(days.toInt())))
                        break
                    }
                }
            }
        }

        for (discoveryId in signals.detailReadIds) {
            val discovery = cards[discoveryId] ?: continue
            if (discovery.type != ContentType.KNOWLEDGE) continue
            if (todaysTopicId != null && discovery.topicId == todaysTopicId) continue

            val readDate = signals.detailReadDates[discoveryId]
            if (readDate != null) {
                val days = ChronoUnit.DAYS.between(readDate, date)
                if (days == 7L) {
                    candidates.add(ReviewPick(discoveryId, ReviewReason.DetailRead(7)))
                }
            }
        }

        return candidates.maxByOrNull {
            when (val r = it.reason) {
                is ReviewReason.WrongQuiz -> r.daysAgo
                is ReviewReason.DetailRead -> r.daysAgo
            }
        }
    }
}
