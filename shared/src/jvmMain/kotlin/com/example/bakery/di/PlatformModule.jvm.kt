package com.example.bakery.di

import androidx.room3.RoomDatabase
import com.example.bakery.data.BakeryDatabase
import com.example.bakery.data.getDatabaseBuilder
import com.russhwolf.settings.Settings
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule = module{
    single { KSafe() }
    factory<HttpClientEngine> { OkHttp.create() }
    single<RoomDatabase.Builder<BakeryDatabase>> { getDatabaseBuilder() }
}