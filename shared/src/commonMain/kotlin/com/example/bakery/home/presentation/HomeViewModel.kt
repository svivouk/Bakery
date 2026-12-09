package com.example.bakery.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.filter
import androidx.paging.map
import com.example.bakery.auth.domain.usecase.LogoutUseCase
import com.example.bakery.data.useCase.ObserveSavedIdsUseCase
import com.example.bakery.data.useCase.ToggleSavedProductUseCase
import com.example.bakery.home.domain.GetProductsPageUseCase
import com.example.bakery.home.domain.Product
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel internal constructor(
    private val getProductsPage: GetProductsPageUseCase,
    private val logout: LogoutUseCase,
    private val observeSavedIds: ObserveSavedIdsUseCase,
    private val toggleSaved: ToggleSavedProductUseCase,
) : ViewModel() {
    val savedIds: StateFlow<Set<String>> =
        observeSavedIds().stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    fun onToggleSaved(product: Product) { viewModelScope.launch { toggleSaved(product) } }
    private val pager: Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE,
            prefetchDistance = 3,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { ProductsPagingSource(getProductsPage, PAGE_SIZE) },
    ).flow

    private val knownCategories = MutableStateFlow<Set<String>>(emptySet())
    val categories: StateFlow<List<String>> = knownCategories
        .map { it.sorted() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val products: Flow<PagingData<Product>> = _category
        .flatMapLatest { selected ->
            pager.map { data ->
                data.map { product ->
                    if (product.category.isNotBlank()) knownCategories.update { it + product.category }
                    product
                }.filter { selected == null || it.category == selected }
            }
        }
        .cachedIn(viewModelScope)

    private val _selected = MutableStateFlow<Product?>(null)
    val selected: StateFlow<Product?> = _selected.asStateFlow()

    fun onCategory(value: String?) { _category.value = value }
    fun onSelect(product: Product) { _selected.value = product }
    fun onLogout() { viewModelScope.launch { logout() } }

    private companion object { const val PAGE_SIZE = 10 }
}
