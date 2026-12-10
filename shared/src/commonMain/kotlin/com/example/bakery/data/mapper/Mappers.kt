package com.example.bakery.data.mapper

import com.example.bakery.data.CategoryEntity
import com.example.bakery.data.ProductEntity
import com.example.bakery.data.ProductStatsEntity
import com.example.bakery.home.domain.Product

fun Product.toCategoryEntity() = CategoryEntity(name = category)

fun Product.toEntity() = ProductEntity(
    id = id, name = name, categoryName = category, price = price, inStock = inStock
)

fun Product.toStatsEntity() = ProductStatsEntity(
    productId = id, rating = rating, reviewCount = reviewCount
)
