package com.example.shop

import com.example.shop.cart.Cart
import com.example.shop.inventory.Inventory
import com.example.shop.inventory.OutOfStockException
import com.example.shop.pricing.PriceCalculator
import com.example.shop.pricing.TaxCalculator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CheckoutTest {
    private val inventory = Inventory(mapOf("PEN-1" to 5, "INK-1" to 1))
    private val checkout = Checkout(inventory, PriceCalculator(TaxCalculator(mapOf("DE" to 19))))

    @Test
    fun `places an order and reserves stock`() {
        val cart = Cart()
        cart.add("PEN-1", 1000, 2)
        val result = checkout.place(cart, "DE")
        assertEquals(2000, result.subtotal)
        assertEquals(3, inventory.available("PEN-1"))
    }

    @Test
    fun `an empty cart is rejected`() {
        assertFailsWith<IllegalStateException> { checkout.place(Cart(), "DE") }
    }

    @Test
    fun `a failed line releases earlier reservations`() {
        val cart = Cart()
        cart.add("PEN-1", 1000, 2)
        cart.add("INK-1", 500, 2)
        assertFailsWith<OutOfStockException> { checkout.place(cart, "DE") }
        assertEquals(5, inventory.available("PEN-1"))
    }
}
