package com.example.bakery.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.bakery.data.ProductStatsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductStatsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: ProductStatsEntity)

    @Update
    suspend fun update(stats: ProductStatsEntity)

    @Query("DELETE FROM product_stats WHERE productId = :productId")
    suspend fun deleteById(productId: String)

    @Query("SELECT * FROM product_stats")
    fun observeAll(): Flow<List<ProductStatsEntity>>
}


