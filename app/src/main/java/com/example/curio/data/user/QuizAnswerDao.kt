package com.example.curio.data.user

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface QuizAnswerDao {
    @Upsert
    suspend fun upsert(entity: QuizAnswerEntity)

    @Query("SELECT * FROM quiz_answer")
    suspend fun getAll(): List<QuizAnswerEntity>

    @Query("DELETE FROM quiz_answer")
    suspend fun deleteAll()
}
