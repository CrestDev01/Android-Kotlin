package com.example.boilerplate.feature.grocery.domain

import javax.inject.Inject

class SaveGroceryItem
    @Inject
    constructor(
        private val repository: GroceryRepository,
    ) {
        /** Returns false, and saves nothing, when the title is blank. */
        suspend operator fun invoke(item: GroceryItem): Boolean {
            if (item.title.isBlank()) return false
            repository.save(item.copy(title = item.title.trim(), note = item.note.trim()))
            return true
        }
    }
