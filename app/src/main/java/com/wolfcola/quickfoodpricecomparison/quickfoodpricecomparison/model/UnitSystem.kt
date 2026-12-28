package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model

/** The two groups of result units that the user can switch between. */
enum class UnitSystem(
    val displayName: String,
    val mass: UnitCategory,
    val volume: UnitCategory,
    /** The unit of the large price at the top of the results. */
    val mainUnit: ConversionUnit
) {
    METRIC("Metric", UnitCategory.METRIC_MASS, UnitCategory.METRIC_VOLUME, ConversionUnit(UnitSymbol.KG, 1.0)),
    US("US", UnitCategory.IMPERIAL_MASS, UnitCategory.IMPERIAL_VOLUME, ConversionUnit(UnitSymbol.LBS, 1.0))
}
