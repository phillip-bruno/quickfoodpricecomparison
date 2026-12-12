package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeHistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.setMainScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.testViewModel
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.waitForText
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.tabLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Drives the real MainScreen + MainViewModel (over in-memory fakes) the way a user would:
 * typing, tapping and reading what's on screen.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class MainScreenBehaviorTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun searchAndSelect(query: String, foodName: String) {
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput(query)
        composeRule.onNodeWithText(foodName).performClick()
    }

    private fun enterPrice(price: String) =
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).performTextReplacement(price)

    private fun convert() = composeRule.onNodeWithText("Convert").performClick()

    private fun historyRow(index: Int) = composeRule.onNodeWithTag(TestTags.historyRow(index)).performScrollTo()

    @Test
    fun `fresh launch shows default inputs, empty history and no results`() {
        composeRule.setMainScreen(testViewModel())

        composeRule.onNodeWithTag(TestTags.CURRENCY_FIELD).assertTextEquals("$")
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextEquals("1")
        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("Price per kilogram")
        composeRule.onNodeWithText("No conversions yet. Press Convert to get started.").assertIsDisplayed()
        composeRule.onNodeWithText("Price Per Unit").assertDoesNotExist()
        composeRule.onNodeWithText("Clear").assertDoesNotExist()
    }

    @Test
    fun `typing a search shows matching foods with their category`() {
        composeRule.setMainScreen(testViewModel())

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("mil")

        composeRule.onNodeWithText("Milk").assertIsDisplayed()
        composeRule.onNodeWithText("Dairy").assertIsDisplayed()
        composeRule.onNodeWithText("Water").assertDoesNotExist()
    }

    @Test
    fun `search matches on category too`() {
        composeRule.setMainScreen(testViewModel())

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("cereal")

        composeRule.onNodeWithText("Flour, wheat").assertIsDisplayed()
    }

    @Test
    fun `selecting a food closes the dropdown and shows its info`() {
        composeRule.setMainScreen(testViewModel())

        searchAndSelect("mil", "Milk")

        composeRule.onNodeWithText("Dairy").assertDoesNotExist()
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Milk")
        composeRule.onNodeWithText("Category: Dairy | Density: 1.03 g/ml | Source: USDA").assertIsDisplayed()
    }

    @Test
    fun `a search with no results says so`() {
        composeRule.setMainScreen(testViewModel())

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("zzz")

        composeRule.onNodeWithText("No matches").assertIsDisplayed()
    }

    @Test
    fun `the clear icon empties the search and forgets the selected food`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")

        composeRule.onNodeWithContentDescription("Clear").performClick()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextEquals("Search food or category", "")
        composeRule.onNodeWithText("Category: Beverages | Density: 1.0 g/ml").assertDoesNotExist()
    }

    @Test
    fun `convert without a food does nothing`() {
        val history = FakeHistoryStore()
        composeRule.setMainScreen(testViewModel(history = history))

        convert()

        composeRule.onNodeWithText("Price Per Unit").assertDoesNotExist()
        composeRule.onNodeWithText("No conversions yet. Press Convert to get started.").assertExists()
        assertTrue(history.saved.isEmpty())
    }

    @Test
    fun `a conversion shows the price per unit, results and a new history row`() {
        val history = FakeHistoryStore()
        composeRule.setMainScreen(testViewModel(history = history))
        enterPrice("10")
        searchAndSelect("wat", "Water")
        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).performTextInput("store A")

        convert()

        composeRule.onNodeWithText("Price Per Unit").assertIsDisplayed()
        // $10/kg is $0.01/g: shown both as the price per unit and in the "per 1 gram" row.
        composeRule.onAllNodesWithText("$0.01").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Results").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Price per 1 kilogram:").assertExists()
        composeRule.onNodeWithText("Clear").assertIsDisplayed()
        historyRow(0)
            .assertTextContains("Price per kilogram")
            .assertTextContains("10")
            .assertTextContains("Water")
            .assertTextContains("store A")
        composeRule.onNodeWithText("No conversions yet. Press Convert to get started.").assertDoesNotExist()
        assertEquals(1, history.saved.size)
    }

    @Test
    fun `an invalid price shows an error until it is edited`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")
        enterPrice("-1")

        convert()

        composeRule.onNodeWithText("Price can't be negative").assertIsDisplayed()
        composeRule.onNodeWithText("Price Per Unit").assertDoesNotExist()

        enterPrice("2")

        composeRule.onNodeWithText("Price can't be negative").assertDoesNotExist()
    }

    @Test
    fun `the chosen unit is used for the conversion`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")

        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).performClick()
        composeRule.onNodeWithText("Price per pound").performScrollTo().performClick()
        convert()

        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("Price per pound")
        historyRow(0).assertTextContains("Price per pound")
        // $1/lb is $1 for the "Price per 1 pound" result row.
        composeRule.onNodeWithText(tabLabel("American Mass")).performScrollTo().performClick()
        composeRule.onNodeWithText("Price per 1 pound:").assertExists()
        composeRule.onAllNodesWithText("$1").onFirst().assertExists()
    }

    @Test
    fun `result tabs switch between unit families`() {
        composeRule.setMainScreen(testViewModel())
        enterPrice("10")
        searchAndSelect("wat", "Water")
        convert()

        composeRule.onNodeWithText(tabLabel("American Volume")).performScrollTo().performClick()

        composeRule.onNodeWithText("Price per 1 cup:").assertExists()
        // Water is 1 g/ml, so a 236.588 ml cup at $10/kg costs $2.36588.
        composeRule.onNodeWithText("$2.36588").assertExists()
        composeRule.onNodeWithText("Price per 1 kilogram:").assertDoesNotExist()

        composeRule.onNodeWithText(tabLabel("Metric Volume")).performClick()

        composeRule.onNodeWithText("Price per 1 liter:").assertExists()
        composeRule.onNodeWithText("Price per 1 cup:").assertDoesNotExist()
    }

    @Test
    fun `clear button resets inputs but keeps currency and history`() {
        composeRule.setMainScreen(testViewModel())
        composeRule.onNodeWithTag(TestTags.CURRENCY_FIELD).performTextReplacement("€")
        enterPrice("10")
        searchAndSelect("wat", "Water")
        convert()

        composeRule.onNodeWithText("Clear").performClick()

        composeRule.onNodeWithTag(TestTags.CURRENCY_FIELD).assertTextEquals("€")
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextEquals("1")
        composeRule.onNodeWithText("Price Per Unit").assertDoesNotExist()
        composeRule.onNodeWithText("Clear").assertDoesNotExist()
        historyRow(0).assertTextContains("Water")
    }

    @Test
    fun `menu clear input resets the inputs`() {
        composeRule.setMainScreen(testViewModel())
        enterPrice("7")
        searchAndSelect("wat", "Water")
        convert()

        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Clear Input").performClick()

        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextEquals("1")
        composeRule.onNodeWithText("Price Per Unit").assertDoesNotExist()
        composeRule.onNodeWithText("Clear Input").assertDoesNotExist() // menu closed
    }

    @Test
    fun `menu clear history empties the list and the store`() {
        val history = FakeHistoryStore(initial = listOf(HistoryEntry("Price per gram", "3", "Milk", "")))
        composeRule.setMainScreen(testViewModel(history = history))
        historyRow(0).assertTextContains("Milk")

        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Clear History").performClick()

        composeRule.onNodeWithText("No conversions yet. Press Convert to get started.").assertExists()
        composeRule.onNodeWithTag(TestTags.historyRow(0)).assertDoesNotExist()
        assertTrue(history.cleared)
    }

    @Test
    fun `saved history is shown on launch`() {
        val history = FakeHistoryStore(
            initial = listOf(
                HistoryEntry("Price per kilogram", "2", "Water", "tap"),
                HistoryEntry("Price per gram", "3", "Milk", "")
            )
        )
        composeRule.setMainScreen(testViewModel(history = history))

        historyRow(0).assertTextContains("Water").assertTextContains("tap")
        historyRow(1).assertTextContains("Milk")
    }

    @Test
    fun `tapping a history row restores its inputs and reruns the conversion`() {
        val entry = HistoryEntry("Price per 500 grams", "4", "Milk", "corner shop")
        composeRule.setMainScreen(testViewModel(history = FakeHistoryStore(initial = listOf(entry))))

        historyRow(0).performClick()

        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).performScrollTo().assertTextEquals("4")
        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("Price per 500 grams")
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Milk")
        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).assertTextContains("corner shop")
        // $4 per 500 g = $0.008/g.
        composeRule.onNodeWithText("Price Per Unit").assertIsDisplayed()
        composeRule.onAllNodesWithText("$0.008").onFirst().assertIsDisplayed()
    }

    @Test
    fun `a failed save is reported in a snackbar`() {
        val history = FakeHistoryStore().apply { failSave = true }
        composeRule.setMainScreen(testViewModel(history = history))
        searchAndSelect("wat", "Water")

        convert()

        composeRule.waitForText("Couldn't save history")
    }
}
