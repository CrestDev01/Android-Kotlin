package com.example.boilerplate.feature.grocery.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import com.example.boilerplate.feature.grocery.domain.GroceryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroceryListUiState(
    val loading: Boolean = true,
    val items: List<GroceryItem> = emptyList(),
)

@HiltViewModel
class GroceryListViewModel
    @Inject
    constructor(
        private val repository: GroceryRepository,
    ) : ViewModel() {
        val uiState =
            repository
                .observeItems()
                .map { GroceryListUiState(loading = false, items = it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GroceryListUiState())

        fun delete(item: GroceryItem) {
            viewModelScope.launch { repository.delete(item.id) }
        }

        fun restore(item: GroceryItem) {
            viewModelScope.launch { repository.save(item) }
        }
    }
