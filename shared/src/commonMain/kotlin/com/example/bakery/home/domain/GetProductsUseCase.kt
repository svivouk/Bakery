package com.example.bakery.home.domain

import com.example.bakery.common.ApiResult

class GetProductsPageUseCase(private val repository: ProductsRepository) {
    suspend operator fun invoke(page: Int, pageSize: Int): ApiResult<ProductsPage> =
        repository.getProducts(page, pageSize)
}