package com.example.curio.data.user

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "quiz_answer", primaryKeys = ["discoveryId", "date"])
data class QuizAnswerEntity(
    val discoveryId: String,
    val date: String,
    val correct: Boolean,
    val answeredAt: Long,
)

@Dao
interface QuizAnswerDao {
    @Upsert
    suspend fun upsert(entity: QuizAnswerEntity)

    @Query("SELECT * FROM quiz_answer")
    suspend fun all(): List<QuizAnswerEntity>

    @Query("SELECT * FROM quiz_answer WHERE discoveryId = :id")
    suspend fun forDiscovery(id: String): List<QuizAnswerEntity>

    @Query("SELECT * FROM quiz_answer")
    fun observeAll(): Flow<List<QuizAnswerEntity>>

    @Query("DELETE FROM quiz_answer")
    suspend fun deleteAll()
}
