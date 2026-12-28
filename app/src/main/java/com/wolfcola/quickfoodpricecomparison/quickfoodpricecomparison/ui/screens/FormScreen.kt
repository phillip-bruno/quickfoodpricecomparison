package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.HistoryButton
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.RecentSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainUiState

/** The first screen: the price to convert, and the newest conversions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    state: MainUiState,
    onConvert: () -> Unit,
    onClear: () -> Unit,
    onOpenHistory: () -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    snackbarHost: @Composable () -> Unit,
    input: @Composable () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        snackbarHost = snackbarHost,
        topBar = {
            TopAppBar(
                title = { Text("Food prices") },
                actions = {
                    if (state.showClearButton) TextButton(onClick = onClear) { Text("Clear") }
                    HistoryButton(onClick = onOpenHistory)
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding()
                .fillMaxSize()
                // A tap on an empty area closes the food groups and the keyboard.
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
                .verticalScroll(rememberScrollState())
        ) {
            input()
            Button(
                onClick = onConvert,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Convert")
            }
            RecentSection(entries = state.recentEntries, onEntryClick = onEntryClick, onSeeAll = onOpenHistory)
        }
    }
}
