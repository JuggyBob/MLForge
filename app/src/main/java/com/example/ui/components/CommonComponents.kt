package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.persistence.FontChoice
import com.example.ui.theme.ClassColorA
import com.example.ui.theme.ClassColorC
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.normalizeHexColor
import com.example.ui.theme.parseHexColor
import com.example.ui.theme.rgbToHsv
import com.example.ui.theme.toComposeFontFamily
import com.example.ui.theme.toHexString
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

object MotionTokens {
    const val QUICK_MS = 160
    const val STANDARD_MS = 260
    const val EMPHASIZED_MS = 380
    const val EXPRESSIVE_SHEET_MS = 360
    val StandardEasing = FastOutSlowInEasing

    fun <T> expressiveSpring() = spring<T>(
        dampingRatio = 0.72f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> subtleSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )

    fun floatSpec(reducedMotion: Boolean, expressive: Boolean) = when {
        reducedMotion -> tween<Float>(0)
        expressive -> spring<Float>(dampingRatio = 0.74f, stiffness = Spring.StiffnessLow)
        else -> tween<Float>(STANDARD_MS, easing = StandardEasing)
    }

    fun durationMs(baseMs: Int, reducedMotion: Boolean, expressive: Boolean): Int = when {
        reducedMotion -> 0
        expressive -> (baseMs * 1.15f).toInt()
        else -> (baseMs * 0.85f).toInt()
    }
}

val LocalExpressiveMotion = compositionLocalOf { true }
val LocalReducedMotion = compositionLocalOf { false }
val LocalFloatingNavExtraBottom = compositionLocalOf { 0.dp }

