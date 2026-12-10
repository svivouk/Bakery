package com.example.bakery.home.domain

import com.example.bakery.common.ApiResult
import kotlinx.coroutines.flow.Flow

data class SavedProduct(
    val id: String,
    val name: String,
    val price: Double,
    val rating: Double,
    val reviewCount: Int,
    val inStock: Boolean,
    )

data class SavedCategory(
    val name: String,
    val products: List<SavedProduct>,
)
interface ProductsRepository {
    suspend fun getProducts(page: Int, pageSize: Int): ApiResult<ProductsPage>   // вже є

    fun observeSavedIds(): Flow<Set<String>>
    fun observeSavedCategories(): Flow<List<SavedCategory>>
    suspend fun toggleSaved(product: Product)
}