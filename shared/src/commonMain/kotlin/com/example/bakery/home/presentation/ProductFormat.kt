package com.example.bakery.home.presentation

import kotlin.math.roundToLong

internal fun formatPrice(price: Double): String {
    val cents = (price * 100).roundToLong()
    return "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}

internal fun formatRating(rating: Double): String {
    val tenths = (rating * 10).roundToLong()
    return "${tenths / 10}.${tenths % 10}"
}
