package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui

/**
 * Semantics tags for UI tests. Only needed where a node can't be found by its visible text,
 * e.g. the currency button, or a field whose label also occurs somewhere else.
 */
object TestTags {
    const val CURRENCY_BUTTON = "currency_button"
    /** In the dialog that the currency button opens. */
    const val CURRENCY_FIELD = "currency_field"
    const val PRICE_FIELD = "price_field"
    const val UNIT_SELECTOR = "unit_selector"
    const val FOOD_SEARCH_FIELD = "food_search_field"
    const val COMMENT_FIELD = "comment_field"

    fun historyRow(index: Int) = "history_row_$index"
}
