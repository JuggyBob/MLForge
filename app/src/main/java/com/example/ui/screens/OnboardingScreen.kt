package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.persistence.ThemeMode
import com.example.core.persistence.UserPreferences
import com.example.ui.components.ForgeCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MotionTokens
import com.example.ui.components.SelectablePill
import com.example.ui.theme.AccentPresets
import com.example.ui.theme.contrastingOnColor
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class OnboardingPageSpec(
    @param:DrawableRes val illustrationRes: Int,
    val badgeIcon: ImageVector,
    val badgeText: String,
    val title: String,
    val description: String,
    val highlights: List<String>
)

@Composable
fun OnboardingScreen(
    prefs: UserPreferences,
    onThemeMode: (ThemeMode) -> Unit,
    onAccentHex: (String) -> Unit,
    onLiquidGlassNavBar: (Boolean) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onFinish: () -> Unit
) {
    val lang = prefs.language
    val reducedMotion = LocalReducedMotion.current
    val expressiveMotion = LocalExpressiveMotion.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pageCount = 4
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })
    val isLastPage = pagerState.currentPage == pageCount - 1

    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            val target = (pagerState.currentPage - 1).coerceAtLeast(0)
            if (reducedMotion) pagerState.scrollToPage(target)
            else pagerState.animateScrollToPage(target)
        }
    }

    val pages = listOf(
        OnboardingPageSpec(
            illustrationRes = R.drawable.img_onboard_learn_1797961259481,
            badgeIcon = Icons.Default.MenuBook,
            badgeText = UiStrings.navLearn(lang),
            title = tr(lang, "Master ML from First Principles", "Padroneggia il ML dalle Basi"),
            description = tr(
                lang,
                "Explore 42+ structured lessons from linear algebra to transformers with step-by-step LaTeX formulas and 100% offline access.",
                "Esplora oltre 42 lezioni strutturate dall'algebra lineare ai transformer con formule LaTeX passo dopo passo e accesso 100% offline."
            ),
            highlights = listOf(
                tr(lang, "42+ Lessons", "42+ Lezioni"),
                tr(lang, "LaTeX Math", "Formule LaTeX"),
                UiStrings.offlineBadge(lang)
            )
        ),
        OnboardingPageSpec(
            illustrationRes = R.drawable.img_onboard_labs_1797961261312,
            badgeIcon = Icons.Default.Science,
            badgeText = UiStrings.navLabs(lang),
            title = tr(lang, "Experiment in 41 Live Labs", "Sperimenta in 41 Laboratori Live"),
            description = tr(
                lang,
                "Touch vector planes, tune gradient descent, step through autograd graphs, and watch attention heatmaps react in real time.",
                "Manipola piani vettoriali, regola la discesa del gradiente, esplora grafi autograd e osserva mappe di attenzione dal vivo."
            ),
            highlights = listOf(
                tr(lang, "41 Visual Labs", "41 Lab Visivi"),
                tr(lang, "Autograd Graph", "Grafo Autograd"),
                tr(lang, "Real-Time Physics", "Motore Real-Time")
            )
        ),
        OnboardingPageSpec(
            illustrationRes = R.drawable.img_onboard_practice_1797961258725,
            badgeIcon = Icons.Default.Code,
            badgeText = UiStrings.navPractice(lang),
            title = tr(lang, "Code, Practice & Ask Your Tutor", "Programma, Esercitati e Chiedi al Tutor"),
            description = tr(
                lang,
                "Train with adaptive drills, run exercises in the built-in NumPy lab, tackle Feynman checks, and learn faster with a context-aware AI tutor.",
                "Allenati con esercizi adattivi, programma nel lab NumPy integrato, affronta verifiche Feynman e chiedi aiuto al Tutor IA contestuale."
            ),
            highlights = listOf(
                tr(lang, "NumPy Coding Lab", "Lab NumPy"),
                tr(lang, "Mastery Drills", "Sfide Guidate"),
                tr(lang, "AI Study Tutor", "Tutor IA")
            )
        ),
        OnboardingPageSpec(
            illustrationRes = R.drawable.img_onboard_customize_1797961260253,
            badgeIcon = Icons.Default.Palette,
            badgeText = UiStrings.appearance(lang),
            title = tr(lang, "Make It Yours", "Personalizza la Tua Esperienza"),
            description = tr(
                lang,
                "Pick your preferred theme, accent style, and language right now — everything updates live.",
                "Scegli subito tema, stile e lingua preferiti — ogni modifica si applica dal vivo."
            ),
            highlights = emptyList()
        )
    )

    val primaryGlow = MaterialTheme.colorScheme.primary
    val tertiaryGlow = MaterialTheme.colorScheme.tertiary
    val surfaceBg = MaterialTheme.colorScheme.background

    val ambientPulse = if (!reducedMotion && expressiveMotion) {
        val transition = rememberInfiniteTransition(label = "onboard_ambient")
        val v by transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "onboard_pulse"
        )
        v
    } else 1f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceBg)
            .testTag("onboarding_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        // Subtle ambient aura drifting gently with pager offset
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shift = (pagerState.currentPage + pagerState.currentPageOffsetFraction) / (pageCount - 1).coerceAtLeast(1)
            val c1 = Offset(w * (0.28f + 0.44f * shift), h * 0.24f)
            val c2 = Offset(w * (0.76f - 0.46f * shift), h * 0.62f)
            val r1 = (w * 0.72f * ambientPulse).coerceAtLeast(1f)
            val r2 = (w * 0.58f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryGlow.copy(alpha = 0.14f), Color.Transparent),
                    center = c1,
                    radius = r1
                ),
                radius = r1,
                center = c1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiaryGlow.copy(alpha = 0.10f), Color.Transparent),
                    center = c2,
                    radius = r2
                ),
                radius = r2,
                center = c2
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Top bar: Brand mark + Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "ML Forge",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AnimatedVisibility(
                    visible = !isLastPage,
                    enter = fadeIn(tween(if (reducedMotion) 0 else 180)),
                    exit = fadeOut(tween(if (reducedMotion) 0 else 140))
                ) {
                    TextButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onFinish()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_skip_btn")
                    ) {
                        Text(
                            text = tr(lang, "Skip", "Salta"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Swipeable feature pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = rawOffset.absoluteValue.coerceIn(0f, 1f)
                val spec = pages[page]

                if (page < pageCount - 1) {
                    OnboardingFeaturePage(
                        spec = spec,
                        pageOffset = rawOffset,
                        absOffset = absOffset,
                        reducedMotion = reducedMotion,
                        ambientPulse = ambientPulse
                    )
                } else {
                    OnboardingPersonalizePage(
                        spec = spec,
                        prefs = prefs,
                        absOffset = absOffset,
                        reducedMotion = reducedMotion,
                        onThemeMode = { mode ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onThemeMode(mode)
                        },
                        onAccentHex = { hex ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAccentHex(hex)
                        },
                        onLiquidGlassNavBar = { enabled ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLiquidGlassNavBar(enabled)
                        },
                        onLanguage = { selectedLang ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onLanguage(selectedLang)
                        }
                    )
                }
            }

            // Morphing capsule dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { idx ->
                    val active = idx == pagerState.currentPage
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 26.dp else 8.dp,
                        animationSpec = if (reducedMotion) tween(0) else spring(
                            dampingRatio = 0.65f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "onboard_dot_w_$idx"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        animationSpec = tween(if (reducedMotion) 0 else 200),
                        label = "onboard_dot_c_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    if (reducedMotion) pagerState.scrollToPage(idx)
                                    else pagerState.animateScrollToPage(idx)
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 8.dp)
                            .testTag("onboarding_dot_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(dotWidth)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }
            }

            // Previous & Next / Get Started action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(
                    visible = pagerState.currentPage > 0,
                    enter = if (reducedMotion) fadeIn(tween(0)) else (expandHorizontally(
                        spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
                    ) + fadeIn(tween(180))),
                    exit = if (reducedMotion) fadeOut(tween(0)) else (shrinkHorizontally(
                        tween(180)
                    ) + fadeOut(tween(120)))
                ) {
                    OutlinedButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                val target = (pagerState.currentPage - 1).coerceAtLeast(0)
                                if (reducedMotion) pagerState.scrollToPage(target)
                                else pagerState.animateScrollToPage(target)
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("onboarding_prev_btn"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = UiStrings.previousLesson(lang),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (isLastPage) {
                            onFinish()
                        } else {
                            scope.launch {
                                val target = (pagerState.currentPage + 1).coerceAtMost(pageCount - 1)
                                if (reducedMotion) pagerState.scrollToPage(target)
                                else pagerState.animateScrollToPage(target)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("onboarding_next_btn"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    AnimatedContent(
                        targetState = isLastPage,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                (fadeIn(tween(180)) + slideInVertically { it / 3 }) togetherWith
                                    (fadeOut(tween(120)) + slideOutVertically { -it / 3 })
                            }
                        },
                        label = "onboard_primary_cta"
                    ) { last ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (last) tr(lang, "Get Started", "Inizia") else tr(lang, "Next", "Avanti"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = if (last) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingFeaturePage(
    spec: OnboardingPageSpec,
    pageOffset: Float,
    absOffset: Float,
    reducedMotion: Boolean,
    ambientPulse: Float
) {
    val scale = if (reducedMotion) 1f else lerp(1f, 0.90f, absOffset)
    val alpha = if (reducedMotion) 1f else lerp(1f, 0.42f, absOffset)
    val textSlideY = if (reducedMotion) 0f else absOffset * 28f

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxHeight < 520.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Framed studio illustration card with parallax & subtle specular border
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (compact) Modifier.heightIn(max = 200.dp)
                        else Modifier.aspectRatio(4f / 3f)
                    )
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                        translationX = if (reducedMotion) 0f else -pageOffset * 36f
                    },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.42f * ambientPulse.coerceAtMost(1.08f)),
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        )
                    )
                ),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = spec.illustrationRes),
                        contentDescription = spec.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle category pill in top-start corner
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = spec.badgeIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = spec.badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 14.dp else 22.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        this.alpha = alpha
                        translationY = textSlideY
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = spec.title,
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = spec.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (spec.highlights.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        spec.highlights.forEach { chip ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingPersonalizePage(
    spec: OnboardingPageSpec,
    prefs: UserPreferences,
    absOffset: Float,
    reducedMotion: Boolean,
    onThemeMode: (ThemeMode) -> Unit,
    onAccentHex: (String) -> Unit,
    onLiquidGlassNavBar: (Boolean) -> Unit,
    onLanguage: (AppLanguage) -> Unit
) {
    val lang = prefs.language
    val alpha = if (reducedMotion) 1f else lerp(1f, 0.45f, absOffset)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .graphicsLayer { this.alpha = alpha },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact header artwork banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = spec.illustrationRes),
                    contentDescription = spec.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.62f),
                                    Color.Black.copy(alpha = 0.20f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = spec.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Immediate Appearance Card
        ForgeCard(
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.testTag("onboard_appearance_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = UiStrings.appearance(lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 8) {
                SelectablePill(
                    label = UiStrings.themeLight(lang),
                    selected = prefs.themeMode == ThemeMode.LIGHT,
                    onClick = { onThemeMode(ThemeMode.LIGHT) },
                    testTag = "onboard_theme_light"
                )
                SelectablePill(
                    label = UiStrings.themeDark(lang),
                    selected = prefs.themeMode == ThemeMode.DARK,
                    onClick = { onThemeMode(ThemeMode.DARK) },
                    testTag = "onboard_theme_dark"
                )
                SelectablePill(
                    label = UiStrings.themeAmoled(lang),
                    selected = prefs.themeMode == ThemeMode.AMOLED,
                    onClick = { onThemeMode(ThemeMode.AMOLED) },
                    testTag = "onboard_theme_amoled"
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 8) {
                AccentPresets.take(6).forEach { (name, hex) ->
                    val color = parseHexColor(hex)
                    val active = prefs.accentHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboard_accent_${name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { onAccentHex(hex) },
                            shape = CircleShape,
                            color = color,
                            border = BorderStroke(
                                width = if (active) 2.5.dp else 1.dp,
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = active,
                                    enter = scaleIn(tween(if (reducedMotion) 0 else 160)) + fadeIn(),
                                    exit = scaleOut(tween(if (reducedMotion) 0 else 120)) + fadeOut()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = name,
                                        tint = contrastingOnColor(color),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(lang, "Liquid glass floating bar", "Barra flottante in vetro liquido"),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = prefs.liquidGlassNavBar,
                    onCheckedChange = onLiquidGlassNavBar,
                    modifier = Modifier.testTag("onboard_liquid_glass_toggle")
                )
            }
        }

        // Immediate Language Card
        ForgeCard(
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.testTag("onboard_language_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = UiStrings.chooseLanguage(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = lang.nativeName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 8) {
                AppLanguage.entries.forEach { item ->
                    val selected = item == lang
                    val bg by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        animationSpec = tween(if (reducedMotion) 0 else MotionTokens.QUICK_MS),
                        label = "onboard_lang_bg_${item.code}"
                    )
                    val border by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        animationSpec = tween(if (reducedMotion) 0 else MotionTokens.QUICK_MS),
                        label = "onboard_lang_b_${item.code}"
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboard_lang_${item.code}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onLanguage(item) },
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(if (selected) 1.6.dp else 1.dp, border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(item.flagRes),
                                    contentDescription = item.nativeName,
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 15.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Text(
                                    text = item.nativeName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
