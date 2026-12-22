package com.example.shop.inventory

class OutOfStockException(sku: String, requested: Int, available: Int) :
    RuntimeException("$sku: requested $requested, only $available available")

class Inventory(initial: Map<String, Int> = emptyMap()) {
    private val stock = HashMap(initial)
    private val reserved = HashMap<String, Int>()

    fun available(sku: String): Int {
        val onHand = stock[sku] ?: 0
        val held = reserved[sku] ?: 0
        return onHand - held
    }

    fun restock(sku: String, quantity: Int) {
        require(quantity > 0) { "quantity must be positive" }
        stock[sku] = (stock[sku] ?: 0) + quantity
    }

    fun reserve(sku: String, quantity: Int) {
        require(quantity > 0) { "quantity must be positive" }
        val free = available(sku)
        if (quantity > free) {
            throw OutOfStockException(sku, quantity, free)
        }
        reserved[sku] = (reserved[sku] ?: 0) + quantity
    }

    fun release(sku: String, quantity: Int) {
        val held = reserved[sku] ?: return
        val left = held - quantity
        if (left <= 0) reserved.remove(sku) else reserved[sku] = left
    }

    /** Turns a reservation into a sale: the stock is gone for good. */
    fun commit(sku: String, quantity: Int) {
        val held = reserved[sku] ?: 0
        check(held >= quantity) { "nothing reserved for $sku" }
        reserved[sku] = held - quantity
        stock[sku] = stock.getValue(sku) - quantity
    }

    fun lowStock(threshold: Int = 5): List<String> {
        return stock.keys.filter { available(it) <= threshold }.sorted()
    }
}
