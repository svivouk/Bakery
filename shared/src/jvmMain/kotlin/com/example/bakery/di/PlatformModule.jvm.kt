package com.example.bakery.di

import com.russhwolf.settings.Settings
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule = module{
    single { KSafe() }
    factory<HttpClientEngine> { OkHttp.create() }
}