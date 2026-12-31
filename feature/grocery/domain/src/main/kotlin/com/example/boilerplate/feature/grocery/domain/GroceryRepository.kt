package com.example.boilerplate.feature.grocery.domain

import kotlinx.coroutines.flow.Flow

interface GroceryRepository {
    fun observeItems(): Flow<List<GroceryItem>>

    suspend fun getItem(id: Long): GroceryItem?

    suspend fun save(item: GroceryItem)

    suspend fun delete(id: Long)
}
