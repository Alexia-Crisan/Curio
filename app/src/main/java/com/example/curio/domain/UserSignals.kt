package com.example.curio.domain

import java.time.LocalDate

data class UserSignals(
    val shownTopicsByDate: Map<LocalDate, String> = emptyMap(),
    val completedIds: Set<String> = emptySet(),
    val savedIds: Set<String> = emptySet(),
    val notedIds: Set<String> = emptySet(),
    val detailReadDates: Map<String, LocalDate> = emptyMap(),
    val quizAnswers: List<QuizAnswer> = emptyList(),
    val reviewShownDates: Map<String, List<LocalDate>> = emptyMap(),
)
