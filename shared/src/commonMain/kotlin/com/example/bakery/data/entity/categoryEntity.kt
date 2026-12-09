package com.example.bakery.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Index

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val name: String
)