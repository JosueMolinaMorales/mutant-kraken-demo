package com.example.shop.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ValidationTest {
    @Test
    fun `accepts a normal sku`() {
        assertTrue(Validation.isValidSku("ABC-123"))
    }

    @Test
    fun `rejects null and blank skus`() {
        assertFalse(Validation.isValidSku(null))
        assertFalse(Validation.isValidSku("   "))
    }

    @Test
    fun `rejects lower case skus`() {
        assertFalse(Validation.isValidSku("abc-123"))
    }

    @Test
    fun `rejects a sku that is too short`() {
        assertFalse(Validation.isValidSku("AB"))
    }

    @Test
    fun `normalizeCoupon cleans valid codes`() {
        assertEquals("SAVE10", Validation.normalizeCoupon("  save10 "))
    }

    @Test
    fun `normalizeCoupon returns null for junk`() {
        assertNull(Validation.normalizeCoupon(null))
        assertNull(Validation.normalizeCoupon("HELLO"))
    }

    @Test
    fun `requireQuantity rejects zero`() {
        assertFailsWith<IllegalArgumentException> { Validation.requireQuantity(0) }
    }

    @Test
    fun `requireQuantity returns the quantity`() {
        assertEquals(5, Validation.requireQuantity(5))
    }

    @Test
    fun `sanitizeName falls back to unnamed`() {
        assertEquals("unnamed", Validation.sanitizeName(null))
        assertEquals("Ada", Validation.sanitizeName("  Ada "))
    }
}
