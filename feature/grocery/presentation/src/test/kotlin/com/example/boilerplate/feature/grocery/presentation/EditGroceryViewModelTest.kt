package com.example.boilerplate.feature.grocery.presentation

import com.example.boilerplate.core.testing.MainDispatcherRule
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import com.example.boilerplate.feature.grocery.domain.GroceryRepository
import com.example.boilerplate.feature.grocery.domain.SaveGroceryItem
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class EditGroceryViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val saved = mutableListOf<GroceryItem>()
    private val repository =
        object : GroceryRepository {
            override fun observeItems() = flowOf(emptyList<GroceryItem>())

            override suspend fun getItem(id: Long) = GroceryItem(id, "Milk", "2 litres")

            override suspend fun save(item: GroceryItem) {
                saved += item
            }

            override suspend fun delete(id: Long) = Unit
        }

    private fun viewModel(id: Long) = EditGroceryViewModel(id, repository, SaveGroceryItem(repository))

    @Test
    fun blankTitleKeepsTheScreenOpenAndShowsAnError() {
        val viewModel = viewModel(0)
        viewModel.onNoteChange("kept")

        viewModel.onSave()

        val state = viewModel.uiState.value
        assertTrue(state.titleMissing)
        assertFalse(state.saved)
        assertEquals("kept", state.note)
        assertTrue(saved.isEmpty())
    }

    @Test
    fun savingTwiceAddsOneItem() {
        val viewModel = viewModel(0)
        viewModel.onTitleChange("Bread")

        viewModel.onSave()
        viewModel.onSave()

        assertEquals(1, saved.size)
    }

    @Test
    fun editingLoadsTheItemThenSavesTheChange() {
        val viewModel = viewModel(7)
        assertEquals("Milk", viewModel.uiState.value.title)

        viewModel.onTitleChange(" Oat milk ")
        viewModel.onSave()

        assertEquals(listOf(GroceryItem(7, "Oat milk", "2 litres")), saved)
        assertTrue(viewModel.uiState.value.saved)
    }
}
