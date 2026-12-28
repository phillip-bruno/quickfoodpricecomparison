package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil

import android.app.Application
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.model.FoodDensity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.screens.MainScreen
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.QuickFoodPriceComparisonTheme
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.viewmodel.MainViewModel

/** A real MainViewModel over in-memory fakes, for Robolectric UI tests. */
fun testViewModel(
    foods: List<FoodDensity> = TEST_FOODS,
    history: FakeHistoryStore = FakeHistoryStore(),
    settings: FakeSettingsStore = FakeSettingsStore(),
    documents: FakeDocuments = FakeDocuments()
) = MainViewModel(
    application = ApplicationProvider.getApplicationContext<Application>(),
    repository = FakeFoodDensitySource(foods),
    historyStore = history,
    settings = settings,
    documents = documents
)

/**
 * Shows MainScreen exactly as MainActivity does, but with fake file pickers. [darkTheme] is read
 * during composition, so a lambda over a mutableStateOf flips the theme without a new setContent.
 * Screenshot tests pass [ripples] = false; see WithoutRipples.
 */
fun ComposeContentTestRule.setMainScreen(
    viewModel: MainViewModel,
    darkTheme: () -> Boolean = { false },
    activityResults: FakeActivityResults = FakeActivityResults(),
    ripples: Boolean = true
) = setContent {
    val screen = @Composable {
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides activityResults) {
            QuickFoodPriceComparisonTheme(darkTheme = darkTheme()) {
                MainScreen(viewModel = viewModel)
            }
        }
    }
    if (ripples) screen() else WithoutRipples(screen)
}

/** Waits for a snackbar (or any other text that appears asynchronously) to show [text]. */
fun ComposeContentTestRule.waitForText(text: String, timeoutMillis: Long = 5_000) =
    waitUntil(timeoutMillis) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
