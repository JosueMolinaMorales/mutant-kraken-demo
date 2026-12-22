package com.example.shop.pricing

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoyaltyPointsTest {
    @Test
    fun `new customers are bronze`() {
        assertEquals(Tier.BRONZE, LoyaltyPoints.tierFor(10))
    }

    @Test
    fun `bronze earns one point per unit`() {
        assertEquals(20, LoyaltyPoints.pointsEarned(2000, Tier.BRONZE))
    }

    @Test
    fun `gold earns a bonus`() {
        assertTrue(LoyaltyPoints.pointsEarned(2000, Tier.GOLD) > 20)
    }

    @Test
    fun `points can be redeemed`() {
        assertTrue(LoyaltyPoints.redeemableCents(100, 10000) > 0)
    }
}
