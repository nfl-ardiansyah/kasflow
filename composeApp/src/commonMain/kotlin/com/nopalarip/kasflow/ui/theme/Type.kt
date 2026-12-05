package com.nopalarip.kasflow.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kasflow.composeapp.generated.resources.Res
import kasflow.composeapp.generated.resources.geist_mono_bold
import kasflow.composeapp.generated.resources.geist_mono_medium
import kasflow.composeapp.generated.resources.geist_mono_regular
import kasflow.composeapp.generated.resources.geist_mono_semibold
import kasflow.composeapp.generated.resources.google_sans_flex_bold
import kasflow.composeapp.generated.resources.google_sans_flex_medium
import kasflow.composeapp.generated.resources.google_sans_flex_regular
import kasflow.composeapp.generated.resources.google_sans_flex_semibold
import org.jetbrains.compose.resources.Font

@Immutable
data class FinanceNumericStyles(
    val amountHero: TextStyle,
    val amountCard: TextStyle,
    val amountRow: TextStyle,
    val percentage: TextStyle,
)

@Composable
fun rememberGoogleSansFlexFontFamily(): FontFamily {
    val regular = Font(Res.font.google_sans_flex_regular, FontWeight.Normal)
    val medium = Font(Res.font.google_sans_flex_medium, FontWeight.Medium)
    val semiBold = Font(Res.font.google_sans_flex_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.google_sans_flex_bold, FontWeight.Bold)
    return remember(regular, medium, semiBold, bold) {
        FontFamily(regular, medium, semiBold, bold)
    }
}

@Composable
fun rememberGeistMonoFontFamily(): FontFamily {
    val regular = Font(Res.font.geist_mono_regular, FontWeight.Normal)
    val medium = Font(Res.font.geist_mono_medium, FontWeight.Medium)
    val semiBold = Font(Res.font.geist_mono_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.geist_mono_bold, FontWeight.Bold)
    return remember(regular, medium, semiBold, bold) {
        FontFamily(regular, medium, semiBold, bold)
    }
}

fun buildFinanceTypography(uiFont: FontFamily): Typography {
    val defaults = Typography()
    return Typography(
        displayLarge = defaults.displayLarge.copy(fontFamily = uiFont),
        displayMedium = defaults.displayMedium.copy(fontFamily = uiFont),
        displaySmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
        ),
        headlineLarge = defaults.headlineLarge.copy(fontFamily = uiFont),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = uiFont),
        headlineSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
        ),
        titleLarge = defaults.titleLarge.copy(fontFamily = uiFont),
        titleMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 24.sp,
        ),
        titleSmall = defaults.titleSmall.copy(fontFamily = uiFont),
        bodyLarge = defaults.bodyLarge.copy(fontFamily = uiFont),
        bodyMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        labelLarge = defaults.labelLarge.copy(fontFamily = uiFont, fontWeight = FontWeight.SemiBold),
        labelMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.8.sp,
        ),
    )
}

fun buildNumericStyles(fontFamily: FontFamily): FinanceNumericStyles = FinanceNumericStyles(
    amountHero = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontFeatureSettings = "tnum",
    ),
    amountCard = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = "tnum",
    ),
    amountRow = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    ),
    percentage = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
)

val LocalFinanceNumericStyles = staticCompositionLocalOf {
    buildNumericStyles(FontFamily.Monospace)
}
