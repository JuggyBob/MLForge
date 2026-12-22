package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.ai.ContentGenerationPipeline
import com.example.core.ai.ContentSchemas
import com.example.core.data.Difficulty
import com.example.core.data.SymbolMeaning
import com.example.core.data.WorkedStep
import com.example.core.localization.LText
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.CustomFlashcardEntity
import com.example.core.persistence.GeneratedExerciseEntity
import com.example.core.persistence.GeneratedFlashcardDeckEntity
import com.example.core.persistence.GeneratedLessonEntity
import com.example.core.persistence.GeneratedPathEntity
import com.example.ui.AppUiState
import com.example.ui.components.CodeBlock
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.FormulaExplanationCard
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.RichMathText
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

@Composable
fun AILearningStudioScreen(
    state: AppUiState,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onGenerateLesson: suspend (topic: String, subject: String, difficulty: String, includeNumPy: Boolean) -> Result<ContentSchemas.GeneratedLessonData>,
    onGenerateOutline: suspend (goal: String, difficulty: String, count: Int) -> Result<ContentSchemas.GeneratedPathOutline>,
    onGenerateExercises: suspend (topic: String, subject: String, difficulty: String, count: Int, includeNumPy: Boolean) -> Result<List<ContentSchemas.GeneratedExerciseData>>,
    onGenerateFlashcardDeck: suspend (topic: String, subject: String, difficulty: String, count: Int) -> Result<ContentSchemas.GeneratedFlashcardDeckData> = { _, _, _, _ -> Result.failure(IllegalStateException("Unavailable")) },
    onSaveGeneratedLesson: (GeneratedLessonEntity) -> Unit,
    onDeleteGeneratedLesson: (String) -> Unit,
    onSaveGeneratedPath: (GeneratedPathEntity) -> Unit,
    onSaveGeneratedExercises: (List<GeneratedExerciseEntity>) -> Unit,
    onSaveGeneratedFlashcardDeck: (GeneratedFlashcardDeckEntity, List<CustomFlashcardEntity>) -> Unit = { _, _ -> },
    onDeleteFlashcardDeck: (String) -> Unit = {},
    onOpenAISettings: () -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val scope = rememberCoroutineScope()
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) } // 0=Lesson, 1=Path, 2=Exercises, 3=Flashcards, 4=Library
    var topic by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Linear Algebra") }
    var diff by remember { mutableStateOf(Difficulty.BEGINNER) }
    var includeNumPy by remember { mutableStateOf(true) }
    var count by remember { mutableIntStateOf(3) }
    var cardCount by remember { mutableIntStateOf(8) }
    var loading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var savedMsg by remember { mutableStateOf<String?>(null) }

    var previewLesson by remember { mutableStateOf<ContentSchemas.GeneratedLessonData?>(null) }
    var previewOutline by remember { mutableStateOf<ContentSchemas.GeneratedPathOutline?>(null) }
    var previewExercises by remember { mutableStateOf<List<ContentSchemas.GeneratedExerciseData>?>(null) }
    var previewDeck by remember { mutableStateOf<ContentSchemas.GeneratedFlashcardDeckData?>(null) }
    var viewingStoredLesson by remember { mutableStateOf<GeneratedLessonEntity?>(null) }

    BackHandler(enabled = viewingStoredLesson != null || true) {
        if (viewingStoredLesson != null) viewingStoredLesson = null else onBack()
    }

    viewingStoredLesson?.let { stored ->
        val parsed = remember(stored.payloadJson) {
            ContentGenerationPipeline.parseAndValidateLesson(stored.payloadJson).getOrNull()
        }
        Column(Modifier.fillMaxSize()) {
            ForgeTopBar(
                title = stored.title,
                subtitle = tr(lang, "AI-Generated Lesson · Local", "Lezione Generata IA · Locale"),
                onBack = { viewingStoredLesson = null },
                language = lang,
                onLanguageClick = onLanguageClick
            )
            if (parsed != null) {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        ForgeCard {
                            Text(parsed.summary, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(6.dp))
                            RichMathText(parsed.intuition, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (!parsed.formula.isNullOrBlank()) {
                        item {
                            FormulaExplanationCard(
                                language = lang,
                                formula = parsed.formula,
                                intuitionText = parsed.formulaIntuition,
                                symbols = parsed.symbols.map { SymbolMeaning(it.symbol, LText(it.meaning, it.meaning)) },
                                workedSteps = parsed.workedSteps.map { WorkedStep(it.math, LText(it.explanation, it.explanation)) },
                                interpretation = parsed.interpretation
                            )
                        }
                    }
                    parsed.numpyCode?.let { code -> item { CodeBlock(code) } }
                }
            }
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "AI Learning Studio", "Studio IA"),
            subtitle = tr(lang, "Preview & validate before saving locally", "Anteprima e verifica prima del salvataggio"),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
            SelectablePill(tr(lang, "Lesson", "Lezione"), tab == 0, { tab = 0; errorMsg = null; savedMsg = null })
            SelectablePill(tr(lang, "Path", "Percorso"), tab == 1, { tab = 1; errorMsg = null; savedMsg = null })
            SelectablePill(tr(lang, "Exercises", "Esercizi"), tab == 2, { tab = 2; errorMsg = null; savedMsg = null })
            SelectablePill(tr(lang, "Flashcards", "Flashcard"), tab == 3, { tab = 3; errorMsg = null; savedMsg = null })
            val libCount = state.generatedLessons.size + state.generatedPaths.size + state.flashcardDecks.size
            SelectablePill(trFmt(lang, "Library ({0})", "Libreria ({0})", libCount), tab == 4, { tab = 4 })
        }

        if (!state.prefs.aiPermissions.aiEnabled && tab != 4) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = ClassColorB.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ClassColorB.copy(alpha = 0.45f))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        tr(lang, "Enable AI in Settings to generate new content.", "Attiva l'IA nelle Impostazioni per generare contenuti."),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(tr(lang, "Open", "Apri"), onClick = onOpenAISettings)
                }
            }
        }

        if (loading) ForgeWavyLoadingBar(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp))

        errorMsg?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = ClassColorB, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }
        savedMsg?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = SemanticSuccess, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        LazyColumn(
            modifier = Modifier.weight(1f).imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (tab != 4) {
                item {
                    ForgeCard {
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = {
                                Text(
                                    when (tab) {
                                        1 -> tr(lang, "Your learning goal", "Il tuo obiettivo di studio")
                                        else -> tr(lang, "Topic (e.g., Eigenvalues in PCA)", "Argomento (es. Autovalori nella PCA)")
                                    }
                                )
                            },
                            singleLine = false,
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("studio_topic_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        if (tab != 1) {
                            Text(tr(lang, "Subject", "Materia"), style = MaterialTheme.typography.labelMedium)
                            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                                listOf("Linear Algebra", "Calculus", "Statistics", "Python / NumPy", "Machine Learning", "Neural Networks", "Transformers").forEach { s ->
                                    SelectablePill(s, subject == s, { subject = s })
                                }
                            }
                        }
                        Text(tr(lang, "Difficulty", "Difficoltà"), style = MaterialTheme.typography.labelMedium)
                        HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                            Difficulty.entries.forEach { d ->
                                SelectablePill(d.label.get(lang), diff == d, { diff = d })
                            }
                        }
                        if (tab == 0 || tab == 2) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = includeNumPy, onCheckedChange = { includeNumPy = it })
                                Text(tr(lang, "Include Python / NumPy workbook examples", "Includi esempi Python / NumPy"), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (tab == 1 || tab == 2) {
                            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                                val options = if (tab == 1) listOf(4, 6, 8) else listOf(2, 3, 5)
                                options.forEach { n ->
                                    SelectablePill("$n ${tr(lang, "items", "elementi")}", count == n, { count = n })
                                }
                            }
                        }
                        if (tab == 3) {
                            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                                listOf(6, 8, 12, 16).forEach { n ->
                                    SelectablePill("$n ${tr(lang, "cards", "carte")}", cardCount == n, { cardCount = n })
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Generate Preview", "Genera Anteprima"),
                            icon = Icons.Default.AutoAwesome,
                            enabled = !loading && topic.isNotBlank() && state.prefs.aiPermissions.aiEnabled,
                            onClick = {
                                loading = true; errorMsg = null; savedMsg = null
                                scope.launch {
                                    when (tab) {
                                        0 -> onGenerateLesson(topic.trim(), subject, diff.name, includeNumPy)
                                            .onSuccess { previewLesson = it }
                                            .onFailure { errorMsg = it.message }
                                        1 -> onGenerateOutline(topic.trim(), diff.name, count)
                                            .onSuccess { previewOutline = it }
                                            .onFailure { errorMsg = it.message }
                                        2 -> onGenerateExercises(topic.trim(), subject, diff.name, count, includeNumPy)
                                            .onSuccess { previewExercises = it }
                                            .onFailure { errorMsg = it.message }
                                        3 -> onGenerateFlashcardDeck(topic.trim(), subject, diff.name, cardCount)
                                            .onSuccess { previewDeck = it }
                                            .onFailure { errorMsg = it.message }
                                    }
                                    loading = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "studio_generate_btn"
                        )
                    }
                }
            }

            // Previews (Require explicit user approval before saving!)
            if (tab == 0 && previewLesson != null) {
                val p = previewLesson!!
                item {
                    ForgeCard(highlighted = true) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (p.mathValidated) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (p.mathValidated) SemanticSuccess else ClassColorB,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(p.validationNote, style = MaterialTheme.typography.labelSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(p.title, style = MaterialTheme.typography.titleLarge)
                        Text(p.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        RichMathText(p.intuition, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Approve & Save Locally", "Approva e Salva"),
                            onClick = {
                                onSaveGeneratedLesson(
                                    GeneratedLessonEntity(
                                        lessonId = "ai_lesson_${UUID.randomUUID().toString().take(8)}",
                                        title = p.title,
                                        subject = p.subject,
                                        difficulty = p.difficulty,
                                        language = lang.code,
                                        payloadJson = ContentGenerationPipeline.toLessonJson(p),
                                        mathValidated = p.mathValidated,
                                        validationNote = p.validationNote
                                    )
                                )
                                previewLesson = null
                                savedMsg = tr(lang, "Saved! Now visible in Learn & Prerequisite Map.", "Salvato! Visibile in Impara e Mappa.")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (tab == 1 && previewOutline != null) {
                val o = previewOutline!!
                item {
                    ForgeCard(highlighted = true) {
                        Text(o.title, style = MaterialTheme.typography.titleLarge)
                        o.modules.forEach { (mTitle, lessons) ->
                            Spacer(Modifier.height(8.dp))
                            Text(mTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            lessons.forEach { l -> Text("• ${l.title} (${trFmt(lang, "{0} min", l.estimatedMinutes)})", style = MaterialTheme.typography.bodySmall) }
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Save Learning Path Outline", "Salva Percorso"),
                            onClick = {
                                onSaveGeneratedPath(
                                    GeneratedPathEntity(
                                        pathId = "ai_path_${UUID.randomUUID().toString().take(8)}",
                                        title = o.title,
                                        goal = o.goal,
                                        difficulty = o.difficulty,
                                        language = lang.code,
                                        outlineJson = JSONObject().put("title", o.title).put("goal", o.goal).toString()
                                    )
                                )
                                previewOutline = null
                                savedMsg = tr(lang, "Learning path saved!", "Percorso salvato!")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (tab == 2 && previewExercises != null) {
                val exList = previewExercises!!
                item {
                    ForgeCard(highlighted = true) {
                        Text(trFmt(lang, "{0} validated exercises ready", "{0} esercizi pronti", exList.size), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        exList.forEach { ex ->
                            Text("• [${ex.kind}] ${ex.title}", style = MaterialTheme.typography.titleSmall)
                            Text(ex.prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Save to Exercise Bank", "Salva negli Esercizi"),
                            onClick = {
                                val entities = exList.map { ex ->
                                    GeneratedExerciseEntity(
                                        exerciseId = "ai_ex_${UUID.randomUUID().toString().take(8)}",
                                        subject = subject,
                                        difficulty = ex.difficulty,
                                        kind = ex.kind,
                                        language = lang.code,
                                        payloadJson = ContentGenerationPipeline.toExerciseJson(ex),
                                        mathValidated = ex.mathValidated,
                                        validationNote = ex.validationNote
                                    )
                                }
                                onSaveGeneratedExercises(entities)
                                previewExercises = null
                                savedMsg = trFmt(lang, "{0} exercises added to Practice!", "{0} esercizi aggiunti!", entities.size)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (tab == 3 && previewDeck != null) {
                val deck = previewDeck!!
                item {
                    ForgeCard(highlighted = true) {
                        Text(deck.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            trFmt(lang, "{0} unique cards · {1}", "{0} carte uniche · {1}", deck.cards.size, deck.difficulty),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        deck.cards.take(6).forEachIndexed { idx, c ->
                            Text("${idx + 1}. ${c.front}", style = MaterialTheme.typography.titleSmall)
                            Text(c.back, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                        }
                        if (deck.cards.size > 6) {
                            Text(
                                trFmt(lang, "+ {0} more cards", "+ altre {0} carte", deck.cards.size - 6),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryForgeButton(
                            label = tr(lang, "Save Flashcard Deck", "Salva Mazzo Flashcard"),
                            onClick = {
                                val deckId = "ai_deck_${UUID.randomUUID().toString().take(8)}"
                                val deckEntity = GeneratedFlashcardDeckEntity(
                                    deckId = deckId,
                                    title = deck.title,
                                    topic = deck.topic,
                                    difficulty = deck.difficulty,
                                    language = lang.code,
                                    cardCount = deck.cards.size
                                )
                                val cardEntities = deck.cards.mapIndexed { idx, c ->
                                    CustomFlashcardEntity(
                                        cardId = "${deckId}_c$idx",
                                        deckId = deckId,
                                        front = c.front,
                                        back = c.back,
                                        category = c.category,
                                        difficulty = c.difficulty,
                                        formula = c.formula,
                                        hint = c.hint
                                    )
                                }
                                onSaveGeneratedFlashcardDeck(deckEntity, cardEntities)
                                previewDeck = null
                                savedMsg = tr(lang, "Deck saved to Flashcards!", "Mazzo salvato nelle Flashcard!")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (tab == 4) {
                if (state.generatedLessons.isEmpty() && state.generatedPaths.isEmpty() && state.flashcardDecks.isEmpty()) {
                    item {
                        ForgeCard {
                            Text(
                                tr(
                                    lang,
                                    "No AI-generated items saved yet. Saved lessons appear in Learn & the Prerequisite Map, exercises in Practice, and decks in Flashcards.",
                                    "Nessun contenuto IA salvato. Le lezioni salvate compaiono in Impara e nella Mappa, gli esercizi in Pratica e i mazzi nelle Flashcard."
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                if (state.generatedLessons.isNotEmpty()) {
                    item {
                        Text(tr(lang, "AI-Generated Lessons", "Lezioni Generate IA"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    items(state.generatedLessons, key = { it.lessonId }) { gl ->
                        ForgeCard(onClick = { viewingStoredLesson = gl }) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("${gl.subject} · ${gl.difficulty}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(gl.title, style = MaterialTheme.typography.titleSmall)
                                }
                                IconButton(onClick = { onDeleteGeneratedLesson(gl.lessonId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = tr(lang, "Delete", "Elimina"))
                                }
                            }
                        }
                    }
                }
                if (state.flashcardDecks.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text(tr(lang, "AI Flashcard Decks", "Mazzi Flashcard IA"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    items(state.flashcardDecks, key = { it.deckId }) { dk ->
                        ForgeCard {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text("${dk.topic} · ${trFmt(lang, "{0} cards", dk.cardCount)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(dk.title, style = MaterialTheme.typography.titleSmall)
                                }
                                IconButton(onClick = { onDeleteFlashcardDeck(dk.deckId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = tr(lang, "Delete", "Elimina"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
