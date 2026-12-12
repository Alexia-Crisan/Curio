package com.example.curio.data.user

import androidx.room.Entity
import com.example.curio.domain.QuizAnswer
import java.time.LocalDate

@Entity(tableName = "quiz_answer", primaryKeys = ["discoveryId", "date"])
data class QuizAnswerEntity(
    val discoveryId: String,
    val date: String,
    val correct: Boolean,
    val answeredAt: Long,
)

fun QuizAnswerEntity.toDomain() = QuizAnswer(discoveryId, LocalDate.parse(date), correct, answeredAt)
fun QuizAnswer.toEntity() = QuizAnswerEntity(discoveryId, date.toString(), correct, answeredAt)
