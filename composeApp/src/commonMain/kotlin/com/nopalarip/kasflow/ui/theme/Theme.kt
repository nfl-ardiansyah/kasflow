package com.nopalarip.kasflow.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.nopalarip.kasflow.domain.model.ThemeMode
import com.nopalarip.kasflow.domain.model.ThemePreferences

object FinanceTheme {
    val colors: FinanceSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFinanceColors.current

    val numbers: FinanceNumericStyles
        @Composable
        @ReadOnlyComposable
        get() = LocalFinanceNumericStyles.current
}

@Composable
fun FinanceDashboardTheme(
    themePreferences: ThemePreferences,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themePreferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = buildColorScheme(
        preset = themePreferences.accentPreset,
        darkTheme = darkTheme,
    )
    val semanticColors = if (darkTheme) buildDarkSemanticColors() else buildLightSemanticColors()

    ConfigureSystemBars(darkTheme = darkTheme)

    val uiFont = rememberGoogleSansFlexFontFamily()
    val monoFont = rememberGeistMonoFontFamily()
    val typography = buildFinanceTypography(uiFont)
    val numericStyles = buildNumericStyles(monoFont)

    CompositionLocalProvider(
        LocalFinanceColors provides semanticColors,
        LocalFinanceNumericStyles provides numericStyles,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = FinanceMaterialShapes,
            content = content,
        )
    }
}
