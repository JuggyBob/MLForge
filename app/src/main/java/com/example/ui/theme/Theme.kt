package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.core.persistence.FontChoice
import com.example.core.persistence.ThemeMode

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

fun buildColorScheme(mode: ThemeMode, accentHex: String): ColorScheme {
    val accent = parseHexColor(accentHex)
    return when (mode) {
        ThemeMode.LIGHT -> {
            val primary = shiftBrightness(accent, 0.88f)
            val container = blendColors(accent, Color.White, 0.84f)
            lightColorScheme(
                primary = primary,
                onPrimary = contrastingOnColor(primary),
                primaryContainer = container,
                onPrimaryContainer = shiftBrightness(accent, 0.42f),
                secondary = blendColors(accent, Color(0xFF444440), 0.35f),
                onSecondary = Color.White,
                secondaryContainer = LightSurfaceVariant,
                onSecondaryContainer = LightOnBackground,
                tertiary = shiftBrightness(accent, 0.7f),
                background = LightBackground,
                onBackground = LightOnBackground,
                surface = LightSurface,
                onSurface = LightOnBackground,
                surfaceVariant = LightSurfaceVariant,
                onSurfaceVariant = LightOnSurfaceVariant,
                surfaceContainerLowest = LightSurface,
                surfaceContainerLow = Color(0xFFFAFAF8),
                surfaceContainer = LightSurfaceVariant,
                surfaceContainerHigh = LightSurfaceHigh,
                surfaceContainerHighest = Color(0xFFDADAD3),
                outline = LightOutline,
                outlineVariant = LightOutlineVariant,
                error = SemanticError,
                onError = Color.White
            )
        }
        ThemeMode.DARK -> {
            val container = blendColors(accent, DarkSurface, 0.76f)
            darkColorScheme(
                primary = accent,
                onPrimary = contrastingOnColor(accent),
                primaryContainer = container,
                onPrimaryContainer = blendColors(accent, Color.White, 0.55f),
                secondary = blendColors(accent, Color(0xFFD0D0D0), 0.45f),
                onSecondary = Color(0xFF121212),
                secondaryContainer = DarkSurfaceVariant,
                onSecondaryContainer = DarkOnBackground,
                tertiary = blendColors(accent, Color.White, 0.25f),
                background = DarkBackground,
                onBackground = DarkOnBackground,
                surface = DarkSurface,
                onSurface = DarkOnBackground,
                surfaceVariant = DarkSurfaceVariant,
                onSurfaceVariant = DarkOnSurfaceVariant,
                surfaceContainerLowest = Color(0xFF0E0E0E),
                surfaceContainerLow = DarkSurface,
                surfaceContainer = DarkSurfaceVariant,
                surfaceContainerHigh = DarkSurfaceHigh,
                surfaceContainerHighest = Color(0xFF383838),
                outline = DarkOutline,
                outlineVariant = DarkOutlineVariant,
                error = SemanticError,
                onError = Color.White
            )
        }
        ThemeMode.AMOLED -> {
            val container = blendColors(accent, Color(0xFF0A0A0A), 0.78f)
            darkColorScheme(
                primary = accent,
                onPrimary = contrastingOnColor(accent),
                primaryContainer = container,
                onPrimaryContainer = blendColors(accent, Color.White, 0.6f),
                secondary = blendColors(accent, Color(0xFFE0E0E0), 0.4f),
                onSecondary = Color(0xFF000000),
                secondaryContainer = AmoledSurfaceVariant,
                onSecondaryContainer = AmoledOnBackground,
                tertiary = blendColors(accent, Color.White, 0.3f),
                background = AmoledBackground, // Pure #000000
                onBackground = AmoledOnBackground,
                surface = AmoledSurface,
                onSurface = AmoledOnBackground,
                surfaceVariant = AmoledSurfaceVariant,
                onSurfaceVariant = AmoledOnSurfaceVariant,
                surfaceContainerLowest = AmoledBackground,
                surfaceContainerLow = AmoledSurface,
                surfaceContainer = AmoledSurfaceVariant,
                surfaceContainerHigh = AmoledSurfaceHigh,
                surfaceContainerHighest = Color(0xFF262626),
                outline = AmoledOutline,
                outlineVariant = AmoledOutlineVariant,
                error = SemanticError,
                onError = Color.White
            )
        }
    }
}

@Composable
private fun animateScheme(target: ColorScheme, reducedMotion: Boolean): ColorScheme {
    if (reducedMotion) return target
    val spec = androidx.compose.animation.core.tween<Color>(durationMillis = 260)
    val primary by androidx.compose.animation.animateColorAsState(target.primary, spec, label = "primary")
    val onPrimary by androidx.compose.animation.animateColorAsState(target.onPrimary, spec, label = "onPrimary")
    val primaryContainer by androidx.compose.animation.animateColorAsState(target.primaryContainer, spec, label = "primaryContainer")
    val onPrimaryContainer by androidx.compose.animation.animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer")
    val background by androidx.compose.animation.animateColorAsState(target.background, spec, label = "background")
    val onBackground by androidx.compose.animation.animateColorAsState(target.onBackground, spec, label = "onBackground")
    val surface by androidx.compose.animation.animateColorAsState(target.surface, spec, label = "surface")
    val onSurface by androidx.compose.animation.animateColorAsState(target.onSurface, spec, label = "onSurface")
    val surfaceVariant by androidx.compose.animation.animateColorAsState(target.surfaceVariant, spec, label = "surfaceVariant")
    val onSurfaceVariant by androidx.compose.animation.animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant")
    val outline by androidx.compose.animation.animateColorAsState(target.outline, spec, label = "outline")
    val outlineVariant by androidx.compose.animation.animateColorAsState(target.outlineVariant, spec, label = "outlineVariant")
    return target.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        outline = outline,
        outlineVariant = outlineVariant
    )
}

@Composable
fun MLForgeTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentHex: String = "#10B981",
    fontChoice: FontChoice = FontChoice.POPPINS,
    fontScale: Float = 1.0f,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val rawScheme = buildColorScheme(themeMode, accentHex)
    val colorScheme = animateScheme(rawScheme, reducedMotion)
    val typography = buildAppTypography(fontChoice, fontScale)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val isLight = themeMode == ThemeMode.LIGHT
            insetsController.isAppearanceLightStatusBars = isLight
            insetsController.isAppearanceLightNavigationBars = isLight
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AppShapes,
        content = content
    )
}
