package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.SELECTION_LIST
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.LocalExtendedColors
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSection(
    state: MainUiState,
    onCurrencyChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onUnitSelected: (Int) -> Unit,
    onFoodSearchQueryChanged: (String) -> Unit,
    onFoodSelected: (FoodDensity) -> Unit,
    onCommentChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalExtendedColors.current.inputBackground)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Input", style = MaterialTheme.typography.titleMedium)

        // Cost input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cost:", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = state.currency,
                onValueChange = onCurrencyChanged,
                modifier = Modifier
                    .width(60.dp)
                    .testTag(TestTags.CURRENCY_FIELD),
                singleLine = true
            )
            OutlinedTextField(
                value = state.price,
                onValueChange = onPriceChanged,
                modifier = Modifier
                    .weight(1f)
                    .testTag(TestTags.PRICE_FIELD),
                singleLine = true,
                isError = state.priceError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
        state.priceError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Unit selection dropdown
        DropdownSelector(
            label = "Unit",
            items = SELECTION_LIST.map { it.name },
            selectedIndex = state.selectedUnitIndex,
            onSelected = onUnitSelected
        )

        // Food search field (replaces Category + Food Item dropdowns)
        FoodSearchField(
            query = state.foodSearchQuery,
            results = state.foodSearchResults,
            recentFoods = state.recentFoods,
            foodGroups = state.foodGroups,
            hasSelection = state.selectedFood != null,
            onQueryChanged = onFoodSearchQueryChanged,
            onFoodSelected = onFoodSelected
        )

        // Food info subtitle
        val foodInfo = state.foodInfo
        if (foodInfo.isNotEmpty()) {
            Text(
                text = foodInfo,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                color = LocalExtendedColors.current.foodInfo
            )
        }

        // Comment
        OutlinedTextField(
            value = state.comment,
            onValueChange = onCommentChanged,
            label = { Text("Comment") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.COMMENT_FIELD),
            singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    items: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedText = items.getOrElse(selectedIndex) { items.firstOrNull() ?: "" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("$label:", style = MaterialTheme.typography.bodyMedium)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
            modifier = Modifier.weight(1f)
        ) {
            OutlinedTextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .testTag(TestTags.UNIT_SELECTOR),
                singleLine = true
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                items.forEachIndexed { index, text ->
                    DropdownMenuItem(
                        text = { Text(text) },
                        onClick = {
                            onSelected(index)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
