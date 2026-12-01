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
    val textSecondary: Color,
    val glassHighlight: Color,
    val clayShadow: Color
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
        textSecondary = LightTextSecondary,
        glassHighlight = Color.White,
        clayShadow = LightClayShadow
    )
}

private val CampusShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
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
            primaryContainer = Color(0xFF282468),
            onPrimaryContainer = Color(0xFFEBE8FF),
            secondary = SecondaryBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFF152E66),
            onSecondaryContainer = Color(0xFFD8E7FF),
            tertiary = RoyalPurple,
            onTertiary = Color.White,
            background = DarkBackground,
            onBackground = DarkTextPrimary,
            surface = Color(0xFF111A36),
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
            primaryContainer = Color(0xFFECEBFF),
            onPrimaryContainer = DeepNavy,
            secondary = SecondaryBlue,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE0ECFF),
            onSecondaryContainer = DeepNavy,
            tertiary = RoyalPurple,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = LightTextPrimary,
            surface = Color(0xFFFCFDFE),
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
            textSecondary = DarkTextSecondary,
            glassHighlight = Color(0xFF7CA4FF),
            clayShadow = DarkClayShadow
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
            textSecondary = LightTextSecondary,
            glassHighlight = Color.White,
            clayShadow = LightClayShadow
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
