package com.example.shop.pricing

import com.example.shop.util.Money

class TaxCalculator(private val ratesByRegion: Map<String, Int>) {
    private val defaultRate = 20

    fun rateFor(region: String?): Int {
        val key = region?.trim()?.uppercase() ?: return defaultRate
        return ratesByRegion[key] ?: defaultRate
    }

    fun taxOn(netCents: Long, region: String?, taxExempt: Boolean = false): Long {
        if (taxExempt) return 0
        if (netCents <= 0) return 0
        return Money.percentOf(netCents, rateFor(region))
    }

    fun grossOf(netCents: Long, region: String?): Long {
        return netCents + taxOn(netCents, region)
    }
}
