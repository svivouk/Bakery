package com.example.bakery.data.useCase

import com.example.bakery.home.domain.ProductsRepository

class ObserveSavedIdsUseCase(private val repo: ProductsRepository) {
    operator fun invoke() = repo.observeSavedIds()
}