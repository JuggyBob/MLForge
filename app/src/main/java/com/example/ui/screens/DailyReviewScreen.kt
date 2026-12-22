package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.DailyReviewAvailability
import com.example.core.data.DailyReviewEngine
import com.example.core.data.DailyReviewItem
import com.example.core.data.DailyReviewItemType
import com.example.core.data.DailyReviewPlan
import com.example.core.data.DerivationCatalog
import com.example.core.data.ExerciseGrader
import com.example.core.data.FeynmanCatalog
import com.example.core.data.FeynmanEvaluationBand
import com.example.core.data.FeynmanEvaluator
import com.example.core.data.RichExerciseFormat
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.curatedRichExercises
import com.example.core.data.findLesson
import com.example.core.data.richFlashcardsCatalog
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.numpy.allNumPyExercises
import com.example.ui.AppUiState
import com.example.ui.components.CodeBlock
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.FormulaBlock
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.SemanticWarning

@Composable
fun DailyReviewScreen(
    state: AppUiState,
    plan: DailyReviewPlan,
    onBack: () -> Unit,
    onSaveSessionState: (dateKey: String, itemsJson: String, currentIndex: Int, completedIndicesCsv: String, correctCount: Int, completed: Boolean) -> Unit,
    onRateFlashcard: (cardId: String, rating: Int) -> Unit,
    onRecordConceptReinforcement: (lessonId: String, topicId: String, correct: Boolean, questionIndex: Int) -> Unit,
    onRecordExerciseAttempt: (exerciseId: String, topicId: String, topicLabel: String, correct: Boolean, hintsUsed: Int) -> Unit,
    onRecordShapeDrill: (drillId: String, topicId: String, correct: Boolean) -> Unit,
    onSaveFeynman: (promptId: String, topicId: String, responseText: String, scoreBand: Int, checkpointsMet: Int, totalCheckpoints: Int, aiFeedback: String?) -> Unit,
    onOpenNumPyExercise: (exerciseId: String) -> Unit,
    onOpenDerivation: (derivationId: String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var currentIndex by remember(plan.dateKey, plan.items.size) {
        mutableIntStateOf(plan.currentIndex.coerceIn(0, plan.items.size))
    }
    var completedIndices by remember(plan.dateKey, plan.items.size) {
        mutableStateOf(plan.completedIndices)
    }
    var correctCount by remember(plan.dateKey, plan.items.size) {
        mutableIntStateOf(plan.correctCount)
    }
    var sessionDone by remember(plan.dateKey, plan.availability) {
        mutableStateOf(plan.availability == DailyReviewAvailability.COMPLETED_TODAY)
    }

    fun persistProgress(nextIdx: Int, newCompleted: Set<Int>, newCorrect: Int, finished: Boolean) {
        onSaveSessionState(
            plan.dateKey,
            DailyReviewEngine.serializeItems(plan.items),
            nextIdx,
            DailyReviewEngine.serializeIntSet(newCompleted),
            newCorrect,
            finished
        )
    }

    fun completeCurrentAndAdvance(wasCorrect: Boolean) {
        val newCompleted = completedIndices + currentIndex
        val newCorrect = if (wasCorrect) correctCount + 1 else correctCount
        val nextIdx = (currentIndex + 1).coerceAtMost(plan.items.size)
        val finished = newCompleted.size >= plan.items.size
        completedIndices = newCompleted
        correctCount = newCorrect
        currentIndex = nextIdx
        sessionDone = finished
        persistProgress(nextIdx, newCompleted, newCorrect, finished)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "Today's Review", "Ripasso di Oggi"),
            subtitle = if (plan.items.isNotEmpty()) {
                trFmt(
                    lang,
                    "{0}/{1} completed · {2} min",
                    "{0}/{1} completati · {2} min",
                    completedIndices.size,
                    plan.items.size,
                    plan.estimatedMinutes.coerceAtLeast(1)
                )
            } else {
                tr(lang, "Personalized spaced practice", "Ripasso spaziato personalizzato")
            },
            onBack = {
                if (plan.items.isNotEmpty() && !sessionDone) {
                    persistProgress(currentIndex, completedIndices, correctCount, false)
                }
                onBack()
            },
            language = lang,
            onLanguageClick = onLanguageClick
        )

        if (plan.items.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ForgeCard(highlighted = true) {
                        Text(
                            when (plan.availability) {
                                DailyReviewAvailability.NO_HISTORY_YET -> tr(lang, "Your Review Queue Grows With You", "La Tua Coda di Ripasso Cresce Con Te")
                                else -> tr(lang, "All Caught Up for Today!", "Tutto Aggiornato per Oggi!")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = SemanticSuccess
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            when (plan.availability) {
                                DailyReviewAvailability.NO_HISTORY_YET -> tr(
                                    lang,
                                    "Complete your first lesson or solve a couple of exercises — ML Forge will schedule due flashcards, 3/7/21-day memory checks, and targeted weakness drills right here.",
                                    "Completa la prima lezione o risolvi qualche esercizio: ML Forge programmerà qui flashcard, verifiche a 3/7/21 giorni ed esercizi mirati."
                                )
                                else -> tr(
                                    lang,
                                    "Nothing is overdue right now. Great consistency! Explore a new lesson or build a derivation to keep expanding your queue.",
                                    "Nessun ripasso in scadenza adesso. Ottima costanza! Esplora una nuova lezione o una derivazione."
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(12.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Back to Home", "Torna alla Home"),
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            ForgeProgressBar(
                progress = completedIndices.size.toFloat() / plan.items.size.coerceAtLeast(1),
                heightDp = 7,
                color = if (sessionDone) SemanticSuccess else MaterialTheme.colorScheme.primary
            )
        }

        if (sessionDone || currentIndex >= plan.items.size) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    ForgeCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, null, tint = SemanticSuccess, modifier = Modifier.size(30.dp))
                            Column {
                                Text(
                                    tr(lang, "Today's Review Complete!", "Ripasso Completato!"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SemanticSuccess
                                )
                                Text(
                                    trFmt(
                                        lang,
                                        "Reviewed {0} items across {1} modalities · {2} strong",
                                        "Ripassati {0} elementi in {1} modalità · {2} corretti",
                                        plan.items.size,
                                        plan.dueBreakdown.size,
                                        correctCount
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Done", "Fine"),
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "daily_review_done_btn"
                        )
                    }
                }
            }
            return
        }

        val activeItem = plan.items[currentIndex]
        AnimatedContent(
            targetState = activeItem,
            label = "daily_review_item",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { item ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                item.type.label.get(lang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            item.reasonTag.get(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    ReviewItemCard(
                        item = item,
                        state = state,
                        onDone = ::completeCurrentAndAdvance,
                        onRateFlashcard = onRateFlashcard,
                        onRecordConceptReinforcement = onRecordConceptReinforcement,
                        onRecordExerciseAttempt = onRecordExerciseAttempt,
                        onRecordShapeDrill = onRecordShapeDrill,
                        onSaveFeynman = onSaveFeynman,
                        onOpenNumPyExercise = onOpenNumPyExercise,
                        onOpenDerivation = onOpenDerivation,
                        onOpenLesson = onOpenLesson,
                        onAskTutor = onAskTutor
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewItemCard(
    item: DailyReviewItem,
    state: AppUiState,
    onDone: (Boolean) -> Unit,
    onRateFlashcard: (String, Int) -> Unit,
    onRecordConceptReinforcement: (String, String, Boolean, Int) -> Unit,
    onRecordExerciseAttempt: (String, String, String, Boolean, Int) -> Unit,
    onRecordShapeDrill: (String, String, Boolean) -> Unit,
    onSaveFeynman: (String, String, String, Int, Int, Int, String?) -> Unit,
    onOpenNumPyExercise: (String) -> Unit,
    onOpenDerivation: (String) -> Unit,
    onOpenLesson: (String) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit
) {
    val lang = state.prefs.language
    when (item.type) {
        DailyReviewItemType.FLASHCARD -> {
            val card = richFlashcardsCatalog.firstOrNull { it.id == item.refId }
            var flipped by remember(item.id) { mutableStateOf(false) }
            ForgeCard(highlighted = flipped) {
                Text(card?.front?.let { tr(lang, it) } ?: item.title.get(lang), style = MaterialTheme.typography.titleMedium)
                card?.formula?.let { Spacer(Modifier.height(6.dp)); FormulaBlock(formula = it) }
                if (!flipped) {
                    Spacer(Modifier.height(12.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Reveal Answer", "Mostra Risposta"),
                        onClick = { flipped = true },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_fc_reveal"
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                    Text(card?.back?.let { tr(lang, it) } ?: "", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedForgeButton(
                            label = tr(lang, "Again", "Ripeti"),
                            onClick = { onRateFlashcard(item.refId, 0); onDone(false) },
                            modifier = Modifier.weight(1f),
                            testTag = "review_fc_again"
                        )
                        OutlinedForgeButton(
                            label = tr(lang, "Good", "Bene"),
                            onClick = { onRateFlashcard(item.refId, 2); onDone(true) },
                            modifier = Modifier.weight(1f),
                            testTag = "review_fc_good"
                        )
                        PrimaryForgeButton(
                            label = tr(lang, "Easy", "Facile"),
                            onClick = { onRateFlashcard(item.refId, 3); onDone(true) },
                            modifier = Modifier.weight(1f),
                            testTag = "review_fc_easy"
                        )
                    }
                }
            }
        }

        DailyReviewItemType.CONCEPT_CHECK -> {
            val lesson = findLesson(item.refId)
            if (lesson == null) {
                FallbackContinueCard(item.title.get(lang), tr(lang, "Continue", "Continua"), onDone)
                return
            }
            val q = remember(lesson.id, item.variantIndex) {
                DailyReviewEngine.buildLessonConceptQuestion(lesson, item.variantIndex)
            }
            var picked by remember(item.id) { mutableStateOf<Int?>(null) }
            ForgeCard(highlighted = picked != null) {
                Text(q.prompt.get(lang), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    q.options.forEachIndexed { idx, opt ->
                        val isSel = picked == idx
                        val right = idx == q.correctIndex
                        Surface(
                            onClick = {
                                if (picked == null) {
                                    picked = idx
                                    onRecordConceptReinforcement(lesson.id, item.topicId, right, item.variantIndex)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                picked != null && right -> SemanticSuccess.copy(alpha = 0.12f)
                                isSel && !right -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            border = BorderStroke(1.dp, if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth().testTag("review_cc_opt_$idx")
                        ) {
                            Text(opt.get(lang), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                if (picked != null) {
                    val ok = picked == q.correctIndex
                    Spacer(Modifier.height(10.dp))
                    Text(q.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { onOpenLesson(lesson.id) }, label = { Text(tr(lang, "Revisit Lesson", "Rivedi Lezione")) })
                    }
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Continue", "Continua"),
                        onClick = { onDone(ok) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_continue_btn"
                    )
                }
            }
        }

        DailyReviewItemType.EXERCISE -> {
            val ex = curatedRichExercises.firstOrNull { it.id == item.refId }
            if (ex == null) {
                FallbackContinueCard(item.title.get(lang), tr(lang, "Continue", "Continua"), onDone)
                return
            }
            var selectedIdx by remember(ex.id) { mutableStateOf<Int?>(null) }
            var numInput by remember(ex.id) { mutableStateOf("") }
            var submitted by remember(ex.id) { mutableStateOf(false) }
            var isRight by remember(ex.id) { mutableStateOf(false) }

            ForgeCard(highlighted = submitted) {
                Text(ex.prompt.get(lang), style = MaterialTheme.typography.titleMedium)
                ex.formula?.let { Spacer(Modifier.height(6.dp)); FormulaBlock(formula = it) }
                Spacer(Modifier.height(10.dp))
                if (ex.format == RichExerciseFormat.NUMERIC) {
                    OutlinedTextField(
                        value = numInput,
                        onValueChange = { if (!submitted) numInput = it },
                        label = { Text(tr(lang, "Numeric Answer", "Risposta Numerica")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    if (!submitted) {
                        PrimaryForgeButton(
                            label = tr(lang, "Check Answer", "Verifica"),
                            onClick = {
                                val ok = ExerciseGrader.gradeNumeric(numInput, ex.numericAnswer ?: 0.0, ex.tolerance)
                                isRight = ok; submitted = true
                                onRecordExerciseAttempt(ex.id, item.topicId, ex.subject.en, ok, 0)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ex.options.forEachIndexed { idx, opt ->
                            Surface(
                                onClick = {
                                    if (!submitted) {
                                        selectedIdx = idx
                                        val ok = idx == ex.correctIndex
                                        isRight = ok; submitted = true
                                        onRecordExerciseAttempt(ex.id, item.topicId, ex.subject.en, ok, 0)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    submitted && idx == ex.correctIndex -> SemanticSuccess.copy(alpha = 0.12f)
                                    selectedIdx == idx && idx != ex.correctIndex -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(opt.get(lang), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                }
                if (submitted) {
                    Spacer(Modifier.height(8.dp))
                    Text(ex.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Continue", "Continua"),
                        onClick = { onDone(isRight) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_continue_btn"
                    )
                }
            }
        }

        DailyReviewItemType.SHAPE_DRILL -> {
            val drill = TensorShapeDrillsCatalog.allDrills.firstOrNull { it.id == item.refId }
            if (drill == null) {
                FallbackContinueCard(item.title.get(lang), tr(lang, "Continue", "Continua"), onDone)
                return
            }
            var chosen by remember(drill.id) { mutableStateOf<Int?>(null) }
            ForgeCard(highlighted = chosen != null) {
                Text(drill.prompt.get(lang), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                CodeBlock(code = drill.codeExpression)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    drill.options.forEachIndexed { idx, opt ->
                        Surface(
                            onClick = {
                                if (chosen == null) {
                                    chosen = idx
                                    onRecordShapeDrill(drill.id, drill.topicId, idx == drill.correctIndex)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                chosen != null && idx == drill.correctIndex -> SemanticSuccess.copy(alpha = 0.12f)
                                chosen == idx && idx != drill.correctIndex -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(opt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                if (chosen != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(drill.explanation.get(lang), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Continue", "Continua"),
                        onClick = { onDone(chosen == drill.correctIndex) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_continue_btn"
                    )
                }
            }
        }

        DailyReviewItemType.MISCONCEPTION -> {
            val probe = FeynmanCatalog.allMisconceptions.firstOrNull { it.id == item.refId }
            if (probe == null) {
                FallbackContinueCard(item.title.get(lang), tr(lang, "Continue", "Continua"), onDone)
                return
            }
            var chosen by remember(probe.id) { mutableStateOf<Int?>(null) }
            ForgeCard(highlighted = chosen != null) {
                Text(probe.claimTitle.get(lang), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(probe.statementClaim.get(lang), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    probe.options.forEachIndexed { idx, opt ->
                        Surface(
                            onClick = { if (chosen == null) chosen = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                chosen != null && idx == probe.correctIndex -> SemanticSuccess.copy(alpha = 0.12f)
                                chosen == idx && idx != probe.correctIndex -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(opt.get(lang), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                if (chosen != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(probe.coreCorrection.get(lang), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Continue", "Continua"),
                        onClick = { onDone(chosen == probe.correctIndex) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_continue_btn"
                    )
                }
            }
        }

        DailyReviewItemType.FEYNMAN_PROMPT -> {
            val prompt = FeynmanCatalog.allPrompts.firstOrNull { it.id == item.refId }
            if (prompt == null) {
                FallbackContinueCard(item.title.get(lang), tr(lang, "Continue", "Continua"), onDone)
                return
            }
            var draft by remember(prompt.id) { mutableStateOf("") }
            var evaluated by remember(prompt.id) { mutableStateOf<com.example.core.data.FeynmanEvalResult?>(null) }
            ForgeCard(highlighted = evaluated != null) {
                Text(prompt.title.get(lang), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(prompt.prompt.get(lang), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    minLines = 2,
                    maxLines = 4,
                    label = { Text(tr(lang, "2-sentence explanation", "Spiegazione breve")) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                if (evaluated == null) {
                    PrimaryForgeButton(
                        label = tr(lang, "Check", "Verifica"),
                        onClick = {
                            val r = FeynmanEvaluator.evaluateOffline(prompt, draft, lang)
                            evaluated = r
                            onSaveFeynman(prompt.id, prompt.topicId, draft, r.band.scoreValue, r.checkpointsMetCount, r.totalCheckpoints, null)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    val ev = evaluated!!
                    Text(ev.feedbackSummary, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    PrimaryForgeButton(
                        label = tr(lang, "Continue", "Continua"),
                        onClick = { onDone(ev.band != FeynmanEvaluationBand.INCOMPLETE) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "review_continue_btn"
                    )
                }
            }
        }

        DailyReviewItemType.NUMPY_DRILL -> {
            val ex = allNumPyExercises.firstOrNull { it.id == item.refId }
            ForgeCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.BugReport, null, tint = MaterialTheme.colorScheme.primary)
                    Text(ex?.title?.let { tr(lang, it) } ?: item.title.get(lang), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text(ex?.prompt?.let { tr(lang, it) } ?: "", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedForgeButton(
                        label = tr(lang, "Skip", "Salta"),
                        onClick = { onDone(false) },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryForgeButton(
                        label = tr(lang, "Open & Fix in Lab", "Apri nel Lab"),
                        onClick = { onDone(true); onOpenNumPyExercise(item.refId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        DailyReviewItemType.DERIVATION_MINI -> {
            val deriv = DerivationCatalog.byId(item.refId)
            ForgeCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Functions, null, tint = MaterialTheme.colorScheme.primary)
                    Text(deriv?.title?.get(lang) ?: item.title.get(lang), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(6.dp))
                deriv?.goalLatex?.let { FormulaBlock(formula = it) }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedForgeButton(
                        label = tr(lang, "Later", "Dopo"),
                        onClick = { onDone(false) },
                        modifier = Modifier.weight(1f)
                    )
                    PrimaryForgeButton(
                        label = tr(lang, "Resume Derivation", "Riprendi"),
                        onClick = { onDone(true); onOpenDerivation(item.refId) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FallbackContinueCard(title: String, continueLabel: String, onDone: (Boolean) -> Unit) {
    ForgeCard {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        PrimaryForgeButton(label = continueLabel, onClick = { onDone(true) }, modifier = Modifier.fillMaxWidth())
    }
}
