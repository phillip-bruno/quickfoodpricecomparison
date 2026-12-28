package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SelectionListTest {

    /** History files contain these names. A changed name breaks the old entries of each user. */
    @Test
    fun `the unit names in history files do not change`() {
        assertEquals(
            listOf(
                "Price per kilogram", "Price per 900 grams", "Price per 800 grams", "Price per 750 grams",
                "Price per 700 grams", "Price per 600 grams", "Price per 500 grams", "Price per 400 grams",
                "Price per 250 grams", "Price per 200 grams", "Price per 100 grams", "Price per gram",
                "Price per milligram", "Price per pound", "Price per 12 oz", "Price per 8 oz", "Price per 6 oz",
                "Price per 4 oz", "Price per 2 oz", "Price per oz"
            ),
            SELECTION_LIST.map { it.name }
        )
    }

    @Test
    fun `each unit has a short label and a text without the prefix`() {
        val labels = SELECTION_LIST.associate { it.unitText to it.shortLabel }
        assertEquals("kg", labels["kilogram"])
        assertEquals("500 g", labels["500 grams"])
        assertEquals("lb", labels["pound"])
        assertEquals("12 oz", labels["12 oz"])
    }
}
