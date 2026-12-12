package com.example.curio.domain

import java.time.LocalDate

data class QuizAnswer(
    val discoveryId: String,
    val date: LocalDate,
    val correct: Boolean,
    val answeredAt: Long,
)
