package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.testutil

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme.QuickFoodPriceComparisonTheme

/** Golden images live in app/src/test/screenshots (unit tests run with app/ as working dir). */
private const val GOLDEN_DIR = "src/test/screenshots"

private const val SNAPSHOT_TAG = "snapshot"

/**
 * Goldens are recorded on one machine and verified on CI's, where text anti-aliasing can differ
 * by a few pixels. A 0.5% budget absorbs that, but not real layout changes, which move far more.
 */
val ROBORAZZI_OPTIONS = RoborazziOptions(
    compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.005f)
)

private fun goldenPath(name: String) = "$GOLDEN_DIR/$name.png"

/**
 * Lets tab indicators and other time-based animations finish on the test clock before a
 * capture. One second is well inside a Short snackbar's four.
 */
private fun ComposeContentTestRule.settle() {
    mainClock.advanceTimeBy(1_000)
    waitForIdle()
}

/** Captures the whole compose root (no popups). */
fun ComposeContentTestRule.captureRoot(name: String) {
    settle()
    onRoot().captureRoboImage(goldenPath(name), ROBORAZZI_OPTIONS)
}

/** Captures every window, so dropdowns, menus and other popups are included. */
@OptIn(ExperimentalRoborazziApi::class)
fun ComposeContentTestRule.captureScreen(name: String) {
    settle()
    captureScreenRoboImage(goldenPath(name), ROBORAZZI_OPTIONS)
}

/** Captures just the node set up by [setThemedComponent], cropped to its size. */
fun ComposeContentTestRule.captureComponent(name: String) {
    settle()
    onNodeWithTag(SNAPSHOT_TAG).captureRoboImage(goldenPath(name), ROBORAZZI_OPTIONS)
}

/**
 * Shows [content] full-width on a themed Surface. Returns a setter that switches between the
 * light and dark theme in place, so one test can record both variants.
 */
fun ComposeContentTestRule.setThemedComponent(content: @Composable () -> Unit): (Boolean) -> Unit {
    var dark by mutableStateOf(false)
    setContent {
        WithoutRipples {
            QuickFoodPriceComparisonTheme(darkTheme = dark) {
                Surface(Modifier.fillMaxWidth().testTag(SNAPSHOT_TAG)) { content() }
            }
        }
    }
    return { dark = it }
}

/**
 * Turns off touch ripples. They animate on the platform's clock rather than the Compose test
 * clock, so a ripple from an earlier tap could still be fading at capture time, at random.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithoutRipples(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalRippleConfiguration provides null, content = content)

/** Records [name]_light and [name]_dark of the same component. */
fun ComposeContentTestRule.captureComponentLightAndDark(name: String, content: @Composable () -> Unit) {
    val setDark = setThemedComponent(content)
    captureComponent("${name}_light")
    setDark(true)
    captureComponent("${name}_dark")
}
