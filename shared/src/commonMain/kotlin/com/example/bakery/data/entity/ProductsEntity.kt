package com.example.bakery.data.entity
import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.example.bakery.data.CategoryEntity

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
    val basePrice: Double,
    @ColumnInfo(defaultValue = "1") val inStock: Boolean = true,
)