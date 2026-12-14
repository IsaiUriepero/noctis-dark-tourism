package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalNoctisTokens = staticCompositionLocalOf { AtmospherePalettes.Base }

val NoctisShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun NoctisArchiveTheme(
    atmosphere: CategoryAtmosphere = CategoryAtmosphere.BASE,
    content: @Composable () -> Unit,
) {
    val target = AtmospherePalettes.forAtmosphere(atmosphere)
    val animSpec = tween<Color>(durationMillis = 300)

    val animatedTokens = SemanticThemeTokens(
        surface = animateColorAsState(target.surface, animSpec, label = "surface").value,
        surfaceElevated = animateColorAsState(target.surfaceElevated, animSpec, label = "surfaceElevated").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurface = animateColorAsState(target.onSurface, animSpec, label = "onSurface").value,
        onSurfaceMuted = animateColorAsState(target.onSurfaceMuted, animSpec, label = "onSurfaceMuted").value,
        primary = animateColorAsState(target.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, animSpec, label = "onPrimary").value,
        secondary = animateColorAsState(target.secondary, animSpec, label = "secondary").value,
        accent = animateColorAsState(target.accent, animSpec, label = "accent").value,
        outline = animateColorAsState(target.outline, animSpec, label = "outline").value,
        outlineHairline = animateColorAsState(target.outlineHairline, animSpec, label = "outlineHairline").value,
        statusWarning = animateColorAsState(target.statusWarning, animSpec, label = "statusWarning").value,
        isDark = target.isDark,
    )

    val colorScheme = if (target.isDark) {
        darkColorScheme(
            primary = animatedTokens.primary,
            onPrimary = animatedTokens.onPrimary,
            secondary = animatedTokens.secondary,
            onSecondary = animatedTokens.onPrimary,
            tertiary = animatedTokens.accent,
            background = animatedTokens.surface,
            onBackground = animatedTokens.onSurface,
            surface = animatedTokens.surfaceElevated,
            onSurface = animatedTokens.onSurface,
            surfaceVariant = animatedTokens.surfaceVariant,
            onSurfaceVariant = animatedTokens.onSurfaceMuted,
            outline = animatedTokens.outline,
            outlineVariant = animatedTokens.outlineHairline,
            error = animatedTokens.statusWarning,
        )
    } else {
        lightColorScheme(
            primary = animatedTokens.primary,
            onPrimary = animatedTokens.onPrimary,
            secondary = animatedTokens.secondary,
            onSecondary = animatedTokens.onPrimary,
            tertiary = animatedTokens.accent,
            background = animatedTokens.surface,
            onBackground = animatedTokens.onSurface,
            surface = animatedTokens.surfaceElevated,
            onSurface = animatedTokens.onSurface,
            surfaceVariant = animatedTokens.surfaceVariant,
            onSurfaceVariant = animatedTokens.onSurfaceMuted,
            outline = animatedTokens.outline,
            outlineVariant = animatedTokens.outlineHairline,
            error = animatedTokens.statusWarning,
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !target.isDark
            controller.isAppearanceLightNavigationBars = !target.isDark
        }
    }

    CompositionLocalProvider(LocalNoctisTokens provides animatedTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NoctisTypography,
            shapes = NoctisShapes,
            content = content,
        )
    }
}
