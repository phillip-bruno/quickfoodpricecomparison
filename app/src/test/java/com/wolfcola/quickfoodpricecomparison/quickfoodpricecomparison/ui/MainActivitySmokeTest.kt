package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui

import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.MainActivity
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.persistence.HistoryManager
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil.waitForText
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Launches the real MainActivity with its real dependencies: the ViewModel is created by
 * AndroidViewModelFactory (so the one-argument constructor must exist), foods come from the
 * bundled food_density.csv and history is written to the app's files dir.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class MainActivitySmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `real app searches the bundled data, converts and saves history to disk`() {
        composeRule.onNodeWithTag(TestTags.FOOD_SEARCH_FIELD).performTextInput("tonic")
        composeRule.waitForText("carbonated beverage, tonic water")
        composeRule.onNodeWithText("carbonated beverage, tonic water").performClick()

        composeRule.onNodeWithText("Convert").performClick()

        composeRule.onNodeWithText("Price Per Unit").assertExists()
        composeRule.onNodeWithTag(TestTags.historyRow(0)).performScrollTo()
            .assertTextContains("carbonated beverage, tonic water")
        composeRule.waitUntil(5_000) {
            runBlocking { HistoryManager(composeRule.activity).load() }.isNotEmpty()
        }
        val saved = runBlocking { HistoryManager(composeRule.activity).load() }
        assertEquals("carbonated beverage, tonic water", saved.single().densitySelection)
    }
}
