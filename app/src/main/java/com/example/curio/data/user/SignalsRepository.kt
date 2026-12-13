package com.example.curio.data.user

import com.example.curio.domain.UserSignals
import java.time.LocalDate

open class SignalsRepository(private val database: CurioDatabase? = null) {
    open suspend fun signals(): UserSignals {
        if (database == null) return UserSignals()
        return UserSignalsBuilder.build(database)
    }

    open suspend fun recordQuizAnswer(discoveryId: String, date: LocalDate, correct: Boolean) {
        database?.quizAnswerDao()?.upsert(
            QuizAnswerEntity(discoveryId, date.toString(), correct, System.currentTimeMillis())
        )
    }
}

object NoOpSignalsRepository : SignalsRepository() {
    override suspend fun signals(): UserSignals = UserSignals()
    override suspend fun recordQuizAnswer(discoveryId: String, date: LocalDate, correct: Boolean) {}
}
