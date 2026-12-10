package com.example.bakery.home.data


import com.example.bakery.common.ApiResult
import com.example.bakery.common.CatalogApi
import com.example.bakery.common.ProductListItem
import com.example.bakery.common.safeRequest
import com.example.bakery.data.dao.ProductDao
import com.example.bakery.data.mapper.toCategoryEntity
import com.example.bakery.data.mapper.toEntity
import com.example.bakery.data.mapper.toStatsEntity
import com.example.bakery.data.relation.CategoryWithProducts
import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.ProductsPage
import com.example.bakery.home.domain.ProductsRepository
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.home.domain.SavedProduct
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class ProductsRepositoryImpl(
    private val api: CatalogApi,
    private val productDao: ProductDao
) : ProductsRepository {

    override suspend fun getProducts(page: Int, pageSize: Int): ApiResult<ProductsPage> = safeRequest {
        val dto = api.productsPage(page, pageSize)
        val hasMore =
            if (dto.total > 0) page * pageSize < dto.total
            else dto.items.size >= pageSize
        ProductsPage(items = dto.items.map { it.toDomain() }, page = page, hasMore = hasMore)
    }

    override fun observeSavedIds(): Flow<Set<String>> =
        productDao.observeIds().map { it.toSet() }

    override fun observeSavedCategories(): Flow<List<SavedCategory>> =
        productDao.observeCategoryWithProducts().map { list -> list.map { it.toDomain() } }

    override suspend fun toggleSaved(product: Product) {
        // перемикаємо за станом у БД, а не за станом кнопки в UI
        if (productDao.count(product.id) > 0) {
            productDao.removeWithCleanup(product.id)
        } else {
            productDao.saveWithRelations(
                category = product.toCategoryEntity(),
                product = product.toEntity(),
                stats = product.toStatsEntity()
            )
        }
    }
}

private fun ProductListItem.toDomain() = Product(
    id = productId,
    name = name,
    category = categoryName,
    price = basePrice,
    rating = avgRating,
    reviewCount = reviewCount,
    inStock = inStock,
)

private fun CategoryWithProducts.toDomain() = SavedCategory(
    name = category.name,
    products = products.map {
        SavedProduct(
            id = it.product.id,
            name = it.product.name,
            price = it.product.basePrice,
            rating = it.stats.ratingTenths / 10.0,
            inStock = it.product.inStock,
            reviewCount = it.stats.reviewCount,
        )
    }
)