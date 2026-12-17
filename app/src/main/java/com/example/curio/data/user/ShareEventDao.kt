package com.example.curio.data.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShareEventDao {
    @Insert
    suspend fun insert(entity: ShareEventEntity): Long

    @Query("SELECT * FROM share_event")
    suspend fun getAll(): List<ShareEventEntity>

    @Query("SELECT * FROM share_event")
    fun observeAll(): Flow<List<ShareEventEntity>>

    @Query("DELETE FROM share_event")
    suspend fun deleteAll()
}
