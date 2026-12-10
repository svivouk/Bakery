package com.example.bakery

import androidx.room3.Room
import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.example.bakery.data.BakeryDatabase
import com.example.bakery.data.getRoomDatabase
import com.example.bakery.data.migration.MIGRATION_3_4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MigrationTest {

    private lateinit var dir: Path
    private lateinit var dbPath: Path

    @BeforeTest
    fun setUp() {
        dir = Files.createTempDirectory("bakery-migration")
        dbPath = dir.resolve("migration-test.db")
    }

    @AfterTest
    fun tearDown() {
        dir.toFile().deleteRecursively()
    }

    private fun helper() = MigrationTestHelper(
        schemaDirectoryPath = Paths.get("schemas"),
        databasePath = dbPath,
        driver = BundledSQLiteDriver(),
        databaseClass = BakeryDatabase::class,
    )

    private fun SQLiteConnection.longOf(sql: String): Long =
        prepare(sql).use { it.step(); it.getLong(0) }

    @Test
    fun migrate3To4_convertsRatingAndKeepsRelations() = runTest {
        val helper = helper()

        val v3 = helper.createDatabase(3)
        v3.execSQL("INSERT INTO categories (name) VALUES ('Хліб')")
        v3.execSQL("INSERT INTO products (id, name, categoryName, basePrice, inStock) VALUES ('p1', 'Багет', 'Хліб', 35.5, 1)")
        v3.execSQL("INSERT INTO products (id, name, categoryName, basePrice, inStock) VALUES ('p2', 'Чіабата', 'Хліб', 40.0, 0)")
        v3.execSQL("INSERT INTO product_stats (productId, rating, reviewCount) VALUES ('p1', 4.6, 12)")
        v3.execSQL("INSERT INTO product_stats (productId, rating, reviewCount) VALUES ('p2', 3.8, 5)")
        v3.close()

        val m = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        // дані перетворено, id не змінилися
        m.prepare("SELECT productId, ratingTenths, reviewCount FROM product_stats ORDER BY productId").use {
            assertTrue(it.step())
            assertEquals("p1", it.getText(0)); assertEquals(46L, it.getLong(1)); assertEquals(12L, it.getLong(2))
            assertTrue(it.step())
            assertEquals("p2", it.getText(0)); assertEquals(38L, it.getLong(1)); assertEquals(5L, it.getLong(2))
            assertFalse(it.step())
        }
        // зв'язки з products збереглися
        assertEquals(2L, m.longOf("SELECT COUNT(*) FROM product_stats s JOIN products p ON p.id = s.productId"))
        m.prepare("PRAGMA foreign_key_check").use { assertFalse(it.step()) }   // немає порушень FK
        m.close()
    }

    @Test
    fun migrateAll_1To4() = runTest {
        // схема 1: price, без inStock; rating Double
        val v1 = helper().createDatabase(1)
        v1.execSQL("INSERT INTO categories (name) VALUES ('Хліб')")
        v1.execSQL("INSERT INTO products (id, name, categoryName, price) VALUES ('p1', 'Багет', 'Хліб', 35.5)")
        v1.execSQL("INSERT INTO products (id, name, categoryName, price) VALUES ('p2', 'Чіабата', 'Хліб', 40.0)")
        v1.execSQL("INSERT INTO product_stats (productId, rating, reviewCount) VALUES ('p1', 4.6, 12)")
        v1.execSQL("INSERT INTO product_stats (productId, rating, reviewCount) VALUES ('p2', 3.8, 5)")
        v1.close()

        val db = getRoomDatabase(Room.databaseBuilder<BakeryDatabase>(name = dbPath.toString()))
        try {
            val stats = db.productStatsDao().observeAll().first().sortedBy { it.productId }
            assertEquals(listOf("p1" to 46, "p2" to 38), stats.map { it.productId to it.ratingTenths })

            val group = db.productDao().observeCategoryWithProducts().first().single()
            assertEquals("Хліб", group.category.name)
            val products = group.products.sortedBy { it.product.id }
            assertEquals(listOf(35.5, 40.0), products.map { it.product.basePrice })   // 2: price -> basePrice
            assertTrue(products.all { it.product.inStock })                           // 1: default inStock = 1
            assertEquals(listOf(46, 38), products.map { it.stats.ratingTenths })      // 4: перетворення + зв'язок
        } finally {
            db.close()
        }
    }
}