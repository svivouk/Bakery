package com.example.bakery.onboarding

import com.example.bakery.common.CatalogApi
import com.example.bakery.onboarding.domain.onboarding.save.SaveOnboardingCompletedUseCase
import com.example.bakery.onboarding.presentation.OnboardingEffect
import com.example.bakery.onboarding.presentation.OnboardingIntent
import com.example.bakery.onboarding.presentation.OnboardingState
import com.example.bakery.onboarding.presentation.OnboardingViewModel
import com.example.bakery.onboarding.presentation.ProductsState
import com.example.bakery.testutil.*
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.*

class OnboardingViewModelTest : ViewModelTest() {

    private val okJson = """{"items":[{"productId":"p1","name":"Багет","categoryName":"Хліб",
        "basePrice":35.5,"avgRating":4.6,"reviewCount":12,"inStock":true}],"total":1,"page":1,"pageSize":5}"""

    private val ok: MockRequestHandler = {
        respond(okJson, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
    }

    private val repo = FakeOnboardingRepository()

    private fun api(handler: MockRequestHandler) = CatalogApi(
        baseUrl = "http://test",
        client = HttpClient(MockEngine(handler)) {
            expectSuccess = true
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
    )

    private fun vm(handler: MockRequestHandler = ok) =
        OnboardingViewModel(SaveOnboardingCompletedUseCase(repo), api(handler))

    private suspend fun OnboardingViewModel.awaitLoaded() = state.first { it.popular !is ProductsState.Loading }

    @Test
    fun init_loadsPopularProducts() = runTest(testDispatcher) {
        val state = vm().awaitLoaded()
        val loaded = assertIs<ProductsState.Loaded>(state.popular)
        assertEquals("p1", loaded.items.single().productId)
    }

    @Test
    fun serverError_setsFailed_andRetryRecovers() = runTest(testDispatcher) {
        var calls = 0
        val vm = vm {
            calls++
            if (calls == 1) respondError(HttpStatusCode.InternalServerError)
            else respond(okJson, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertEquals(ProductsState.Failed, vm.awaitLoaded().popular)

        vm.onIntent(OnboardingIntent.RetryClicked)
        assertIs<ProductsState.Loaded>(vm.state.first { it.popular is ProductsState.Loaded }.popular)
    }

    @Test
    fun nextClicked_movesToNextPage() = runTest(testDispatcher) {
        val vm = vm()
        vm.onIntent(OnboardingIntent.NextClicked)
        assertEquals(1, vm.state.value.currentPage)
    }

    @Test
    fun pageChanged_setsCurrentPage() = runTest(testDispatcher) {
        val vm = vm()
        vm.onIntent(OnboardingIntent.PageChanged(2))
        assertEquals(2, vm.state.value.currentPage)
    }

    @Test
    fun nextOnLastPage_savesCompletion_andNavigates() = runTest(testDispatcher) {
        val vm = vm()
        vm.onIntent(OnboardingIntent.PageChanged(OnboardingState().pages.lastIndex))
        vm.onIntent(OnboardingIntent.NextClicked)

        assertEquals(OnboardingEffect.NavigateToHome, vm.effect.first())
        assertTrue(repo.completed)
        assertFalse(vm.state.value.isSaving)
    }

    @Test
    fun skipClicked_savesCompletion_andNavigates() = runTest(testDispatcher) {
        val vm = vm()
        vm.onIntent(OnboardingIntent.SkipClicked)
        assertEquals(OnboardingEffect.NavigateToHome, vm.effect.first())
        assertTrue(repo.completed)
    }
}