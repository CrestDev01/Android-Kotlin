package com.example.boilerplate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.boilerplate.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class SessionState { Loading, SignedOut, SignedIn }

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val auth: AuthRepository,
    ) : ViewModel() {
        val session =
            auth.currentUser
                .map { if (it == null) SessionState.SignedOut else SessionState.SignedIn }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionState.Loading)

        fun signOut() = auth.signOut()
    }
