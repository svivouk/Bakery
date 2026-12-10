package com.example.bakery.data.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import com.example.bakery.data.CategoryEntity
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.ProductStatsEntity
import com.example.bakery.data.relation.CategoryWithProducts
import com.example.bakery.data.relation.ProductWithStats
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ProductDao {

    @Upsert abstract suspend fun upsertCategory(category: CategoryEntity)
    @Upsert abstract suspend fun upsertProduct(product: ProductEntity)
    @Upsert abstract suspend fun upsertStats(stats: ProductStatsEntity)

    @Update abstract suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    abstract suspend fun deleteById(id: String)           // статистика видаляється CASCADE

    @Query("DELETE FROM categories WHERE name NOT IN (SELECT categoryName FROM products)")
    abstract suspend fun deleteUnusedCategories()

    @Query("SELECT COUNT(*) FROM products WHERE id = :id")
    abstract suspend fun count(id: String): Int

    @Query("SELECT id FROM products")
    abstract fun observeIds(): Flow<List<String>>

    @Query("SELECT * FROM products ORDER BY name")
    abstract fun observeAll(): Flow<List<ProductEntity>>

    // ---- 1:1 ----
    @Transaction
    @Query("SELECT * FROM products ORDER BY name")
    abstract fun observeProductWithStats(): Flow<List<ProductWithStats>>

    // ---- 1:N ----
    @Transaction
    @Query("SELECT * FROM categories ORDER BY name")
    abstract fun observeCategoryWithProducts(): Flow<List<CategoryWithProducts>>

    @Transaction
    open suspend fun saveWithRelations(
        category: CategoryEntity,
        product: ProductEntity,
        stats: ProductStatsEntity
    ) {
        upsertCategory(category)
        upsertProduct(product)
        upsertStats(stats)
    }

    @Transaction
    open suspend fun removeWithCleanup(id: String) {
        deleteById(id)
        deleteUnusedCategories()
    }
}