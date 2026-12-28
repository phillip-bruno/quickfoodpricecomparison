package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.R
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.conversion.formatEnteredPrice
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.data.SELECTION_LIST
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags

/** All [entries], in the order of the list. */
@Composable
fun HistorySection(entries: List<HistoryEntry>, onEntryClick: (HistoryEntry) -> Unit) {
    if (entries.isEmpty()) {
        Text(
            "No conversions yet. Your conversions will show here.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    } else {
        Column(modifier = Modifier.fillMaxWidth()) {
            entries.forEachIndexed { index, entry ->
                HistoryRow(entry, onClick = { onEntryClick(entry) }, modifier = Modifier.testTag(TestTags.historyRow(index)))
            }
        }
    }
}

/** A short list of the newest [entries] for the form. Shows nothing when there is no history. */
@Composable
fun RecentSection(entries: List<HistoryEntry>, onEntryClick: (HistoryEntry) -> Unit, onSeeAll: () -> Unit) {
    if (entries.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 16.dp)
        ) {
            Text(
                "Recent",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )
            TextButton(onClick = onSeeAll) { Text("See all") }
        }
        HistorySection(entries, onEntryClick)
    }
}

/** Opens the history from the top bar of the other screens. */
@Composable
fun HistoryButton(onClick: () -> Unit) = IconButton(onClick = onClick) {
    Icon(painterResource(R.drawable.ic_history), contentDescription = "History")
}

/**
 * The food with its price, then the note. There is no currency symbol, because an entry does not
 * contain the currency that the user had at that time.
 */
@Composable
private fun HistoryRow(entry: HistoryEntry, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = entry.densitySelection ?: "Unknown food",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = entry.priceText(),
                style = MaterialTheme.typography.bodyLarge.withTabularFigures(),
                textAlign = TextAlign.End
            )
        }
        if (!entry.comment.isNullOrBlank()) {
            Text(
                text = entry.comment,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** For example "4.99 / lb". A unit that the app does not know shows as it is in the file. */
private fun HistoryEntry.priceText(): String {
    val unit = SELECTION_LIST.firstOrNull { it.name == unitSelection }?.shortLabel ?: unitSelection
    return listOfNotNull(unitValue?.let(::formatEnteredPrice), unit).joinToString(" / ")
}
