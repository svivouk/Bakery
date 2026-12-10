package com.example.bakery.data

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import com.example.bakery.data.entity.ProductEntity

@Entity(
    tableName = "product_stats",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ProductStatsEntity(
    @PrimaryKey val productId: String,
    val rating: Double,
    val reviewCount: Int
)