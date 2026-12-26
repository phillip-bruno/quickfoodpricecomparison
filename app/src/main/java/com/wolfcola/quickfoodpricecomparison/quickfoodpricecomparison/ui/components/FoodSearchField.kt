package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodGroup
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.LocalExtendedColors

/**
 * The food field. When it has focus and no text, its dropdown shows [recentFoods] and
 * [foodGroups]. When the user types, the dropdown shows the search [results].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodSearchField(
    query: String,
    results: List<FoodDensity>,
    hasSelection: Boolean,
    onQueryChanged: (String) -> Unit,
    onFoodSelected: (FoodDensity) -> Unit,
    recentFoods: List<FoodDensity> = emptyList(),
    foodGroups: List<FoodGroup> = emptyList()
) {
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var openGroup by remember { mutableStateOf<FoodGroup?>(null) }

    val searching = query.isNotBlank() && results.isNotEmpty() && !hasSelection
    val browsing = focused && query.isBlank() && !hasSelection && foodGroups.isNotEmpty()

    val selectFood = { food: FoodDensity ->
        onFoodSelected(food)
        focusManager.clearFocus()
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Food:", style = MaterialTheme.typography.bodyMedium)
            ExposedDropdownMenuBox(
                expanded = searching || browsing,
                onExpandedChange = {},
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        openGroup = null
                        onQueryChanged(it)
                    },
                    label = { Text("Search food or category") },
                    trailingIcon = {
                        if (query.isNotEmpty() || browsing) {
                            IconButton(onClick = {
                                if (query.isNotEmpty()) onQueryChanged("")
                                focusManager.clearFocus()
                            }) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = if (query.isNotEmpty()) "Clear" else "Close"
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                        .fillMaxWidth()
                        .onFocusChanged {
                            focused = it.isFocused
                            if (!it.isFocused) openGroup = null
                        }
                        .testTag(TestTags.FOOD_SEARCH_FIELD),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
                if (searching || browsing) {
                    val scrollState = rememberScrollState()
                    // The best matches are at the top, so each new search or group starts there.
                    LaunchedEffect(query, openGroup) { scrollState.scrollTo(0) }
                    ExposedDropdownMenu(
                        expanded = true,
                        // Taps on the keyboard can also request a dismissal, so do not close here.
                        onDismissRequest = {}
                    ) {
                        // ExposedDropdownMenuBox has its own Back handler, which calls onExpandedChange.
                        // The newest handler gets the event, so this one must be in the open menu.
                        BackHandler(enabled = browsing) {
                            if (openGroup != null) openGroup = null else focusManager.clearFocus()
                        }
                        Column(
                            modifier = Modifier
                                // Three recent foods and the first food groups must fit.
                                .heightIn(max = if (browsing) 288.dp else 240.dp)
                                .verticalScroll(scrollState)
                        ) {
                            val group = openGroup
                            when {
                                searching -> results.forEach { FoodItem(it, onClick = selectFood) }
                                group != null -> GroupFoods(group, onBack = { openGroup = null }, onFoodSelected = selectFood)
                                else -> BrowseItems(recentFoods, foodGroups, onFoodSelected = selectFood, onGroupOpened = { openGroup = it })
                            }
                        }
                    }
                }
            }
        }

        if (query.isNotBlank() && results.isEmpty() && !hasSelection) {
            Text(
                text = "No matches",
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                color = LocalExtendedColors.current.foodInfo,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}

@Composable
private fun BrowseItems(
    recentFoods: List<FoodDensity>,
    foodGroups: List<FoodGroup>,
    onFoodSelected: (FoodDensity) -> Unit,
    onGroupOpened: (FoodGroup) -> Unit
) {
    if (recentFoods.isNotEmpty()) {
        MenuHeading("Recent foods")
        recentFoods.forEach { FoodItem(it, onClick = onFoodSelected) }
    }
    MenuHeading("Food groups")
    foodGroups.forEach { group ->
        DropdownMenuItem(
            text = { Text(group.name, style = MaterialTheme.typography.bodyMedium) },
            trailingIcon = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
            onClick = { onGroupOpened(group) }
        )
    }
}

@Composable
private fun GroupFoods(group: FoodGroup, onBack: () -> Unit, onFoodSelected: (FoodDensity) -> Unit) {
    DropdownMenuItem(
        text = { Text(group.name, style = MaterialTheme.typography.titleSmall) },
        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to food groups") },
        onClick = onBack
    )
    group.foods.forEach { FoodItem(it, showCategory = false, onClick = onFoodSelected) }
}

@Composable
private fun FoodItem(food: FoodDensity, showCategory: Boolean = true, onClick: (FoodDensity) -> Unit) {
    DropdownMenuItem(
        text = {
            Column {
                Text(text = food.foodName, style = MaterialTheme.typography.bodyMedium)
                if (showCategory) {
                    Text(
                        text = food.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalExtendedColors.current.foodInfo
                    )
                }
            }
        },
        onClick = { onClick(food) }
    )
}

@Composable
private fun MenuHeading(text: String) = Text(
    text = text,
    style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier
        .padding(horizontal = 12.dp, vertical = 8.dp)
        .semantics { heading() }
)
