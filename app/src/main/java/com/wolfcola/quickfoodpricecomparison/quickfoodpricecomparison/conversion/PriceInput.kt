package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

sealed interface PriceInput {
    data class Valid(val value: Double) : PriceInput
    data class Invalid(val message: String) : PriceInput

    companion object {
        /**
         * The single place user-entered (or history-restored) price text is validated.
         * Note that String.toDoubleOrNull() happily accepts "NaN" and "Infinity", so finiteness
         * has to be checked explicitly.
         */
        fun parse(text: String): PriceInput {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return Invalid("Enter a price")
            val value = trimmed.toDoubleOrNull()
            return when {
                value == null || !value.isFinite() -> Invalid("Not a valid number")
                value < 0 -> Invalid("Price can't be negative")
                else -> Valid(value)
            }
        }
    }
}

/**
 * Formats a calculated price for display. A price of 1 or more has two decimals: "$11.00". A
 * smaller price keeps up to three significant digits, because a price per gram has no use as
 * "$0.00": "$0.44", "$0.011", "$0.00035". Always uses plain notation, never "$3.5E-4".
 */
fun formatPrice(currency: String, value: Double): String {
    val exact = BigDecimal.valueOf(value)
    val rounded = if (value >= 1) exact else exact.round(MathContext(3, RoundingMode.HALF_UP)).stripTrailingZeros()
    val decimals = if (value >= 1) 2 else rounded.scale().coerceAtLeast(2)
    return currency + rounded.setScale(decimals, RoundingMode.HALF_UP).toPlainString()
}

private val PLAIN_NUMBER = Regex("""\d+(\.\d+)?""")

/**
 * Formats a price that the user typed. Adds decimals ("2" becomes "2.00") but never rounds, so
 * the user always sees the price that the app used. Other text stays as it is.
 */
fun formatEnteredPrice(text: String): String {
    val trimmed = text.trim()
    if (!PLAIN_NUMBER.matches(trimmed)) return text
    val value = BigDecimal(trimmed)
    return value.setScale(value.scale().coerceAtLeast(2)).toPlainString()
}
