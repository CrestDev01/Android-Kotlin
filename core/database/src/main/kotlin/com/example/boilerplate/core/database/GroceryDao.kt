package com.example.boilerplate.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Every query is limited to one owner, so accounts on a shared device stay separate. */
@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items WHERE ownerId = :ownerId ORDER BY id DESC")
    fun observeAll(ownerId: String): Flow<List<GroceryEntity>>

    @Query("SELECT * FROM grocery_items WHERE id = :id AND ownerId = :ownerId")
    suspend fun find(id: Long, ownerId: String): GroceryEntity?

    @Upsert
    suspend fun upsert(item: GroceryEntity)

    @Query("DELETE FROM grocery_items WHERE id = :id AND ownerId = :ownerId")
    suspend fun delete(id: Long, ownerId: String)
}
