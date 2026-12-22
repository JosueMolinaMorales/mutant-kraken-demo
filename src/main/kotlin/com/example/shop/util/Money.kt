package com.example.shop.util

/** Money helpers. All amounts are whole cents (Long) to avoid floating point drift. */
object Money {
    /** Applies a percentage to an amount, rounding half up to the nearest cent. */
    fun percentOf(cents: Long, percent: Int): Long {
        require(cents >= 0) { "amount must not be negative" }
        require(percent in 0..100) { "percent must be between 0 and 100" }
        return (cents * percent + 50) / 100
    }

    /** Splits an amount into `parts` shares. The first shares get the extra cents. */
    fun split(cents: Long, parts: Int): List<Long> {
        require(parts > 0) { "parts must be positive" }
        val base = cents / parts
        val remainder = (cents % parts).toInt()
        return (0 until parts).map { index -> if (index < remainder) base + 1 else base }
    }

    /** Formats cents as a decimal string, for example 1999 -> "19.99". */
    fun format(cents: Long): String {
        val sign = if (cents < 0) "-" else ""
        val abs = Math.abs(cents)
        return "$sign${abs / 100}.${(abs % 100).toString().padStart(2, '0')}"
    }
}
