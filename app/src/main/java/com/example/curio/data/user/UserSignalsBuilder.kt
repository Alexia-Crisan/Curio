package com.example.curio.data.user

import com.example.curio.domain.UserSignals
import java.time.LocalDate

object UserSignalsBuilder {
    suspend fun build(db: CurioDatabase): UserSignals {
        val dayChoices = db.dayChoiceDao().getAll()
        val shownTopicsByDate = dayChoices.associate { LocalDate.parse(it.date) to it.topicId }

        val viewEvents = db.viewEventDao().getAll()
        val completedIds = viewEvents.filter { it.completed }.map { it.discoveryId }.toSet()
        val detailReads = viewEvents.filter { it.detailDwellMs > 0 || it.source == "DETAIL" }
        val detailReadIds = detailReads.map { it.discoveryId }.toSet()
        val detailReadDates = detailReads.associate { it.discoveryId to LocalDate.parse(it.date) }

        val savedIds = db.savedDao().getIds().toSet()
        val notedIds = db.savedDao().getNotedIds().toSet()

        val quizAnswerEntities = db.quizAnswerDao().getAll()
        val quizAnswers = quizAnswerEntities.map { it.toDomain() }

        return UserSignals(
            shownTopicsByDate = shownTopicsByDate,
            completedIds = completedIds,
            savedIds = savedIds,
            notedIds = notedIds,
            detailReadIds = detailReadIds,
            detailReadDates = detailReadDates,
            quizAnswers = quizAnswers,
        )
    }
}