@Composable
fun rememberEffectiveReducedMotion(userReducedMotion: Boolean): Boolean {
    val ctx = LocalContext.current
    val systemDisabled = remember(ctx) {
        try {
            val scale = Settings.Global.getFloat(
                ctx.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale <= 0f
        } catch (_: Throwable) {
            false
        }
    }
    return userReducedMotion || systemDisabled
}

/**
 * M3 Expressive-spec determinate wavy linear progress bar implemented with Compose Canvas
 * (since material3 1.4.0 in the pinned Compose BOM does not include LinearWavyProgressIndicator).
 * Automatically falls back to a calm flat bar when reducedMotion is enabled or expressive motion is off.
 */
@Composable
fun ForgeProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    heightDp: Int = 7,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    reducedMotion: Boolean = LocalReducedMotion.current,
    expressive: Boolean = LocalExpressiveMotion.current
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(
        targetValue = clamped,
        animationSpec = MotionTokens.floatSpec(reducedMotion, expressive),
        label = "forge_progress"
    )
    if (reducedMotion || !expressive) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .clip(RoundedCornerShape(heightDp.dp))
                .background(trackColor)
        ) {
            if (animated > 0.004f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animated.coerceIn(0f, 1f))
                        .height(heightDp.dp)
                        .clip(RoundedCornerShape(heightDp.dp))
                        .background(color)
                )
            }
        }
        return
    }

    val shouldAnimateWave = clamped > 0.01f && clamped < 0.99f
    val phase = if (shouldAnimateWave) {
        val transition = rememberInfiniteTransition(label = "forge_wave_det")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "forge_wave_phase"
        )
        value
    } else 0f

    // Reserve gentle vertical headroom for the sinusoidal amplitude without jumping layout height
    val canvasHeightDp = maxOf(heightDp + 4, 10)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeightDp.dp)
    ) {
        val cy = size.height / 2f
        val strokePx = (heightDp.coerceIn(4, 10) * 0.55f).dp.toPx()
        val halfStroke = strokePx / 2f
        val startX = halfStroke
        val endX = (size.width - halfStroke).coerceAtLeast(startX)
        val usableWidth = (endX - startX).coerceAtLeast(1f)
        val fraction = animated.coerceIn(0f, 1f)
        val activeLen = usableWidth * fraction
        val activeEndX = (startX + activeLen).coerceAtMost(endX)
        val gapPx = 4.dp.toPx()
        val isRtl = layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl
        fun mapX(x: Float): Float = if (isRtl) size.width - x else x

        // Track segment after active bar (NO stop-indicator dot at the far end)
        val showActive = fraction > 0.006f
        val showTrack = fraction < 0.996f
        val trackStartX = if (showActive) activeEndX + gapPx else startX
        if (showTrack && trackStartX < endX) {
            drawLine(
                color = trackColor,
                start = Offset(mapX(trackStartX), cy),
                end = Offset(mapX(endX), cy),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        // Active wavy segment (amplitude tapers smoothly at 0% and 100% per M3 Expressive spec)
        if (showActive) {
            val edgeTaper = when {
                fraction < 0.1f -> fraction / 0.1f
                fraction > 0.92f -> ((1f - fraction) / 0.08f).coerceIn(0f, 1f)
                else -> 1f
            }
            val maxAmp = ((size.height - strokePx) * 0.42f).coerceAtLeast(0f)
            val amp = maxAmp * edgeTaper
            val wavelengthPx = 28.dp.toPx()
            val span = (activeEndX - startX).coerceAtLeast(0f)
            if (span <= 2f || amp < 0.35f) {
                drawLine(
                    color = color,
                    start = Offset(mapX(startX), cy),
                    end = Offset(mapX(activeEndX), cy),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            } else {
                val path = Path()
                val stepPx = 2.5.dp.toPx().coerceAtLeast(2f)
                var x = startX
                val y0 = cy + (sin(phase) * amp)
                path.moveTo(mapX(x), y0)
                while (x < activeEndX) {
                    x = (x + stepPx).coerceAtMost(activeEndX)
                    val angle = ((x - startX) / wavelengthPx) * (2.0 * PI).toFloat() + phase
                    path.lineTo(mapX(x), cy + sin(angle) * amp)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

/**
 * M3 Expressive-spec indeterminate wavy linear loading bar with reduced-motion fallback.
 */
@Composable
fun ForgeWavyLoadingBar(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    reducedMotion: Boolean = LocalReducedMotion.current,
    expressive: Boolean = LocalExpressiveMotion.current
) {
    if (reducedMotion || !expressive) {
        LinearProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = trackColor
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "forge_wavy_indet")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "forge_wavy_indet_progress"
    )
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "forge_wavy_indet_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val cy = size.height / 2f
        val strokePx = 3.2.dp.toPx()
        val half = strokePx / 2f
        val usable = (size.width - strokePx).coerceAtLeast(1f)
        val seg1Start = ((progress * 1.35f) - 0.35f).coerceIn(0f, 1f)
        val seg1End = (progress * 1.35f).coerceIn(0f, 1f)
        val shifted = (progress + 0.52f) % 1f
        val seg2Start = ((shifted * 1.35f) - 0.25f).coerceIn(0f, 1f)
        val seg2End = (shifted * 1.35f).coerceIn(0f, 1f)

        drawLine(
            color = trackColor,
            start = Offset(half, cy),
            end = Offset(size.width - half, cy),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )

        val amp = ((size.height - strokePx) * 0.42f).coerceAtLeast(1f)
        val wavelengthPx = 26.dp.toPx()
        val stepPx = 2.5.dp.toPx().coerceAtLeast(2f)

        fun drawWaveSegment(fStart: Float, fEnd: Float) {
            if (fEnd - fStart <= 0.02f) return
            val xStart = half + usable * fStart
            val xEnd = half + usable * fEnd
            val path = Path()
            var x = xStart
            path.moveTo(x, cy + sin(((x - half) / wavelengthPx) * (2.0 * PI).toFloat() + phase) * amp)
            while (x < xEnd) {
                x = (x + stepPx).coerceAtMost(xEnd)
                val angle = ((x - half) / wavelengthPx) * (2.0 * PI).toFloat() + phase
                path.lineTo(x, cy + sin(angle) * amp)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawWaveSegment(seg1Start, seg1End)
        drawWaveSegment(seg2Start, seg2End)
    }
}

/**
 * M3 Expressive-spec indeterminate circular wavy loading indicator with reduced-motion fallback.
 */
@Composable
fun ForgeCircularLoadingIndicator(
    modifier: Modifier = Modifier.size(28.dp),
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    strokeWidthDp: Float = 2.8f,
    reducedMotion: Boolean = LocalReducedMotion.current,
    expressive: Boolean = LocalExpressiveMotion.current
) {
    if (reducedMotion || !expressive) {
        CircularProgressIndicator(
            modifier = modifier,
            color = color,
            trackColor = trackColor,
            strokeWidth = strokeWidthDp.dp
        )
        return
    }
    val transition = rememberInfiniteTransition(label = "forge_circ_wavy")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "forge_circ_rot"
    )
    val sweepBreath by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "forge_circ_sweep"
    )
    Canvas(modifier = modifier) {
        val strokePx = strokeWidthDp.dp.toPx()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRadius = (size.minDimension / 2f) - strokePx - 1.5.dp.toPx()
        if (baseRadius <= 2f) return@Canvas
        val amp = (baseRadius * 0.095f).coerceIn(0.8.dp.toPx(), 2.2.dp.toPx())
        val waveCount = 7

        drawCircle(
            color = trackColor,
            radius = baseRadius,
            center = Offset(cx, cy),
            style = Stroke(width = strokePx * 0.8f)
        )

        val arcRad = (sweepBreath * 2.0 * PI).toFloat()
        val steps = 48
        val path = Path()
        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val theta = rotation + t * arcRad
            val r = baseRadius + sin(theta * waveCount + rotation * 2f) * amp
            val x = cx + cos(theta) * r
            val y = cy + sin(theta) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun ForgeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor by animateColorAsState(
        if (highlighted) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "card_border"
    )
    val bg by animateColorAsState(
        if (highlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "card_bg"
    )
    val shape = RoundedCornerShape(16.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(contentPadding), content = content)
    }
}

@Composable
fun ForgeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    action: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        action?.invoke()
    }
}

@Composable
fun ForgeGroupedSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun ForgeTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    language: AppLanguage,
    onLanguageClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back")
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = UiStrings.close(language),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        actions()
        Spacer(Modifier.width(4.dp))
        LanguageQuickButton(language = language, onClick = onLanguageClick)
    }
}

@Composable
fun LanguageQuickButton(
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("language_quick_button"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Image(
                painter = painterResource(language.flagRes),
                contentDescription = language.nativeName,
                modifier = Modifier
                    .size(width = 22.dp, height = 15.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Text(
                text = language.code.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/** Single horizontally scrollable row with subtle scroll-fade cue — NEVER wraps options onto multiple lines. */
@Composable
fun HorizontalOptionRow(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp),
    spacing: Int = 8,
    content: @Composable RowScope.() -> Unit
) {
    val scroll = rememberScrollState()
    val fadeBg = MaterialTheme.colorScheme.background
    Box(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scroll)
                .padding(contentPadding),
            horizontalArrangement = Arrangement.spacedBy(spacing.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
        if (scroll.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .matchParentSize()
                    .padding(start = 0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(20.dp)
                        .height(48.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, fadeBg.copy(alpha = 0.72f))
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun SelectablePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingDot: Color? = null,
    testTag: String? = null
) {
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "pill_bg"
    )
    val fg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "pill_fg"
    )
    val border by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "pill_border"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            color = bg,
            border = BorderStroke(1.dp, border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (leadingDot != null) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(leadingDot)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Guaranteed 1:1 square selector tile for numbered question/exercise jump rows,
 * challenge selectors, and compact numeric options.
 * Preserves a full 48.dp accessible hit target while visually staying crisp and square.
 */
@Composable
fun SquareNumberTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Int = 44,
    completed: Boolean = false,
    statusDot: Color? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            selected -> MaterialTheme.colorScheme.primary
            completed -> SemanticSuccess.copy(alpha = 0.14f)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "sq_tile_bg"
    )
    val fg by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            selected -> MaterialTheme.colorScheme.onPrimary
            completed -> SemanticSuccess
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "sq_tile_fg"
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.outlineVariant
            selected -> MaterialTheme.colorScheme.primary
            completed -> SemanticSuccess.copy(alpha = 0.65f)
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "sq_tile_border"
    )
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(sizeDp.dp)
                .aspectRatio(1f)
                .clip(shape)
                .clickable(enabled = enabled, onClick = onClick),
            shape = shape,
            color = bg,
            border = BorderStroke(if (selected) 1.6.dp else 1.dp, border)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected || completed) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false
                )
                val badgeColor = when {
                    statusDot != null -> statusDot
                    completed && !selected -> SemanticSuccess
                    else -> null
                }
                if (badgeColor != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (selected) MaterialTheme.colorScheme.onPrimary else badgeColor)
                    )
                }
            }
        }
    }
}

