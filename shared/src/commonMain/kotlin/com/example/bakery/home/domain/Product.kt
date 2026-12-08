package com.example.bakery.home.domain

data class Product(
    val id: String,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Double,
    val reviewCount: Int,
    val inStock: Boolean,
)

data class ProductsPage(
    val items: List<Product>,
    val page: Int,
    val hasMore: Boolean,
)