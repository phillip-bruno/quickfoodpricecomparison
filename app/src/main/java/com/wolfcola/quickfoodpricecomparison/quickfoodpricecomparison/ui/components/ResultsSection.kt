package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.formatPrice
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.CONVERSION_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitCategory

private val TAB_CATEGORIES = listOf(
    "Metric Mass" to UnitCategory.METRIC_MASS,
    "American Mass" to UnitCategory.IMPERIAL_MASS,
    "Metric Volume" to UnitCategory.METRIC_VOLUME,
    "American Volume" to UnitCategory.IMPERIAL_VOLUME,
)

/** "American Volume" -> "American\nVolume": the unit system over the quantity. */
internal fun tabLabel(title: String): String = title.replace(' ', '\n')

/**
 * Two lines ("American" / "Volume"), shrinking the font only as far as needed to fit. A single
 * clipped line used to cut every label down to an ambiguous "Metric" or "American", and at
 * large font sizes even to "Metri" / "Ameri".
 */
@Composable
private fun TabLabel(title: String) {
    val style = LocalTextStyle.current
    val color = LocalContentColor.current // Tab animates this between selected and unselected.
    BasicText(
        text = tabLabel(title),
        style = style.copy(textAlign = TextAlign.Center),
        color = { color },
        maxLines = 2,
        autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = style.fontSize)
    )
}

@Composable
fun ResultsSection(currency: String, prices: Map<ConversionUnit, Double>) {
    var savedTab by rememberSaveable { mutableIntStateOf(0) }

    // A food with no density has no volume prices, so its volume tabs are not shown. The mass
    // tabs come first in the same order, so the remainder keeps the unit system: "American
    // Volume" becomes "American Mass". The saved tab comes back with the next food.
    val tabs = TAB_CATEGORIES.filter { (_, category) -> prices.keys.any { it.category == category } }
        .ifEmpty { TAB_CATEGORIES }
    val selectedTab = savedTab % tabs.size

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            "Results",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, (title, _) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { savedTab = index },
                    text = { TabLabel(title) }
                )
            }
        }

        val category = tabs[selectedTab].second
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            CONVERSION_UNITS.filter { it.category == category }.forEach { unit ->
                prices[unit]?.let { value ->
                    ResultRow(label = unit.displayLabel(), value = formatPrice(currency, value))
                }
            }
        }
    }
}
