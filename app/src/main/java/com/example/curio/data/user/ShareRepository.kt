package com.example.curio.data.user

import com.example.curio.domain.ShareEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ShareRepository {
    suspend fun recordShare(discoveryId: String, sharedAt: Long)
    fun observeAll(): Flow<List<ShareEvent>>
    suspend fun getAll(): List<ShareEvent>
}

class RealShareRepository(
    private val db: CurioDatabase,
) : ShareRepository {
    private val dao = db.shareEventDao()

    override suspend fun recordShare(discoveryId: String, sharedAt: Long) {
        dao.insert(ShareEventEntity(discoveryId = discoveryId, sharedAt = sharedAt))
    }

    override fun observeAll(): Flow<List<ShareEvent>> =
        dao.observeAll().map { list -> list.map { ShareEvent(it.discoveryId, it.sharedAt) } }

    override suspend fun getAll(): List<ShareEvent> =
        dao.getAll().map { entity -> ShareEvent(entity.discoveryId, entity.sharedAt) }
}
