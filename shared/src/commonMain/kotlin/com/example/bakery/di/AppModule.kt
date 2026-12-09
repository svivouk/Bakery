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
import com.example.bakery.data.BakeryDatabase
import com.example.bakery.data.getRoomDatabase
import com.example.bakery.data.useCase.ObserveSavedCategoriesUseCase
import com.example.bakery.data.useCase.ObserveSavedIdsUseCase
import com.example.bakery.data.useCase.ToggleSavedProductUseCase
import com.example.bakery.home.data.ProductsRepositoryImpl
import com.example.bakery.home.domain.GetProductsPageUseCase
import com.example.bakery.home.domain.ProductsRepository
import com.example.bakery.home.presentation.SavedViewModel
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf

val appModule = module {
    single<Settings> { Settings() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    single<BakeryDatabase> { getRoomDatabase(get()) }      // get() = builder з platformModule
    single { get<BakeryDatabase>().productDao() }

    factory { SaveOnboardingCompletedUseCase(get()) }
    factory { isOnboardingCompleted(get()) }
    factoryOf(::ValidateUsernameUseCase)
    factoryOf(::ValidatePasswordUseCase)
    factory { GetProductsPageUseCase(get()) }
    factory { ObserveSavedIdsUseCase(get()) }
    factory { ObserveSavedCategoriesUseCase(get()) }
    factory { ToggleSavedProductUseCase(get()) }

    single { CatalogApi(DEFAULT_CATALOG_API_BASE_URL, get<HttpClient>(ApiClient)) }
    single<ProductsRepository> { ProductsRepositoryImpl(get(), get()) }   // api + productDao
    factory { GetProductsPageUseCase(get()) }


    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::SavedViewModel)
}