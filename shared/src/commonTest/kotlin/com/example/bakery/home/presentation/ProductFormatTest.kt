package com.example.bakery.home.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class ProductFormatTest {
    @Test fun formatPrice_alwaysTwoDecimals() {
        assertEquals("35.50", formatPrice(35.5))
        assertEquals("0.00", formatPrice(0.0))
        assertEquals("5.05", formatPrice(5.05))
    }
    @Test fun formatRating_oneDecimal() {
        assertEquals("4.6", formatRating(4.6))
        assertEquals("5.0", formatRating(5.0))
    }
}