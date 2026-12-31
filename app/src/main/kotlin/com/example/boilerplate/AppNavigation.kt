package com.example.boilerplate

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.boilerplate.feature.auth.presentation.SignInScreen
import com.example.boilerplate.feature.auth.presentation.SignUpScreen
import com.example.boilerplate.feature.auth.presentation.WelcomeScreen
import com.example.boilerplate.feature.grocery.presentation.EditGroceryScreen
import com.example.boilerplate.feature.grocery.presentation.GroceryListScreen
import kotlinx.serialization.Serializable

// The app module owns navigation, so features never depend on each other.
@Serializable private data object Loading : NavKey

@Serializable private data object Welcome : NavKey

@Serializable private data object SignInKey : NavKey

@Serializable private data object SignUpKey : NavKey

@Serializable private data object GroceryList : NavKey

@Serializable private data class EditGrocery(
    val itemId: Long,
) : NavKey

/**
 * One back stack for the whole app. When the session changes it is emptied down to the new start
 * screen, which also clears the ViewModels of the screens that left, so nothing carries over from
 * one account to the next.
 */
@Composable
fun AppNavigation(viewModel: MainViewModel = hiltViewModel()) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(Loading)

    LaunchedEffect(session) {
        when (session) {
            SessionState.Loading -> Unit
            SessionState.SignedOut -> backStack.resetTo(Welcome)
            SessionState.SignedIn -> backStack.resetTo(GroceryList)
        }
    }

    val back: () -> Unit = { if (backStack.size > 1) backStack.removeLastOrNull() }

    Surface(Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = back,
            entryDecorators =
                listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
            entryProvider =
                entryProvider {
                    entry<Loading> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    entry<Welcome> {
                        WelcomeScreen(
                            onSignIn = { backStack.add(SignInKey) },
                            onSignUp = { backStack.add(SignUpKey) },
                        )
                    }
                    entry<SignInKey> { SignInScreen(onBack = back) }
                    entry<SignUpKey> { SignUpScreen(onBack = back) }
                    entry<GroceryList> {
                        GroceryListScreen(
                            onAdd = { backStack.add(EditGrocery(0)) },
                            onOpen = { backStack.add(EditGrocery(it)) },
                            onSignOut = viewModel::signOut,
                        )
                    }
                    entry<EditGrocery> { key -> EditGroceryScreen(itemId = key.itemId, onDone = back) }
                },
        )
    }
}

/** Keeps the stack when it already starts at [root], as after rotation or process death. */
private fun NavBackStack<NavKey>.resetTo(root: NavKey) {
    if (firstOrNull() == root) return
    add(root)
    while (size > 1) removeAt(0)
}
