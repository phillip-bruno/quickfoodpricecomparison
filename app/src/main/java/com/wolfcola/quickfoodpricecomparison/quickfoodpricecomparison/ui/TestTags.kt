package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui

/**
 * Semantics tags for UI tests. Only needed where a node can't be found by its visible text,
 * e.g. the currency and price fields, which have no label.
 */
object TestTags {
    const val CURRENCY_FIELD = "currency_field"
    const val PRICE_FIELD = "price_field"
    const val UNIT_SELECTOR = "unit_selector"
    const val FOOD_SEARCH_FIELD = "food_search_field"
    const val COMMENT_FIELD = "comment_field"

    fun historyRow(index: Int) = "history_row_$index"
}
