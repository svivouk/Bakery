package com.example.bakery.data.useCase

import com.example.bakery.home.domain.ProductsRepository

class ObserveSavedCategoriesUseCase(private val repo: ProductsRepository) {
    operator fun invoke() = repo.observeSavedCategories()
}