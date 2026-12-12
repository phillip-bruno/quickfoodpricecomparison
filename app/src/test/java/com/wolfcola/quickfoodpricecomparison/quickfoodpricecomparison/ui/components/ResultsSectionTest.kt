package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.PriceConverter
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.CONVERSION_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.QuickFoodPriceComparisonTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ResultsSectionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val prices = PriceConverter.convertAllPrices(
        price = 10.0, sourceMassInGrams = 1000.0, densityGPerMl = 1.0, units = CONVERSION_UNITS
    )

    @Test
    fun `selected tab survives activity recreation`() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            QuickFoodPriceComparisonTheme { ResultsSection(currency = "$", prices = prices) }
        }
        composeRule.onNodeWithText(tabLabel("Metric Volume")).performClick()
        composeRule.onNodeWithText("Price per 1 liter:").assertExists()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText(tabLabel("Metric Volume")).assertIsSelected()
        composeRule.onNodeWithText("Price per 1 liter:").assertExists()
        composeRule.onNodeWithText("Price per 1 kilogram:").assertDoesNotExist()
    }
}
