package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodGroup
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry

/** Raw numeric output of a conversion. Formatting (currency, notation) happens at display time. */
data class ConversionResult(
    val pricePerGram: Double,
    val prices: Map<ConversionUnit, Double>
)

/** With more than this, the recent foods push the food groups out of view. */
private const val MAX_RECENT_FOODS = 3

data class MainUiState(
    val currency: String = "$",
    val price: String = "1",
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
    val history: List<HistoryEntry> = emptyList(),
    /** One-off feedback (e.g. import/export outcome), shown once then cleared via onMessageShown(). */
    val message: String? = null
) {
    val showClearButton: Boolean get() = result != null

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
