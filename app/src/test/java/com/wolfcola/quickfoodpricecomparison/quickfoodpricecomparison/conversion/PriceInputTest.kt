package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceInputTest {

    @Test
    fun `accepts non-negative numbers, ignoring surrounding whitespace`() {
        assertEquals(PriceInput.Valid(0.0), PriceInput.parse("0"))
        assertEquals(PriceInput.Valid(12.5), PriceInput.parse(" 12.5 "))
    }

    @Test
    fun `rejects blank, non-numeric, non-finite and negative input`() {
        for (bad in listOf("", "  ", "abc", "1,5", "NaN", "Infinity", "-0.01")) {
            assertTrue("'$bad' should be invalid", PriceInput.parse(bad) is PriceInput.Invalid)
        }
    }

    @Test
    fun `formatPrice uses plain notation for small values`() {
        assertEquals("$0.00035", formatPrice("$", 0.00035))
        assertEquals("$0.01", formatPrice("$", 0.01))
    }

    @Test
    fun `formatPrice shows two decimals for prices of 1 or more`() {
        assertEquals("€10.00", formatPrice("€", 10.0))
        assertEquals("€2.50", formatPrice("€", 2.50))
        assertEquals("€11.00", formatPrice("€", 11.00107))
        assertEquals("€1234.57", formatPrice("€", 1234.5678))
    }

    @Test
    fun `formatPrice keeps three significant digits below 1, and at least two decimals`() {
        assertEquals("€0.44", formatPrice("€", 0.44004))
        assertEquals("€0.123", formatPrice("€", 0.12346))
        assertEquals("€0.50", formatPrice("€", 0.5))
        assertEquals("€1.00", formatPrice("€", 0.9999))
        assertEquals("€0.00", formatPrice("€", 0.0))
    }

    @Test
    fun `formatEnteredPrice adds decimals but never rounds`() {
        assertEquals("2.00", formatEnteredPrice("2"))
        assertEquals("1.50", formatEnteredPrice(" 1.5 "))
        assertEquals("1.2599", formatEnteredPrice("1.2599"))
        assertEquals("abc", formatEnteredPrice("abc"))
        assertEquals("1e9", formatEnteredPrice("1e9"))
    }
}
