package com.example.shop.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MoneyTest {
    @Test
    fun `percentOf rounds half up`() {
        assertEquals(3, Money.percentOf(250, 1))
        assertEquals(2, Money.percentOf(249, 1))
        assertEquals(2, Money.percentOf(150, 1))
        assertEquals(0, Money.percentOf(49, 1))
        assertEquals(1, Money.percentOf(50, 1))
    }

    @Test
    fun `percentOf accepts the full range`() {
        assertEquals(0, Money.percentOf(1000, 0))
        assertEquals(1000, Money.percentOf(1000, 100))
        assertEquals(0, Money.percentOf(0, 50))
        assertEquals(200, Money.percentOf(1000, 20))
    }

    @Test
    fun `percentOf rejects bad input`() {
        assertFailsWith<IllegalArgumentException> { Money.percentOf(-1, 10) }
        assertFailsWith<IllegalArgumentException> { Money.percentOf(100, -1) }
        assertFailsWith<IllegalArgumentException> { Money.percentOf(100, 101) }
    }

    @Test
    fun `split gives the extra cents to the first shares`() {
        assertEquals(listOf(4L, 3L, 3L), Money.split(10, 3))
        assertEquals(listOf(3L, 3L, 3L), Money.split(9, 3))
        assertEquals(listOf(5L), Money.split(5, 1))
        assertEquals(listOf(0L, 0L), Money.split(0, 2))
    }

    @Test
    fun `split rejects zero or negative parts`() {
        assertFailsWith<IllegalArgumentException> { Money.split(10, 0) }
        assertFailsWith<IllegalArgumentException> { Money.split(10, -2) }
    }

    @Test
    fun `format prints two decimals`() {
        assertEquals("19.99", Money.format(1999))
        assertEquals("0.05", Money.format(5))
        assertEquals("0.00", Money.format(0))
        assertEquals("1.00", Money.format(100))
        assertEquals("-19.99", Money.format(-1999))
        assertEquals("-0.50", Money.format(-50))
    }
}
