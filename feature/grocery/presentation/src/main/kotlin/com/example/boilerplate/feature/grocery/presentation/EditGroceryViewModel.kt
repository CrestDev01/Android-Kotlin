package com.example.boilerplate.feature.grocery.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import com.example.boilerplate.feature.grocery.domain.GroceryRepository
import com.example.boilerplate.feature.grocery.domain.SaveGroceryItem
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditGroceryUiState(
    val title: String = "",
    val note: String = "",
    val loading: Boolean = false,
    val titleMissing: Boolean = false,
    val saved: Boolean = false,
)

/** The item is loaded once here, never while drawing, so typing survives rotation. */
@HiltViewModel(assistedFactory = EditGroceryViewModel.Factory::class)
class EditGroceryViewModel
    @AssistedInject
    constructor(
        @Assisted private val itemId: Long,
        repository: GroceryRepository,
        private val saveItem: SaveGroceryItem,
    ) : ViewModel() {
        private val state = MutableStateFlow(EditGroceryUiState(loading = itemId != 0L))
        val uiState = state.asStateFlow()

        init {
            if (itemId != 0L) {
                viewModelScope.launch {
                    val item = repository.getItem(itemId)
                    state.update { it.copy(title = item?.title.orEmpty(), note = item?.note.orEmpty(), loading = false) }
                }
            }
        }

        fun onTitleChange(value: String) = state.update { it.copy(title = value, titleMissing = false) }

        fun onNoteChange(value: String) = state.update { it.copy(note = value) }

        private var saving: Job? = null

        fun onSave() {
            val current = state.value
            // A second tap must not add the same new item twice.
            if (current.loading || current.saved || saving?.isActive == true) return
            saving = viewModelScope.launch {
                val ok = saveItem(GroceryItem(itemId, current.title, current.note))
                state.update { it.copy(saved = ok, titleMissing = !ok) }
            }
        }

        @AssistedFactory
        interface Factory {
            fun create(itemId: Long): EditGroceryViewModel
        }
    }
