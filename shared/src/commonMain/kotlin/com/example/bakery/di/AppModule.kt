package com.example.bakery.di

import com.example.bakery.auth.data.remote.AuthApi
import com.example.bakery.auth.domain.usecase.LoginUseCase
import com.example.bakery.auth.domain.usecase.ValidatePasswordUseCase
import com.example.bakery.auth.domain.usecase.ValidateUsernameUseCase
import com.example.bakery.auth.presentation.LoginViewModel
import com.example.bakery.home.presentation.HomeViewModel
import com.example.bakery.main.MainViewModel
import com.example.bakery.onboarding.data.CatalogApi
import org.koin.dsl.module
import com.example.bakery.onboarding.data.OnboardingRepositoryImpl
import com.example.bakery.onboarding.domain.onboarding.OnboardingRepository
import com.example.bakery.onboarding.domain.onboarding.complete.isOnboardingCompleted
import com.example.bakery.onboarding.domain.onboarding.save.SaveOnboardingCompletedUseCase
import com.example.bakery.onboarding.presentation.OnboardingViewModel
import com.example.bakery.common.DEFAULT_CATALOG_API_BASE_URL
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf

val appModule = module {
    single<Settings> { Settings() }
    single<OnboardingRepository> { OnboardingRepositoryImpl(get()) }
    factory { SaveOnboardingCompletedUseCase(get()) }
    factory { isOnboardingCompleted(get()) }
    factoryOf(::ValidateUsernameUseCase)
    factoryOf(::ValidatePasswordUseCase)

    single { CatalogApi(DEFAULT_CATALOG_API_BASE_URL) }


    viewModelOf(::MainViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
}