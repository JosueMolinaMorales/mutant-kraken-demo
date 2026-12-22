package com.example.shop.util

object Validation {
    private const val MAX_SKU_LENGTH = 12

    /** A SKU is 3 to 12 characters: upper case letters, digits and dashes. */
    fun isValidSku(sku: String?): Boolean {
        if (sku == null) return false
        if (sku.isBlank()) return false
        if (sku.length < 3 || sku.length > MAX_SKU_LENGTH) return false
        return sku.all { it.isUpperCase() || it.isDigit() || it == '-' }
    }

    /** Returns the cleaned coupon code, or null when the input is not a coupon. */
    fun normalizeCoupon(raw: String?): String? {
        val code = raw?.trim()?.uppercase() ?: return null
        if (code.isEmpty()) return null
        return if (code.startsWith("SAVE") && code.length > 4) code else null
    }

    fun requireQuantity(quantity: Int): Int {
        when {
            quantity <= 0 -> throw IllegalArgumentException("quantity must be positive")
            quantity > 1000 -> throw IllegalArgumentException("quantity is too large")
        }
        return quantity
    }

    fun sanitizeName(name: String?): String {
        val cleaned = (name ?: "").trim()
        return if (cleaned.isEmpty()) "unnamed" else cleaned.take(40)
    }
}
