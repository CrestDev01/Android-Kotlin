package com.example.boilerplate.feature.grocery.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boilerplate.core.designsystem.AppTopBar
import com.example.boilerplate.feature.grocery.domain.GroceryItem
import kotlinx.coroutines.launch

@Composable
fun GroceryListScreen(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    onSignOut: () -> Unit,
    viewModel: GroceryListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.item_deleted)
    val undo = stringResource(R.string.undo)

    GroceryListContent(
        state = state,
        snackbar = snackbar,
        onAdd = onAdd,
        onOpen = onOpen,
        onSignOut = onSignOut,
        onDelete = { item ->
            viewModel.delete(item)
            scope.launch {
                val result = snackbar.showSnackbar(deletedMessage, undo, duration = SnackbarDuration.Long)
                if (result == SnackbarResult.ActionPerformed) viewModel.restore(item)
            }
        },
    )
}

@Composable
internal fun GroceryListContent(
    state: GroceryListUiState,
    snackbar: SnackbarHostState,
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    onSignOut: () -> Unit,
    onDelete: (GroceryItem) -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(title = stringResource(R.string.grocery_title)) {
                TextButton(onClick = onSignOut) { Text(stringResource(R.string.sign_out)) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add_item))
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when {
                state.loading -> CircularProgressIndicator()

                state.items.isEmpty() -> Text(stringResource(R.string.empty_list))

                else ->
                    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp)) {
                        items(state.items, key = { it.id }) { item ->
                            GroceryRow(item, onOpen = { onOpen(item.id) }, onDelete = { onDelete(item) })
                        }
                    }
            }
        }
    }
}

@Composable
private fun GroceryRow(
    item: GroceryItem,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(onClick = onOpen, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
        ListItem(
            headlineContent = { Text(item.title) },
            supportingContent = if (item.note.isEmpty()) null else ({ Text(item.note) }),
            trailingContent = {
                IconButton(onClick = onDelete) {
                    Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.delete_item, item.title))
                }
            },
        )
    }
}