@Composable
fun PrimaryForgeButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun OutlinedForgeButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.2.dp, if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
    }
}

@Composable
fun FormulaBlock(formula: String, modifier: Modifier = Modifier) {
    LatexFormulaBox(latex = formula, modifier = modifier)
}

@Composable
fun CodeBlock(
    code: String,
    modifier: Modifier = Modifier,
    languageTag: String = "python",
    showCopy: Boolean = true
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(code) { mutableStateOf(false) }
    val palette = rememberPythonSyntaxPalette()
    val isPythonLike = languageTag.isBlank() ||
        languageTag.equals("python", ignoreCase = true) ||
        languageTag.equals("py", ignoreCase = true) ||
        languageTag.equals("numpy", ignoreCase = true)

    val highlighted = remember(code, palette, isPythonLike) {
        if (isPythonLike) highlightPythonAnnotatedString(code, palette)
        else AnnotatedString(code)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = palette.background,
        border = BorderStroke(1.dp, palette.borderUnfocused)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (showCopy || languageTag.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.gutterBackground)
                        .padding(start = 12.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = languageTag.uppercase(),
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.gutterText
                    )
                    if (showCopy) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(code))
                                copied = true
                            }
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = if (copied) "Copied" else "Copy code",
                                tint = if (copied) SemanticSuccess else palette.gutterText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                HorizontalDivider(color = palette.borderUnfocused.copy(alpha = 0.7f))
            }
            Box(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp)) {
                Text(
                    text = highlighted,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.base,
                    lineHeight = TextUnit(18f, TextUnitType.Sp)
                )
            }
        }
    }
}

