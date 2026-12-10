package com.example.bakery.auth.presentation

import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.AuthResult
import com.example.bakery.auth.domain.PasswordError
import com.example.bakery.auth.domain.UsernameError
import com.example.bakery.auth.domain.usecase.LoginUseCase
import com.example.bakery.auth.domain.usecase.ValidatePasswordUseCase
import com.example.bakery.auth.domain.usecase.ValidateUsernameUseCase
import com.example.bakery.testutil.FakeAuthRepository
import com.example.bakery.testutil.ViewModelTest
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class LoginViewModelTest : ViewModelTest() {

    private val repo = FakeAuthRepository()
    private fun vm() = LoginViewModel(ValidateUsernameUseCase(), ValidatePasswordUseCase(), LoginUseCase(repo))

    private fun LoginViewModel.fill(user: String, pass: String) {
        onIntent(LoginIntent.UsernameChanged(user))
        onIntent(LoginIntent.PasswordChanged(pass))
    }

    @Test fun initialState_isDefault() = assertEquals(LoginState(), vm().state.value)

    @Test
    fun fieldChanges_updateState_andClearErrors() {
        val vm = vm()
        vm.onIntent(LoginIntent.SignInClicked)
        assertEquals(UsernameError.Empty, vm.state.value.usernameError)

        vm.onIntent(LoginIntent.UsernameChanged("anna"))
        assertEquals("anna", vm.state.value.username)
        assertNull(vm.state.value.usernameError)
    }

    @Test
    fun toggles_work() {
        val vm = vm()
        vm.onIntent(LoginIntent.TogglePasswordVisibility)
        assertTrue(vm.state.value.isPasswordVisible)
        vm.onIntent(LoginIntent.RememberMeChanged(false))
        assertFalse(vm.state.value.rememberMe)
    }

    @Test
    fun signIn_withEmptyFields_showsErrors_andSkipsRepository() {
        val vm = vm()
        vm.onIntent(LoginIntent.SignInClicked)
        assertEquals(UsernameError.Empty, vm.state.value.usernameError)
        assertEquals(PasswordError.Empty, vm.state.value.passwordError)
        assertTrue(repo.loginCalls.isEmpty())
    }

    @Test
    fun signIn_withShortUsernameAndPassword_showsTooShort() {
        val vm = vm().apply { fill("ab", "abc") }
        vm.onIntent(LoginIntent.SignInClicked)
        assertEquals(UsernameError.TooShort, vm.state.value.usernameError)
        assertEquals(PasswordError.TooShort, vm.state.value.passwordError)
    }

    @Test
    fun signIn_withPasswordWithoutDigit_showsNoDigit() {
        val vm = vm().apply { fill("anna", "abcdefg") }
        vm.onIntent(LoginIntent.SignInClicked)
        assertNull(vm.state.value.usernameError)
        assertEquals(PasswordError.NoDigit, vm.state.value.passwordError)
    }

    @Test
    fun signIn_withInvalidChars_showsInvalidChars() {
        val vm = vm().apply { fill("an na", "secret1") }
        vm.onIntent(LoginIntent.SignInClicked)
        assertEquals(UsernameError.InvalidChars, vm.state.value.usernameError)
    }

    @Test
    fun signIn_success_navigatesHome_trimsUsername_andStopsLoading() = runTest(testDispatcher) {
        val vm = vm().apply { fill("  anna  ", "secret1") }
        vm.onIntent(LoginIntent.SignInClicked)

        assertEquals(LoginEffect.NavigateToHome, vm.effect.first())
        assertFalse(vm.state.value.isLoading)
        assertEquals(listOf("anna" to "secret1"), repo.loginCalls)
    }

    @Test
    fun signIn_failure_sendsShowError() = runTest(testDispatcher) {
        repo.loginResult = AuthResult.Failure(AuthError.InvalidCredentials)
        val vm = vm().apply { fill("anna", "secret1") }
        vm.onIntent(LoginIntent.SignInClicked)

        assertEquals(LoginEffect.ShowError(AuthError.InvalidCredentials), vm.effect.first())
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun secondClickWhileLoading_isIgnored() = runTest(testDispatcher) {
        repo.loginGate = CompletableDeferred()
        val vm = vm().apply { fill("anna", "secret1") }

        vm.onIntent(LoginIntent.SignInClicked)
        assertTrue(vm.state.value.isLoading)
        vm.onIntent(LoginIntent.SignInClicked)
        assertEquals(1, repo.loginCalls.size)

        repo.loginGate!!.complete(Unit)
        assertEquals(LoginEffect.NavigateToHome, vm.effect.first())
    }
}