package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.HistorySection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.InputSection
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainViewModel

/**
 * The only composable that knows about MainViewModel: it collects the single UI state, selects the
 * screen to show, and hands plain values and callbacks to the stateless composables.
 */
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current

    // Clear only after the snackbar finishes: clearing first would change the key and cancel it.
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportHistory(it.toString()) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.importHistory(it.toString()) } }

    val snackbarHost = @Composable { SnackbarHost(snackbarHostState) }
    val result = state.result

    if (state.showResult && result != null) {
        ResultScreen(
            state = state,
            result = result,
            onEdit = viewModel::onEditInput,
            onUnitSystemSelected = viewModel::onUnitSystemSelected,
            snackbarHost = snackbarHost
        )
        return
    }

    Scaffold(
        snackbarHost = snackbarHost,
        topBar = {
            MainTopBar(
                showClear = state.showClearButton,
                onClearInput = viewModel::resetInput,
                onClearHistory = viewModel::clearHistory,
                onExportHistory = {
                    val epoch = System.currentTimeMillis() / 1000
                    exportLauncher.launch("quick_food_price_comparison_$epoch.json")
                },
                onImportHistory = { importLauncher.launch("*/*") }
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
            InputSection(
                state = state,
                onCurrencyChanged = viewModel::onCurrencyChanged,
                onPriceChanged = viewModel::onPriceChanged,
                onUnitSelected = viewModel::onUnitSelected,
                onFoodSearchQueryChanged = viewModel::onFoodSearchQueryChanged,
                onFoodSelected = viewModel::onFoodItemDirectlySelected,
                onAddNote = viewModel::onAddNote,
                onCommentChanged = viewModel::onCommentChanged
            )
            Button(
                onClick = viewModel::performConversion,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("Convert")
            }
            HistorySection(entries = state.history, onEntryClick = viewModel::onHistoryItemSelected)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainTopBar(
    showClear: Boolean,
    onClearInput: () -> Unit,
    onClearHistory: () -> Unit,
    onExportHistory: () -> Unit,
    onImportHistory: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    @Composable
    fun MenuItem(label: String, onClick: () -> Unit) = DropdownMenuItem(
        text = { Text(label) },
        onClick = {
            onClick()
            menuExpanded = false
        }
    )

    TopAppBar(
        title = { Text("Food prices") },
        actions = {
            if (showClear) TextButton(onClick = onClearInput) { Text("Clear") }
            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                MenuItem("Clear History", onClearHistory)
                MenuItem("Export History", onExportHistory)
                MenuItem("Import History", onImportHistory)
            }
        }
    )
}
