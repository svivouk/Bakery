package com.example.bakery.di

import com.example.bakery.auth.domain.usecase.ValidatePasswordUseCase
import com.example.bakery.auth.domain.usecase.ValidateUsernameUseCase
import com.example.bakery.auth.presentation.LoginViewModel
import com.example.bakery.home.presentation.HomeViewModel
import com.example.bakery.main.MainViewModel
import com.example.bakery.common.CatalogApi
import com.example.bakery.common.DEFAULT_API_BASE_URL
import org.koin.dsl.module
import com.example.bakery.onboarding.data.OnboardingRepositoryImpl
import com.example.bakery.onboarding.domain.onboarding.OnboardingRepository
import com.example.bakery.onboarding.domain.onboarding.complete.isOnboardingCompleted
import com.example.bakery.onboarding.domain.onboarding.save.SaveOnboardingCompletedUseCase
import com.example.bakery.onboarding.presentation.OnboardingViewModel
import com.example.bakery.common.DEFAULT_CATALOG_API_BASE_URL
import com.example.bakery.home.data.ProductsRepositoryImpl
import com.example.bakery.home.domain.GetProductsPageUseCase
import com.example.bakery.home.domain.ProductsRepository
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf

val appModule = module {
    single<Settings> { Settings() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    factory { SaveOnboardingCompletedUseCase(get()) }
    factory { isOnboardingCompleted(get()) }
    factoryOf(::ValidateUsernameUseCase)
    factoryOf(::ValidatePasswordUseCase)

    single { CatalogApi(DEFAULT_CATALOG_API_BASE_URL, get<HttpClient>(ApiClient)) }
    single<ProductsRepository> { ProductsRepositoryImpl(get()) }
    factory { GetProductsPageUseCase(get()) }


    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
}