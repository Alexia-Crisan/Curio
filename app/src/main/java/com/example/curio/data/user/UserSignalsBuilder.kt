package com.example.curio.data.user

import com.example.curio.domain.QuizAnswer
import com.example.curio.domain.UserSignals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

object UserSignalsBuilder {
    suspend fun build(database: CurioDatabase): UserSignals = withContext(Dispatchers.IO) {
        val dayChoices = database.dayChoiceDao().getAll()
        val viewEvents = database.viewEventDao().getAll()
        val savedIds = database.savedDao().getIds().toSet()
        val notesList = database.savedDao().getNotes()
        val quizEntities = database.quizAnswerDao().all()

        val shownTopicsByDate = dayChoices.associate { LocalDate.parse(it.date) to it.topicId }
        val completedIds = viewEvents.filter { it.completed }.map { it.discoveryId }.toSet()
        val notedIds = notesList.filter { it.note.isNotBlank() }.map { it.discoveryId }.toSet()
        val detailReadDates = viewEvents
            .filter { it.detailDwellMs > 0 }
            .groupBy({ it.discoveryId }, { LocalDate.parse(it.date) })
            .mapValues { (_, dates) -> dates.min() }

        val quizAnswers = quizEntities.map {
            QuizAnswer(it.discoveryId, LocalDate.parse(it.date), it.correct, it.answeredAt)
        }

        val reviewShownDates = viewEvents
            .filter { it.source == "BONUS" || it.source == "REVIEW" }
            .groupBy(
                keySelector = { it.discoveryId },
                valueTransform = { LocalDate.parse(it.date) }
            )

        UserSignals(
            shownTopicsByDate = shownTopicsByDate,
            completedIds = completedIds,
            savedIds = savedIds,
            notedIds = notedIds,
            detailReadDates = detailReadDates,
            quizAnswers = quizAnswers,
            reviewShownDates = reviewShownDates,
        )
    }
}
