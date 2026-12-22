package com.example.shop.pricing

import com.example.shop.util.Money

sealed class DiscountRule {
    abstract fun discountFor(subtotalCents: Long, itemCount: Int): Long

    /** Percent off the whole cart once the subtotal reaches a minimum. */
    class PercentOff(private val percent: Int, private val minSubtotalCents: Long) : DiscountRule() {
        override fun discountFor(subtotalCents: Long, itemCount: Int): Long {
            if (subtotalCents < minSubtotalCents) return 0
            return Money.percentOf(subtotalCents, percent)
        }
    }

    /** A fixed amount off, never more than the subtotal. */
    class FixedOff(private val cents: Long) : DiscountRule() {
        override fun discountFor(subtotalCents: Long, itemCount: Int): Long {
            return minOf(cents, subtotalCents)
        }
    }

    /** Every third item is free, priced at the average item price. */
    class BulkItems(private val everyNth: Int = 3) : DiscountRule() {
        override fun discountFor(subtotalCents: Long, itemCount: Int): Long {
            if (itemCount < everyNth) return 0
            val free = itemCount / everyNth
            return subtotalCents / itemCount * free
        }
    }
}
