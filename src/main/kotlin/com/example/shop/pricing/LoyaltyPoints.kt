package com.example.shop.pricing

enum class Tier { BRONZE, SILVER, GOLD }

/** Loyalty points: 1 point per whole currency unit spent, with a bonus for higher tiers. */
object LoyaltyPoints {
    const val POINT_VALUE_CENTS = 2L
    const val MAX_REDEEM_PERCENT = 50

    fun tierFor(lifetimePoints: Int): Tier = when {
        lifetimePoints >= 5000 -> Tier.GOLD
        lifetimePoints >= 1000 -> Tier.SILVER
        else -> Tier.BRONZE
    }

    fun pointsEarned(totalCents: Long, tier: Tier): Int {
        if (totalCents <= 0) return 0
        val base = (totalCents / 100).toInt()
        return when (tier) {
            Tier.BRONZE -> base
            Tier.SILVER -> base + base / 4
            Tier.GOLD -> base + base / 2
        }
    }

    /** How many cents `points` are worth on an order, never more than half the order. */
    fun redeemableCents(points: Int, orderCents: Long): Long {
        if (points <= 0 || orderCents <= 0) return 0
        val worth = points * POINT_VALUE_CENTS
        val cap = orderCents * MAX_REDEEM_PERCENT / 100
        return minOf(worth, cap)
    }
}
