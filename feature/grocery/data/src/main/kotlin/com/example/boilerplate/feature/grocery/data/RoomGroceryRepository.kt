package com.example.boilerplate.feature.grocery.data

import com.example.boilerplate.core.common.UserSession
import com.example.boilerplate.core.database.GroceryDao
import com.example.boilerplate.core.database.GroceryEntity
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import com.example.boilerplate.feature.grocery.domain.GroceryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class RoomGroceryRepository
    @Inject
    constructor(
        private val dao: GroceryDao,
        private val session: UserSession,
    ) : GroceryRepository {
        override fun observeItems(): Flow<List<GroceryItem>> {
            val owner = session.currentUserId ?: return emptyFlow()
            return dao.observeAll(owner).map { rows -> rows.map { it.toDomain() } }
        }

        override suspend fun getItem(id: Long): GroceryItem? = session.currentUserId?.let { dao.find(id, it)?.toDomain() }

        override suspend fun save(item: GroceryItem) {
            val owner = session.currentUserId ?: return
            dao.upsert(GroceryEntity(item.id, owner, item.title, item.note))
        }

        override suspend fun delete(id: Long) {
            session.currentUserId?.let { dao.delete(id, it) }
        }

        private fun GroceryEntity.toDomain() = GroceryItem(id, title, note)
    }
