package com.example.bakery.home.domain

import com.example.bakery.common.ApiResult


interface ProductsRepository {
    suspend fun getProducts(page: Int, pageSize: Int): ApiResult<ProductsPage>
}
