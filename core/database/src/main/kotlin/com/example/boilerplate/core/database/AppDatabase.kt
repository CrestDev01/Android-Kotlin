package com.example.boilerplate.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [GroceryEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groceryDao(): GroceryDao
}
