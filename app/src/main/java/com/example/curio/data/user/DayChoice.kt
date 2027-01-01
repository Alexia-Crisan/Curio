package com.example.curio.data.user

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import com.example.curio.domain.DailyMode
import com.example.curio.domain.DayChoice
import com.example.curio.domain.PickReason
import java.time.LocalDate

@Entity(tableName = "day_choice")
data class DayChoiceEntity(
    @PrimaryKey val date: String,
    val themeId: String,
    val topicId: String,
    val mode: String,
    val reason: String? = null,
)

fun DayChoiceEntity.toDomain(topicTitle: String = ""): DayChoice {
    val pickReason = when {
        reason == "CONTINUE" -> PickReason.Continue(topicTitle, topicId)
        reason?.startsWith("INTEREST:") == true -> {
            val parts = reason.split(":")
            PickReason.Interest(
                parts.getOrNull(1)?.toInt() ?: 0,
                parts.getOrNull(2)?.toInt() ?: 0,
                parts.getOrNull(3)?.toInt() ?: 0,
                topicTitle,
                topicId,
            )
        }
        reason == "NEW_TOPIC" -> PickReason.NewTopic
        reason == "ROTATION" -> PickReason.Rotation
        else -> null
    }
    return DayChoice(LocalDate.parse(date), themeId, topicId, DailyMode.valueOf(mode), pickReason)
}

fun DayChoice.toEntity(): DayChoiceEntity {
    val code = when (val r = reason) {
        is PickReason.Continue -> "CONTINUE"
        is PickReason.Interest -> "INTEREST:${r.saved}:${r.noted}:${r.read}"
        PickReason.NewTopic -> "NEW_TOPIC"
        PickReason.Rotation -> "ROTATION"
        null -> null
    }
    return DayChoiceEntity(date.toString(), themeId, topicId, mode.name, code)
}

@Dao
interface DayChoiceDao {
    @Query("SELECT * FROM day_choice WHERE date = :date")
    suspend fun find(date: String): DayChoiceEntity?

    @Upsert
    suspend fun upsert(entity: DayChoiceEntity)

    @Query("DELETE FROM day_choice WHERE date = :date")
    suspend fun delete(date: String)

    @Query("SELECT * FROM day_choice")
    fun observeAll(): Flow<List<DayChoiceEntity>>

    @Query("SELECT * FROM day_choice")
    suspend fun getAll(): List<DayChoiceEntity>

    @Query("DELETE FROM day_choice")
    suspend fun deleteAll()
}
