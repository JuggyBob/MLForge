package com.example.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.ui.components.LocalReducedMotion
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.delay

private enum class PromptAccent { PRIMARY, SECONDARY, TERTIARY, SUCCESS }

private data class StarterPromptCardData(
    val prompt: String,
    val category: String,
    val icon: ImageVector,
    val accent: PromptAccent
)

@Composable
private fun accentColor(accent: PromptAccent): Color {
    val cs = MaterialTheme.colorScheme
    return when (accent) {
        PromptAccent.PRIMARY -> cs.primary
        PromptAccent.SECONDARY -> cs.secondary
        PromptAccent.TERTIARY -> cs.tertiary
        PromptAccent.SUCCESS -> SemanticSuccess
    }
}

private fun buildPromptPool(
    contextPrompts: List<String>,
    activeContext: ActiveScreenContext,
    lang: AppLanguage
): List<StarterPromptCardData> {
    val contextIcon = when (activeContext) {
        is ActiveScreenContext.LessonContext -> Icons.Rounded.Functions
        is ActiveScreenContext.LabContext -> Icons.Rounded.Science
        is ActiveScreenContext.ExerciseContext -> Icons.Rounded.Lightbulb
        is ActiveScreenContext.GlossaryContext -> Icons.Rounded.Psychology
        is ActiveScreenContext.MasteryContext -> Icons.Rounded.AutoAwesome
        ActiveScreenContext.General -> Icons.Rounded.Calculate
    }
    val contextCategory = when (activeContext) {
        is ActiveScreenContext.LessonContext -> tr(lang, "Lesson", "Lezione")
        is ActiveScreenContext.LabContext -> tr(lang, "Lab", "Lab")
        is ActiveScreenContext.ExerciseContext -> tr(lang, "Practice", "Pratica")
        is ActiveScreenContext.GlossaryContext -> tr(lang, "Term", "Termine")
        is ActiveScreenContext.MasteryContext -> tr(lang, "Mastery", "Padronanza")
        ActiveScreenContext.General -> tr(lang, "Core idea", "Idea chiave")
    }
    val primaryItems = contextPrompts.mapIndexed { idx, text ->
        val accent = PromptAccent.entries[idx % PromptAccent.entries.size]
        val icon = when (idx % 4) {
            0 -> contextIcon
            1 -> Icons.Rounded.TrendingDown
            2 -> Icons.Rounded.Hub
            else -> Icons.Rounded.Route
        }
        StarterPromptCardData(
            prompt = text,
            category = contextCategory,
            icon = icon,
            accent = accent
        )
    }

    val curatedExtras = listOf(
        StarterPromptCardData(
            prompt = tr(lang, "Explain overfitting with a real example", "Spiega l'overfitting con un esempio reale"),
            category = tr(lang, "Generalization", "Generalizzazione"),
            icon = Icons.Rounded.Timeline,
            accent = PromptAccent.TERTIARY
        ),
        StarterPromptCardData(
            prompt = tr(lang, "Intuition behind eigenvalues and eigenvectors", "Intuizione su autovalori e autovettori"),
            category = tr(lang, "Linear algebra", "Algebra lineare"),
            icon = Icons.Rounded.Hub,
            accent = PromptAccent.PRIMARY
        ),
        StarterPromptCardData(
            prompt = tr(lang, "Why do we need activation functions like ReLU?", "Perché servono attivazioni come ReLU?"),
            category = tr(lang, "Neural nets", "Reti neurali"),
            icon = Icons.Rounded.Psychology,
            accent = PromptAccent.SUCCESS
        ),
        StarterPromptCardData(
            prompt = tr(lang, "Walk through Bayes' theorem with numbers", "Spiega il teorema di Bayes con numeri"),
            category = tr(lang, "Probability", "Probabilità"),
            icon = Icons.Rounded.Calculate,
            accent = PromptAccent.SECONDARY
        ),
        StarterPromptCardData(
            prompt = tr(lang, "How does backpropagation apply the chain rule?", "Come usa la regola della catena la backprop?"),
            category = tr(lang, "Calculus", "Analisi"),
            icon = Icons.Rounded.Functions,
            accent = PromptAccent.PRIMARY
        ),
        StarterPromptCardData(
            prompt = tr(lang, "Compare L1 vs L2 regularization intuitively", "Confronta regolarizzazione L1 e L2"),
            category = tr(lang, "Optimization", "Ottimizzazione"),
            icon = Icons.Rounded.TrendingDown,
            accent = PromptAccent.TERTIARY
        )
    )

    val seen = primaryItems.map { it.prompt.lowercase() }.toMutableSet()
    val merged = primaryItems.toMutableList()
    for (extra in curatedExtras) {
        if (merged.size >= 8) break
        if (seen.add(extra.prompt.lowercase())) merged.add(extra)
    }
    return merged
}

