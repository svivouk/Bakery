package com.example.bakery.home.presentation

import androidx.paging.testing.asSnapshot
import com.example.bakery.auth.domain.usecase.LogoutUseCase
import com.example.bakery.common.ApiResult
import com.example.bakery.data.useCase.ObserveSavedCategoriesUseCase
import com.example.bakery.data.useCase.ObserveSavedIdsUseCase
import com.example.bakery.data.useCase.ToggleSavedProductUseCase
import com.example.bakery.home.domain.GetProductsPageUseCase
import com.example.bakery.home.domain.ProductsPage
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.home.domain.SavedProduct
import com.example.bakery.testutil.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class HomeViewModelTest : ViewModelTest() {

    private val products = FakeProductsRepository()
    private val auth = FakeAuthRepository()

    private fun vm() = HomeViewModel(
        GetProductsPageUseCase(products),
        LogoutUseCase(auth),
        ObserveSavedIdsUseCase(products),
        ToggleSavedProductUseCase(products),
    )

    private fun page1(vararg items: com.example.bakery.home.domain.Product) {
        products.pages[1] = ApiResult.Success(ProductsPage(items.toList(), page = 1, hasMore = false))
    }

    @Test
    fun savedIds_reflectRepository_andUpdateLive() {
        products.saved.value = setOf("p1")
        val vm = vm()
        assertEquals(setOf("p1"), vm.savedIds.value)

        products.saved.value = setOf("p1", "p2")
        assertEquals(setOf("p1", "p2"), vm.savedIds.value)
    }

    @Test
    fun onToggleSaved_delegatesToRepository_andFlipsState() {
        val vm = vm()
        val p = fakeProduct("p1")

        vm.onToggleSaved(p)
        assertEquals(listOf(p), products.toggled)
        assertEquals(setOf("p1"), vm.savedIds.value)

        vm.onToggleSaved(p)
        assertTrue(vm.savedIds.value.isEmpty())
    }

    @Test
    fun onSelect_setsSelectedProduct() {
        val vm = vm()
        assertNull(vm.selected.value)
        vm.onSelect(fakeProduct("p1"))
        assertEquals("p1", vm.selected.value?.id)
    }

    @Test
    fun onCategory_setsAndResetsCategory() {
        val vm = vm()
        vm.onCategory("Хліб")
        assertEquals("Хліб", vm.category.value)
        vm.onCategory(null)
        assertNull(vm.category.value)
    }

    @Test
    fun onLogout_callsRepository() {
        vm().onLogout()
        assertEquals(1, auth.logoutCalls)
    }

    @Suppress("VisibleForTests")
    @Test
    fun products_loadFirstPage() = runTest(testDispatcher) {
        val a = fakeProduct("p1"); val b = fakeProduct("p2")
        page1(a, b)
        assertEquals(listOf(a, b), vm().products.asSnapshot())
    }

    @Suppress("VisibleForTests")
    @Test
    fun products_areFilteredBySelectedCategory() = runTest(testDispatcher) {
        val bread1 = fakeProduct("p1", "Хліб"); val cake = fakeProduct("p2", "Десерти"); val bread2 = fakeProduct("p3", "Хліб")
        page1(bread1, cake, bread2)
        val vm = vm()
        vm.onCategory("Хліб")
        assertEquals(listOf(bread1, bread2), vm.products.asSnapshot())
    }

    @Test
    fun categories_collectedFromLoadedProducts_andSorted() = runTest(testDispatcher) {
        page1(fakeProduct("p1", "Хліб"), fakeProduct("p2", "Десерти"), fakeProduct("p3", "Хліб"))
        val vm = vm()
        vm.products.asSnapshot()
        assertEquals(listOf("Десерти", "Хліб"), vm.categories.value)
    }
}