@Composable
fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                valueText,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
fun MetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Surface(
        modifier = modifier.heightIn(min = 76.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            OutlinedForgeButton(label = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun FontPreviewCard(
    font: FontChoice,
    selected: Boolean,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val family = font.toComposeFontFamily()
    val border by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "font_card_border"
    )
    val bg by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
        else MaterialTheme.colorScheme.surface,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "font_card_bg"
    )
    Surface(
        modifier = modifier
            .width(194.dp)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("font_card_${font.name}"),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aa",
                    fontFamily = family,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (selected) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = font.displayName,
                fontFamily = family,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = font.category(language),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            Text(
                text = "f(x) = wx + b · 0123",
                fontFamily = family,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    current: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(UiStrings.chooseLanguage(current), style = MaterialTheme.typography.titleLarge)
            Text(
                UiStrings.languageSubtitle(current),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            AppLanguage.entries.forEach { lang ->
                val selected = lang == current
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            onSelect(lang)
                            onDismiss()
                        }
                        .testTag("lang_option_${lang.code}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        if (selected) 1.5.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(lang.flagRes),
                                contentDescription = lang.nativeName,
                                modifier = Modifier
                                    .size(width = 34.dp, height = 24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(0.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                            )
                            Column {
                                Text(lang.nativeName, style = MaterialTheme.typography.titleMedium)
                                if (lang.englishName != lang.nativeName) {
                                    Text(
                                        "${lang.englishName} · ${lang.code.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (selected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontPreviewSheet(
    font: FontChoice,
    isSelected: Boolean,
    language: AppLanguage,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val family = font.toComposeFontFamily()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        font.displayName,
                        fontFamily = family,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        if (isSelected) tr(language, "Currently active", "Attualmente attivo")
                        else "${font.category(language)} · ${tr(language, "Offline", "Locale")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_font_preview")) {
                    Icon(Icons.Default.Close, contentDescription = UiStrings.close(language))
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(language, "Linear Algebra & Neural Networks", "Algebra Lineare & Reti Neurali"),
                        fontFamily = family,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = tr(
                            language,
                            "Gradient descent follows the steepest downhill slope toward the minimum of the loss.",
                            "La discesa del gradiente segue la pendenza più ripida verso il minimo della perdita."
                        ),
                        fontFamily = family,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "0123456789  ·  à é ñ ü ж 中 あ  ·  Σ λ θ ∇",
                        fontFamily = family,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "y_hat = np.dot(w, x) + b",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.bodySmall,
                        color = ClassColorA
                    )
                    LatexFormulaBox(
                        latex = "\\theta_{t+1} = \\theta_t - \\eta \\nabla L(\\theta_t)",
                        accentBorder = false,
                        fontSize = TextUnit(14f, TextUnitType.Sp)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedForgeButton(
                    label = UiStrings.close(language),
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.9f)
                )
                PrimaryForgeButton(
                    label = if (isSelected) tr(language, "Applied", "Attivo") else (UiStrings.apply(language) + " " + font.displayName),
                    onClick = {
                        if (!isSelected) onApply()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1.3f),
                    testTag = "apply_font_button"
                )
            }
        }
    }
}

@Composable
fun ColorWheelDialog(
    initialHex: String,
    language: AppLanguage,
    onSelectHex: (String) -> Unit,
    onRestoreDefault: () -> Unit,
    onDismiss: () -> Unit
) {
    val startHsv = remember(initialHex) { rgbToHsv(parseHexColor(initialHex)) }
    var hue by remember { mutableFloatStateOf(startHsv[0]) }
    var sat by remember { mutableFloatStateOf(startHsv[1].coerceAtLeast(0.45f)) }
    var value by remember { mutableFloatStateOf(startHsv[2].coerceAtLeast(0.6f)) }
    val wheelColor = remember(hue, sat, value) {
        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))
    }
    var hexInput by remember(initialHex) {
        mutableStateOf(normalizeHexColor(initialHex) ?: wheelColor.toHexString())
    }
    val parsedManualHex = normalizeHexColor(hexInput)
    val selectedColor = parsedManualHex?.let { parseHexColor(it) } ?: wheelColor
    val resolvedHex = parsedManualHex ?: wheelColor.toHexString()
    val hasHexError = hexInput.isNotBlank() && parsedManualHex == null

    fun syncFromWheel() {
        val next = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))).toHexString()
        hexInput = next
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(UiStrings.accentColor(language), style = MaterialTheme.typography.titleLarge)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = selectedColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Spacer(Modifier.size(width = 48.dp, height = 28.dp))
                    }
                }

                val hueColors = remember {
                    List(13) { i -> Color(android.graphics.Color.HSVToColor(floatArrayOf(i * 30f, 1f, 1f))) }
                }
                Box(
                    modifier = Modifier
                        .size(172.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                val cx = size.width / 2f; val cy = size.height / 2f
                                val maxR = minOf(cx, cy)
                                val dx = pos.x - cx; val dy = pos.y - cy
                                val dist = hypot(dx, dy)
                                val angle = ((atan2(dy, dx) * 180.0 / PI) + 360.0) % 360.0
                                hue = angle.toFloat()
                                sat = (dist / maxR).coerceIn(0f, 1f)
                                syncFromWheel()
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                val pos = change.position
                                val cx = size.width / 2f; val cy = size.height / 2f
                                val maxR = minOf(cx, cy)
                                val dx = pos.x - cx; val dy = pos.y - cy
                                val dist = hypot(dx, dy)
                                val angle = ((atan2(dy, dx) * 180.0 / PI) + 360.0) % 360.0
                                hue = angle.toFloat()
                                sat = (dist / maxR).coerceIn(0f, 1f)
                                syncFromWheel()
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.sweepGradient(hueColors, center),
                            radius = radius,
                            center = center
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color.White, Color.Transparent),
                                center = center,
                                radius = radius
                            ),
                            radius = radius,
                            center = center
                        )
                        val dimAlpha = (1f - value).coerceIn(0f, 0.85f)
                        if (dimAlpha > 0.01f) {
                            drawCircle(Color.Black.copy(alpha = dimAlpha), radius = radius, center = center)
                        }
                        val rad = Math.toRadians(hue.toDouble())
                        val thumb = Offset(
                            center.x + (cos(rad) * sat * radius).toFloat(),
                            center.y + (sin(rad) * sat * radius).toFloat()
                        )
                        drawCircle(Color.White, radius = 12.dp.toPx(), center = thumb, style = Stroke(width = 3.dp.toPx()))
                        drawCircle(selectedColor, radius = 9.dp.toPx(), center = thumb)
                    }
                }

                LabeledSlider(
                    label = tr(language, "Brightness", "Luminosità"),
                    valueText = "${(value * 100).toInt()}%",
                    value = value,
                    range = 0.25f..1.0f,
                    onValueChange = {
                        value = it
                        syncFromWheel()
                    }
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val filtered = raw.filter { it == '#' || it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                            .take(7)
                            .uppercase()
                        hexInput = filtered
                        normalizeHexColor(filtered)?.let { validHex ->
                            val hsv = rgbToHsv(parseHexColor(validHex))
                            hue = hsv[0]
                            sat = hsv[1]
                            value = hsv[2].coerceAtLeast(0.25f)
                        }
                    },
                    label = { Text(tr(language, "Custom Hex Color", "Colore Hex Personalizzato")) },
                    placeholder = { Text("#10B981", fontFamily = JetBrainsMonoFontFamily) },
                    isError = hasHexError,
                    supportingText = if (hasHexError) {
                        { Text(tr(language, "Enter 3 or 6 hex digits (e.g. #10B981)", "Inserisci 3 o 6 cifre esadecimali (es. #10B981)")) }
                    } else null,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(selectedColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (parsedManualHex != null) {
                                onSelectHex(parsedManualHex)
                                onDismiss()
                            }
                        }
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("color_wheel_hex_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedForgeButton(
                        label = UiStrings.restoreDefault(language),
                        onClick = {
                            onRestoreDefault()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryForgeButton(
                        label = UiStrings.apply(language),
                        onClick = {
                            onSelectHex(resolvedHex)
                            onDismiss()
                        },
                        enabled = !hasHexError,
                        modifier = Modifier.weight(1f),
                        testTag = "apply_custom_color"
                    )
                }
            }
        }
    }
}
