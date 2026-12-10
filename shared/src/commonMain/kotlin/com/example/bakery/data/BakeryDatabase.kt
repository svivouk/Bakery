package com.example.bakery.data

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.bakery.data.dao.CategoryDao
import com.example.bakery.data.dao.ProductDao
import com.example.bakery.data.dao.ProductStatsDao
import kotlinx.coroutines.Dispatchers
import androidx.room3.AutoMigration
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.migration.MIGRATION_3_4
import com.example.bakery.data.migration.Migration2To3

@Database(
    entities = [CategoryEntity::class, ProductEntity::class, ProductStatsEntity::class],
    version = 4,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),

    ]
)
@ConstructedBy(BakeryDatabaseConstructor::class)
abstract class BakeryDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun productStatsDao(): ProductStatsDao
}

@Suppress("KotlinNoActualForExpect")
expect object BakeryDatabaseConstructor : RoomDatabaseConstructor<BakeryDatabase> {
    override fun initialize(): BakeryDatabase
}

fun getRoomDatabase(
    builder: RoomDatabase.Builder<BakeryDatabase>
): BakeryDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .addMigrations(MIGRATION_3_4)
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()