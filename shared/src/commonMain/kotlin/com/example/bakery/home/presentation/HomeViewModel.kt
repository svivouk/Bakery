package com.example.bakery.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakery.auth.domain.usecase.LogoutUseCase
import kotlinx.coroutines.launch

class HomeViewModel internal constructor(
    private val logout: LogoutUseCase,
) : ViewModel() {
    fun onLogout() { viewModelScope.launch { logout() } }
}
