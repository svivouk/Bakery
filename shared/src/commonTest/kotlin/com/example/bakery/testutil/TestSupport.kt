package com.example.bakery.testutil

import com.example.bakery.auth.domain.AuthRepository
import com.example.bakery.auth.domain.AuthResult
import com.example.bakery.auth.domain.AuthState
import com.example.bakery.common.ApiError
import com.example.bakery.common.ApiResult
import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.ProductsPage
import com.example.bakery.home.domain.ProductsRepository
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.onboarding.domain.onboarding.OnboardingRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest {
    protected val testDispatcher = UnconfinedTestDispatcher()
    @BeforeTest fun setMain() { Dispatchers.setMain(testDispatcher) }
    @AfterTest fun resetMain() { Dispatchers.resetMain() }
}

fun fakeProduct(id: String, category: String = "Хліб", inStock: Boolean = true) = Product(
    id = id, name = "Продукт $id", category = category,
    price = 10.0, rating = 4.5, reviewCount = 3, inStock = inStock,
)

class FakeAuthRepository(initial: AuthState = AuthState.Unknown) : AuthRepository {
    private val _authState = MutableStateFlow(initial)
    override val authState: StateFlow<AuthState> = _authState

    var loginResult: AuthResult<Unit> = AuthResult.Success(Unit)
    var loginGate: CompletableDeferred<Unit>? = null      // щоб «зависити» в login()
    val loginCalls = mutableListOf<Pair<String, String>>()
    var stateAfterRestore: AuthState = AuthState.Unauthenticated
    var restoreCalls = 0
    var logoutCalls = 0

    override suspend fun restoreSession() { restoreCalls++; _authState.value = stateAfterRestore }
    override suspend fun login(userNameOrEmail: String, password: String): AuthResult<Unit> {
        loginCalls += userNameOrEmail to password
        loginGate?.await()
        return loginResult
    }
    override suspend fun register(username: String, email: String, password: String): AuthResult<Unit> =
        AuthResult.Success(Unit)
    override suspend fun refresh(): AuthResult<Unit> = AuthResult.Success(Unit)
    override suspend fun logout() { logoutCalls++; _authState.value = AuthState.Unauthenticated }
}

class FakeOnboardingRepository(var completed: Boolean = false) : OnboardingRepository {
    var gate: CompletableDeferred<Unit>? = null
    override suspend fun setOnboardingComplete(completed: Boolean) { this.completed = completed }
    override suspend fun isOnboardingCompleted(): Boolean { gate?.await(); return completed }
}

class FakeProductsRepository : ProductsRepository {
    val pages = mutableMapOf<Int, ApiResult<ProductsPage>>()
    val saved = MutableStateFlow<Set<String>>(emptySet())
    val savedCategories = MutableStateFlow<List<SavedCategory>>(emptyList())
    val toggled = mutableListOf<Product>()

    override suspend fun getProducts(page: Int, pageSize: Int): ApiResult<ProductsPage> =
        pages[page] ?: ApiResult.Failure(ApiError.Unknown)
    override fun observeSavedIds(): Flow<Set<String>> = saved
    override fun observeSavedCategories(): Flow<List<SavedCategory>> = savedCategories
    override suspend fun toggleSaved(product: Product) {
        toggled += product
        saved.update { if (product.id in it) it - product.id else it + product.id }
    }
}