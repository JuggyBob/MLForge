package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.data.Difficulty
import com.example.core.data.FlashcardDeckId
import com.example.core.data.richFlashcardsCatalog
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MotionTokens
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning

enum class FlashcardStudyMode(val labelEn: String, val labelIt: String) {
    SEQUENTIAL("Sequential", "Sequenziale"),
    RANDOM("Random", "Casuale"),
    TOPIC("Topic Deck", "Per Tema"),
    DIFFICULTY("Difficulty", "Difficoltà"),
    MISSED("Missed", "Da Ripassare"),
    UNSEEN("Unseen", "Nuove"),
    SAVED("Saved", "Salvate")
}

private data class StudyCard(
    val id: String,
    val categoryLabel: String,
    val difficulty: Difficulty,
    val front: String,
    val back: String,
    val formula: String? = null,
    val hint: String? = null,
    val isAiGenerated: Boolean = false
)

private data class FlashcardSlideState(
    val index: Int,
    val cardId: String?,
    val sessionComplete: Boolean
)

@Composable
fun FlashcardsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onRateCard: (cardId: String, quality: Int) -> Unit,
    onToggleSaved: (cardId: String) -> Unit,
    onDeleteAiDeck: (deckId: String) -> Unit,
    onOpenAIStudio: () -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val reducedMotion = LocalReducedMotion.current
    val expressive = LocalExpressiveMotion.current
    val density = LocalDensity.current.density
    val haptics = LocalHapticFeedback.current

    var selectedDeckKey by remember { mutableStateOf("ALL") } // "ALL", FlashcardDeckId.name, or ai deckId
    var studyMode by remember { mutableStateOf(FlashcardStudyMode.SEQUENTIAL) }
    var diffFilter by remember { mutableStateOf(Difficulty.BEGINNER) }
    var cardIndex by remember { mutableIntStateOf(0) }
    var navDirection by remember { mutableIntStateOf(1) } // +1 forward, -1 backward
    var flipped by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var sessionComplete by remember { mutableStateOf(false) }
    var reviewedCount by remember { mutableIntStateOf(0) }
    var lastRatingFeedback by remember { mutableStateOf<Pair<String, Color>?>(null) }
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    val builtInStudyCards = remember(lang) {
        richFlashcardsCatalog.map { c ->
            StudyCard(
                id = c.id,
                categoryLabel = tr(lang, c.deck.titleEn, c.deck.titleIt),
                difficulty = c.difficulty,
                front = tr(lang, c.front),
                back = tr(lang, c.back),
                formula = c.formula,
                hint = c.hint?.let { tr(lang, it) }
            )
        }
    }
    val aiStudyCards = remember(state.customFlashcards) {
        state.customFlashcards.map { c ->
            StudyCard(
                id = c.cardId,
                categoryLabel = "${c.category} · AI",
                difficulty = runCatching { Difficulty.valueOf(c.difficulty) }.getOrDefault(Difficulty.BEGINNER),
                front = c.front,
                back = c.back,
                formula = c.formula,
                hint = c.hint,
                isAiGenerated = true
            )
        }
    }

    val reviewMap = remember(state.flashcardReviews) { state.flashcardReviews.associateBy { it.cardId } }
    val savedIds = state.savedFlashcardIds

    val deckFiltered = remember(selectedDeckKey, builtInStudyCards, aiStudyCards, state.customFlashcards) {
        when {
            selectedDeckKey == "ALL" -> builtInStudyCards + aiStudyCards
            selectedDeckKey.startsWith("ai_deck_") -> {
                val ids = state.customFlashcards.filter { it.deckId == selectedDeckKey }.map { it.cardId }.toSet()
                aiStudyCards.filter { it.id in ids }
            }
            else -> {
                val deckEnum = runCatching { FlashcardDeckId.valueOf(selectedDeckKey) }.getOrNull()
                if (deckEnum == null || deckEnum == FlashcardDeckId.ALL) builtInStudyCards
                else richFlashcardsCatalog.filter { it.deck == deckEnum }.map { c ->
                    StudyCard(c.id, tr(lang, c.deck.titleEn, c.deck.titleIt), c.difficulty, c.front, c.back, c.formula, c.hint)
                }
            }
        }
    }

    val cards = remember(deckFiltered, studyMode, diffFilter, reviewMap, savedIds) {
        when (studyMode) {
            FlashcardStudyMode.SEQUENTIAL, FlashcardStudyMode.TOPIC -> deckFiltered
            FlashcardStudyMode.RANDOM -> deckFiltered.shuffled()
            FlashcardStudyMode.DIFFICULTY -> deckFiltered.filter { it.difficulty == diffFilter }.ifEmpty { deckFiltered }
            FlashcardStudyMode.MISSED -> deckFiltered.filter {
                val r = reviewMap[it.id]?.lastRating
                r == "AGAIN" || r == "HARD"
            }
            FlashcardStudyMode.UNSEEN -> deckFiltered.filter { reviewMap[it.id]?.reviewCount ?: 0 == 0 }
            FlashcardStudyMode.SAVED -> deckFiltered.filter { it.id in savedIds }
        }
    }

    val safeIndex = if (cards.isEmpty()) 0 else cardIndex.coerceIn(0, cards.lastIndex)
    val currentCard = cards.getOrNull(safeIndex)

    fun goNext(clearFeedback: Boolean = true) {
        navDirection = 1
        flipped = false
        showHint = false
        dragAccum = 0f
        isDragging = false
        if (clearFeedback) lastRatingFeedback = null
        if (cards.isEmpty()) return
        if (safeIndex < cards.lastIndex) cardIndex = safeIndex + 1
        else sessionComplete = true
    }

    fun goPrev() {
        if (safeIndex <= 0 && !sessionComplete) return
        navDirection = -1
        flipped = false
        showHint = false
        dragAccum = 0f
        isDragging = false
        lastRatingFeedback = null
        if (sessionComplete) {
            sessionComplete = false
        } else if (safeIndex > 0) {
            cardIndex = safeIndex - 1
        }
    }

    val flipRotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = if (reducedMotion) tween(0) else if (expressive) MotionTokens.expressiveSpring() else tween(MotionTokens.STANDARD_MS),
        label = "flashcard_3d_flip"
    )
    val dragTranslationX by animateFloatAsState(
        targetValue = if (isDragging) dragAccum * 0.42f else 0f,
        animationSpec = if (isDragging || reducedMotion) tween(0) else MotionTokens.expressiveSpring(),
        label = "flashcard_drag_offset"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = UiStrings.tabFlashcards(lang),
            subtitle = trFmt(lang, "{0} cards · 3D active recall", "{0} carte · Richiamo attivo 3D", builtInStudyCards.size + aiStudyCards.size),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(onClick = onOpenAIStudio, modifier = Modifier.testTag("flashcards_ai_generate_btn")) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = tr(lang, "Generate deck with AI", "Genera mazzo con IA"), tint = MaterialTheme.colorScheme.primary)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Study Mode selector (7 modes)
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                FlashcardStudyMode.entries.forEach { m ->
                    SelectablePill(
                        label = tr(lang, m.labelEn, m.labelIt),
                        selected = studyMode == m,
                        onClick = {
                            navDirection = -1
                            studyMode = m
                            cardIndex = 0; flipped = false; showHint = false; sessionComplete = false
                        }
                    )
                }
            }

            if (studyMode == FlashcardStudyMode.DIFFICULTY) {
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                    Difficulty.entries.forEach { d ->
                        SelectablePill(d.label.get(lang), diffFilter == d, {
                            navDirection = -1
                            diffFilter = d; cardIndex = 0; flipped = false; sessionComplete = false
                        })
                    }
                }
            }

            // Deck Selector (built-in + saved AI decks)
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(
                    label = trFmt(lang, "All ({0})", "Tutte ({0})", builtInStudyCards.size + aiStudyCards.size),
                    selected = selectedDeckKey == "ALL",
                    onClick = {
                        navDirection = -1
                        selectedDeckKey = "ALL"; cardIndex = 0; flipped = false; showHint = false; sessionComplete = false
                    }
                )
                FlashcardDeckId.entries.filter { it != FlashcardDeckId.ALL }.forEach { dk ->
                    SelectablePill(
                        label = tr(lang, dk.titleEn, dk.titleIt),
                        selected = selectedDeckKey == dk.name,
                        onClick = {
                            navDirection = -1
                            selectedDeckKey = dk.name; cardIndex = 0; flipped = false; showHint = false; sessionComplete = false
                        }
                    )
                }
                state.flashcardDecks.forEach { aiDeck ->
                    SelectablePill(
                        label = "✦ ${aiDeck.title}",
                        selected = selectedDeckKey == aiDeck.deckId,
                        onClick = {
                            navDirection = -1
                            selectedDeckKey = aiDeck.deckId; cardIndex = 0; flipped = false; showHint = false; sessionComplete = false
                        }
                    )
                }
            }

            // Delete button if viewing a saved AI deck
            if (selectedDeckKey.startsWith("ai_deck_")) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = {
                        onDeleteAiDeck(selectedDeckKey)
                        selectedDeckKey = "ALL"
                        cardIndex = 0
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(4.dp))
                        Text(tr(lang, "Delete AI deck", "Elimina mazzo IA"))
                    }
                }
            }

            // Progress telemetry & transient rating confirmation badge
            if (cards.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = "${safeIndex + 1} / ${cards.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        AnimatedContent(
                            targetState = lastRatingFeedback,
                            transitionSpec = {
                                (fadeIn(tween(150)) + scaleIn(initialScale = 0.9f)) togetherWith fadeOut(tween(150))
                            },
                            label = "fc_rating_toast"
                        ) { feedback ->
                            if (feedback != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = feedback.second.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, feedback.second.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = feedback.first,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = feedback.second,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = trFmt(lang, "{0} rated", "{0} valutate", reviewedCount),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ForgeProgressBar(
                    progress = (safeIndex + 1).toFloat() / cards.size.toFloat(),
                    heightDp = 6
                )
            }

            if (sessionComplete) {
                ForgeCard(highlighted = true) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SemanticSuccess, modifier = Modifier.size(46.dp))
                        Text(tr(lang, "Session Complete!", "Sessione Completata!"), style = MaterialTheme.typography.headlineSmall)
                        Text(
                            trFmt(lang, "You reviewed {0} cards in this run.", "Hai ripassato {0} carte.", reviewedCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryForgeButton(
                            label = tr(lang, "Restart Deck", "Ricomincia"),
                            icon = Icons.Default.Refresh,
                            onClick = {
                                navDirection = -1
                                cardIndex = 0; flipped = false; showHint = false; sessionComplete = false; reviewedCount = 0
                            }
                        )
                    }
                }
            } else if (currentCard == null) {
                ForgeCard {
                    Text(
                        tr(lang, "No cards match this filter yet. Try another study mode or generate a deck with AI.", "Nessuna carta corrisponde a questo filtro. Prova un'altra modalità o genera un mazzo con IA."),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedForgeButton(
                        label = tr(lang, "Generate Deck with AI", "Genera mazzo con IA"),
                        icon = Icons.Default.AutoAwesome,
                        onClick = onOpenAIStudio
                    )
                }
            } else {
                val primaryColor = MaterialTheme.colorScheme.primary
                val surfaceColor = MaterialTheme.colorScheme.surface
                val flippedTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.36f)
                val outlineVariant = MaterialTheme.colorScheme.outlineVariant

                // Layered deck depth + directional card slide transition
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (safeIndex < cards.lastIndex) 6.dp else 0.dp)
                ) {
                    if (safeIndex < cards.lastIndex) {
                        // Subtle stacked backing card to convey deck depth
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 246.dp)
                                .align(Alignment.BottomCenter)
                                .offset(y = 6.dp)
                                .graphicsLayer {
                                    scaleX = 0.955f
                                    alpha = 0.62f
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, outlineVariant.copy(alpha = 0.65f))
                        ) {
                            Spacer(Modifier.fillMaxWidth().height(246.dp))
                        }
                    }

                    AnimatedContent(
                        targetState = FlashcardSlideState(safeIndex, currentCard.id, false),
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else if (expressive) {
                                val dir = if (navDirection >= 0) 1 else -1
                                val enterSlide = slideInHorizontally(
                                    animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow)
                                ) { w -> dir * (w / 3) }
                                val exitSlide = slideOutHorizontally(
                                    animationSpec = tween(MotionTokens.QUICK_MS, easing = MotionTokens.StandardEasing)
                                ) { w -> -dir * (w / 3) }
                                (enterSlide + fadeIn(tween(MotionTokens.STANDARD_MS)) + scaleIn(initialScale = 0.94f)) togetherWith
                                    (exitSlide + fadeOut(tween(MotionTokens.QUICK_MS)) + scaleOut(targetScale = 0.92f))
                            } else {
                                val dir = if (navDirection >= 0) 1 else -1
                                (slideInHorizontally(tween(200)) { dir * (it / 5) } + fadeIn(tween(200))) togetherWith
                                    (slideOutHorizontally(tween(150)) { -dir * (it / 5) } + fadeOut(tween(150)))
                            }
                        },
                        label = "flashcard_card_transition"
                    ) { slide ->
                        val card = cards.getOrNull(slide.index) ?: currentCard
                        val isSaved = card.id in savedIds
                        val isShowingBack = flipRotation > 90f

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 248.dp)
                                .graphicsLayer {
                                    translationX = dragTranslationX
                                    rotationZ = (dragTranslationX / 48f).coerceIn(-3.5f, 3.5f)
                                    rotationY = flipRotation
                                    cameraDistance = 14f * density
                                }
                                .pointerInput(slide.index, cards.size) {
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            dragAccum = 0f
                                            isDragging = true
                                        },
                                        onHorizontalDrag = { _, dragAmount -> dragAccum += dragAmount },
                                        onDragCancel = {
                                            dragAccum = 0f
                                            isDragging = false
                                        },
                                        onDragEnd = {
                                            val delta = dragAccum
                                            dragAccum = 0f
                                            isDragging = false
                                            if (delta < -85f) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                goNext()
                                            } else if (delta > 85f && safeIndex > 0) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                goPrev()
                                            }
                                        }
                                    )
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    lastRatingFeedback = null
                                    flipped = !flipped
                                }
                                .testTag("flashcard_3d_surface"),
                            shape = RoundedCornerShape(24.dp),
                            color = if (!isShowingBack) surfaceColor else flippedTint,
                            border = BorderStroke(
                                1.4.dp,
                                if (!isShowingBack) outlineVariant else primaryColor.copy(alpha = 0.6f)
                            ),
                            tonalElevation = if (!isShowingBack) 3.dp else 6.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 248.dp)
                                    .drawBehind {
                                        val glowColor = if (!isShowingBack) {
                                            primaryColor.copy(alpha = 0.09f)
                                        } else {
                                            primaryColor.copy(alpha = 0.16f)
                                        }
                                        drawRect(
                                            brush = Brush.radialGradient(
                                                colors = listOf(glowColor, Color.Transparent),
                                                center = Offset(size.width * 0.82f, size.height * 0.18f),
                                                radius = size.maxDimension * 0.85f
                                            )
                                        )
                                    }
                            ) {
                                if (!isShowingBack) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 248.dp)
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = primaryColor.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f))
                                            ) {
                                                Text(
                                                    text = "${card.categoryLabel} · ${card.difficulty.label.get(lang)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = primaryColor,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleSaved(card.id) },
                                                modifier = Modifier.testTag("flashcard_save_btn")
                                            ) {
                                                Icon(
                                                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = tr(lang, "Save card", "Salva carta"),
                                                    tint = if (isSaved) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Text(
                                            text = card.front,
                                            style = MaterialTheme.typography.titleLarge.copy(lineHeight = 30.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp, horizontal = 4.dp)
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.FlipCameraAndroid,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = tr(lang, "Tap card to flip · Swipe for next/prev", "Tocca per girare · Scorri per cambiare"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                } else {
                                    // Mirror back face so text reads cleanly left-to-right
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 248.dp)
                                            .graphicsLayer { rotationY = 180f }
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = primaryColor.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = tr(lang, "ANSWER", "RISPOSTA"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = primaryColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleSaved(card.id) },
                                                modifier = Modifier.testTag("flashcard_save_back_btn")
                                            ) {
                                                Icon(
                                                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = tr(lang, "Save card", "Salva carta"),
                                                    tint = if (isSaved) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = card.back,
                                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                                textAlign = TextAlign.Center
                                            )
                                            card.formula?.let { f ->
                                                FormulaBlock(formula = f)
                                            }
                                        }

                                        Text(
                                            text = tr(lang, "Tap card to flip back", "Tocca per tornare al fronte"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Prev / Hint (or Flip) / Next Control Bar
                val canShowHint = !currentCard.hint.isNullOrBlank() && !flipped
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavPillIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "Previous card", "Precedente"),
                        enabled = safeIndex > 0,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            goPrev()
                        },
                        testTag = "flashcard_prev_btn"
                    )

                    if (canShowHint) {
                        HintToggleButton(
                            isOpen = showHint,
                            label = if (showHint) tr(lang, "Hide Hint", "Nascondi") else tr(lang, "Hint", "Aiuto"),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showHint = !showHint
                            },
                            testTag = "flashcard_hint_btn"
                        )
                    } else {
                        HintToggleButton(
                            isOpen = flipped,
                            iconOverride = Icons.Default.FlipCameraAndroid,
                            label = if (flipped) tr(lang, "Show Question", "Domanda") else tr(lang, "Show Answer", "Risposta"),
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                flipped = !flipped
                            },
                            testTag = "flashcard_flip_btn"
                        )
                    }

                    NavPillIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = tr(lang, "Next card", "Successiva"),
                        enabled = true,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            goNext()
                        },
                        testTag = "flashcard_next_btn"
                    )
                }

                // Animated Hint Popup anchored right below the Hint button
                AnimatedVisibility(
                    visible = showHint && canShowHint,
                    enter = if (reducedMotion) {
                        fadeIn(tween(0))
                    } else {
                        expandVertically(
                            expandFrom = Alignment.Top,
                            animationSpec = tween(220, easing = MotionTokens.StandardEasing)
                        ) + scaleIn(
                            initialScale = 0.88f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium)
                        ) + fadeIn(tween(180))
                    },
                    exit = if (reducedMotion) {
                        fadeOut(tween(0))
                    } else {
                        shrinkVertically(
                            shrinkTowards = Alignment.Top,
                            animationSpec = tween(160, easing = MotionTokens.StandardEasing)
                        ) + scaleOut(
                            targetScale = 0.92f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            animationSpec = tween(140)
                        ) + fadeOut(tween(120))
                    }
                ) {
                    currentCard.hint?.let { hintText ->
                        HintPopoverPopup(
                            lang = lang,
                            hintText = hintText,
                            onDismiss = { showHint = false }
                        )
                    }
                }

                // SM-2 / Leitner Self-Rating Section
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val existingRating = reviewMap[currentCard.id]?.lastRating
                    Text(
                        text = tr(lang, "How well did you recall it?", "Quanto bene la ricordavi?"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RateButton(
                            label = tr(lang, "Again", "Di nuovo"),
                            subLabel = tr(lang, "Reset", "Ripeti"),
                            color = ClassColorB,
                            wasLastSelected = existingRating == "AGAIN",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                lastRatingFeedback = tr(lang, "Saved: Again", "Salvato: Di nuovo") to ClassColorB
                                onRateCard(currentCard.id, 1)
                                reviewedCount++
                                goNext(clearFeedback = false)
                            },
                            modifier = Modifier.weight(1f),
                            tag = "fc_rate_again"
                        )
                        RateButton(
                            label = tr(lang, "Hard", "Difficile"),
                            subLabel = tr(lang, "Soon", "Presto"),
                            color = SemanticWarning,
                            wasLastSelected = existingRating == "HARD",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                lastRatingFeedback = tr(lang, "Saved: Hard", "Salvato: Difficile") to SemanticWarning
                                onRateCard(currentCard.id, 3)
                                reviewedCount++
                                goNext(clearFeedback = false)
                            },
                            modifier = Modifier.weight(1f),
                            tag = "fc_rate_hard"
                        )
                        RateButton(
                            label = tr(lang, "Good", "Bene"),
                            subLabel = tr(lang, "Normal", "Normale"),
                            color = primaryColor,
                            wasLastSelected = existingRating == "GOOD",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                lastRatingFeedback = tr(lang, "Saved: Good", "Salvato: Bene") to primaryColor
                                onRateCard(currentCard.id, 4)
                                reviewedCount++
                                goNext(clearFeedback = false)
                            },
                            modifier = Modifier.weight(1f),
                            tag = "fc_rate_good"
                        )
                        RateButton(
                            label = tr(lang, "Easy", "Facile"),
                            subLabel = tr(lang, "Longer", "Lungo"),
                            color = SemanticSuccess,
                            wasLastSelected = existingRating == "EASY",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                lastRatingFeedback = tr(lang, "Saved: Easy", "Salvato: Facile") to SemanticSuccess
                                onRateCard(currentCard.id, 5)
                                reviewedCount++
                                goNext(clearFeedback = false)
                            },
                            modifier = Modifier.weight(1f),
                            tag = "fc_rate_easy"
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

