package com.example.bakery.data.migration

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

@RenameColumn(
    tableName = "products",
    fromColumnName = "price",
    toColumnName = "basePrice")
class Migration2To3 : AutoMigrationSpec