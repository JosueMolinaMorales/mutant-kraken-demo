package com.example.shop.pricing

import com.example.shop.cart.CartLine

data class PriceBreakdown(
    val subtotal: Long,
    val discount: Long,
    val tax: Long,
    val shipping: Long,
) {
    val total: Long get() = subtotal - discount + tax + shipping
}

class PriceCalculator(
    private val tax: TaxCalculator,
    private val rules: List<DiscountRule> = emptyList(),
) {
    companion object {
        const val FREE_SHIPPING_FROM = 5000L
        const val SHIPPING_FEE = 599L
    }

    fun price(lines: List<CartLine>, region: String?, taxExempt: Boolean = false): PriceBreakdown {
        if (lines.isEmpty()) return PriceBreakdown(0, 0, 0, 0)

        var subtotal = 0L
        var items = 0
        for (line in lines) {
            subtotal += line.unitPriceCents * line.quantity
            items += line.quantity
        }

        val discount = bestDiscount(subtotal, items)
        val net = subtotal - discount
        val taxAmount = tax.taxOn(net, region, taxExempt)
        val shipping = if (net >= FREE_SHIPPING_FROM) 0 else SHIPPING_FEE
        return PriceBreakdown(subtotal, discount, taxAmount, shipping)
    }

    private fun bestDiscount(subtotal: Long, items: Int): Long {
        var best = 0L
        for (rule in rules) {
            val value = rule.discountFor(subtotal, items)
            if (value > best) best = value
        }
        return minOf(best, subtotal)
    }
}