/**
 * Floating popover-style Hint card with an upward caret pointing directly at the centered Hint button.
 */
@Composable
private fun HintPopoverPopup(
    lang: AppLanguage,
    hintText: String,
    onDismiss: () -> Unit
) {
    val accent = SemanticWarning
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
    val borderColor = accent.copy(alpha = 0.55f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flashcard_hint_popup"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Upward caret triangle aligned directly below the Hint pill button
        Canvas(
            modifier = Modifier
                .width(18.dp)
                .height(9.dp)
        ) {
            val triangle = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(path = triangle, color = bgColor)
            val borderStroke = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width / 2f, 0f)
                lineTo(size.width, size.height)
            }
            drawPath(
                path = borderStroke,
                color = borderColor,
                style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(1.2.dp, borderColor),
            tonalElevation = 6.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.16f)
                ) {
                    Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = tr(lang, "Hint", "Suggerimento"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("flashcard_hint_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = tr(lang, "Close hint", "Chiudi suggerimento"),
                        tint = primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HintToggleButton(
    isOpen: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String,
    iconOverride: ImageVector? = null
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "hint_pill_scale"
    )
    val accent = if (iconOverride != null) MaterialTheme.colorScheme.primary else if (isOpen) SemanticWarning else MaterialTheme.colorScheme.primary
    val bg by animateColorAsState(
        targetValue = if (isOpen) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "hint_pill_bg"
    )
    val border by animateColorAsState(
        targetValue = if (isOpen) accent.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "hint_pill_border"
    )

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(999.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent),
                onClick = onClick
            )
            .testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.1.dp, border)
    ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = iconOverride ?: if (isOpen) Icons.Default.Lightbulb else Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
}

@Composable
private fun NavPillIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.9f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "nav_pill_scale"
    )
    val fg = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.34f)
    val bg = if (enabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f)

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag(testTag),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(
            1.dp,
            if (enabled) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun RateButton(
    label: String,
    subLabel: String,
    color: Color,
    wasLastSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "rate_btn_scale"
    )
    val bg by animateColorAsState(
        targetValue = when {
            pressed -> color.copy(alpha = 0.30f)
            wasLastSelected -> color.copy(alpha = 0.22f)
            else -> color.copy(alpha = 0.13f)
        },
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "rate_btn_bg"
    )
    val border by animateColorAsState(
        targetValue = when {
            pressed -> color
            wasLastSelected -> color.copy(alpha = 0.85f)
            else -> color.copy(alpha = 0.45f)
        },
        animationSpec = tween(MotionTokens.QUICK_MS),
        label = "rate_btn_border"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 54.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = color),
                onClick = onClick
            )
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (wasLastSelected || pressed) 1.5.dp else 1.dp, border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = color.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
