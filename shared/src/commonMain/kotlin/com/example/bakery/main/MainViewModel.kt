package com.example.bakery.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakery.auth.domain.AuthState
import com.example.bakery.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.bakery.auth.domain.usecase.RestoreSessionUseCase
import com.example.bakery.onboarding.domain.onboarding.complete.isOnboardingCompleted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StartDestination {
    data object Loading : StartDestination
    data object Onboarding : StartDestination
    data object Login : StartDestination
    data object Home : StartDestination
}

data class MainState(val start: StartDestination = StartDestination.Loading)

class MainViewModel internal constructor(
    private val isOnboardingCompleted: isOnboardingCompleted,
    private val restoreSession: RestoreSessionUseCase,
    private val observeAuthState: ObserveAuthStateUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val start = if (!isOnboardingCompleted()) {
                StartDestination.Onboarding
            } else {
                restoreSession()
                if (observeAuthState().value is AuthState.Authenticated) StartDestination.Home
                else StartDestination.Login
            }
            _state.value = MainState(start)
        }
    }
}
