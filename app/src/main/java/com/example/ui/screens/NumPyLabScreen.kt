package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.Difficulty
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.numpy.NumPyCategory
import com.example.core.numpy.NumPyEvalResult
import com.example.core.numpy.NumPyExercise
import com.example.core.numpy.NumPyRunResult
import com.example.core.numpy.NumPyRuntime
import com.example.core.numpy.allNumPyExercises
import com.example.ui.AppUiState
import com.example.ui.components.CodeBlock
import com.example.ui.components.DEFAULT_NUMPY_SNIPPETS
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MotionTokens
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.PythonCodeEditor
import com.example.ui.components.SelectablePill
import com.example.ui.components.rememberPythonSyntaxPalette
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.launch

@Composable
fun NumPyLabScreen(
    state: AppUiState,
    initialCategory: NumPyCategory? = null,
    initialExerciseId: String? = null,
    onBack: () -> Unit,
    onSaveDraft: (exerciseId: String, code: String) -> Unit,
    onSaveProgress: (exerciseId: String, code: String, passed: Boolean, stdout: String?, error: String?) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    var activeExerciseId by remember(initialExerciseId) { mutableStateOf(initialExerciseId) }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var onlyUnsolved by remember { mutableStateOf(false) }

    val passedIds = state.passedNumPyIds
    val filtered = remember(selectedCategory, selectedDifficulty, onlyUnsolved, passedIds) {
        allNumPyExercises.filter { ex ->
            (selectedCategory == null || ex.category == selectedCategory) &&
                (selectedDifficulty == null || ex.difficulty == selectedDifficulty) &&
                (!onlyUnsolved || ex.id !in passedIds)
        }
    }
    val activeExercise = remember(activeExerciseId) {
        allNumPyExercises.firstOrNull { it.id == activeExerciseId }
    }

    BackHandler(enabled = activeExercise != null) {
        activeExerciseId = null
    }

    if (activeExercise != null) {
        val navList = remember(filtered, activeExercise.id) {
            if (filtered.any { it.id == activeExercise.id }) filtered else allNumPyExercises
        }
        val currentIdx = navList.indexOfFirst { it.id == activeExercise.id }.coerceAtLeast(0)
        NumPyExerciseEditorScreen(
            exercise = activeExercise,
            exerciseIndex = currentIdx,
            exerciseTotal = navList.size,
            state = state,
            onBack = { activeExerciseId = null },
            onSaveDraft = onSaveDraft,
            onSaveProgress = onSaveProgress,
            onAskTutor = onAskTutor,
            onLanguageClick = onLanguageClick,
            onPrevExercise = if (currentIdx > 0) {
                { activeExerciseId = navList[currentIdx - 1].id }
            } else null,
            onNextExercise = if (currentIdx < navList.lastIndex) {
                { activeExerciseId = navList[currentIdx + 1].id }
            } else null
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = tr(lang, "NumPy Coding Lab", "Laboratorio NumPy"),
            subtitle = trFmt(
                lang,
                "{0}/{1} solved · Offline NumPy-subset sandbox",
                "{0}/{1} risolti · Sandbox NumPy offline",
                passedIds.size,
                allNumPyExercises.size
            ),
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ForgeProgressBar(
                progress = if (allNumPyExercises.isEmpty()) 0f else passedIds.size.toFloat() / allNumPyExercises.size,
                heightDp = 7,
                color = SemanticSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                SelectablePill(
                    tr(lang, "All", "Tutti"),
                    selectedCategory == null && !onlyUnsolved,
                    { selectedCategory = null; onlyUnsolved = false }
                )
                SelectablePill(
                    tr(lang, "Unsolved", "Da fare"),
                    onlyUnsolved,
                    { onlyUnsolved = !onlyUnsolved }
                )
                NumPyCategory.entries.forEach { cat ->
                    SelectablePill(
                        label = tr(lang, cat.labelEn, cat.labelIt),
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                    )
                }
            }
            HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp)) {
                Difficulty.entries.forEach { d ->
                    SelectablePill(
                        label = d.label.get(lang),
                        selected = selectedDifficulty == d,
                        onClick = { selectedDifficulty = if (selectedDifficulty == d) null else d }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { ex ->
                val isPassed = ex.id in passedIds
                val prog = state.numPyProgress.firstOrNull { it.exerciseId == ex.id }
                ForgeCard(
                    onClick = { activeExerciseId = ex.id },
                    highlighted = isPassed,
                    modifier = Modifier.testTag("numpy_ex_${ex.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isPassed -> Icons.Default.CheckCircle
                                ex.isBugHunt -> Icons.Default.BugReport
                                else -> Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = if (isPassed) tr(lang, "Passed", "Superato") else tr(lang, "Pending", "Da svolgere"),
                            tint = when {
                                isPassed -> SemanticSuccess
                                ex.isBugHunt -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.outline
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr(lang, ex.title), style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${tr(lang, ex.category.labelEn, ex.category.labelIt)} · ${ex.difficulty.label.get(lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ex.isBugHunt && !isPassed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                tr(lang, ex.prompt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (prog != null && prog.attempts > 0 && !isPassed) {
                                Text(
                                    trFmt(lang, "{0} attempts", "{0} tentativi", prog.attempts),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ClassColorB
                                )
                            }
                        }
                        Icon(
                            Icons.Default.Code,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumPyExerciseEditorScreen(
    exercise: NumPyExercise,
    exerciseIndex: Int,
    exerciseTotal: Int,
    state: AppUiState,
    onBack: () -> Unit,
    onSaveDraft: (String, String) -> Unit,
    onSaveProgress: (String, String, Boolean, String?, String?) -> Unit,
    onAskTutor: (ActiveScreenContext) -> Unit,
    onLanguageClick: () -> Unit,
    onPrevExercise: (() -> Unit)?,
    onNextExercise: (() -> Unit)?
) {
    val lang = state.prefs.language
    val scope = rememberCoroutineScope()
    val reducedMotion = LocalReducedMotion.current
    val expressiveMotion = LocalExpressiveMotion.current
    val syntaxPalette = rememberPythonSyntaxPalette()

    val saved = remember(exercise.id, state.numPyProgress) {
        state.numPyProgress.firstOrNull { it.exerciseId == exercise.id }
    }
    var codeValue by remember(exercise.id) {
        val initial = saved?.lastCode?.takeIf { it.isNotBlank() } ?: exercise.starterCode
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange(initial.length)))
    }
    // 0 = Problem, 1 = Code, 2 = Output
    var workspaceTab by remember(exercise.id) { mutableIntStateOf(1) }
    var running by remember { mutableStateOf(false) }
    var runResult by remember(exercise.id) { mutableStateOf<NumPyRunResult?>(null) }
    var evalResult by remember(exercise.id) { mutableStateOf<NumPyEvalResult?>(null) }
    var resultSubTab by remember(exercise.id) { mutableIntStateOf(0) } // 0=Tests, 1=Stdout, 2=Shapes
    var revealedHints by remember(exercise.id) { mutableIntStateOf(0) }
    var showSolution by remember(exercise.id) { mutableStateOf(false) }

    val snippetBar = remember(exercise.numpyFunctions) {
        val custom = exercise.numpyFunctions
            .map { it.trim() }
            .filter { it.isNotBlank() && it.length <= 20 }
            .distinct()
            .take(5)
        (custom + DEFAULT_NUMPY_SNIPPETS).distinct()
    }

    LaunchedEffect(codeValue.text) {
        if (codeValue.text != exercise.starterCode) {
            onSaveDraft(exercise.id, codeValue.text)
        }
    }

    val isPassed = exercise.id in state.passedNumPyIds || evalResult?.allPassed == true

    fun triggerRun() {
        if (running) return
        running = true
        val snapshot = codeValue.text
        scope.launch {
            val r = NumPyRuntime.runAsync(snapshot)
            runResult = r
            resultSubTab = 1
            workspaceTab = 2
            running = false
        }
    }

    fun triggerEvaluate() {
        if (running) return
        running = true
        val snapshot = codeValue.text
        scope.launch {
            val ev = NumPyRuntime.evaluateAsync(snapshot, exercise.testCases)
            evalResult = ev
            runResult = ev.runResult
            resultSubTab = 0
            workspaceTab = 2
            onSaveProgress(
                exercise.id,
                snapshot,
                ev.allPassed,
                ev.runResult.stdout.ifBlank { null },
                ev.runResult.errorMessage
            )
            running = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        ForgeTopBar(
            title = tr(lang, exercise.title),
            subtitle = "${tr(lang, exercise.category.labelEn, exercise.category.labelIt)} · ${exercise.difficulty.label.get(lang)} · ${exerciseIndex + 1}/$exerciseTotal",
            onBack = onBack,
            language = lang,
            onLanguageClick = onLanguageClick,
            actions = {
                if (onPrevExercise != null) {
                    IconButton(onClick = onPrevExercise, modifier = Modifier.testTag("numpy_prev_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr(lang, "Previous exercise", "Esercizio precedente"),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (onNextExercise != null) {
                    IconButton(onClick = onNextExercise, modifier = Modifier.testTag("numpy_next_btn")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = tr(lang, "Next exercise", "Prossimo esercizio"),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        onAskTutor(
                            ActiveScreenContext.ExerciseContext(
                                exerciseId = exercise.id,
                                title = exercise.title,
                                question = "${exercise.prompt}\n\nStudent code:\n${codeValue.text}",
                                isCodingWorkbook = true,
                                difficulty = exercise.difficulty.label.get(lang),
                                objective = "Python / NumPy"
                            )
                        )
                    },
                    modifier = Modifier.testTag("numpy_ask_tutor_btn")
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = tr(lang, "Ask AI Tutor", "Chiedi al Tutor IA"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        if (running) {
            ForgeWavyLoadingBar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            )
        }

        // Workspace tabs: Problem | Code | Output
        val outputBadge = when {
            evalResult?.allPassed == true -> " ✓"
            runResult?.ok == false -> " !"
            evalResult != null -> " ${evalResult!!.testResults.count { it.passed }}/${evalResult!!.testResults.size}"
            else -> ""
        }
        PrimaryTabRow(
            selectedTabIndex = workspaceTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = workspaceTab == 0,
                onClick = { workspaceTab = 0 },
                modifier = Modifier.testTag("numpy_tab_problem"),
                text = {
                    Text(
                        if (exercise.isBugHunt) "${tr(lang, "Problem", "Problema")} •" else tr(lang, "Problem", "Problema"),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
            Tab(
                selected = workspaceTab == 1,
                onClick = { workspaceTab = 1 },
                modifier = Modifier.testTag("numpy_tab_code"),
                text = { Text(tr(lang, "Code", "Codice"), maxLines = 1) }
            )
            Tab(
                selected = workspaceTab == 2,
                onClick = { workspaceTab = 2 },
                modifier = Modifier.testTag("numpy_tab_output"),
                text = {
                    Text(
                        "${tr(lang, "Output", "Output")}$outputBadge",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }

        AnimatedContent(
            targetState = workspaceTab,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else if (expressiveMotion) {
                    val forward = targetState >= initialState
                    val slideIn = slideInHorizontally(tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing)) { w ->
                        if (forward) w / 12 else -w / 12
                    }
                    val slideOut = slideOutHorizontally(tween(MotionTokens.QUICK_MS, easing = MotionTokens.StandardEasing)) { w ->
                        if (forward) -w / 14 else w / 14
                    }
                    (fadeIn(tween(MotionTokens.STANDARD_MS)) + slideIn) togetherWith
                        (fadeOut(tween(MotionTokens.QUICK_MS)) + slideOut)
                } else {
                    fadeIn(tween(MotionTokens.QUICK_MS)) togetherWith fadeOut(tween(MotionTokens.QUICK_MS))
                }
            },
            label = "numpy_workspace_tab"
        ) { tab ->
            when (tab) {
                0 -> ProblemTabContent(
                    exercise = exercise,
                    isPassed = isPassed,
                    revealedHints = revealedHints,
                    showSolution = showSolution,
                    lang = lang,
                    onRevealHint = { revealedHints++ },
                    onToggleSolution = { showSolution = !showSolution },
                    onLoadSolution = {
                        codeValue = TextFieldValue(
                            text = exercise.solutionCode,
                            selection = TextRange(exercise.solutionCode.length)
                        )
                        workspaceTab = 1
                    },
                    onStartCoding = { workspaceTab = 1 }
                )
                1 -> LazyColumn(
                    modifier = Modifier.fillMaxSize().testTag("numpy_code_column"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Compact problem reminder strip directly above editor
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (exercise.isBugHunt) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            onClick = { workspaceTab = 0 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (exercise.isBugHunt) Icons.Default.BugReport else Icons.Default.Code,
                                    contentDescription = null,
                                    tint = if (exercise.isBugHunt) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (exercise.isBugHunt && exercise.bugSymptom.isNotBlank()) tr(lang, exercise.bugSymptom) else tr(lang, exercise.prompt),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isPassed) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = tr(lang, "Passed", "Superato"),
                                        tint = SemanticSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        PythonCodeEditor(
                            value = codeValue,
                            onValueChange = { codeValue = it },
                            language = lang,
                            errorLine = runResult?.takeIf { !it.ok }?.errorLine,
                            quickSnippets = snippetBar,
                            minHeightDp = 150,
                            maxHeightDp = 320,
                            onReset = {
                                codeValue = TextFieldValue(
                                    text = exercise.starterCode,
                                    selection = TextRange(exercise.starterCode.length)
                                )
                                runResult = null
                                evalResult = null
                            }
                        )
                    }

                    if (runResult?.ok == false) {
                        item {
                            ErrorBannerCard(
                                lang = lang,
                                errorType = runResult?.errorType ?: "Error",
                                errorLine = runResult?.errorLine,
                                errorMessage = runResult?.errorMessage.orEmpty()
                            )
                        }
                    }
                }
                else -> OutputTabContent(
                    exercise = exercise,
                    runResult = runResult,
                    evalResult = evalResult,
                    resultSubTab = resultSubTab,
                    syntaxBg = syntaxPalette.background,
                    syntaxFg = syntaxPalette.base,
                    lang = lang,
                    onSelectSubTab = { resultSubTab = it },
                    onBackToCode = { workspaceTab = 1 },
                    onRun = ::triggerRun,
                    onEvaluate = ::triggerEvaluate,
                    onNextExercise = onNextExercise
                )
            }
        }

        // Persistent bottom execution bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedForgeButton(
                        label = tr(lang, "Run", "Esegui"),
                        icon = Icons.Default.PlayArrow,
                        enabled = !running,
                        onClick = ::triggerRun,
                        modifier = Modifier.weight(1f),
                        testTag = "numpy_run_btn"
                    )
                    PrimaryForgeButton(
                        label = tr(lang, "Evaluate", "Verifica"),
                        icon = Icons.Default.TaskAlt,
                        enabled = !running,
                        onClick = ::triggerEvaluate,
                        modifier = Modifier.weight(1f),
                        testTag = "numpy_eval_btn"
                    )
                }
            }
        }
    }
}

@Composable
private fun ProblemTabContent(
    exercise: NumPyExercise,
    isPassed: Boolean,
    revealedHints: Int,
    showSolution: Boolean,
    lang: com.example.core.localization.AppLanguage,
    onRevealHint: () -> Unit,
    onToggleSolution: () -> Unit,
    onLoadSolution: () -> Unit,
    onStartCoding: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("numpy_problem_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeCard(highlighted = isPassed) {
                if (exercise.isBugHunt) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                tr(lang, "BUG HUNT · SYMPTOM", "CACCIA AL BUG · SINTOMO"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(tr(lang, exercise.bugSymptom), style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${tr(lang, "Target", "Obiettivo")}: ${tr(lang, exercise.expectedBehavior)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SemanticSuccess
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                Text(tr(lang, exercise.prompt), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "${tr(lang, "Math concept", "Concetto matematico")}: ${tr(lang, exercise.mathConcept)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "${tr(lang, "ML connection", "Collegamento ML")}: ${tr(lang, exercise.mlConnection)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (exercise.numpyFunctions.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        tr(lang, "Recommended NumPy APIs", "API NumPy consigliate"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    HorizontalOptionRow(contentPadding = PaddingValues(vertical = 2.dp), spacing = 6) {
                        exercise.numpyFunctions.forEach { fn ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    fn,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    trFmt(
                        lang,
                        "Automated evaluation: {0} test case(s)",
                        "Valutazione automatica: {0} test",
                        exercise.testCases.size
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(10.dp))
                PrimaryForgeButton(
                    label = tr(lang, "Open Code Editor", "Apri Editor Codice"),
                    icon = Icons.Default.Code,
                    onClick = onStartCoding,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(tr(lang, "Hints & Solution", "Suggerimenti e Soluzione"), style = MaterialTheme.typography.titleSmall)
                    }
                    if (revealedHints < exercise.hints.size) {
                        TextButton(onClick = onRevealHint) {
                            Text(trFmt(lang, "Hint ({0}/{1})", "Aiuto ({0}/{1})", revealedHints, exercise.hints.size))
                        }
                    }
                }
                repeat(revealedHints) { i ->
                    Text("• ${tr(lang, exercise.hints[i])}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 3.dp))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedForgeButton(
                    label = if (showSolution) tr(lang, "Hide Solution", "Nascondi soluzione") else tr(lang, "Show Reference Solution", "Mostra soluzione"),
                    onClick = onToggleSolution,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "numpy_show_solution_btn"
                )
                AnimatedVisibility(visible = showSolution) {
                    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CodeBlock(exercise.solutionCode)
                        Text(tr(lang, exercise.explanation), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedForgeButton(
                            label = tr(lang, "Load into editor", "Carica nell'editor"),
                            onClick = onLoadSolution,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "numpy_load_solution_btn"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OutputTabContent(
    exercise: NumPyExercise,
    runResult: NumPyRunResult?,
    evalResult: NumPyEvalResult?,
    resultSubTab: Int,
    syntaxBg: androidx.compose.ui.graphics.Color,
    syntaxFg: androidx.compose.ui.graphics.Color,
    lang: com.example.core.localization.AppLanguage,
    onSelectSubTab: (Int) -> Unit,
    onBackToCode: () -> Unit,
    onRun: () -> Unit,
    onEvaluate: () -> Unit,
    onNextExercise: (() -> Unit)?
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (runResult == null && evalResult == null) {
            item {
                ForgeCard {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Terminal,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            tr(lang, "No output yet", "Nessun output ancora"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            tr(
                                lang,
                                "Run your code to inspect stdout and tensor shapes, or Evaluate to grade all automated checks.",
                                "Esegui il codice per vedere stdout e forme, oppure Verifica per controllare tutti i test."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedForgeButton(tr(lang, "Edit Code", "Modifica"), onBackToCode, icon = Icons.Default.Code)
                            PrimaryForgeButton(tr(lang, "Evaluate", "Verifica"), onEvaluate, icon = Icons.Default.TaskAlt)
                        }
                    }
                }
            }
            return@LazyColumn
        }

        if (runResult != null && !runResult.ok) {
            item {
                ErrorBannerCard(
                    lang = lang,
                    errorType = runResult.errorType ?: "Error",
                    errorLine = runResult.errorLine,
                    errorMessage = runResult.errorMessage.orEmpty()
                )
            }
        }

        item {
            ForgeCard(highlighted = evalResult?.allPassed == true) {
                HorizontalOptionRow(contentPadding = PaddingValues(bottom = 8.dp)) {
                    SelectablePill(
                        label = tr(lang, "Tests", "Test"),
                        selected = resultSubTab == 0,
                        onClick = { onSelectSubTab(0) },
                        testTag = "numpy_output_subtab_tests"
                    )
                    SelectablePill(
                        label = tr(lang, "Stdout", "Stdout"),
                        selected = resultSubTab == 1,
                        onClick = { onSelectSubTab(1) },
                        testTag = "numpy_output_subtab_stdout"
                    )
                    SelectablePill(
                        label = tr(lang, "Shapes", "Forme"),
                        selected = resultSubTab == 2,
                        onClick = { onSelectSubTab(2) },
                        testTag = "numpy_output_subtab_shapes"
                    )
                }

                when (resultSubTab) {
                    0 -> {
                        if (evalResult == null) {
                            Text(
                                tr(lang, "Tap Evaluate to run automated checks.", "Premi Verifica per eseguire i test."),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(8.dp))
                            PrimaryForgeButton(tr(lang, "Evaluate", "Verifica"), onEvaluate, Modifier.fillMaxWidth())
                        } else {
                            val passedCount = evalResult.testResults.count { it.passed }
                            val totalCount = evalResult.testResults.size
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                Icon(
                                    imageVector = if (evalResult.allPassed) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (evalResult.allPassed) SemanticSuccess else ClassColorB,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = if (evalResult.allPassed) tr(lang, "All tests passed!", "Tutti i test superati!")
                                    else trFmt(lang, "{0} of {1} tests passed", "{0} di {1} test superati", passedCount, totalCount),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (evalResult.allPassed) SemanticSuccess else ClassColorB,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            evalResult.testResults.forEach { trItem ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = (if (trItem.passed) SemanticSuccess else ClassColorB).copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, (if (trItem.passed) SemanticSuccess else ClassColorB).copy(alpha = 0.35f))
                                ) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            "${if (trItem.passed) "✓" else "✗"} ${trItem.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (trItem.passed) SemanticSuccess else ClassColorB,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (!trItem.passed) {
                                            if (trItem.errorMessage != null) {
                                                Text(trItem.errorMessage, style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                Text(
                                                    trFmt(lang, "Expected: {0}", "Atteso:   {0}", trItem.expectedText),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                                Text(
                                                    trFmt(lang, "Got:      {0}", "Ottenuto: {0}", trItem.actualText),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (evalResult.allPassed) {
                                Spacer(Modifier.height(8.dp))
                                Text(tr(lang, exercise.explanation), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (onNextExercise != null) {
                                    Spacer(Modifier.height(10.dp))
                                    PrimaryForgeButton(
                                        label = tr(lang, "Next Exercise", "Prossimo esercizio"),
                                        onClick = onNextExercise,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(8.dp))
                                OutlinedForgeButton(
                                    label = tr(lang, "Back to Code Editor", "Torna all'editor"),
                                    icon = Icons.Default.Code,
                                    onClick = onBackToCode,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    1 -> {
                        val out = runResult?.stdout.orEmpty()
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = syntaxBg,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = if (out.isBlank()) tr(lang, "(No stdout printed — check Shapes tab to inspect variables.)", "(Nessun output stampato — controlla Forme per ispezionare le variabili.)") else out,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (out.isBlank()) syntaxFg.copy(alpha = 0.65f) else syntaxFg
                                )
                            }
                        }
                    }
                    2 -> {
                        val vars = runResult?.variableSummaries.orEmpty()
                        if (vars.isEmpty()) {
                            Text(tr(lang, "No variables defined yet.", "Nessuna variabile definita."), style = MaterialTheme.typography.bodySmall)
                        } else {
                            vars.forEachIndexed { idx, v ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                v.name,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    "${v.typeLabel} ${v.shapeLabel}".trim(),
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            v.preview,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (idx < vars.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(
    lang: com.example.core.localization.AppLanguage,
    errorType: String,
    errorLine: Int?,
    errorMessage: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ClassColorB.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, ClassColorB.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = ClassColorB,
                modifier = Modifier.size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    if (errorLine != null) trFmt(lang, "{0} (line {1})", "{0} (riga {1})", errorType, errorLine) else errorType,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ClassColorB
                )
                Text(
                    errorMessage,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
