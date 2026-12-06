package com.example.bakery.auth.data.session

import com.example.bakery.auth.domain.AuthState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager {
    private val _state = MutableStateFlow<AuthState>(AuthState.Unknown)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun markAuthenticated() { _state.value = AuthState.Authenticated }
    fun markUnauthenticated() { _state.value = AuthState.Unauthenticated }
}