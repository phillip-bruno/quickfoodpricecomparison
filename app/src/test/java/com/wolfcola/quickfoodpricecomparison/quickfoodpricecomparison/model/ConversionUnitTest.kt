package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversionUnitTest {

    @Test
    fun `equal symbol and value are treated as the same unit`() {
        assertEquals(ConversionUnit(UnitSymbol.KG, 1.0), ConversionUnit(UnitSymbol.KG, 1.0))
        assertFalse(ConversionUnit(UnitSymbol.KG, 1.0) == ConversionUnit(UnitSymbol.G, 1.0))
        assertFalse(ConversionUnit(UnitSymbol.G, 500.0) == ConversionUnit(UnitSymbol.G, 100.0))
    }

    @Test
    fun `label for g 500 is 500 g`() {
        val unit = ConversionUnit(UnitSymbol.G, 500.0)
        assertEquals("500 g", unit.label())
    }

    @Test
    fun `label for gallon half is 0_5 gallon`() {
        val unit = ConversionUnit(UnitSymbol.GALLON, 0.5)
        assertEquals("0.5 gallon", unit.label())
    }

    @Test
    fun `label for fluid ounce uses its short name`() {
        val unit = ConversionUnit(UnitSymbol.FLUID_OUNCE, 1.0)
        assertEquals("1 fl oz", unit.label())
    }

    @Test
    fun `isMass true for metric mass`() {
        val unit = ConversionUnit(UnitSymbol.KG, 1.0)
        assertTrue(unit.isMass)
        assertFalse(unit.isVolume)
    }

    @Test
    fun `isMass true for imperial mass`() {
        val unit = ConversionUnit(UnitSymbol.LBS, 1.0)
        assertTrue(unit.isMass)
        assertFalse(unit.isVolume)
    }

    @Test
    fun `isVolume true for metric volume`() {
        val unit = ConversionUnit(UnitSymbol.L, 1.0)
        assertFalse(unit.isMass)
        assertTrue(unit.isVolume)
    }

    @Test
    fun `isVolume true for imperial volume`() {
        val unit = ConversionUnit(UnitSymbol.GALLON, 1.0)
        assertFalse(unit.isMass)
        assertTrue(unit.isVolume)
    }
}
