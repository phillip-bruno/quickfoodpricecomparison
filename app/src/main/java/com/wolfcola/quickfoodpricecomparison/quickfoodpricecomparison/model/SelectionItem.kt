package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model

/** One unit that the user can enter a price for. */
data class SelectionItem(
    /** Saved and exported history files use this name as a key. Do not change it. */
    val name: String,
    /** For lists with little space, for example "lb" or "500 g". */
    val shortLabel: String,
    val massInGrams: Double
) {
    /** The name without "Price per", for example "pound" or "500 grams". */
    val unitText: String get() = name.removePrefix("Price per ")
}
