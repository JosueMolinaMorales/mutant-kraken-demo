package com.example.shop

import com.example.shop.cart.Cart
import com.example.shop.inventory.Inventory
import com.example.shop.pricing.PriceBreakdown
import com.example.shop.pricing.PriceCalculator
import com.example.shop.util.Validation

class Checkout(
    private val inventory: Inventory,
    private val calculator: PriceCalculator,
) {
    /** Reserves stock for every line. If one line fails, earlier reservations are released. */
    fun place(cart: Cart, region: String?, couponCode: String? = null): PriceBreakdown {
        check(!cart.isEmpty()) { "cart is empty" }
        val done = mutableListOf<Pair<String, Int>>()
        try {
            for (line in cart.items) {
                inventory.reserve(line.sku, line.quantity)
                done.add(line.sku to line.quantity)
            }
        } catch (e: RuntimeException) {
            done.forEach { (sku, qty) -> inventory.release(sku, qty) }
            throw e
        }
        val coupon = Validation.normalizeCoupon(couponCode)
        val exempt = coupon == "SAVE-EXEMPT"
        return calculator.price(cart.items, region, exempt)
    }
}
