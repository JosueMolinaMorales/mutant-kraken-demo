package com.example.shop.pricing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DiscountRuleTest {
    @Test
    fun `percent off applies above the minimum`() {
        val rule = DiscountRule.PercentOff(10, 5000)
        assertEquals(1000, rule.discountFor(10000, 2))
    }

    @Test
    fun `percent off does nothing below the minimum`() {
        val rule = DiscountRule.PercentOff(10, 5000)
        assertEquals(0, rule.discountFor(1000, 2))
    }

    @Test
    fun `fixed off is capped at the subtotal`() {
        val rule = DiscountRule.FixedOff(500)
        assertEquals(500, rule.discountFor(2000, 1))
        assertEquals(300, rule.discountFor(300, 1))
    }

    @Test
    fun `bulk gives a free item`() {
        val rule = DiscountRule.BulkItems()
        assertTrue(rule.discountFor(3000, 3) > 0)
    }
}
