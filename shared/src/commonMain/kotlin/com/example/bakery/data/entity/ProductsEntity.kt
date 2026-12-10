package com.example.bakery.data
import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["name"],
            childColumns = ["categoryName"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryName")]
)
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val price: Double,
    @ColumnInfo(defaultValue = "1") val inStock: Boolean = true,
)