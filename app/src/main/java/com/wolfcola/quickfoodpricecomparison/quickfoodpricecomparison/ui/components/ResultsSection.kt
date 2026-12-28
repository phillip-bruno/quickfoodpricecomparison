package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.formatPrice
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.COMMON_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.CONVERSION_UNITS
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.ConversionUnit
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitCategory
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem

/**
 * One large price, then the most common sizes. "Show all sizes" adds the other sizes and
 * [foodInfo], which only some users need.
 */
@Composable
fun ResultsSection(
    currency: String,
    prices: Map<ConversionUnit, Double>,
    unitSystem: UnitSystem,
    onUnitSystemSelected: (UnitSystem) -> Unit,
    foodInfo: String = ""
) {
    var showAll by rememberSaveable { mutableStateOf(false) }

    @Composable
    fun Group(title: String, category: UnitCategory) {
        GroupHeading(title)
        val units = CONVERSION_UNITS.filter { it.category == category && it in prices }
        if (units.isEmpty()) {
            Text(
                "No ${title.lowercase()} prices for this food",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
        units.filter { showAll || it in COMMON_UNITS }.forEach { unit ->
            ResultRow(label = unit.label(), value = formatPrice(currency, prices.getValue(unit)))
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        prices[unitSystem.mainUnit]?.let {
            MainPrice(currency = currency, price = it, unitName = unitSystem.mainUnit.symbol.displayName)
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            UnitSystem.entries.forEachIndexed { index, system ->
                SegmentedButton(
                    selected = system == unitSystem,
                    onClick = { onUnitSystemSelected(system) },
                    shape = SegmentedButtonDefaults.itemShape(index, UnitSystem.entries.size)
                ) {
                    Text(system.displayName)
                }
            }
        }

        Group("Weight", unitSystem.mass)
        Group("Volume", unitSystem.volume)

        if (showAll && foodInfo.isNotEmpty()) {
            Text(
                text = foodInfo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)
            )
        }

        TextButton(
            onClick = { showAll = !showAll },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(vertical = 8.dp)
        ) {
            Text(if (showAll) "Show fewer sizes" else "Show all sizes")
            Icon(if (showAll) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null)
        }
    }
}

@Composable
private fun GroupHeading(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier
        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 2.dp)
        .semantics { heading() }
)
