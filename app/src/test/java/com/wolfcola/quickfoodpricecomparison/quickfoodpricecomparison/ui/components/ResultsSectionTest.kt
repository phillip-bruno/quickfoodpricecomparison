package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.PriceConverter
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.COMMON_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.CONVERSION_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.QuickFoodPriceComparisonTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ResultsSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val prices = PriceConverter.convertAllPrices(
        price = 10.0, sourceMassInGrams = 1000.0, densityGPerMl = 1.0, units = CONVERSION_UNITS
    )

    @Test
    fun `the list of all sizes stays open after activity recreation`() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            QuickFoodPriceComparisonTheme { ResultsSection("$", prices, UnitSystem.METRIC, onUnitSystemSelected = {}) }
        }
        composeRule.onNodeWithText("1 mg").assertDoesNotExist()
        composeRule.onNodeWithText("Show all sizes").performClick()
        composeRule.onNodeWithText("1 mg").assertExists()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("1 mg").assertExists()
    }

    @Test
    fun `the main unit and the common units are conversion units of each system`() {
        for (system in UnitSystem.entries) {
            val units = CONVERSION_UNITS.filter { it.category == system.mass || it.category == system.volume }
            assertTrue(system.mainUnit in units)
            assertTrue(COMMON_UNITS.count { it in units } >= 4)
        }
        assertTrue(CONVERSION_UNITS.containsAll(COMMON_UNITS))
    }
}
