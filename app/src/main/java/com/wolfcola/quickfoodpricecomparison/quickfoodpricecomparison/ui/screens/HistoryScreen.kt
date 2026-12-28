package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components.HistorySection

/** All conversions, newest first, and the functions that apply to the full history. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    newestFirst: List<HistoryEntry>,
    onBack: () -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClear: () -> Unit,
    snackbarHost: @Composable () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        snackbarHost = snackbarHost,
        topBar = {
            TopAppBar(
                title = { Text("History") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = { HistoryMenu(hasEntries = newestFirst.isNotEmpty(), onExport, onImport, onClear) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            HistorySection(entries = newestFirst, onEntryClick = onEntryClick)
        }
    }
}

@Composable
private fun HistoryMenu(hasEntries: Boolean, onExport: () -> Unit, onImport: () -> Unit, onClear: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    @Composable
    fun MenuItem(label: String, enabled: Boolean, onClick: () -> Unit) = DropdownMenuItem(
        text = { Text(label) },
        enabled = enabled,
        onClick = {
            onClick()
            expanded = false
        }
    )

    IconButton(onClick = { expanded = true }) {
        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        MenuItem("Export history", enabled = hasEntries, onExport)
        MenuItem("Import history", enabled = true, onImport)
        MenuItem("Clear history", enabled = hasEntries, onClear)
    }
}
