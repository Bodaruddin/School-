package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CampusSemanticColors(
    val isDark: Boolean,
    val navy: Color,
    val royalPurple: Color,
    val electricBlue: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val LocalCampusColors = staticCompositionLocalOf {
    CampusSemanticColors(
        isDark = false,
        navy = DeepNavy,
        royalPurple = RoyalPurple,
        electricBlue = SecondaryBlue,
        success = SuccessEmerald,
        warning = WarningAmber,
        danger = DangerCrimson,
        cardBackground = LightCard,
        cardBorder = LightBorder,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary
    )
}

private val CampusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun CampusPulseTheme(
    darkTheme: Boolean = false,
    accentPrimary: Color = PrimaryPurple,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentPrimary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFF2D2766),
            onPrimaryContainer = Color(0xFFE7E4FF),
            secondary = SecondaryBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFF1A346B),
            onSecondaryContainer = Color(0xFFD8E4FF),
            tertiary = RoyalPurple,
            onTertiary = Color.White,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = DarkCard,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkBorder,
            error = DangerCrimson,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentPrimary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFECE9FF),
            onPrimaryContainer = DeepNavy,
            secondary = SecondaryBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2ECFF),
            onSecondaryContainer = DeepNavy,
            tertiary = RoyalPurple,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = LightCard,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            outline = LightBorder,
            error = DangerCrimson,
            onError = Color.White
        )
    }

    val semanticColors = if (darkTheme) {
        CampusSemanticColors(
            isDark = true,
            navy = DeepNavy,
            royalPurple = RoyalPurple,
            electricBlue = SecondaryBlue,
            success = SuccessEmerald,
            warning = WarningAmber,
            danger = DangerCrimson,
            cardBackground = DarkCard,
            cardBorder = DarkBorder,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary
        )
    } else {
        CampusSemanticColors(
            isDark = false,
            navy = DeepNavy,
            royalPurple = RoyalPurple,
            electricBlue = SecondaryBlue,
            success = SuccessEmerald,
            warning = WarningAmber,
            danger = DangerCrimson,
            cardBackground = LightCard,
            cardBorder = LightBorder,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary
        )
    }

    CompositionLocalProvider(LocalCampusColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CampusTypography,
            shapes = CampusShapes,
            content = content
        )
    }
}
