package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.PriceConverter
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.CONVERSION_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodGroup
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.MILK
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.TEST_FOODS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.captureComponent
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.captureComponentLightAndDark
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.captureScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.setThemedComponent
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.CurrencyDialog
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.FoodSearchField
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.HistorySection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.InputSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.MainPrice
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.RecentSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.ResultsSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Golden images of each stateless section, fed fixed state. Record with
 * `./gradlew recordRoborazziDebug`, check with `./gradlew verifyRoborazziDebug`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ComponentScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val prices = PriceConverter.convertAllPrices(
        price = 4.99, sourceMassInGrams = 1000.0, densityGPerMl = MILK.gMl, units = CONVERSION_UNITS
    )

    @Composable
    private fun Input(state: MainUiState) = InputSection(
        state = state,
        onCurrencyChanged = {},
        onPriceChanged = {},
        onUnitSelected = {},
        onFoodSearchQueryChanged = {},
        onFoodSelected = {},
        onAddNote = {},
        onCommentChanged = {}
    )

    @Test
    fun input_default() = composeRule.captureComponentLightAndDark("input_default") {
        Input(MainUiState())
    }

    @Test
    fun input_priceError() = composeRule.captureComponentLightAndDark("input_price_error") {
        Input(MainUiState(price = "-3", priceError = "Price can't be negative"))
    }

    @Test
    fun input_noFoodError() = composeRule.captureComponentLightAndDark("input_no_food_error") {
        Input(MainUiState(foodError = "Select a food"))
    }

    @Test
    fun input_currencyDialog() {
        val setDark = composeRule.setThemedComponent {
            Input(MainUiState())
            CurrencyDialog(currency = "$", onSave = {}, onDismiss = {})
        }
        // The dialog is a separate window, so capture the whole screen rather than one node.
        composeRule.captureScreen("input_currency_dialog_light")
        setDark(true)
        composeRule.captureScreen("input_currency_dialog_dark")
    }

    @Test
    fun input_selectedFood() = composeRule.captureComponentLightAndDark("input_selected_food") {
        Input(
            MainUiState(
                price = "4.99",
                selectedUnitIndex = 13,
                selectedFood = MILK,
                foodSearchQuery = MILK.foodName,
                comment = "Corner shop",
                noteOpen = true
            )
        )
    }

    @Test
    fun input_longFoodName() = composeRule.captureComponentLightAndDark("input_long_food_name") {
        val food = FoodDensity(
            foodName = "Cheese, cheddar, shredded, loosely packed, reduced fat, store brand",
            gMl = 0.3381,
            biblioId = "USDA SR Legacy",
            category = "Dairy products and egg-based dishes"
        )
        Input(MainUiState(price = "123456.78", currency = "CHF", selectedFood = food, foodSearchQuery = food.foodName))
    }

    @Test
    fun foodSearch_dropdownOpen() {
        val setDark = composeRule.setThemedComponent {
            FoodSearchField(
                query = "a",
                results = TEST_FOODS,
                hasSelection = false,
                onQueryChanged = {},
                onFoodSelected = {}
            )
        }
        // The dropdown is a popup window, so capture the whole screen rather than one node.
        composeRule.captureScreen("food_search_dropdown_light")
        setDark(true)
        composeRule.captureScreen("food_search_dropdown_dark")
    }

    @Test
    fun foodSearch_browse() {
        val setDark = composeRule.setThemedComponent {
            FoodSearchField(
                query = "",
                results = emptyList(),
                recentFoods = TEST_FOODS,
                foodGroups = FoodGroup.from(TEST_FOODS),
                hasSelection = false,
                onQueryChanged = {},
                onFoodSelected = {}
            )
        }
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performClick()
        composeRule.captureScreen("food_browse_groups_light")
        setDark(true)
        composeRule.captureScreen("food_browse_groups_dark")
        setDark(false)
        composeRule.onNode(hasTextExactly("Beverages")).performClick()
        composeRule.captureScreen("food_browse_open_group")
    }

    @Test
    fun foodSearch_noMatches() = composeRule.captureComponentLightAndDark("food_search_no_matches") {
        FoodSearchField(query = "zzz", results = emptyList(), hasSelection = false, onQueryChanged = {}, onFoodSelected = {})
    }

    @Test
    fun mainPrice_typical() = composeRule.captureComponentLightAndDark("main_price_typical") {
        MainPrice(currency = "$", price = 4.99, unitName = "kilogram")
    }

    @Test
    fun mainPrice_tinyValue() = composeRule.captureComponentLightAndDark("main_price_tiny_value") {
        MainPrice(currency = "kr ", price = 0.00001, unitName = "pound")
    }

    @Test
    fun results_eachUnitSystem() {
        var system by mutableStateOf(UnitSystem.METRIC)
        val setDark = composeRule.setThemedComponent {
            ResultsSection("$", prices, system, onUnitSystemSelected = {}, foodInfo = "Category: Dairy | Density: 1.03 g/ml | Source: USDA")
        }
        fun captureEach(suffix: String) {
            for (dark in listOf(false, true)) {
                setDark(dark)
                for (each in UnitSystem.entries) {
                    system = each
                    val theme = if (dark) "dark" else "light"
                    composeRule.captureComponent("results_${each.name.lowercase()}${suffix}_$theme")
                }
            }
        }
        captureEach("")
        composeRule.onNodeWithText("Show all sizes").performClick()
        captureEach("_all")
    }

    @Test
    fun results_massOnly() = composeRule.captureComponentLightAndDark("results_mass_only") {
        ResultsSection("$", prices.filterKeys { it.isMass }, UnitSystem.METRIC, onUnitSystemSelected = {})
    }

    @Test
    fun history_empty() = composeRule.captureComponentLightAndDark("history_empty") {
        HistorySection(entries = emptyList(), onEntryClick = {})
    }

    @Test
    fun recentEntries() = composeRule.captureComponentLightAndDark("recent_entries") {
        RecentSection(
            entries = listOf(
                HistoryEntry("Price per pound", "3.49", "Milk", ""),
                HistoryEntry("Price per 500 grams", "1.25", "Flour, wheat", "bulk bin"),
            ),
            onEntryClick = {},
            onSeeAll = {}
        )
    }

    @Test
    fun history_entries() = composeRule.captureComponentLightAndDark("history_entries") {
        HistorySection(
            entries = listOf(
                HistoryEntry("Price per kilogram", "2", "Water", "tap"),
                HistoryEntry("Price per pound", "3.49", "Milk", ""),
                HistoryEntry("Price per 500 grams", "1.25", "Flour, wheat", "bulk bin"),
            ),
            onEntryClick = {}
        )
    }

    @Test
    fun history_longAndMissingFields() = composeRule.captureComponentLightAndDark("history_long_and_missing") {
        HistorySection(
            entries = listOf(
                HistoryEntry(
                    "Price per 12 oz",
                    "1234.5678",
                    "Cheese, cheddar, shredded, loosely packed",
                    "Bought at the farmers market on Saturday morning, the stall near the fountain"
                ),
                HistoryEntry(unitSelection = "Price per gram", unitValue = "0.5", densitySelection = null, comment = null),
            ),
            onEntryClick = {}
        )
    }
}
