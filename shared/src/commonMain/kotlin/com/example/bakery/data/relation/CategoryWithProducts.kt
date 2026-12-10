package com.example.bakery.data.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.bakery.data.CategoryEntity
import com.example.bakery.data.entity.ProductEntity

data class CategoryWithProducts(
    @Embedded val category: CategoryEntity,
    @Relation(
        parentColumns = ["name"],
        entityColumns = ["categoryName"],
        entity = ProductEntity::class
    )
    val products: List<ProductWithStats>
)