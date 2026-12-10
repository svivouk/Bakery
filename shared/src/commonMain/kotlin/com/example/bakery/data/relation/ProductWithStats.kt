package com.example.bakery.data.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.ProductStatsEntity

data class ProductWithStats(
    @Embedded val product: ProductEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["productId"])
    val stats: ProductStatsEntity
)