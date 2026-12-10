package com.example.bakery.home.presentation

import com.example.bakery.data.useCase.ObserveSavedCategoriesUseCase
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.home.domain.SavedProduct
import com.example.bakery.testutil.FakeProductsRepository
import com.example.bakery.testutil.ViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SavedViewModelTest : ViewModelTest() {

    private val repo = FakeProductsRepository()
    private fun vm() = SavedViewModel(ObserveSavedCategoriesUseCase(repo))

    @Test fun initially_empty() = assertTrue(vm().categories.value.isEmpty())

    @Test
    fun exposesCategoriesFromRepository_andUpdatesLive() {
        val vm = vm()
        val bread = SavedCategory("Хліб", listOf(SavedProduct("p1", "Багет", 35.5, 4.6, 12, true)))

        repo.savedCategories.value = listOf(bread)
        assertEquals(listOf(bread), vm.categories.value)

        repo.savedCategories.value = emptyList()
        assertTrue(vm.categories.value.isEmpty())
    }
}