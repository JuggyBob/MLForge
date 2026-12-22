package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min

// Preset curated accents that look sharp on Light, Neutral Dark, and True-Black AMOLED
val AccentPresets: List<Pair<String, String>> = listOf(
    "Emerald" to "#10B981",
    "Amber" to "#F59E0B",
    "Coral" to "#F43F5E",
    "Cyan" to "#06B6D4",
    "Violet" to "#8B5CF6",
    "Lime" to "#84CC16",
    "Orange" to "#F97316",
    "Teal" to "#14B8A6"
)

fun normalizeHexColor(raw: String): String? {
    val clean = raw.trim().removePrefix("#").uppercase()
    if (clean.length == 6 && clean.all { it in '0'..'9' || it in 'A'..'F' }) {
        return "#$clean"
    }
    if (clean.length == 3 && clean.all { it in '0'..'9' || it in 'A'..'F' }) {
        val expanded = buildString(6) {
            clean.forEach { ch -> append(ch); append(ch) }
        }
        return "#$expanded"
    }
    return null
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF10B981)): Color {
    return try {
        val normalized = normalizeHexColor(hex)
        if (normalized != null) {
            val value = normalized.removePrefix("#").toLong(16)
            return Color((0xFF000000L or value).toInt())
        }
        val clean = hex.trim().removePrefix("#")
        val value = clean.toLong(16)
        when (clean.length) {
            6 -> Color((0xFF000000L or value).toInt())
            8 -> Color(value.toInt())
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun Color.toHexString(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return "#%02X%02X%02X".format(r, g, b)
}

fun contrastingOnColor(bg: Color): Color =
    if (bg.luminance() > 0.42f) Color(0xFF111111) else Color(0xFFFFFFFF)

fun shiftBrightness(color: Color, factor: Float): Color = Color(
    red = (color.red * factor).coerceIn(0f, 1f),
    green = (color.green * factor).coerceIn(0f, 1f),
    blue = (color.blue * factor).coerceIn(0f, 1f),
    alpha = color.alpha
)

fun blendColors(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red * (1f - c) + b.red * c,
        green = a.green * (1f - c) + b.green * c,
        blue = a.blue * (1f - c) + b.blue * c,
        alpha = 1f
    )
}

// Neutral Dark theme palette (NO blue tint — pure charcoal/grey)
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1C1C1C)
val DarkSurfaceVariant = Color(0xFF262626)
val DarkSurfaceHigh = Color(0xFF2E2E2E)
val DarkOutline = Color(0xFF3E3E3E)
val DarkOutlineVariant = Color(0xFF2B2B2B)
val DarkOnBackground = Color(0xFFF3F3F3)
val DarkOnSurfaceVariant = Color(0xFFB5B5B5)

// True-Black AMOLED theme palette (#000000 pure background)
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0B0B0B)
val AmoledSurfaceVariant = Color(0xFF151515)
val AmoledSurfaceHigh = Color(0xFF1E1E1E)
val AmoledOutline = Color(0xFF2E2E2E)
val AmoledOutlineVariant = Color(0xFF1E1E1E)
val AmoledOnBackground = Color(0xFFFFFFFF)
val AmoledOnSurfaceVariant = Color(0xFFAFAFAF)

// Comfortable Light theme palette (soft off-white, high readability)
val LightBackground = Color(0xFFF6F6F4)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFECECE8)
val LightSurfaceHigh = Color(0xFFE3E3DE)
val LightOutline = Color(0xFFCFCFC8)
val LightOutlineVariant = Color(0xFFE4E4DE)
val LightOnBackground = Color(0xFF181818)
val LightOnSurfaceVariant = Color(0xFF5A5A55)

// Semantic chart & feedback colors (accessible, distinct shapes accompany them in charts)
val SemanticError = Color(0xFFEF4444)
val SemanticSuccess = Color(0xFF22C55E)
val SemanticWarning = Color(0xFFF59E0B)
val ClassColorA = Color(0xFF10B981)
val ClassColorB = Color(0xFFF43F5E)
val ClassColorC = Color(0xFFF59E0B)

fun rgbToHsv(color: Color): FloatArray {
    val r = color.red; val g = color.green; val b = color.blue
    val maxC = max(r, max(g, b))
    val minC = min(r, min(g, b))
    val delta = maxC - minC
    val h = when {
        delta == 0f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val s = if (maxC == 0f) 0f else delta / maxC
    return floatArrayOf(h, s, maxC)
}
