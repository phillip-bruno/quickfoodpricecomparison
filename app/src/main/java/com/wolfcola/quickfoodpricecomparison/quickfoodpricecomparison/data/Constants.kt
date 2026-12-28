package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data

import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.SelectionItem
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSymbol

val SELECTION_LIST = listOf(
    SelectionItem("Price per kilogram", "kg", 1000.0),
    SelectionItem("Price per 900 grams", "900 g", 900.0),
    SelectionItem("Price per 800 grams", "800 g", 800.0),
    SelectionItem("Price per 750 grams", "750 g", 750.0),
    SelectionItem("Price per 700 grams", "700 g", 700.0),
    SelectionItem("Price per 600 grams", "600 g", 600.0),
    SelectionItem("Price per 500 grams", "500 g", 500.0),
    SelectionItem("Price per 400 grams", "400 g", 400.0),
    SelectionItem("Price per 250 grams", "250 g", 250.0),
    SelectionItem("Price per 200 grams", "200 g", 200.0),
    SelectionItem("Price per 100 grams", "100 g", 100.0),
    SelectionItem("Price per gram", "g", 1.0),
    SelectionItem("Price per milligram", "mg", 0.001),
    SelectionItem("Price per pound", "lb", UnitSymbol.LBS.baseAmount),
    SelectionItem("Price per 12 oz", "12 oz", 12.0 * UnitSymbol.OZ.baseAmount),
    SelectionItem("Price per 8 oz", "8 oz", 8.0 * UnitSymbol.OZ.baseAmount),
    SelectionItem("Price per 6 oz", "6 oz", 6.0 * UnitSymbol.OZ.baseAmount),
    SelectionItem("Price per 4 oz", "4 oz", 4.0 * UnitSymbol.OZ.baseAmount),
    SelectionItem("Price per 2 oz", "2 oz", 2.0 * UnitSymbol.OZ.baseAmount),
    SelectionItem("Price per oz", "oz", UnitSymbol.OZ.baseAmount),
)

val CONVERSION_UNITS = listOf(
    // Metric mass
    ConversionUnit(UnitSymbol.KG, 1.0),
    ConversionUnit(UnitSymbol.G, 900.0),
    ConversionUnit(UnitSymbol.G, 800.0),
    ConversionUnit(UnitSymbol.G, 750.0),
    ConversionUnit(UnitSymbol.G, 700.0),
    ConversionUnit(UnitSymbol.G, 600.0),
    ConversionUnit(UnitSymbol.G, 500.0),
    ConversionUnit(UnitSymbol.G, 400.0),
    ConversionUnit(UnitSymbol.G, 300.0),
    ConversionUnit(UnitSymbol.G, 250.0),
    ConversionUnit(UnitSymbol.G, 200.0),
    ConversionUnit(UnitSymbol.G, 100.0),
    ConversionUnit(UnitSymbol.G, 1.0),
    ConversionUnit(UnitSymbol.MG, 1.0),
    // Imperial mass
    ConversionUnit(UnitSymbol.LBS, 3.0),
    ConversionUnit(UnitSymbol.LBS, 1.0),
    ConversionUnit(UnitSymbol.OZ, 12.0),
    ConversionUnit(UnitSymbol.OZ, 8.0),
    ConversionUnit(UnitSymbol.OZ, 6.0),
    ConversionUnit(UnitSymbol.OZ, 4.0),
    ConversionUnit(UnitSymbol.OZ, 2.0),
    ConversionUnit(UnitSymbol.OZ, 1.0),
    // Metric volume
    ConversionUnit(UnitSymbol.L, 1.0),
    ConversionUnit(UnitSymbol.ML, 900.0),
    ConversionUnit(UnitSymbol.ML, 800.0),
    ConversionUnit(UnitSymbol.ML, 700.0),
    ConversionUnit(UnitSymbol.ML, 600.0),
    ConversionUnit(UnitSymbol.ML, 500.0),
    ConversionUnit(UnitSymbol.ML, 400.0),
    ConversionUnit(UnitSymbol.ML, 300.0),
    ConversionUnit(UnitSymbol.ML, 200.0),
    ConversionUnit(UnitSymbol.ML, 100.0),
    // Imperial volume
    ConversionUnit(UnitSymbol.GALLON, 1.0),
    ConversionUnit(UnitSymbol.GALLON, 0.5),
    ConversionUnit(UnitSymbol.QUART, 1.0),
    ConversionUnit(UnitSymbol.PINT, 1.0),
    ConversionUnit(UnitSymbol.FLUID_OUNCE, 1.0),
    ConversionUnit(UnitSymbol.CUP, 1.0),
)

/** The result sizes that show first. "Show all sizes" shows the other CONVERSION_UNITS. */
val COMMON_UNITS = setOf(
    // Metric. The large price already shows 1 kg.
    ConversionUnit(UnitSymbol.G, 500.0),
    ConversionUnit(UnitSymbol.G, 100.0),
    ConversionUnit(UnitSymbol.L, 1.0),
    ConversionUnit(UnitSymbol.ML, 100.0),
    // US. The large price already shows 1 lb.
    ConversionUnit(UnitSymbol.OZ, 8.0),
    ConversionUnit(UnitSymbol.OZ, 1.0),
    ConversionUnit(UnitSymbol.GALLON, 1.0),
    ConversionUnit(UnitSymbol.QUART, 1.0),
    ConversionUnit(UnitSymbol.FLUID_OUNCE, 1.0),
)
