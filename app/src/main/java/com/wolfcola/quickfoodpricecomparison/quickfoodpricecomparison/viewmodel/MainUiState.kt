package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.formatEnteredPrice
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.SELECTION_LIST
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodGroup
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem

/** Raw numeric output of a conversion. Formatting (currency, notation) happens at display time. */
data class ConversionResult(
    val prices: Map<ConversionUnit, Double>
)

/** Text for a snackbar. [canUndoClear] adds an Undo button, which restores the cleared history. */
data class UiMessage(val text: String, val canUndoClear: Boolean = false)

/** With more than this, the recent foods push the food groups out of view. */
private const val MAX_RECENT_FOODS = 3

/** The form has space for this number of entries. The history screen shows all of them. */
private const val MAX_RECENT_ENTRIES = 3

private const val DEFAULT_PRICE = "1"

data class MainUiState(
    val currency: String = "$",
    val price: String = DEFAULT_PRICE,
    val priceError: String? = null,
    val selectedUnitIndex: Int = 0,
    val foodSearchQuery: String = "",
    val foodSearchResults: List<FoodDensity> = emptyList(),
    val foodGroups: List<FoodGroup> = emptyList(),
    val selectedFood: FoodDensity? = null,
    /** Set when the user tries to convert without a food. */
    val foodError: String? = null,
    val comment: String = "",
    /** The note field is hidden until the user asks for it or a history entry has a note. */
    val noteOpen: Boolean = false,
    val result: ConversionResult? = null,
    /** True while the result screen is open. */
    val showResult: Boolean = false,
    /** True while the history screen is open. It is on top of the form or the result. */
    val showHistory: Boolean = false,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    /** Oldest first, as in the history file. The screens show the newest first. */
    val history: List<HistoryEntry> = emptyList(),
    /** One-off feedback (e.g. import/export outcome), shown once then cleared via onMessageShown(). */
    val message: UiMessage? = null
) {
    /** True when the form has data that the user can clear. */
    val showClearButton: Boolean
        get() = price != DEFAULT_PRICE || selectedUnitIndex != 0 || foodSearchQuery.isNotEmpty() || noteOpen

    /** What the user entered, for example "$4.99 per pound". */
    val priceSummary: String
        get() = "$currency${formatEnteredPrice(price)} per ${SELECTION_LIST.getOrNull(selectedUnitIndex)?.unitText.orEmpty()}"

    /** The newest entries, newest first. */
    val recentEntries: List<HistoryEntry> get() = history.takeLast(MAX_RECENT_ENTRIES).asReversed()

    /** The foods of the newest history entries, without repeats. Foods from the legacy list are left out. */
    val recentFoods: List<FoodDensity>
        get() {
            val foodsByName = foodGroups.flatMap { it.foods }.associateBy { it.foodName }
            return history.asReversed().asSequence()
                .mapNotNull { foodsByName[it.densitySelection] }
                .distinct()
                .take(MAX_RECENT_FOODS)
                .toList()
        }

    val foodInfo: String
        get() = selectedFood?.let { food ->
            buildList {
                if (food.category.isNotEmpty()) add("Category: ${food.category}")
                add(if (food.gMl != null) "Density: ${food.gMl} g/ml" else "Mass prices only")
                if (food.biblioId.isNotEmpty()) add("Source: ${food.biblioId}")
            }.joinToString(" | ")
        } ?: ""
}
