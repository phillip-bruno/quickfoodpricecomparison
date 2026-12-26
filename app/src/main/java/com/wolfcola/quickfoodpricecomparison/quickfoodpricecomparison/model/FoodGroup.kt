package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model

/** The foods of one category, so that the user can find a food without a search. */
data class FoodGroup(val name: String, val foods: List<FoodDensity>) {
    companion object {
        /**
         * Groups are in alphabetical order. The foods in a group stay in the order of [foods].
         * Foods with no category are left out.
         */
        fun from(foods: List<FoodDensity>): List<FoodGroup> =
            foods.filter { it.category.isNotBlank() }
                .groupBy { it.category }
                .map { (name, members) -> FoodGroup(name, members) }
                .sortedBy { it.name.lowercase() }
    }
}
