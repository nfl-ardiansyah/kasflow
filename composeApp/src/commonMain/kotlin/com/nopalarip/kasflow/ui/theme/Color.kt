package com.nopalarip.kasflow.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.nopalarip.kasflow.domain.model.AccentColorPreset

/**
 * Token warna terpusat berdasarkan `mobile/DESIGN.md`.
 * Seluruh UI wajib membaca warna dari `MaterialTheme.colorScheme` dan `FinanceTheme.colors`.
 */
@Immutable
data class FinanceSemanticColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val budgetSafe: Color,
    val budgetWarn: Color,
    val budgetWarnOnSurface: Color,
    val budgetOver: Color,
    val planned: Color,
    val onSurfaceMuted: Color,
    val scrim: Color,
)

object FinancePalette {
    // Light neutral tokens
    val LightBackground = Color(0xFFF7F9FE)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceVariant = Color(0xFFF1F5F9)
    val LightOnSurface = Color(0xFF0F172A)
    val LightOnSurfaceMuted = Color(0xFF64748B)
    val LightOutline = Color(0xFFE2E8F0)

    // Dark neutral tokens
    val DarkBackground = Color(0xFF131720)
    val DarkSurface = Color(0xFF1D222D)
    val DarkSurfaceVariant = Color(0xFF262C3A)
    val DarkSecondary = Color(0xFF2B3140)
    val DarkOnSurface = Color(0xFFF8FAFC)
    val DarkOnSurfaceMuted = Color(0xFF94A3B8)
    val DarkOutline = Color(0xFF303645)

    // Fixed semantic finance tokens
    val Income = Color(0xFF10B981)
    val Expense = Color(0xFFEF4444)
    val BudgetSafe = Color(0xFF10B981)
    val BudgetWarn = Color(0xFFF59E0B)
    val BudgetOver = Color(0xFFEF4444)
    val Planned = Color(0xFF64748B)
    val Scrim = Color(0x730F172A) // rgba(15, 23, 42, 0.45)

    val LightOnPrimaryText = Color(0xFFF8FAFC)
    val DarkOnPrimaryText = Color(0xFF0F172A)
}

fun buildLightSemanticColors(): FinanceSemanticColors = FinanceSemanticColors(
    income = FinancePalette.Income,
    incomeContainer = Color(0xFFD1FAE5),
    expense = FinancePalette.Expense,
    expenseContainer = Color(0xFFFEE2E2),
    budgetSafe = FinancePalette.BudgetSafe,
    budgetWarn = FinancePalette.BudgetWarn,
    budgetWarnOnSurface = Color(0xFFB45309),
    budgetOver = FinancePalette.BudgetOver,
    planned = FinancePalette.Planned,
    onSurfaceMuted = FinancePalette.LightOnSurfaceMuted,
    scrim = FinancePalette.Scrim,
)

fun buildDarkSemanticColors(): FinanceSemanticColors = FinanceSemanticColors(
    income = Color(0xFF34D399),
    incomeContainer = Color(0xFF064E3B),
    expense = Color(0xFFF87171),
    expenseContainer = Color(0xFF7F1D1D),
    budgetSafe = Color(0xFF34D399),
    budgetWarn = Color(0xFFFBBF24),
    budgetWarnOnSurface = Color(0xFFFBBF24),
    budgetOver = Color(0xFFF87171),
    planned = FinancePalette.DarkOnSurfaceMuted,
    onSurfaceMuted = FinancePalette.DarkOnSurfaceMuted,
    scrim = FinancePalette.Scrim,
)

fun buildColorScheme(
    preset: AccentColorPreset,
    darkTheme: Boolean,
): ColorScheme {
    val primary = parseHexColor(if (darkTheme) preset.darkPrimaryHex else preset.lightPrimaryHex)
    val primaryContainer = parseHexColor(
        if (darkTheme) preset.darkContainerHex else preset.lightContainerHex,
    )
    return if (darkTheme) {
        val tintedBackground = lerp(FinancePalette.DarkBackground, primary, 0.08f)
        val tintedSurface = lerp(FinancePalette.DarkSurface, primary, 0.12f)
        val tintedSurfaceVariant = lerp(FinancePalette.DarkSurfaceVariant, primary, 0.14f)
        val tintedOutline = lerp(FinancePalette.DarkOutline, primary, 0.20f)
        darkColorScheme(
            primary = primary,
            onPrimary = FinancePalette.DarkOnPrimaryText,
            primaryContainer = primaryContainer,
            onPrimaryContainer = parseHexColor(preset.lightContainerHex),
            secondary = tintedSurfaceVariant,
            onSecondary = FinancePalette.DarkOnSurface,
            secondaryContainer = primaryContainer,
            onSecondaryContainer = parseHexColor(preset.lightContainerHex),
            background = tintedBackground,
            onBackground = FinancePalette.DarkOnSurface,
            surface = tintedSurface,
            onSurface = FinancePalette.DarkOnSurface,
            surfaceVariant = tintedSurfaceVariant,
            onSurfaceVariant = FinancePalette.DarkOnSurfaceMuted,
            outline = tintedOutline,
            outlineVariant = tintedOutline,
            error = FinancePalette.Expense,
            onError = FinancePalette.LightOnPrimaryText,
        )
    } else {
        val lightOnPrimary = if (preset == AccentColorPreset.AMBER) {
            FinancePalette.DarkOnPrimaryText
        } else {
            FinancePalette.LightOnPrimaryText
        }
        val tintedBackground = lerp(FinancePalette.LightBackground, primary, 0.11f)
        val tintedSurface = lerp(FinancePalette.LightSurface, primary, 0.035f)
        val tintedSurfaceVariant = lerp(FinancePalette.LightSurfaceVariant, primary, 0.08f)
        val tintedOutline = lerp(FinancePalette.LightOutline, primary, 0.16f)
        lightColorScheme(
            primary = primary,
            onPrimary = lightOnPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = parseHexColor(preset.darkContainerHex),
            secondary = tintedSurfaceVariant,
            onSecondary = FinancePalette.LightOnSurface,
            secondaryContainer = primaryContainer,
            onSecondaryContainer = parseHexColor(preset.darkContainerHex),
            background = tintedBackground,
            onBackground = FinancePalette.LightOnSurface,
            surface = tintedSurface,
            onSurface = FinancePalette.LightOnSurface,
            surfaceVariant = tintedSurfaceVariant,
            onSurfaceVariant = FinancePalette.LightOnSurfaceMuted,
            outline = tintedOutline,
            outlineVariant = tintedOutline,
            error = FinancePalette.Expense,
            onError = FinancePalette.LightOnPrimaryText,
        )
    }
}

fun parseHexColor(
    hex: String,
    fallback: Color = Color(0xFF94A3B8),
): Color {
    val clean = hex.trim().removePrefix("#")
    val parsed = clean.toLongOrNull(16) ?: return fallback
    return when (clean.length) {
        6 -> Color(0xFF000000L or parsed)
        8 -> Color(parsed)
        else -> fallback
    }
}

val LocalFinanceColors = staticCompositionLocalOf { buildLightSemanticColors() }
