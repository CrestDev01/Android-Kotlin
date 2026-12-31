package com.example.boilerplate.feature.grocery.data

import com.example.boilerplate.feature.grocery.domain.GroceryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface GroceryDataModule {
    @Binds
    fun groceryRepository(implementation: RoomGroceryRepository): GroceryRepository
}
