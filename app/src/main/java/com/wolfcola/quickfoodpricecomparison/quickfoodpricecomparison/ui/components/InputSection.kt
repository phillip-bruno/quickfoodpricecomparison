package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.SELECTION_LIST
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainUiState

/** With less width than this for each 100% of font scale, the unit goes below the price. */
private val MIN_WIDTH_FOR_ONE_ROW = 320.dp

@Composable
fun InputSection(
    state: MainUiState,
    onCurrencyChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onUnitSelected: (Int) -> Unit,
    onFoodSearchQueryChanged: (String) -> Unit,
    onFoodSelected: (FoodDensity) -> Unit,
    onAddNote: () -> Unit,
    onCommentChanged: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PriceAndUnit(state, onCurrencyChanged, onPriceChanged, onUnitSelected)

        FoodSearchField(
            query = state.foodSearchQuery,
            results = state.foodSearchResults,
            recentFoods = state.recentFoods,
            foodGroups = state.foodGroups,
            hasSelection = state.selectedFood != null,
            error = state.foodError,
            onQueryChanged = onFoodSearchQueryChanged,
            onFoodSelected = onFoodSelected
        )

        NoteField(note = state.comment, open = state.noteOpen, onOpen = onAddNote, onNoteChanged = onCommentChanged)
    }
}

@Composable
private fun PriceAndUnit(
    state: MainUiState,
    onCurrencyChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onUnitSelected: (Int) -> Unit
) {
    @Composable
    fun Price(modifier: Modifier) = PriceField(
        currency = state.currency,
        price = state.price,
        error = state.priceError,
        onCurrencyChanged = onCurrencyChanged,
        onPriceChanged = onPriceChanged,
        modifier = modifier
    )

    @Composable
    fun Unit(modifier: Modifier) = UnitSelector(state.selectedUnitIndex, onUnitSelected, modifier)

    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= MIN_WIDTH_FOR_ONE_ROW * fontScale) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Price(Modifier.weight(1f))
                Unit(Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Price(Modifier.fillMaxWidth())
                Unit(Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PriceField(
    currency: String,
    price: String,
    error: String?,
    onCurrencyChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    modifier: Modifier
) {
    var dialogOpen by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = price,
        onValueChange = onPriceChanged,
        label = { Text("Price") },
        leadingIcon = {
            TextButton(
                onClick = { dialogOpen = true },
                modifier = Modifier
                    .widthIn(max = 80.dp)
                    .testTag(TestTags.CURRENCY_BUTTON)
                    .semantics { contentDescription = "Currency symbol $currency. Tap to change it." }
            ) {
                // The user can delete the symbol. Then the generic sign keeps the button visible.
                Text(currency.trim().ifEmpty { "¤" }, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        modifier = modifier.testTag(TestTags.PRICE_FIELD),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )

    if (dialogOpen) {
        CurrencyDialog(
            currency = currency,
            onSave = {
                onCurrencyChanged(it)
                dialogOpen = false
            },
            onDismiss = { dialogOpen = false }
        )
    }
}

@Composable
internal fun CurrencyDialog(currency: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf(currency) }

    AlertDialog(
        onDismissRequest = onDismiss,
        // The dialog sets its own width. With the platform width, Robolectric never gets idle when
        // the dialog has a text field.
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .widthIn(max = 320.dp),
        title = { Text("Currency symbol") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Symbol") },
                supportingText = { Text("For example \$, €, £ or CHF") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(TestTags.CURRENCY_FIELD),
                singleLine = true
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitSelector(selectedIndex: Int, onSelected: (Int) -> Unit, modifier: Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val selected = SELECTION_LIST.getOrElse(selectedIndex) { SELECTION_LIST.first() }

    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = modifier) {
        OutlinedTextField(
            value = selected.unitText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Per") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(TestTags.UNIT_SELECTOR),
            singleLine = true
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SELECTION_LIST.forEachIndexed { index, unit ->
                DropdownMenuItem(
                    text = { Text(unit.unitText) },
                    onClick = {
                        onSelected(index)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** Most conversions have no note, so the field stays behind a button until the user needs it. */
@Composable
private fun NoteField(note: String, open: Boolean, onOpen: () -> Unit, onNoteChanged: (String) -> Unit) {
    // Set only by the button, so a note from the history does not open the keyboard.
    var focusWhenOpen by remember { mutableStateOf(false) }

    if (!open) {
        TextButton(onClick = {
            focusWhenOpen = true
            onOpen()
        }) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text("Add a note")
        }
        return
    }

    val focusRequester = remember { FocusRequester() }
    OutlinedTextField(
        value = note,
        onValueChange = onNoteChanged,
        label = { Text("Note") },
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .testTag(TestTags.COMMENT_FIELD),
        singleLine = true
    )
    LaunchedEffect(Unit) {
        if (focusWhenOpen) focusRequester.requestFocus()
        focusWhenOpen = false
    }
}
