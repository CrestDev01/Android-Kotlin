package com.example.boilerplate.feature.grocery.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boilerplate.core.designsystem.AppButton
import com.example.boilerplate.core.designsystem.AppTextField
import com.example.boilerplate.core.designsystem.FormScreen

@Composable
fun EditGroceryScreen(
    itemId: Long,
    onDone: () -> Unit,
    viewModel: EditGroceryViewModel =
        hiltViewModel<EditGroceryViewModel, EditGroceryViewModel.Factory>(
            creationCallback = { it.create(itemId) },
        ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onDone() }

    EditGroceryContent(
        isNew = itemId == 0L,
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onNoteChange = viewModel::onNoteChange,
        onSave = viewModel::onSave,
        onBack = onDone,
    )
}

@Composable
internal fun EditGroceryContent(
    isNew: Boolean,
    state: EditGroceryUiState,
    onTitleChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    FormScreen(
        title = stringResource(if (isNew) R.string.add_item else R.string.edit_item),
        onBack = onBack,
    ) {
        AppTextField(
            value = state.title,
            onValueChange = onTitleChange,
            label = stringResource(R.string.item_title),
            error = if (state.titleMissing) stringResource(R.string.error_title) else null,
        )
        AppTextField(value = state.note, onValueChange = onNoteChange, label = stringResource(R.string.item_note))
        AppButton(stringResource(R.string.save), onSave, state.loading)
    }
}
