package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.espresso.Espresso.pressBack
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.BEEF
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeHistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeSettingsStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.TEST_FOODS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.setMainScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.testViewModel
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.waitForText
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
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

    private fun setCurrency(symbol: String) {
        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.CURRENCY_FIELD).performTextReplacement(symbol)
        composeRule.onNodeWithText("Save").performClick()
    }

    private fun edit() = composeRule.onNodeWithText("Edit").performScrollTo().performClick()

    private fun assertResult(size: String, price: String) =
        composeRule.onNode(hasText(size) and hasText(price)).performScrollTo().assertIsDisplayed()

    private fun openHistory() = composeRule.onNodeWithContentDescription("History").performClick()

    private fun convert() = composeRule.onNodeWithText("Convert").performClick()

    private fun historyRow(index: Int) = composeRule.onNodeWithTag(TestTags.historyRow(index)).performScrollTo()

    @Test
    fun `fresh launch shows default inputs, empty history and no results`() {
        composeRule.setMainScreen(testViewModel())

        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).assertTextEquals("$")
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextEquals("Price", "1")
        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("kilogram")
        composeRule.onNodeWithText("Recent").assertDoesNotExist()
        composeRule.onNodeWithText("Show all sizes").assertDoesNotExist()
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
    fun `a changed search scrolls the dropdown back to the best match`() {
        val foods = (1..30).map { FoodDensity(foodName = "Bean $it", gMl = 1.0) }
        composeRule.setMainScreen(testViewModel(foods = foods))
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("bea")
        composeRule.onNodeWithText("Bean 30").performScrollTo()
        composeRule.onNodeWithText("Bean 1").assertIsNotDisplayed()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextReplacement("bean")

        composeRule.onNodeWithText("Bean 1").assertIsDisplayed()
    }

    @Test
    fun `selecting a food closes the dropdown and fills the field`() {
        composeRule.setMainScreen(testViewModel())

        searchAndSelect("mil", "Milk")

        composeRule.onNodeWithText("Dairy").assertDoesNotExist()
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Milk")
    }

    private fun openFoodField() = composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performClick()

    @Test
    fun `the empty food field shows groups, and a group shows its foods to select`() {
        composeRule.setMainScreen(testViewModel())
        composeRule.onNodeWithText("Food groups").assertDoesNotExist()

        openFoodField()
        composeRule.onNodeWithText("Food groups").assertIsDisplayed()
        composeRule.onNodeWithText("Recent foods").assertDoesNotExist()
        composeRule.onNodeWithText("Dairy").performClick()
        composeRule.onNodeWithText("Beverages").assertDoesNotExist()
        composeRule.onNodeWithText("Milk").performClick()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Milk")
        composeRule.onNodeWithText("Food groups").assertDoesNotExist()
    }

    @Test
    fun `the back item and the back button go from a group to the groups, then close them`() {
        composeRule.setMainScreen(testViewModel())
        openFoodField()

        composeRule.onNodeWithText("Dairy").performClick()
        composeRule.onNodeWithContentDescription("Back to food groups").performClick()
        composeRule.onNodeWithText("Food groups").assertIsDisplayed()

        composeRule.onNodeWithText("Dairy").performClick()
        pressBack()
        composeRule.onNodeWithText("Food groups").assertIsDisplayed()
        pressBack()
        composeRule.onNodeWithText("Food groups").assertDoesNotExist()
    }

    @Test
    fun `a recent food can be selected again`() {
        val history = FakeHistoryStore(initial = listOf(HistoryEntry("Price per kilogram", "2", "Water", "")))
        composeRule.setMainScreen(testViewModel(history = history))

        openFoodField()
        composeRule.onNodeWithText("Recent foods").assertIsDisplayed()
        // The history section below also shows "Water", so select the row in the dropdown.
        composeRule.onNode(hasText("Water") and hasText("Beverages")).performClick()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Water")
    }

    @Test
    fun `text replaces the open group with search results`() {
        composeRule.setMainScreen(testViewModel())
        openFoodField()
        composeRule.onNodeWithText("Dairy").performClick()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("wat")
        composeRule.onNodeWithText("Water").assertIsDisplayed()
        composeRule.onNodeWithText("Milk").assertDoesNotExist()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextReplacement("")
        composeRule.onNodeWithText("Food groups").assertIsDisplayed()
    }

    @Test
    fun `the close icon, a tap on an empty area and another field close the food groups`() {
        composeRule.setMainScreen(testViewModel())
        val closeActions = listOf<() -> Unit>(
            { composeRule.onNodeWithContentDescription("Close").performClick() },
            { composeRule.onAllNodes(isRoot()).onFirst().performTouchInput { click(Offset(centerX, bottom - 40f)) } },
            { composeRule.onNodeWithTag(TestTags.PRICE_FIELD).performClick() }
        )
        for (close in closeActions) {
            openFoodField()
            composeRule.onNodeWithText("Food groups").assertIsDisplayed()
            close()
            composeRule.onNodeWithText("Food groups").assertDoesNotExist()
        }
    }

    @Test
    fun `a food without a density has no volume prices`() {
        composeRule.setMainScreen(testViewModel(foods = TEST_FOODS + BEEF))
        searchAndSelect("bee", "Ground beef")
        convert()

        assertResult("500 g", "$0.50")
        composeRule.onNodeWithText("No volume prices for this food").assertExists()
        composeRule.onNodeWithText("1 L").assertDoesNotExist()

        composeRule.onNodeWithText("Show all sizes").performScrollTo().performClick()
        composeRule.onNodeWithText("Category: Meat | Mass prices only").performScrollTo().assertIsDisplayed()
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

        composeRule.onNodeWithContentDescription("Clear food").performClick()

        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextEquals("Food", "")
    }

    @Test
    fun `convert without a food asks for a food`() {
        val history = FakeHistoryStore()
        composeRule.setMainScreen(testViewModel(history = history))

        convert()

        composeRule.onNodeWithText("Show all sizes").assertDoesNotExist()
        composeRule.onNodeWithText("Recent").assertDoesNotExist()
        composeRule.onNodeWithText("Select a food").assertIsDisplayed()
        assertTrue(history.saved.isEmpty())

        searchAndSelect("wat", "Water")
        composeRule.onNodeWithText("Select a food").assertDoesNotExist()
    }

    @Test
    fun `the currency symbol opens a dialog, and only Save changes and stores it`() {
        val settings = FakeSettingsStore()
        composeRule.setMainScreen(testViewModel(settings = settings))

        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.CURRENCY_FIELD).performTextReplacement("£")
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).assertTextEquals("$")

        setCurrency("CHF")
        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).assertTextEquals("CHF")
        assertEquals("CHF", settings.currency)
    }

    @Test
    fun `an empty currency symbol keeps a visible button`() {
        composeRule.setMainScreen(testViewModel(settings = FakeSettingsStore(initialCurrency = "")))

        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).assertTextEquals("¤").assertIsDisplayed()
    }

    @Test
    fun `the note field is hidden until the user adds a note`() {
        composeRule.setMainScreen(testViewModel())
        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).assertDoesNotExist()

        composeRule.onNodeWithText("Add a note").performClick()

        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).assertIsFocused()
        composeRule.onNodeWithText("Add a note").assertDoesNotExist()
    }

    @Test
    fun `a conversion opens the result with the entered price and the common sizes`() {
        val history = FakeHistoryStore()
        composeRule.setMainScreen(testViewModel(history = history))
        enterPrice("10")
        searchAndSelect("mil", "Milk")
        composeRule.onNodeWithText("Add a note").performClick()
        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).assertIsFocused().performTextInput("store A")

        convert()

        composeRule.onNodeWithText("Milk").assertIsDisplayed()
        composeRule.onNodeWithText("$10.00 per kilogram").assertIsDisplayed()
        composeRule.onNodeWithText("store A").assertIsDisplayed()
        composeRule.onNode(hasText("$10.00") and hasText("per kilogram")).assertIsDisplayed()
        assertResult("500 g", "$5.00")
        assertResult("100 g", "$1.00")
        // Milk is 1.03 g/ml, so a liter is 1030 g.
        assertResult("1 L", "$10.30")
        assertResult("100 ml", "$1.03")
        composeRule.onNodeWithText("1 g").assertDoesNotExist()
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertDoesNotExist()
        assertEquals(1, history.saved.size)

        edit()
        historyRow(0)
            .assertTextContains("10.00 / kg")
            .assertTextContains("Milk")
            .assertTextContains("store A")
    }

    @Test
    fun `the common sizes fit on the screen without a scroll`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")
        convert()

        composeRule.onNodeWithText("Show all sizes").assertIsDisplayed()
        composeRule.onNodeWithText("US").performClick()
        composeRule.onNodeWithText("Show all sizes").assertIsDisplayed()
    }

    @Test
    fun `Edit and the two Back controls return to the form and keep the inputs`() {
        composeRule.setMainScreen(testViewModel())
        enterPrice("10")
        searchAndSelect("wat", "Water")
        val waysBack = listOf<() -> Unit>(
            { edit() },
            { composeRule.onNodeWithContentDescription("Back").performClick() },
            { pressBack() }
        )
        for (goBack in waysBack) {
            convert()
            composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertDoesNotExist()
            goBack()
            composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextContains("10")
            composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Water")
        }
    }

    @Test
    fun `show all sizes adds the other sizes and the food information`() {
        composeRule.setMainScreen(testViewModel())
        enterPrice("10")
        searchAndSelect("mil", "Milk")
        convert()

        composeRule.onNodeWithText("Show all sizes").performClick()

        assertResult("1 kg", "$10.00")
        assertResult("1 g", "$0.01")
        composeRule.onNodeWithText("Category: Dairy | Density: 1.03 g/ml | Source: USDA").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithText("Show fewer sizes").performScrollTo().performClick()
        composeRule.onNodeWithText("1 g").assertDoesNotExist()
    }

    @Test
    fun `an invalid price shows an error until it is edited`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")
        enterPrice("-1")

        convert()

        composeRule.onNodeWithText("Price can't be negative").assertIsDisplayed()
        composeRule.onNodeWithText("Show all sizes").assertDoesNotExist()

        enterPrice("2")

        composeRule.onNodeWithText("Price can't be negative").assertDoesNotExist()
    }

    @Test
    fun `the chosen unit is used for the conversion`() {
        composeRule.setMainScreen(testViewModel())
        searchAndSelect("wat", "Water")

        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).performClick()
        composeRule.onNodeWithText("pound").performScrollTo().performClick()
        convert()

        composeRule.onNodeWithText("$1.00 per pound").assertIsDisplayed()
        composeRule.onNodeWithText("US").performClick()
        composeRule.onNode(hasText("$1.00") and hasText("per pound")).assertIsDisplayed()

        edit()
        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("pound")
        historyRow(0).assertTextContains("1.00 / lb")
    }

    @Test
    fun `the unit system changes all the results and stays for the next conversion`() {
        composeRule.setMainScreen(testViewModel())
        enterPrice("10")
        searchAndSelect("wat", "Water")
        convert()

        composeRule.onNodeWithText("US").performClick()

        // $10/kg is $4.53592/lb.
        composeRule.onNode(hasText("$4.54") and hasText("per pound")).assertIsDisplayed()
        // Water is 1 g/ml, so a 946.353 ml quart costs $9.46353.
        assertResult("1 quart", "$9.46")
        composeRule.onNodeWithText("500 g").assertDoesNotExist()

        edit()
        convert()
        composeRule.onNodeWithText("US").assertIsSelected()

        composeRule.onNodeWithText("Metric").performClick()
        assertResult("1 L", "$10.00")
        composeRule.onNodeWithText("1 quart").assertDoesNotExist()
    }

    @Test
    fun `clear button resets inputs but keeps currency and history`() {
        composeRule.setMainScreen(testViewModel())
        setCurrency("€")
        enterPrice("10")
        searchAndSelect("wat", "Water")
        convert()
        composeRule.onNodeWithText("€10.00 per kilogram").assertIsDisplayed()
        edit()

        composeRule.onNodeWithText("Clear").performClick()

        composeRule.onNodeWithTag(TestTags.CURRENCY_BUTTON).assertTextEquals("€")
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertTextEquals("Price", "1")
        composeRule.onNodeWithText("Show all sizes").assertDoesNotExist()
        composeRule.onNodeWithText("Clear").assertDoesNotExist()
        historyRow(0).assertTextContains("Water")
    }

    @Test
    fun `clear history empties the list and the store, and Undo restores them`() {
        val entry = HistoryEntry("Price per gram", "3", "Milk", "")
        val history = FakeHistoryStore(initial = listOf(entry))
        composeRule.setMainScreen(testViewModel(history = history))
        openHistory()
        historyRow(0).assertTextContains("Milk")

        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Clear history").performClick()

        composeRule.onNodeWithText("No conversions yet. Your conversions will show here.").assertIsDisplayed()
        composeRule.onNodeWithTag(TestTags.historyRow(0)).assertDoesNotExist()
        assertTrue(history.cleared)
        assertTrue(history.saved.isEmpty())

        composeRule.waitForText("History cleared")
        composeRule.onNodeWithText("Undo").performClick()

        composeRule.waitForText("Milk")
        historyRow(0).assertTextContains("3.00 / g")
        assertEquals(listOf(entry), history.saved)
    }

    @Test
    fun `the form shows the three newest entries, and See all opens the full history`() {
        val names = listOf("Water", "Milk", "Flour, wheat", "Milk")
        val entries = names.mapIndexed { i, food -> HistoryEntry("Price per kilogram", "${i + 1}", food, "note $i") }
        composeRule.setMainScreen(testViewModel(history = FakeHistoryStore(initial = entries)))

        historyRow(0).assertTextContains("4.00 / kg").assertTextContains("note 3")
        historyRow(2).assertTextContains("2.00 / kg")
        composeRule.onNodeWithTag(TestTags.historyRow(3)).assertDoesNotExist()

        composeRule.onNodeWithText("See all").performScrollTo().performClick()

        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertDoesNotExist()
        historyRow(0).assertTextContains("4.00 / kg")
        historyRow(3).assertTextContains("Water").assertTextContains("1.00 / kg").assertTextContains("note 0")
    }

    @Test
    fun `Back closes the history and shows the screen below it`() {
        composeRule.setMainScreen(testViewModel())
        val waysBack = listOf<() -> Unit>(
            { composeRule.onNodeWithContentDescription("Back").performClick() },
            { pressBack() }
        )
        for (goBack in waysBack) {
            openHistory()
            composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertDoesNotExist()
            goBack()
            composeRule.onNodeWithTag(TestTags.PRICE_FIELD).assertIsDisplayed()
        }

        searchAndSelect("wat", "Water")
        convert()
        for (goBack in waysBack) {
            openHistory()
            composeRule.onNodeWithText("Show all sizes").assertDoesNotExist()
            goBack()
            composeRule.onNodeWithText("Show all sizes").assertIsDisplayed()
        }
    }

    @Test
    fun `an entry on the history screen opens its result`() {
        val entry = HistoryEntry("Price per 500 grams", "4", "Milk", "")
        composeRule.setMainScreen(testViewModel(history = FakeHistoryStore(initial = listOf(entry))))
        openHistory()

        historyRow(0).performClick()

        composeRule.onNodeWithText("$4.00 per 500 grams").assertIsDisplayed()
    }

    @Test
    fun `an entry with missing or unknown data still shows`() {
        val entries = listOf(
            HistoryEntry("Price per stone", "2.345", null, null),
            HistoryEntry(null, "abc", "Water", null)
        )
        composeRule.setMainScreen(testViewModel(history = FakeHistoryStore(initial = entries)))

        historyRow(0).assertTextContains("Water").assertTextContains("abc")
        historyRow(1).assertTextContains("Unknown food").assertTextContains("2.345 / Price per stone")
    }

    @Test
    fun `tapping a history row restores its inputs and reruns the conversion`() {
        val entry = HistoryEntry("Price per 500 grams", "4", "Milk", "corner shop")
        composeRule.setMainScreen(testViewModel(history = FakeHistoryStore(initial = listOf(entry))))

        historyRow(0).performClick()

        composeRule.onNodeWithText("$4.00 per 500 grams").assertIsDisplayed()
        composeRule.onNodeWithText("corner shop").assertIsDisplayed()
        composeRule.onNode(hasText("$8.00") and hasText("per kilogram")).assertIsDisplayed()

        edit()
        composeRule.onNodeWithTag(TestTags.PRICE_FIELD).performScrollTo().assertTextContains("4")
        composeRule.onNodeWithTag(TestTags.UNIT_SELECTOR).assertTextContains("500 grams")
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).assertTextContains("Milk")
        composeRule.onNodeWithTag(TestTags.COMMENT_FIELD).assertTextContains("corner shop")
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
