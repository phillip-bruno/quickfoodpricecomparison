package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screenshots

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.HistoryEntry
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeActivityResults
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.FakeHistoryStore
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.MILK
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.captureRoot
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.captureScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.setMainScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.testViewModel
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.waitForText
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Golden images of the whole screen in its main states, plus layout stress cases (large fonts,
 * a narrow phone, landscape) that the component goldens can't catch.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class MainScreenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    private var dark by mutableStateOf(false)

    private val history = FakeHistoryStore(
        initial = listOf(
            HistoryEntry("Price per kilogram", "2", "Water", "tap"),
            HistoryEntry("Price per 500 grams", "1.25", "Flour, wheat", "bulk bin"),
        )
    )

    /** A ViewModel that has just converted $4.99/lb of milk with a comment. */
    private fun convertedViewModel(): MainViewModel = testViewModel(history = history).apply {
        onPriceChanged("4.99")
        onUnitSelected(13) // Price per pound
        onFoodItemDirectlySelected(MILK)
        onCommentChanged("Corner shop")
        performConversion()
    }

    /** The same conversion, with the form open again. */
    private fun formViewModel() = convertedViewModel().apply { onEditInput() }

    /** The same conversion, with the history open. */
    private fun historyViewModel() = convertedViewModel().apply { onOpenHistory() }

    @Test
    fun fresh() {
        composeRule.setMainScreen(testViewModel(), darkTheme = { dark }, ripples = false)
        composeRule.captureRoot("screen_fresh_light")
        dark = true
        composeRule.captureRoot("screen_fresh_dark")
    }

    @Test
    fun afterConversion() {
        composeRule.setMainScreen(convertedViewModel(), darkTheme = { dark }, ripples = false)
        composeRule.captureRoot("screen_converted_light")
        dark = true
        composeRule.captureRoot("screen_converted_dark")
    }

    @Test
    fun afterConversion_allSizes() {
        composeRule.setMainScreen(convertedViewModel(), ripples = false)
        composeRule.onNodeWithText("Show all sizes").performClick()
        composeRule.captureRoot("screen_converted_all_sizes")
    }

    @Test
    fun formWithData() {
        composeRule.setMainScreen(formViewModel(), darkTheme = { dark }, ripples = false)
        composeRule.captureRoot("screen_form_with_recent_light")
        dark = true
        composeRule.captureRoot("screen_form_with_recent_dark")
    }

    @Test
    fun history() {
        composeRule.setMainScreen(historyViewModel(), darkTheme = { dark }, ripples = false)
        composeRule.captureRoot("screen_history_light")
        dark = true
        composeRule.captureRoot("screen_history_dark")
    }

    @Test
    fun history_menuOpen() {
        composeRule.setMainScreen(historyViewModel(), ripples = false)
        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.captureScreen("screen_history_menu_open")
    }

    @Test
    fun history_undo() {
        composeRule.setMainScreen(historyViewModel(), ripples = false)
        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Clear history").performClick()
        composeRule.waitForText("History cleared")
        composeRule.captureRoot("screen_history_undo")
    }

    @Test
    fun snackbar() {
        val pickers = FakeActivityResults().apply { nextUri = Uri.parse("content://docs/out.json") }
        composeRule.setMainScreen(historyViewModel(), activityResults = pickers, ripples = false)
        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.onNodeWithText("Export history").performClick()
        composeRule.waitForText("History exported")
        composeRule.captureRoot("screen_snackbar")
    }

    @Test
    @Config(fontScale = 1.5f)
    fun fontScale150() {
        composeRule.setMainScreen(convertedViewModel(), ripples = false)
        composeRule.captureRoot("screen_converted_font_150")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun fontScale200() {
        composeRule.setMainScreen(convertedViewModel(), ripples = false)
        composeRule.captureRoot("screen_converted_font_200")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun form_fontScale200() {
        composeRule.setMainScreen(formViewModel(), ripples = false)
        composeRule.captureRoot("screen_form_font_200")
    }

    @Test
    @Config(fontScale = 2.0f)
    fun history_fontScale200() {
        composeRule.setMainScreen(historyViewModel(), ripples = false)
        composeRule.captureRoot("screen_history_font_200")
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun narrowPhone() {
        composeRule.setMainScreen(convertedViewModel(), ripples = false)
        composeRule.captureRoot("screen_converted_narrow_320dp")
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun form_narrowPhone() {
        composeRule.setMainScreen(formViewModel(), ripples = false)
        composeRule.captureRoot("screen_form_narrow_320dp")
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xhdpi")
    fun history_narrowPhone() {
        composeRule.setMainScreen(historyViewModel(), ripples = false)
        composeRule.captureRoot("screen_history_narrow_320dp")
    }

    @Test
    fun landscape() {
        RuntimeEnvironment.setQualifiers("+land")
        composeRule.setMainScreen(convertedViewModel(), ripples = false)
        composeRule.captureRoot("screen_converted_landscape")
    }

    @Test
    fun form_landscape() {
        RuntimeEnvironment.setQualifiers("+land")
        composeRule.setMainScreen(formViewModel(), ripples = false)
        composeRule.captureRoot("screen_form_landscape")
    }
}
