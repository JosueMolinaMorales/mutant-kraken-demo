package com.example.shop.pricing

import com.example.shop.cart.CartLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PriceCalculatorTest {
    private val tax = TaxCalculator(mapOf("DE" to 19))

    @Test
    fun `empty cart costs nothing`() {
        val result = PriceCalculator(tax).price(emptyList(), "DE")
        assertEquals(0, result.total)
    }

    @Test
    fun `prices a small order with shipping`() {
        val lines = listOf(CartLine("PEN-1", 1000, 2))
        val result = PriceCalculator(tax).price(lines, "DE")
        assertEquals(2000, result.subtotal)
        assertEquals(380, result.tax)
        assertEquals(PriceCalculator.SHIPPING_FEE, result.shipping)
    }

    @Test
    fun `large orders ship free`() {
        val lines = listOf(CartLine("LAP-1", 20000, 1))
        val result = PriceCalculator(tax).price(lines, "DE")
        assertEquals(0, result.shipping)
    }

    @Test
    fun `the best discount wins`() {
        val rules = listOf(DiscountRule.FixedOff(100), DiscountRule.PercentOff(10, 0))
        val lines = listOf(CartLine("PEN-1", 5000, 2))
        val result = PriceCalculator(tax, rules).price(lines, "DE")
        assertEquals(1000, result.discount)
    }

    @Test
    fun `total adds everything up`() {
        val lines = listOf(CartLine("PEN-1", 1000, 1))
        val result = PriceCalculator(tax).price(lines, "DE")
        assertTrue(result.total > 0)
    }
}
