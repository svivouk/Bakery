package com.example.bakery.data.mapper

import com.example.bakery.data.CategoryEntity
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.ProductStatsEntity
import com.example.bakery.home.domain.Product
import kotlin.math.roundToInt

fun Product.toCategoryEntity() = CategoryEntity(name = category)

fun Product.toEntity() = ProductEntity(
    id = id, name = name, categoryName = category, basePrice = price, inStock = inStock
)

fun Product.toStatsEntity() = ProductStatsEntity(
    productId = id,
    ratingTenths = (rating * 10).roundToInt(),
    reviewCount = reviewCount
)
