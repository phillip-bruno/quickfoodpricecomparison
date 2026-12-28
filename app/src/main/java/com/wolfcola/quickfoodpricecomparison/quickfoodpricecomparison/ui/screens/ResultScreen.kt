package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.UnitSystem
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.HistoryButton
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.ResultsSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.ConversionResult
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainUiState

/** The prices of one conversion. Back and Edit both go to the form, which keeps its data. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    state: MainUiState,
    result: ConversionResult,
    onEdit: () -> Unit,
    onOpenHistory: () -> Unit,
    onUnitSystemSelected: (UnitSystem) -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    BackHandler(onBack = onEdit)

    Scaffold(
        snackbarHost = snackbarHost,
        topBar = {
            TopAppBar(
                title = { Text(state.selectedFood?.foodName ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { HistoryButton(onClick = onOpenHistory) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            InputSummary(price = state.priceSummary, note = state.comment, onEdit = onEdit)
            ResultsSection(
                currency = state.currency,
                prices = result.prices,
                unitSystem = state.unitSystem,
                onUnitSystemSelected = onUnitSystemSelected,
                foodInfo = state.foodInfo
            )
        }
    }
}

@Composable
private fun InputSummary(price: String, note: String, onEdit: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(price, style = MaterialTheme.typography.bodyLarge)
                if (note.isNotBlank()) {
                    Text(
                        note,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TextButton(onClick = onEdit) { Text("Edit") }
        }
    }
}
