package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

    // Clear only after the snackbar finishes: clearing first would change the key and cancel it.
    LaunchedEffect(state.message) {
        state.message?.let { message ->
            val result = snackbarHostState.showSnackbar(
                message = message.text,
                actionLabel = if (message.canUndoClear) "Undo" else null,
                duration = if (message.canUndoClear) SnackbarDuration.Long else SnackbarDuration.Short
            )
            // First, because the undo can show a message of its own.
            viewModel.onMessageShown()
            if (result == SnackbarResult.ActionPerformed) viewModel.undoClearHistory()
        }
    }

    // These stay here, not in HistoryScreen, so that a result also arrives if that screen closes.
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportHistory(it.toString()) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.importHistory(it.toString()) } }

    val snackbarHost = @Composable { SnackbarHost(snackbarHostState) }
    val result = state.result

    when {
        state.showHistory -> HistoryScreen(
            newestFirst = state.history.asReversed(),
            onBack = viewModel::onCloseHistory,
            onEntryClick = viewModel::onHistoryItemSelected,
            onExport = {
                val epoch = System.currentTimeMillis() / 1000
                exportLauncher.launch("quick_food_price_comparison_$epoch.json")
            },
            onImport = { importLauncher.launch("*/*") },
            onClear = viewModel::clearHistory,
            snackbarHost = snackbarHost
        )

        state.showResult && result != null -> ResultScreen(
            state = state,
            result = result,
            onEdit = viewModel::onEditInput,
            onOpenHistory = viewModel::onOpenHistory,
            onUnitSystemSelected = viewModel::onUnitSystemSelected,
            snackbarHost = snackbarHost
        )

        else -> FormScreen(
            state = state,
            onConvert = viewModel::performConversion,
            onClear = viewModel::resetInput,
            onOpenHistory = viewModel::onOpenHistory,
            onEntryClick = viewModel::onHistoryItemSelected,
            snackbarHost = snackbarHost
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
        }
    }
}
