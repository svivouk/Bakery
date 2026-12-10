package com.example.bakery.data

import com.example.bakery.auth.data.dto.AuthResponseDto
import com.example.bakery.auth.data.dto.toDomain
import com.example.bakery.auth.domain.AuthTokens
import com.example.bakery.common.ProductListItem
import com.example.bakery.data.entity.ProductEntity
import com.example.bakery.data.mapper.toCategoryEntity
import com.example.bakery.data.mapper.toDomain
import com.example.bakery.data.mapper.toEntity
import com.example.bakery.data.mapper.toStatsEntity

import com.example.bakery.data.relation.CategoryWithProducts
import com.example.bakery.data.relation.ProductWithStats
import com.example.bakery.home.domain.Product
import com.example.bakery.home.domain.SavedCategory
import com.example.bakery.home.domain.SavedProduct
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class MappersTest {

    private val product = Product(
        id = "p1", name = "Багет", category = "Хліб",
        price = 35.5, rating = 4.6, reviewCount = 12, inStock = true,
    )

    @Test
    fun product_toCategoryEntity_usesCategoryNameAsKey() {
        assertEquals(CategoryEntity("Хліб"), product.toCategoryEntity())
    }

    @Test
    fun product_toEntity_mapsAllFields() {
        assertEquals(
            ProductEntity(
                id = "p1",
                name = "Багет",
                categoryName = "Хліб",
                basePrice = 35.5,
                inStock = true
            ),
            product.toEntity()
        )
    }

    @Test
    fun product_toEntity_keepsOutOfStockFlag() {
        assertFalse(product.copy(inStock = false).toEntity().inStock)
    }

    @Test
    fun product_toStatsEntity_keepsIdAndReviewCount() {
        val stats = product.toStatsEntity()
        assertEquals("p1", stats.productId)
        assertEquals(12, stats.reviewCount)
    }

    @Test
    fun product_toStatsEntity_convertsRatingToTenths() {
        listOf(0.0 to 0, 4.6 to 46, 5.0 to 50, 4.64 to 46, 4.25 to 43).forEach { [rating, tenths] ->
            assertEquals(tenths, product.copy(rating = rating).toStatsEntity().ratingTenths, "rating=$rating")
        }
    }

    @Test
    fun listItem_toDomain_mapsRenamedFields() {
        val item = ProductListItem(
            productId = "p9", name = "Круасан", categoryName = "Випічка",
            basePrice = 45.0, avgRating = 4.8, reviewCount = 7, inStock = true,
        )
        assertEquals(
            Product("p9", "Круасан", "Випічка", price = 45.0, rating = 4.8, reviewCount = 7, inStock = true),
            item.toDomain()
        )
    }

    @Test
    fun listItem_toDomain_usesDefaultsForMissingFields() {
        val p = ProductListItem(productId = "p1", name = "X").toDomain()
        assertEquals("", p.category)
        assertEquals(0.0, p.price)
        assertFalse(p.inStock)
    }

    @Test
    fun categoryWithProducts_toDomain_convertsTenthsBackToRating() {
        val entity = CategoryWithProducts(
            category = CategoryEntity("Хліб"),
            products = listOf(
                ProductWithStats(
                    ProductEntity("p1", "Багет", "Хліб", basePrice = 35.5),
                    ProductStatsEntity("p1", ratingTenths = 46, reviewCount = 12)
                )
            )
        )
        assertEquals(
            SavedCategory("Хліб", listOf(SavedProduct("p1", "Багет", 35.5, 4.6, 12, inStock = true))),
            entity.toDomain()
        )
    }

    @Test
    fun product_roundTripThroughEntities_preservesValues() {
        val withStats = ProductWithStats(product.toEntity(), product.toStatsEntity())
        val saved = CategoryWithProducts(product.toCategoryEntity(), listOf(withStats)).toDomain()
        val p = saved.products.single()
        assertEquals(product.id, p.id)
        assertEquals(product.name, p.name)
        assertEquals(product.price, p.price)
        assertEquals(product.rating, p.rating)
        assertEquals(product.reviewCount, p.reviewCount)
    }

    @Test
    fun authResponseDto_toDomain_mapsTokens() {
        assertEquals(AuthTokens("a", "r"), AuthResponseDto(accessToken = "a", refreshToken = "r").toDomain())
        assertNull(AuthResponseDto(accessToken = "a").toDomain().refreshToken)
    }
}