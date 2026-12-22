package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.persistence.ThemeMode
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Lightweight tab descriptor used by [LiquidGlassFloatingNavBar].
 */
@Immutable
data class GlassNavItem(
    val id: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Theme-calibrated optical parameters for Light, Dark, and AMOLED glass.
 */
@Immutable
private data class LiquidGlassPalette(
    val glassBase: Color,
    val rimTop: Color,
    val rimBottom: Color,
    val rimWidthDp: Float,
    val lensFillTop: Color,
    val lensFillBottom: Color,
    val lensRim: Color,
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val activeContent: Color,
    val inactiveContent: Color,
    val shimmerColor: Color
)

@Composable
private fun rememberLiquidGlassPalette(
    themeMode: ThemeMode,
    transparency: Float
): LiquidGlassPalette {
    val cs = MaterialTheme.colorScheme
    val t = transparency.coerceIn(0.15f, 0.90f)
    // Lower transparency => frostier (higher alpha). Higher transparency => clearer glass.
    return remember(themeMode, t, cs.primary, cs.surface, cs.onSurface, cs.onSurfaceVariant) {
        when (themeMode) {
            ThemeMode.LIGHT -> {
                val baseAlpha = (0.90f - t * 0.62f).coerceIn(0.24f, 0.88f)
                val lensAlpha = (0.72f - t * 0.34f).coerceIn(0.28f, 0.68f)
                LiquidGlassPalette(
                    glassBase = Color.White.copy(alpha = baseAlpha),
                    rimTop = Color.White.copy(alpha = 0.88f),
                    rimBottom = Color.Black.copy(alpha = 0.14f),
                    rimWidthDp = 1.0f,
                    lensFillTop = Color.White.copy(alpha = lensAlpha),
                    lensFillBottom = cs.primary.copy(alpha = 0.10f),
                    lensRim = Color.White.copy(alpha = 0.92f),
                    shadowAmbient = Color.Black.copy(alpha = 0.12f),
                    shadowSpot = Color.Black.copy(alpha = 0.18f),
                    activeContent = cs.primary,
                    inactiveContent = cs.onSurface.copy(alpha = 0.68f),
                    shimmerColor = Color.White.copy(alpha = 0.72f)
                )
            }
            ThemeMode.DARK -> {
                val baseAlpha = (0.86f - t * 0.58f).coerceIn(0.22f, 0.84f)
                val lensAlpha = (0.34f - t * 0.14f).coerceIn(0.16f, 0.36f)
                LiquidGlassPalette(
                    glassBase = Color(0xFF1A2029).copy(alpha = baseAlpha),
                    rimTop = Color.White.copy(alpha = 0.32f),
                    rimBottom = Color.White.copy(alpha = 0.08f),
                    rimWidthDp = 1.0f,
                    lensFillTop = Color.White.copy(alpha = lensAlpha),
                    lensFillBottom = cs.primary.copy(alpha = 0.16f),
                    lensRim = Color.White.copy(alpha = 0.44f),
                    shadowAmbient = Color.Black.copy(alpha = 0.42f),
                    shadowSpot = Color.Black.copy(alpha = 0.55f),
                    activeContent = cs.primary,
                    inactiveContent = Color.White.copy(alpha = 0.68f),
                    shimmerColor = Color.White.copy(alpha = 0.36f)
                )
            }
            ThemeMode.AMOLED -> {
                // Slightly stronger crisp hairline rim so floating pill separates cleanly over #000000
                val baseAlpha = (0.82f - t * 0.56f).coerceIn(0.20f, 0.80f)
                val lensAlpha = (0.30f - t * 0.12f).coerceIn(0.15f, 0.32f)
                LiquidGlassPalette(
                    glassBase = Color(0xFF12161C).copy(alpha = baseAlpha),
                    rimTop = Color.White.copy(alpha = 0.38f),
                    rimBottom = Color.White.copy(alpha = 0.12f),
                    rimWidthDp = 1.1f,
                    lensFillTop = Color.White.copy(alpha = lensAlpha),
                    lensFillBottom = cs.primary.copy(alpha = 0.18f),
                    lensRim = Color.White.copy(alpha = 0.50f),
                    shadowAmbient = cs.primary.copy(alpha = 0.10f),
                    shadowSpot = Color.Black.copy(alpha = 0.72f),
                    activeContent = cs.primary,
                    inactiveContent = Color.White.copy(alpha = 0.66f),
                    shimmerColor = Color.White.copy(alpha = 0.42f)
                )
            }
        }
    }
}

// AGSL optical refraction shader for the glass backdrop (API 33+).
// Kept branch-light and strictly scoped to the tiny pill-sized region for fast GPU execution.
private const val BACKDROP_REFRACTION_AGSL = """
    uniform shader content;
    uniform float2 size;
    uniform float2 lensCenter;
    uniform float2 lensHalfSize;
    uniform float refraction;
    uniform float dragLift;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 barHalf = size * 0.5;
        float2 bp = fragCoord - barHalf;
        float barR = barHalf.y;
        float barDist = sdRoundedBox(bp, barHalf, barR);
        float barEdge = smoothstep(-barR * 0.58, 0.0, barDist);
        float2 barDir = length(bp) > 0.001 ? normalize(bp) : float2(0.0);
        float2 barOffset = -barDir * (barEdge * barEdge) * (9.0 * refraction);

        float2 lp = fragCoord - lensCenter;
        float lR = lensHalfSize.y;
        float lDist = sdRoundedBox(lp, lensHalfSize, lR);
        float inLens = 1.0 - smoothstep(-1.5, 2.0, lDist);
        float lensEdge = smoothstep(-lR * 0.72, 0.0, lDist) * inLens;
        float2 lDir = length(lp) > 0.001 ? normalize(lp) : float2(0.0);

        float strength = (14.0 + 10.0 * dragLift) * refraction;
        float2 lensOffset = -lDir * (lensEdge * lensEdge) * strength;
        float2 magnify = -lp * (0.04 + 0.03 * dragLift) * inLens * refraction;

        float2 uv = clamp(fragCoord + barOffset + lensOffset + magnify, float2(0.0), size - float2(1.0));
        float ca = (barEdge * 0.4 + lensEdge * 1.1) * (0.7 + 0.6 * dragLift) * refraction;
        float2 caDir = inLens > 0.05 ? lDir : barDir;

        half4 base = content.eval(uv);
        half r = content.eval(clamp(uv + caDir * ca, float2(0.0), size - float2(1.0))).r;
        half b = content.eval(clamp(uv - caDir * ca, float2(0.0), size - float2(1.0))).b;
        return half4(r, base.g, b, base.a);
    }
"""

// AGSL subtle edge-icon lens distortion shader (API 33+).
// Keeps center of the active capsule crisp while gently warping edge icons passing under the rim.
private const val ICON_LENS_AGSL = """
    uniform shader content;
    uniform float2 size;
    uniform float2 lensCenter;
    uniform float2 lensHalfSize;
    uniform float dragLift;

    float sdRoundedBox(float2 p, float2 b, float r) {
        float2 q = abs(p) - b + float2(r);
        return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
    }

    half4 main(float2 fragCoord) {
        float2 lp = fragCoord - lensCenter;
        float r = lensHalfSize.y;
        float d = sdRoundedBox(lp, lensHalfSize, r);
        // Active only near the curved edge band of the capsule when lifted/dragging
        float rimBand = smoothstep(-r * 0.55, 0.0, d) * (1.0 - smoothstep(0.0, r * 0.48, d));
        float2 dir = length(lp) > 0.001 ? normalize(lp) : float2(0.0);
        float warp = rimBand * (5.5 * dragLift);
        float2 uv = clamp(fragCoord - dir * warp, float2(0.0), size - float2(1.0));
        // Tiny prismatic kiss along the icon edge during scrub
        float ca = rimBand * (0.9 * dragLift);
        half4 c = content.eval(uv);
        half cr = content.eval(clamp(uv + dir * ca, float2(0.0), size - float2(1.0))).r;
        half cb = content.eval(clamp(uv - dir * ca, float2(0.0), size - float2(1.0))).b;
        return half4(mix(c.r, cr, dragLift), c.g, mix(c.b, cb, dragLift), c.a);
    }
"""

/**
 * Floating Apple-Music-inspired Liquid Glass bottom navigation bar with:
 * - Scoped live backdrop blur (API 31+) & AGSL optical refraction (API 33+)
 * - Draggable glass lens pill with velocity squash/stretch & edge-icon distortion
 * - Haptic tab-boundary ticks & release-to-navigate
 * - Calibrated Light, Dark, and AMOLED optical themes
 * - Full Reduced Motion fallback & 48.dp+ touch/accessibility targets
 */
@Composable
fun LiquidGlassFloatingNavBar(
    items: List<GlassNavItem>,
    selectedIndex: Int,
    themeMode: ThemeMode,
    transparency: Float,
    backdropLayer: GraphicsLayer?,
    backdropOriginInRoot: Offset,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val reducedMotion = LocalReducedMotion.current
    val expressiveMotion = LocalExpressiveMotion.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val palette = rememberLiquidGlassPalette(themeMode, transparency)

    val safeSelected = selectedIndex.coerceIn(0, items.lastIndex)
    val barHeight = 60.dp
    val pillInset = 4.dp
    val barShape = RoundedCornerShape(999.dp)

    // Pre-allocated shaders for API 33+ (reused across frames, zero GC churn)
    val backdropShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(BACKDROP_REFRACTION_AGSL) }.getOrNull()
        } else null
    }
    val iconLensShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(ICON_LENS_AGSL) }.getOrNull()
        } else null
    }

    var pillOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var barSizePx by remember { mutableStateOf(IntSize.Zero) }

    // Continuous lens position in fractional tab units (0 .. lastIndex)
    val lensPos = remember { Animatable(safeSelected.toFloat()) }
    val stretchFactor = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var lastHoveredIdx by remember { mutableIntStateOf(safeSelected) }
    var tapPulse by remember { mutableIntStateOf(0) }
    var lastDragX by remember { mutableFloatStateOf(0f) }

    val dragLift by animateFloatAsState(
        targetValue = if (isDragging && !reducedMotion) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_drag_lift"
    )

    val barScale by animateFloatAsState(
        targetValue = if (isDragging && !reducedMotion) 1.022f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = 0.6f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glass_bar_scale"
    )

    // Sync lens cleanly when selectedIndex changes externally (e.g. from code or back stack)
    LaunchedEffect(safeSelected, isDragging, reducedMotion, expressiveMotion) {
        if (isDragging) return@LaunchedEffect
        lastHoveredIdx = safeSelected
        if (reducedMotion) {
            lensPos.snapTo(safeSelected.toFloat())
            stretchFactor.snapTo(0f)
        } else {
            launch {
                lensPos.animateTo(
                    targetValue = safeSelected.toFloat(),
                    animationSpec = if (expressiveMotion) {
                        spring(dampingRatio = 0.68f, stiffness = 380f)
                    } else {
                        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f)
                    }
                )
            }
            launch {
                stretchFactor.animateTo(0f, spring(dampingRatio = 0.58f, stiffness = 360f))
            }
        }
    }

    // Calibrated blur radius: clearer at high transparency, silkier frosted at lower transparency
    val blurRadiusPx = remember(transparency, density) {
        val dp = 7f + (1f - transparency.coerceIn(0.15f, 0.90f)) * 13f
        with(density) { dp.dp.toPx() }
    }
    val refractionStrength = remember(transparency, expressiveMotion) {
        val base = 0.55f + transparency.coerceIn(0.15f, 0.90f) * 0.45f
        if (expressiveMotion) base else base * 0.45f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .height(barHeight)
                .graphicsLayer {
                    scaleX = barScale
                    scaleY = barScale
                }
                .shadow(
                    elevation = if (themeMode == ThemeMode.LIGHT) 18.dp else 22.dp,
                    shape = barShape,
                    ambientColor = palette.shadowAmbient,
                    spotColor = palette.shadowSpot
                )
                .clip(barShape)
                .onGloballyPositioned { coords ->
                    pillOriginInRoot = coords.positionInRoot()
                    barSizePx = coords.size
                }
                .pointerInput(items.size, reducedMotion) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val widthPx = size.width.toFloat().coerceAtLeast(1f)
                        val insetPx = with(density) { pillInset.toPx() }
                        val usableWidth = (widthPx - insetPx * 2f).coerceAtLeast(1f)
                        val slotWidth = usableWidth / items.size

                        fun xToFloatIndex(x: Float): Float =
                            ((x - insetPx) / slotWidth - 0.5f).coerceIn(0f, (items.size - 1).toFloat())

                        val startX = down.position.x
                        lastDragX = startX
                        var totalMoved = 0f
                        var dragged = false
                        var hovered = xToFloatIndex(startX).roundToInt().coerceIn(0, items.lastIndex)

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                // Released!
                                if (dragged) {
                                    isDragging = false
                                    val target = hovered.coerceIn(0, items.lastIndex)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    tapPulse++
                                    onSelectIndex(target)
                                    scope.launch {
                                        if (reducedMotion) {
                                            lensPos.snapTo(target.toFloat())
                                            stretchFactor.snapTo(0f)
                                        } else {
                                            launch {
                                                lensPos.animateTo(
                                                    target.toFloat(),
                                                    spring(dampingRatio = 0.60f, stiffness = 400f)
                                                )
                                            }
                                            launch {
                                                stretchFactor.animateTo(
                                                    0f,
                                                    spring(dampingRatio = 0.52f, stiffness = 340f)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // Crisp tap
                                    val target = xToFloatIndex(down.position.x).roundToInt().coerceIn(0, items.lastIndex)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    tapPulse++
                                    onSelectIndex(target)
                                }
                                change.consume()
                                break
                            }

                            val delta = change.positionChange()
                            totalMoved += abs(delta.x)
                            if (!dragged && totalMoved > touchSlop) {
                                dragged = true
                                isDragging = true
                                lastHoveredIdx = hovered
                            }
                            if (dragged) {
                                change.consume()
                                val curX = change.position.x
                                val velPx = curX - lastDragX
                                lastDragX = curX
                                val floatIdx = xToFloatIndex(curX)
                                val newHover = floatIdx.roundToInt().coerceIn(0, items.lastIndex)
                                if (newHover != hovered) {
                                    hovered = newHover
                                    lastHoveredIdx = newHover
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                scope.launch {
                                    lensPos.snapTo(floatIdx)
                                    if (!reducedMotion) {
                                        val desiredStretch = (abs(velPx) / 28f).coerceIn(0f, 0.24f)
                                        stretchFactor.snapTo(
                                            stretchFactor.value * 0.55f + desiredStretch * 0.45f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                .testTag("liquid_glass_nav_bar")
        ) {
            val wPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val hPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val insetPx = with(density) { pillInset.toPx() }
            val usableW = (wPx - insetPx * 2f).coerceAtLeast(1f)
            val slotW = usableW / items.size
            val lensHeightPx = (hPx - insetPx * 2f).coerceAtLeast(1f)
            val lensCenterXPx = insetPx + (lensPos.value + 0.5f) * slotW
            val lensCenterYPx = hPx * 0.5f
            val baseLensHalfW = slotW * 0.5f
            val extraStretchW = baseLensHalfW * (stretchFactor.value + dragLift * 0.08f)
            val lensHalfW = (baseLensHalfW + extraStretchW).coerceAtMost(wPx * 0.5f - insetPx * 0.5f)
            val lensHalfH = (lensHeightPx * 0.5f) * (1f + dragLift * 0.045f)

            // 1) Scoped backdrop blur + optical refraction (only processes the tiny pill area!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        clip = true
                        shape = barShape
                        renderEffect = buildBackdropRenderEffect(
                            widthPx = wPx,
                            heightPx = hPx,
                            lensCenterX = lensCenterXPx,
                            lensCenterY = lensCenterYPx,
                            lensHalfW = lensHalfW,
                            lensHalfH = lensHalfH,
                            blurRadiusPx = blurRadiusPx,
                            refraction = if (reducedMotion) 0f else refractionStrength,
                            dragLift = dragLift,
                            shader = backdropShader
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (backdropLayer != null && backdropLayer.size.width > 0 && backdropLayer.size.height > 0) {
                        val dx = backdropOriginInRoot.x - pillOriginInRoot.x
                        val dy = backdropOriginInRoot.y - pillOriginInRoot.y
                        drawContext.canvas.save()
                        drawContext.canvas.translate(dx, dy)
                        drawLayer(backdropLayer)
                        drawContext.canvas.restore()
                    }
                }
            }

            // 2) Theme-aware frosted tint + directional glass specular rim + floating lens capsule
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cw = size.width
                val ch = size.height
                val barRadius = ch * 0.5f

                // Frosted base wash
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.glassBase,
                            palette.glassBase.copy(alpha = (palette.glassBase.alpha * 0.92f).coerceIn(0.10f, 0.95f))
                        )
                    ),
                    cornerRadius = CornerRadius(barRadius, barRadius)
                )

                // Soft moving inner lens caustic glow behind the active capsule
                val glowRadius = (lensHalfW * 1.65f).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.shimmerColor.copy(alpha = 0.22f + dragLift * 0.22f),
                            Color.Transparent
                        ),
                        center = Offset(lensCenterXPx, lensCenterYPx - lensHalfH * 0.15f),
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = Offset(lensCenterXPx, lensCenterYPx)
                )

                // Draggable glass lens capsule
                val capLeft = (lensCenterXPx - lensHalfW).coerceAtLeast(insetPx * 0.6f)
                val capRight = (lensCenterXPx + lensHalfW).coerceAtMost(cw - insetPx * 0.6f)
                val capTop = (lensCenterYPx - lensHalfH).coerceAtLeast(insetPx * 0.4f)
                val capBottom = (lensCenterYPx + lensHalfH).coerceAtMost(ch - insetPx * 0.4f)
                val capW = (capRight - capLeft).coerceAtLeast(1f)
                val capH = (capBottom - capTop).coerceAtLeast(1f)
                val capRadius = capH * 0.5f

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.lensFillTop,
                            palette.lensFillBottom
                        ),
                        startY = capTop,
                        endY = capBottom
                    ),
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capRadius, capRadius)
                )

                // Top specular glass crescent inside the lens capsule
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.lensRim.copy(alpha = 0.72f + dragLift * 0.24f),
                            palette.lensRim.copy(alpha = 0.10f),
                            palette.lensRim.copy(alpha = 0.28f)
                        ),
                        startY = capTop,
                        endY = capBottom
                    ),
                    topLeft = Offset(capLeft, capTop),
                    size = Size(capW, capH),
                    cornerRadius = CornerRadius(capRadius, capRadius),
                    style = Stroke(width = (1.1f + dragLift * 0.4f).dp.toPx())
                )

                // Outer bar directional glass rim highlight
                val strokePx = palette.rimWidthDp.dp.toPx()
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.rimTop,
                            palette.rimTop.copy(alpha = palette.rimTop.alpha * 0.25f),
                            palette.rimBottom
                        )
                    ),
                    topLeft = Offset(strokePx * 0.5f, strokePx * 0.5f),
                    size = Size((cw - strokePx).coerceAtLeast(1f), (ch - strokePx).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(barRadius, barRadius),
                    style = Stroke(width = strokePx)
                )
            }

            // 3) Interactive tab icons & labels with real-time lens magnification + rim warp
            val highlightedIdx = if (isDragging) lastHoveredIdx else safeSelected
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = pillInset)
                    .graphicsLayer {
                        if (!reducedMotion && dragLift > 0.01f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && iconLensShader != null) {
                            renderEffect = buildIconLensRenderEffect(
                                widthPx = wPx - insetPx * 2f,
                                heightPx = hPx,
                                lensCenterX = (lensCenterXPx - insetPx).coerceIn(0f, usableW),
                                lensCenterY = lensCenterYPx,
                                lensHalfW = lensHalfW,
                                lensHalfH = lensHalfH,
                                dragLift = dragLift,
                                shader = iconLensShader
                            )
                        } else {
                            renderEffect = null
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == safeSelected
                    val isHovered = idx == highlightedIdx
                    val dist = abs(idx.toFloat() - lensPos.value)
                    // Smooth bell curve magnification right inside the capsule
                    val underLens = exp(-(dist * dist) * 3.4f)
                    // Optical edge distortion peaks around the curved rim of the lens (dist ≈ 0.55)
                    val rimDist = dist - 0.58f
                    val rimFactor = exp(-(rimDist * rimDist) * 14f) * dragLift
                    val pushDir = if (idx < lensPos.value) -1f else if (idx > lensPos.value) 1f else 0f

                    val iconScale = if (reducedMotion) {
                        1f
                    } else {
                        1f + underLens * (0.09f + dragLift * 0.14f) - rimFactor * 0.05f
                    }
                    val distortTilt = if (reducedMotion) 0f else pushDir * rimFactor * 8.5f
                    val distortShiftX = if (reducedMotion) 0f else pushDir * rimFactor * with(density) { 4.dp.toPx() }
                    val distortLiftY = if (reducedMotion) 0f else -underLens * dragLift * with(density) { 2.dp.toPx() }
                    val stretchX = if (reducedMotion) 1f else 1f + rimFactor * 0.08f
                    val compressY = if (reducedMotion) 1f else 1f - rimFactor * 0.05f

                    val tintColor by animateColorAsState(
                        targetValue = if (isHovered) palette.activeContent else palette.inactiveContent,
                        animationSpec = if (reducedMotion) tween(0) else tween(140),
                        label = "glass_tab_tint_${item.id}"
                    )

                    val tapPopScale = remember { Animatable(1f) }
                    LaunchedEffect(tapPulse, isSelected, reducedMotion) {
                        if (!reducedMotion && isSelected && tapPulse > 0) {
                            tapPopScale.snapTo(0.88f)
                            tapPopScale.animateTo(
                                1f,
                                spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics {
                                selected = isSelected
                                role = Role.Tab
                                contentDescription = item.label
                                onClick {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    tapPulse++
                                    onSelectIndex(idx)
                                    true
                                }
                            }
                            .testTag(item.testTag)
                            .graphicsLayer {
                                translationX = distortShiftX
                                translationY = distortLiftY
                                scaleX = iconScale * stretchX * tapPopScale.value
                                scaleY = iconScale * compressY * tapPopScale.value
                                rotationZ = distortTilt
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isHovered) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = tintColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = if (isHovered) FontWeight.SemiBold else FontWeight.Medium,
                            color = tintColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun buildBackdropRenderEffect(
    widthPx: Float,
    heightPx: Float,
    lensCenterX: Float,
    lensCenterY: Float,
    lensHalfW: Float,
    lensHalfH: Float,
    blurRadiusPx: Float,
    refraction: Float,
    dragLift: Float,
    shader: RuntimeShader?
): androidx.compose.ui.graphics.RenderEffect? {
    if (widthPx < 4f || heightPx < 4f) return null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    return runCatching {
        val blur = AndroidRenderEffect.createBlurEffect(
            blurRadiusPx.coerceAtLeast(1f),
            blurRadiusPx.coerceAtLeast(1f),
            Shader.TileMode.CLAMP
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null && refraction > 0.01f) {
            shader.setFloatUniform("size", widthPx, heightPx)
            shader.setFloatUniform("lensCenter", lensCenterX, lensCenterY)
            shader.setFloatUniform("lensHalfSize", lensHalfW.coerceAtLeast(8f), lensHalfH.coerceAtLeast(8f))
            shader.setFloatUniform("refraction", refraction)
            shader.setFloatUniform("dragLift", dragLift)
            val refract = AndroidRenderEffect.createRuntimeShaderEffect(shader, "content")
            AndroidRenderEffect.createChainEffect(refract, blur).asComposeRenderEffect()
        } else {
            blur.asComposeRenderEffect()
        }
    }.getOrNull()
}

private fun buildIconLensRenderEffect(
    widthPx: Float,
    heightPx: Float,
    lensCenterX: Float,
    lensCenterY: Float,
    lensHalfW: Float,
    lensHalfH: Float,
    dragLift: Float,
    shader: RuntimeShader
): androidx.compose.ui.graphics.RenderEffect? {
    if (widthPx < 4f || heightPx < 4f || dragLift <= 0.01f) return null
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    return runCatching {
        shader.setFloatUniform("size", widthPx, heightPx)
        shader.setFloatUniform("lensCenter", lensCenterX, lensCenterY)
        shader.setFloatUniform("lensHalfSize", lensHalfW.coerceAtLeast(8f), lensHalfH.coerceAtLeast(8f))
        shader.setFloatUniform("dragLift", dragLift)
        AndroidRenderEffect.createRuntimeShaderEffect(shader, "content").asComposeRenderEffect()
    }.getOrNull()
}

/**
 * Compact live preview strip used in Appearance settings when tuning Liquid Glass transparency.
 */
@Composable
fun LiquidGlassPreviewStrip(
    themeMode: ThemeMode,
    transparency: Float,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val palette = rememberLiquidGlassPalette(themeMode, transparency)
    val density = LocalDensity.current
    val blurPx = remember(transparency, density) {
        with(density) { (4f + (1f - transparency.coerceIn(0.15f, 0.90f)) * 12f).dp.toPx() }
    }
    val shape = RoundedCornerShape(18.dp)
    val orbLayer = rememberGraphicsLayer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(shape)
            .background(cs.background),
        contentAlignment = Alignment.Center
    ) {
        // Record colorful background orbs so the miniature pill blurs them live
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    orbLayer.record { this@drawWithContent.drawContent() }
                    drawLayer(orbLayer)
                }
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                color = cs.primary.copy(alpha = 0.78f),
                radius = h * 0.56f,
                center = Offset(w * 0.22f, h * 0.52f)
            )
            drawCircle(
                color = cs.tertiary.copy(alpha = 0.72f),
                radius = h * 0.48f,
                center = Offset(w * 0.52f, h * 0.34f)
            )
            drawCircle(
                color = cs.secondary.copy(alpha = 0.74f),
                radius = h * 0.52f,
                center = Offset(w * 0.80f, h * 0.62f)
            )
        }

        // Miniature floating glass bar with genuine blurred backdrop slice
        val pillOffsetX = 24.dp
        val pillOffsetXPx = with(density) { pillOffsetX.toPx() }
        val pillHeight = 44.dp
        val pillOffsetYPx = with(density) { ((76.dp - pillHeight) * 0.5f).toPx() }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = pillOffsetX)
                .height(pillHeight)
                .clip(CircleShape)
                .graphicsLayer {
                    clip = true
                    this.shape = CircleShape
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        renderEffect = runCatching {
                            AndroidRenderEffect.createBlurEffect(
                                blurPx.coerceAtLeast(1f),
                                blurPx.coerceAtLeast(1f),
                                Shader.TileMode.CLAMP
                            ).asComposeRenderEffect()
                        }.getOrNull()
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (orbLayer.size.width > 0 && orbLayer.size.height > 0) {
                    drawContext.canvas.save()
                    drawContext.canvas.translate(-pillOffsetXPx, -pillOffsetYPx)
                    drawLayer(orbLayer)
                    drawContext.canvas.restore()
                }
            }
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = pillOffsetX)
                .height(pillHeight)
        ) {
            val r = size.height * 0.5f
            drawRoundRect(
                color = palette.glassBase,
                cornerRadius = CornerRadius(r, r)
            )
            val capW = size.width * 0.28f
            val capX = size.width * 0.14f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(palette.lensFillTop, palette.lensFillBottom)),
                topLeft = Offset(capX, 4.dp.toPx()),
                size = Size(capW, size.height - 8.dp.toPx()),
                cornerRadius = CornerRadius(r, r)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(palette.rimTop, palette.rimBottom)),
                topLeft = Offset(0.6.dp.toPx(), 0.6.dp.toPx()),
                size = Size(size.width - 1.2.dp.toPx(), size.height - 1.2.dp.toPx()),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .size(if (i == 1) 12.dp else 9.dp)
                        .clip(CircleShape)
                        .background(if (i == 1) palette.activeContent else palette.inactiveContent)
                )
            }
        }
    }
}
