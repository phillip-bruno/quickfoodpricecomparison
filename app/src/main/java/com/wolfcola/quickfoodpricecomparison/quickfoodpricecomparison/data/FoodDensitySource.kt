package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity

/**
 * Seam between MainViewModel and where food density data actually comes from, so tests can
 * supply an in-memory fake instead of a real FoodDensityRepository (which needs a Context).
 */
interface FoodDensitySource {
    /** The foods that the user can search and select. */
    suspend fun loadFoodDensities(): List<FoodDensity>

    /**
     * The foods from the list in version 2.5.0 and earlier. The search does not show
     * them. They exist only because history saves food names, and old entries use these names.
     */
    suspend fun loadLegacyFoodDensities(): List<FoodDensity>
}
