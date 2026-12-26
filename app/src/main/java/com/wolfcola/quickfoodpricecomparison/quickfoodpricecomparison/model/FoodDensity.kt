package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model

data class FoodDensity(
    val foodName: String,
    val gMl: Double,
    val specificGravity: Double? = null,
    val biblioId: String = "",
    val category: String = "",
    /** Other names that the food search also matches, for example "yoghurt" for "Yogurt". */
    val synonyms: List<String> = emptyList()
)
