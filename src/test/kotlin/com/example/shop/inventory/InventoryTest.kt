package com.example.shop.inventory

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InventoryTest {
    private fun inventory() = Inventory(mapOf("PEN-1" to 10, "INK-1" to 3))

    @Test
    fun `available counts stock minus reservations`() {
        val inv = inventory()
        inv.reserve("PEN-1", 4)
        assertEquals(6, inv.available("PEN-1"))
        assertEquals(0, inv.available("UNKNOWN"))
    }

    @Test
    fun `reserve fails when there is not enough stock`() {
        val inv = inventory()
        assertFailsWith<OutOfStockException> { inv.reserve("INK-1", 4) }
    }

    @Test
    fun `release frees reserved stock`() {
        val inv = inventory()
        inv.reserve("PEN-1", 4)
        inv.release("PEN-1", 4)
        assertEquals(10, inv.available("PEN-1"))
    }

    @Test
    fun `restock adds stock`() {
        val inv = inventory()
        inv.restock("PEN-1", 5)
        assertEquals(15, inv.available("PEN-1"))
    }

    @Test
    fun `commit removes stock for good`() {
        val inv = inventory()
        inv.reserve("PEN-1", 2)
        inv.commit("PEN-1", 2)
        assertEquals(8, inv.available("PEN-1"))
    }

    @Test
    fun `low stock lists skus at or below the threshold`() {
        val inv = inventory()
        assertEquals(listOf("INK-1"), inv.lowStock())
    }
}
