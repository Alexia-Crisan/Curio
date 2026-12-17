package com.example.curio.data.user

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "share_event")
data class ShareEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val discoveryId: String,
    val sharedAt: Long,
)
