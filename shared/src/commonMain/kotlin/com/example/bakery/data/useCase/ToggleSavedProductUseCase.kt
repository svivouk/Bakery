package com.example.bakery.data.useCase

import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.ProductsRepository

class ToggleSavedProductUseCase(private val repo: ProductsRepository) {
    suspend operator fun invoke(product: Product) = repo.toggleSaved(product)
}