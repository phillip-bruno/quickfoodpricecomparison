package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05) / (dark + 0.05)
    }

    /** WCAG level AA for text of normal size. */
    @Test
    fun `text has a contrast of 4_5 to 1 or more in both themes`() {
        for ((theme, colors) in mapOf("light" to LightColorScheme, "dark" to DarkColorScheme)) {
            val pairs = with(colors) {
                mapOf(
                    "text" to (onSurface to surface),
                    "secondary text" to (onSurfaceVariant to surface),
                    "text on a card" to (onSurface to surfaceContainer),
                    "secondary text on a card" to (onSurfaceVariant to surfaceContainer),
                    "text button" to (primary to surface),
                    "text button on a card" to (primary to surfaceContainer),
                    "filled button" to (onPrimary to primary),
                    "selected segment" to (onSecondaryContainer to secondaryContainer),
                    "error" to (error to surface),
                    "snackbar" to (inverseOnSurface to inverseSurface),
                    "snackbar action" to (inversePrimary to inverseSurface)
                )
            }
            for ((name, pair) in pairs) {
                val ratio = contrast(pair.first, pair.second)
                assertTrue("$theme theme, $name: $ratio", ratio >= 4.5)
            }
        }
    }
}