private val CarouselCardWidth = 236.dp
private val CarouselCardGap = 10.dp
private val SmoothPullEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun StarterPromptCarousel(
    contextPrompts: List<String>,
    activeContext: ActiveScreenContext,
    lang: AppLanguage,
    onSelectPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val pool = remember(contextPrompts, activeContext, lang) {
        buildPromptPool(contextPrompts, activeContext, lang)
    }
    if (pool.isEmpty()) return

    val rowOneItems = remember(pool) {
        pool.filterIndexed { i, _ -> i % 2 == 0 }.ifEmpty { pool }
    }
    val rowTwoItems = remember(pool) {
        pool.filterIndexed { i, _ -> i % 2 == 1 }.ifEmpty { pool }
    }

    var isPointerDown by remember { mutableStateOf(false) }
    var lastTouchAt by remember { mutableLongStateOf(0L) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val anyPressed = event.changes.any { it.pressed }
                        if (anyPressed) {
                            isPointerDown = true
                            lastTouchAt = System.currentTimeMillis()
                        } else if (isPointerDown) {
                            isPointerDown = false
                            lastTouchAt = System.currentTimeMillis()
                        }
                    }
                }
            }
            .testTag("ai_starter_carousel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SlidingPromptRow(
            items = rowOneItems,
            slideLeft = true,
            initialDelayMs = 1700L,
            intervalMs = 3100L,
            isUserTouching = isPointerDown,
            lastTouchAt = lastTouchAt,
            reducedMotion = reducedMotion,
            rowTag = "ai_starter_row_1",
            onSelectPrompt = onSelectPrompt
        )
        SlidingPromptRow(
            items = rowTwoItems,
            slideLeft = false,
            initialDelayMs = 2900L,
            intervalMs = 3400L,
            isUserTouching = isPointerDown,
            lastTouchAt = lastTouchAt,
            reducedMotion = reducedMotion,
            rowTag = "ai_starter_row_2",
            onSelectPrompt = onSelectPrompt
        )
    }
}

@Composable
private fun SlidingPromptRow(
    items: List<StarterPromptCardData>,
    slideLeft: Boolean,
    initialDelayMs: Long,
    intervalMs: Long,
    isUserTouching: Boolean,
    lastTouchAt: Long,
    reducedMotion: Boolean,
    rowTag: String,
    onSelectPrompt: (String) -> Unit
) {
    val virtualCount = 10_000
    val startIndex = remember(items.size) {
        val mid = virtualCount / 2
        mid - (mid % items.size)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val density = LocalDensity.current
    val stepPx = remember(density) {
        with(density) { (CarouselCardWidth + CarouselCardGap).toPx() }
    }

    LaunchedEffect(reducedMotion, items.size, slideLeft) {
        if (reducedMotion || items.size <= 1) return@LaunchedEffect
        delay(initialDelayMs)
        while (true) {
            val idleMs = System.currentTimeMillis() - lastTouchAt
            if (!isUserTouching && !listState.isScrollInProgress && idleMs >= 3000L) {
                val delta = if (slideLeft) stepPx else -stepPx
                runCatching {
                    listState.animateScrollBy(
                        value = delta,
                        animationSpec = tween(durationMillis = 1150, easing = SmoothPullEasing)
                    )
                }
                delay(intervalMs)
            } else {
                delay(400L)
            }
        }
    }

    LazyRow(
        state = listState,
        horizontalArrangement = Arrangement.spacedBy(CarouselCardGap),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.12f to Color.Black,
                        0.88f to Color.Black,
                        1.0f to Color.Transparent
                    ),
                    blendMode = BlendMode.DstIn
                )
            }
            .testTag(rowTag)
    ) {
        items(count = virtualCount, key = { it }) { virtualIdx ->
            val item = items[virtualIdx % items.size]
            StarterPromptCard(
                item = item,
                reducedMotion = reducedMotion,
                onClick = { onSelectPrompt(item.prompt) }
            )
        }
    }
}

@Composable
private fun StarterPromptCard(
    item: StarterPromptCardData,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val tint = accentColor(item.accent)
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reducedMotion) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "starter_card_scale"
    )

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.8f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .width(CarouselCardWidth)
            .heightIn(min = 96.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            tint.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = item.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
