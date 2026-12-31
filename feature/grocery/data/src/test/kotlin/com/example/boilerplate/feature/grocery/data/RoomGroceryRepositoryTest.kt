package com.example.boilerplate.feature.grocery.data

import com.example.boilerplate.core.common.UserSession
import com.example.boilerplate.core.database.GroceryDao
import com.example.boilerplate.core.database.GroceryEntity
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomGroceryRepositoryTest {
    private val written = mutableListOf<GroceryEntity>()
    private val dao =
        object : GroceryDao {
            override fun observeAll(ownerId: String) = flowOf(listOf(GroceryEntity(1, ownerId, "Milk", "")))

            override suspend fun find(
                id: Long,
                ownerId: String,
            ): GroceryEntity? = null

            override suspend fun upsert(item: GroceryEntity) {
                written += item
            }

            override suspend fun delete(
                id: Long,
                ownerId: String,
            ) = Unit
        }

    private fun repository(userId: String?) =
        RoomGroceryRepository(
            dao,
            object : UserSession {
                override val currentUserId = userId
            },
        )

    @Test
    fun savedItemsBelongToTheSignedInUser() =
        runTest {
            repository("a").save(GroceryItem(title = "Eggs"))

            assertEquals("a", written.single().ownerId)
            assertEquals(listOf(GroceryItem(1, "Milk")), repository("a").observeItems().first())
        }

    @Test
    fun nothingIsReadOrWrittenWhenSignedOut() =
        runTest {
            repository(null).save(GroceryItem(title = "Eggs"))

            assertEquals(emptyList<GroceryEntity>(), written)
            assertEquals(emptyList<List<GroceryItem>>(), repository(null).observeItems().toList())
        }
}
