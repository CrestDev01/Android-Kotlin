package com.example.boilerplate.core.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroceryDaoTest {
    private val database =
        Room
            .inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                AppDatabase::class.java,
            ).build()
    private val dao = database.groceryDao()

    @After
    fun close() = database.close()

    @Test
    fun oneOwnerCannotSeeOrDeleteAnothersItems() =
        runTest {
            dao.upsert(GroceryEntity(ownerId = "a", title = "Milk", note = ""))
            val id = dao.observeAll("a").first().single().id

            dao.delete(id, "b")

            assertEquals(emptyList<GroceryEntity>(), dao.observeAll("b").first())
            assertEquals(1, dao.observeAll("a").first().size)
        }
}
