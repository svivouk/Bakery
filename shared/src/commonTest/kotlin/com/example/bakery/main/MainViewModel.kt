package com.example.bakery.main

import com.example.bakery.auth.domain.AuthState
import com.example.bakery.auth.domain.usecase.ObserveAuthStateUseCase
import com.example.bakery.auth.domain.usecase.RestoreSessionUseCase
import com.example.bakery.onboarding.domain.onboarding.complete.isOnboardingCompleted
import com.example.bakery.testutil.*
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test
import kotlin.test.assertEquals

class MainViewModelTest : ViewModelTest() {

    private fun vm(onboarding: FakeOnboardingRepository, auth: FakeAuthRepository) = MainViewModel(
        isOnboardingCompleted(onboarding), RestoreSessionUseCase(auth), ObserveAuthStateUseCase(auth)
    )

    @Test
    fun onboardingNotCompleted_startsOnboarding_withoutRestoringSession() {
        val auth = FakeAuthRepository()
        val vm = vm(FakeOnboardingRepository(completed = false), auth)
        assertEquals(StartDestination.Onboarding, vm.state.value.start)
        assertEquals(0, auth.restoreCalls)
    }

    @Test
    fun completedAndSessionRestored_startsHome() {
        val auth = FakeAuthRepository().apply { stateAfterRestore = AuthState.Authenticated }
        val vm = vm(FakeOnboardingRepository(completed = true), auth)
        assertEquals(StartDestination.Home, vm.state.value.start)
        assertEquals(1, auth.restoreCalls)
    }

    @Test
    fun completedButNoSession_startsLogin() {
        val vm = vm(FakeOnboardingRepository(completed = true), FakeAuthRepository())
        assertEquals(StartDestination.Login, vm.state.value.start)
    }

    @Test
    fun staysLoading_untilOnboardingCheckFinishes() {
        val onboarding = FakeOnboardingRepository(completed = true).apply { gate = CompletableDeferred() }
        val vm = vm(onboarding, FakeAuthRepository())
        assertEquals(StartDestination.Loading, vm.state.value.start)

        onboarding.gate!!.complete(Unit)
        assertEquals(StartDestination.Login, vm.state.value.start)
    }
}