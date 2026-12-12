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
    val reasonStr: String? = null,
)

fun serializeReason(r: PickReason?): String? = when (r) {
    is PickReason.Interest -> "INTEREST:${r.count}:${r.topicName}"
    is PickReason.Continue -> "CONTINUE:${r.topicName}"
    PickReason.NewTopic -> "NEW_TOPIC"
    PickReason.Rotation -> "ROTATION"
    null -> null
}

fun deserializeReason(s: String?): PickReason? {
    if (s == null) return null
    val parts = s.split(":", limit = 3)
    return when (parts.getOrNull(0)) {
        "INTEREST" -> PickReason.Interest(parts.getOrNull(1)?.toIntOrNull() ?: 0, parts.getOrNull(2) ?: "")
        "CONTINUE" -> PickReason.Continue(parts.getOrNull(1) ?: "")
        "NEW_TOPIC" -> PickReason.NewTopic
        "ROTATION" -> PickReason.Rotation
        else -> null
    }
}

fun DayChoiceEntity.toDomain() = DayChoice(LocalDate.parse(date), themeId, topicId, DailyMode.valueOf(mode), deserializeReason(reasonStr))
fun DayChoice.toEntity() = DayChoiceEntity(date.toString(), themeId, topicId, mode.name, serializeReason(reason))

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
