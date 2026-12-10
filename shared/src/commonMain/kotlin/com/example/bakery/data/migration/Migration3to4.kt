package com.example.bakery.data.migration

import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `product_stats_new` (" +
                    "`productId` TEXT NOT NULL, " +
                    "`ratingTenths` INTEGER NOT NULL, " +
                    "`reviewCount` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`productId`), " +
                    "FOREIGN KEY(`productId`) REFERENCES `products`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE)"
        )

        connection.execSQL(
            "INSERT INTO `product_stats_new` (`productId`, `ratingTenths`, `reviewCount`) " +
                    "SELECT `productId`, CAST(ROUND(`rating` * 10) AS INTEGER), `reviewCount` " +
                    "FROM `product_stats`"
        )

        connection.execSQL("DROP TABLE `product_stats`")
        connection.execSQL("ALTER TABLE `product_stats_new` RENAME TO `product_stats`")
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_product_stats_ratingTenths` " +
                    "ON `product_stats` (`ratingTenths`)"
        )
    }
}