package com.example.shop.pricing

import kotlin.test.Test
import kotlin.test.assertEquals

class TaxCalculatorTest {
    private val calculator = TaxCalculator(mapOf("DE" to 19, "US" to 8))

    @Test
    fun `uses the region rate`() {
        assertEquals(19, calculator.rateFor("de"))
        assertEquals(8, calculator.rateFor(" US "))
    }

    @Test
    fun `unknown and missing regions use the default rate`() {
        assertEquals(20, calculator.rateFor("FR"))
        assertEquals(20, calculator.rateFor(null))
    }

    @Test
    fun `computes tax`() {
        assertEquals(190, calculator.taxOn(1000, "DE"))
    }

    @Test
    fun `exempt customers pay no tax`() {
        assertEquals(0, calculator.taxOn(1000, "DE", taxExempt = true))
    }

    @Test
    fun `no tax on a zero amount`() {
        assertEquals(0, calculator.taxOn(0, "DE"))
    }

    @Test
    fun `gross includes tax`() {
        assertEquals(1080, calculator.grossOf(1000, "US"))
    }
}
