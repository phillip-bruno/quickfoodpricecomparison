package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens

import android.net.Uri
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.HistoryCodec
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeActivityResults
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeDocuments
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeHistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.setMainScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.testViewModel
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.waitForText
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.TestTags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Export/Import History go through system file pickers; FakeActivityResults answers those
 * launches with a canned URI so the whole menu → picker → ViewModel → snackbar path runs.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ImportExportBehaviorTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val water = HistoryEntry("Price per kilogram", "2", "Water", "tap")
    private val milk = HistoryEntry("Price per gram", "3", "Milk", "")
    private val flour = HistoryEntry("Price per pound", "1.5", "Flour, wheat", "bulk")

    private val documents = FakeDocuments()
    private val pickers = FakeActivityResults()

    private fun chooseFromMenu(item: String) {
        if (composeRule.onAllNodesWithContentDescription("Menu").fetchSemanticsNodes().isEmpty()) {
            composeRule.onNodeWithContentDescription("History").performClick()
        }
        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText(item).performClick()
    }

    @Test
    fun `export writes history to the chosen file and confirms`() {
        val history = FakeHistoryStore(initial = listOf(water, milk))
        composeRule.setMainScreen(testViewModel(history = history, documents = documents), activityResults = pickers)
        pickers.nextUri = Uri.parse("content://docs/out.json")

        chooseFromMenu("Export history")

        composeRule.waitForText("History exported")
        val suggestedName = pickers.launches.single() as String
        assertTrue(suggestedName, Regex("""quick_food_price_comparison_\d+\.json""").matches(suggestedName))
        val written = String(documents.files.getValue("content://docs/out.json"), Charsets.UTF_8)
        assertEquals(listOf(water, milk), HistoryCodec.decode(written))
    }

    @Test
    fun `a failed export is reported`() {
        documents.failWrite = true
        val history = FakeHistoryStore(initial = listOf(water))
        composeRule.setMainScreen(testViewModel(history = history, documents = documents), activityResults = pickers)
        pickers.nextUri = Uri.parse("content://docs/out.json")

        chooseFromMenu("Export history")

        composeRule.waitForText("Couldn't export history")
    }

    @Test
    fun `import merges new entries, skips duplicates and reports the count`() {
        val history = FakeHistoryStore(initial = listOf(water))
        documents.files["content://docs/in.json"] = HistoryCodec.encode(listOf(water, milk, flour)).toByteArray()
        composeRule.setMainScreen(testViewModel(history = history, documents = documents), activityResults = pickers)
        pickers.nextUri = Uri.parse("content://docs/in.json")

        chooseFromMenu("Import history")

        composeRule.waitForText("Imported 2 new entries")
        composeRule.onNodeWithTag(TestTags.historyRow(0)).performScrollTo().assertTextContains("Flour, wheat")
        composeRule.onNodeWithTag(TestTags.historyRow(1)).performScrollTo().assertTextContains("Milk")
        composeRule.onNodeWithTag(TestTags.historyRow(2)).performScrollTo().assertTextContains("Water")
        composeRule.onNodeWithTag(TestTags.historyRow(3)).assertDoesNotExist()
        assertEquals(listOf(water, milk, flour), history.saved)
        assertEquals("*/*", pickers.launches.single())
    }

    @Test
    fun `importing a file that isn't history is reported and changes nothing`() {
        val history = FakeHistoryStore(initial = listOf(water))
        documents.files["content://docs/cat.jpg"] = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0x00)
        composeRule.setMainScreen(testViewModel(history = history, documents = documents), activityResults = pickers)
        pickers.nextUri = Uri.parse("content://docs/cat.jpg")

        chooseFromMenu("Import history")

        composeRule.waitForText("Couldn't read that file as history")
        composeRule.onNodeWithTag(TestTags.historyRow(1)).assertDoesNotExist()
        assertEquals(listOf(water), history.saved)
    }

    @Test
    fun `cancelling a picker does nothing`() {
        val history = FakeHistoryStore(initial = listOf(water))
        composeRule.setMainScreen(testViewModel(history = history, documents = documents), activityResults = pickers)
        pickers.nextUri = null

        chooseFromMenu("Export history")
        chooseFromMenu("Import history")
        composeRule.waitForIdle()

        assertEquals(2, pickers.launches.size)
        assertTrue(documents.files.isEmpty())
        assertEquals(listOf(water), history.saved)
        composeRule.onNodeWithText("History exported").assertDoesNotExist()
    }

    @Test
    fun `an empty history can import, but not export or clear`() {
        composeRule.setMainScreen(testViewModel(), activityResults = pickers)

        composeRule.onNodeWithContentDescription("History").performClick()
        composeRule.onNodeWithContentDescription("Menu").performClick()

        composeRule.onNodeWithText("Import history").assertIsEnabled()
        composeRule.onNodeWithText("Export history").assertIsNotEnabled()
        composeRule.onNodeWithText("Clear history").assertIsNotEnabled()
    }
}
