package com.example.bakery.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakery.data.useCase.ObserveSavedCategoriesUseCase
import com.example.bakery.home.domain.SavedCategory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SavedViewModel internal constructor(
    observeCategories: ObserveSavedCategoriesUseCase,
) : ViewModel() {
    val categories: StateFlow<List<SavedCategory>> =
        observeCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
}