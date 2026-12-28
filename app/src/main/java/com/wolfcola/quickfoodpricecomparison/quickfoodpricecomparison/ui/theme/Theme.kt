package com.wolfcola.quickfoodpricecomparison.quickfoodpricecomparison.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Each color that the app shows is set here. The Material defaults for the other colors have a
// purple tint. The background and the surface have the same color, so the top bar and the content
// look like one area. Menus, dialogs and cards use the container color.
internal val LightColorScheme = lightColorScheme(
    primary = TealLight,
    onPrimary = Color.White,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = OnTealContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = BackgroundLight,
    onSurface = OnBackgroundLight,
    onSurfaceVariant = SecondaryTextLight,
    surfaceContainerLow = ContainerLight,
    surfaceContainer = ContainerLight,
    surfaceContainerHigh = ContainerLight,
    surfaceContainerHighest = ContainerLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    inverseSurface = ContainerDark,
    inverseOnSurface = OnBackgroundDark,
    inversePrimary = TealDark,
)

internal val DarkColorScheme = darkColorScheme(
    primary = TealDark,
    onPrimary = Color.Black,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = BackgroundDark,
    onSurface = OnBackgroundDark,
    onSurfaceVariant = SecondaryTextDark,
    surfaceContainerLow = ContainerDark,
    surfaceContainer = ContainerDark,
    surfaceContainerHigh = ContainerDark,
    surfaceContainerHighest = ContainerDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    inverseSurface = ContainerLight,
    inverseOnSurface = OnBackgroundLight,
    inversePrimary = TealLight,
)

@Composable
fun QuickFoodPriceComparisonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) = MaterialTheme(
    colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
    content = content
)
