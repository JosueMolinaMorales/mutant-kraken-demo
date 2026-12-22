package com.example.shop.cart

import com.example.shop.util.Validation

data class CartLine(val sku: String, val unitPriceCents: Long, val quantity: Int)

class Cart(private val maxQuantityPerSku: Int = 10, private val maxDistinctSkus: Int = 5) {
    private val lines = LinkedHashMap<String, CartLine>()

    val items: List<CartLine> get() = lines.values.toList()

    val totalQuantity: Int get() = lines.values.sumOf { it.quantity }

    fun add(sku: String, unitPriceCents: Long, quantity: Int = 1) {
        require(Validation.isValidSku(sku)) { "invalid sku: $sku" }
        require(unitPriceCents > 0) { "price must be positive" }
        Validation.requireQuantity(quantity)

        val existing = lines[sku]
        if (existing == null && lines.size >= maxDistinctSkus) {
            throw IllegalStateException("cart is full")
        }
        val newQuantity = (existing?.quantity ?: 0) + quantity
        if (newQuantity > maxQuantityPerSku) {
            throw IllegalStateException("too many of $sku")
        }
        lines[sku] = CartLine(sku, unitPriceCents, newQuantity)
    }

    fun remove(sku: String, quantity: Int = Int.MAX_VALUE): Boolean {
        val existing = lines[sku] ?: return false
        val left = existing.quantity - quantity
        if (left <= 0) {
            lines.remove(sku)
        } else {
            lines[sku] = existing.copy(quantity = left)
        }
        return true
    }

    fun clear() {
        lines.clear()
    }

    fun isEmpty(): Boolean = lines.isEmpty()
}
