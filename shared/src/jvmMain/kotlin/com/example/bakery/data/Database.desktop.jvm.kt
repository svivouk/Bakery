package com.example.bakery.data

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

fun getDatabaseBuilder(): RoomDatabase.Builder<BakeryDatabase> {
    val dir = File(System.getProperty("user.home"), ".bakery").apply { mkdirs() }
    return Room.databaseBuilder<BakeryDatabase>(name = File(dir, "bakery.db").absolutePath)
}