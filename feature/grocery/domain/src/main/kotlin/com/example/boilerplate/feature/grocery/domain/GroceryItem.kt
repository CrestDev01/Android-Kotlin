package com.example.boilerplate.feature.grocery.domain

/** An id of 0 means "not saved yet". */
data class GroceryItem(
    val id: Long = 0,
    val title: String,
    val note: String = "",
)
