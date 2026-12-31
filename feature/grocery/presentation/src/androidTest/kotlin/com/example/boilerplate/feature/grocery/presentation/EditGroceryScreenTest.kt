package com.example.boilerplate.feature.grocery.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class EditGroceryScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun showsTheTitleErrorAndReportsSave() {
        var saves = 0
        compose.setContent {
            EditGroceryContent(
                isNew = true,
                state = EditGroceryUiState(titleMissing = true),
                onTitleChange = {},
                onNoteChange = {},
                onSave = { saves++ },
                onBack = {},
            )
        }

        compose.onNodeWithText("Enter an item name.").assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()

        assertEquals(1, saves)
    }
}
