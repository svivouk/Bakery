package com.example.bakery.home.data


import com.example.bakery.common.ApiResult
import com.example.bakery.common.CatalogApi
import com.example.bakery.common.ProductListItem
import com.example.bakery.common.safeRequest
import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.ProductsPage
import com.example.bakery.home.domain.ProductsRepository

internal class ProductsRepositoryImpl(private val api: CatalogApi) : ProductsRepository {

    override suspend fun getProducts(page: Int, pageSize: Int): ApiResult<ProductsPage> = safeRequest {
        val dto = api.productsPage(page, pageSize)
        val hasMore =
            if (dto.total > 0) page * pageSize < dto.total   // server sent total
            else dto.items.size >= pageSize                  // fallback: full page => maybe more
        ProductsPage(items = dto.items.map { it.toDomain() }, page = page, hasMore = hasMore)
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