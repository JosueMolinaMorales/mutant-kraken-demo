package com.example.shop.cart

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CartTest {
    @Test
    fun `adding the same sku merges the lines`() {
        val cart = Cart()
        cart.add("PEN-1", 100, 2)
        cart.add("PEN-1", 100, 3)
        assertEquals(1, cart.items.size)
        assertEquals(5, cart.totalQuantity)
    }

    @Test
    fun `rejects an invalid sku`() {
        assertFailsWith<IllegalArgumentException> { Cart().add("x", 100) }
    }

    @Test
    fun `rejects a non positive price`() {
        assertFailsWith<IllegalArgumentException> { Cart().add("PEN-1", 0) }
    }

    @Test
    fun `limits the quantity per sku`() {
        val cart = Cart(maxQuantityPerSku = 4)
        cart.add("PEN-1", 100, 3)
        assertFailsWith<IllegalStateException> { cart.add("PEN-1", 100, 2) }
    }

    @Test
    fun `limits the number of distinct skus`() {
        val cart = Cart(maxDistinctSkus = 2)
        cart.add("AAA", 100)
        cart.add("BBB", 100)
        assertFailsWith<IllegalStateException> { cart.add("CCC", 100) }
    }

    @Test
    fun `remove deletes the line`() {
        val cart = Cart()
        cart.add("PEN-1", 100, 2)
        assertTrue(cart.remove("PEN-1"))
        assertTrue(cart.isEmpty())
    }

    @Test
    fun `remove of an unknown sku returns false`() {
        assertFalse(Cart().remove("NOPE"))
    }

    @Test
    fun `clear empties the cart`() {
        val cart = Cart()
        cart.add("PEN-1", 100)
        cart.clear()
        assertTrue(cart.isEmpty())
    }
}
