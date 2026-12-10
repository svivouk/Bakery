package com.example.bakery.data.mapper

import com.example.bakery.common.ProductListItem
import com.example.bakery.data.CategoryEntity
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.ProductStatsEntity
import com.example.bakery.data.relation.CategoryWithProducts
import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.home.domain.SavedProduct
import kotlin.math.roundToInt
internal fun ProductListItem.toDomain() = Product(
    id = productId, name = name, category = categoryName, price = basePrice,
    rating = avgRating, reviewCount = reviewCount, inStock = inStock,
)

fun Product.toCategoryEntity() = CategoryEntity(name = category)

fun Product.toEntity() = ProductEntity(
    id = id, name = name, categoryName = category, basePrice = price, inStock = inStock
)

fun Product.toStatsEntity() = ProductStatsEntity(
    productId = id, ratingTenths = (rating * 10).roundToInt(), reviewCount = reviewCount
)

internal fun CategoryWithProducts.toDomain() = SavedCategory(
    name = category.name,
    products = products.map {
        SavedProduct(
            id = it.product.id,
            name = it.product.name,
            price = it.product.basePrice,
            rating = it.stats.ratingTenths / 10.0,
            reviewCount = it.stats.reviewCount,
            inStock = it.product.inStock
        )
    }
)