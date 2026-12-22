package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.ai.AIContextEngine
import com.example.core.ai.AIChatTurn
import com.example.core.ai.AIError
import com.example.core.ai.AIErrorCode
import com.example.core.ai.AIModelInfo
import com.example.core.ai.AIPermissions
import com.example.core.ai.AIProviderException
import com.example.core.ai.AIProviderType
import com.example.core.ai.AIRouter
import com.example.core.ai.AIStreamEvent
import com.example.core.ai.AITaskType
import com.example.core.ai.ActiveScreenContext
import com.example.core.ai.AndroidSecureKeyVault
import com.example.core.ai.ChatMessageUi
import com.example.core.ai.ChatRole
import com.example.core.ai.ContentGenerationPipeline
import com.example.core.ai.ContentSchemas
import com.example.core.ai.ConversationHelpers
import com.example.core.ai.CustomEndpointConfig
import com.example.core.ai.ImageAttachment
import com.example.core.ai.LearningProfile
import com.example.core.ai.TutorMode
import com.example.core.data.Difficulty
import com.example.core.data.allLessons
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.AIConversationEntity
import com.example.core.persistence.AIMessageEntity
import com.example.core.persistence.AppDatabase
import com.example.core.persistence.BookmarkEntity
import com.example.core.persistence.ChallengeProgressEntity
import com.example.core.persistence.ConceptMasteryEntity
import com.example.core.persistence.ConceptReinforcementEntity
import com.example.core.persistence.CustomFlashcardEntity
import com.example.core.persistence.DailyReviewStateEntity
import com.example.core.persistence.DerivationProgressEntity
import com.example.core.persistence.DiagnosticMissionProgressEntity
import com.example.core.persistence.ExerciseAttemptEntity
import com.example.core.persistence.ExerciseAttemptLogEntity
import com.example.core.persistence.ExerciseBookmarkEntity
import com.example.core.persistence.ExerciseSessionEntity
import com.example.core.persistence.ExperimentProgressEntity
import com.example.core.persistence.ExplanationDepth
import com.example.core.persistence.FeedbackStyle
import com.example.core.persistence.FeynmanAttemptEntity
import com.example.core.persistence.FlashcardProgressEntity
import com.example.core.persistence.FlashcardReviewEntity
import com.example.core.persistence.FontChoice
import com.example.core.persistence.GeneratedExerciseEntity
import com.example.core.persistence.GeneratedFlashcardDeckEntity
import com.example.core.persistence.GeneratedLessonEntity
import com.example.core.persistence.GeneratedPathEntity
import com.example.core.persistence.GlossaryPrefEntity
import com.example.core.persistence.LearningRepository
import com.example.core.persistence.LessonProgressEntity
import com.example.core.persistence.NumPyExerciseProgressEntity
import com.example.core.persistence.MLProjectEntity
import com.example.core.persistence.MLRunEntity
import com.example.core.persistence.NoteEntity
import com.example.core.persistence.PreferencesRepository
import com.example.core.persistence.ShapeDrillProgressEntity
import com.example.core.persistence.ThemeMode
import com.example.core.persistence.UserPreferences
import com.example.core.update.ApkInstallerHelper
import com.example.core.update.DownloadState
import com.example.core.update.GitHubUpdateChecker
import com.example.core.update.UpdateCheckState
import com.example.BuildConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class AppUiState(
    val prefsLoaded: Boolean = false,
    val prefs: UserPreferences = UserPreferences(),
    val lessonProgress: List<LessonProgressEntity> = emptyList(),
    val exerciseAttempts: List<ExerciseAttemptEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val experiments: List<ExperimentProgressEntity> = emptyList(),
    val flashcards: List<FlashcardProgressEntity> = emptyList(),
    val projects: List<MLProjectEntity> = emptyList(),
    val runs: List<MLRunEntity> = emptyList(),
    val challenges: List<ChallengeProgressEntity> = emptyList(),
    // v3
    val aiConversations: List<AIConversationEntity> = emptyList(),
    val aiMessages: List<AIMessageEntity> = emptyList(),
    val generatedLessons: List<GeneratedLessonEntity> = emptyList(),
    val generatedPaths: List<GeneratedPathEntity> = emptyList(),
    val generatedExercises: List<GeneratedExerciseEntity> = emptyList(),
    val conceptMastery: List<ConceptMasteryEntity> = emptyList(),
    val exerciseSessions: List<ExerciseSessionEntity> = emptyList(),
    val exerciseBookmarks: List<ExerciseBookmarkEntity> = emptyList(),
    // v4
    val flashcardDecks: List<GeneratedFlashcardDeckEntity> = emptyList(),
    val customFlashcards: List<CustomFlashcardEntity> = emptyList(),
    val flashcardReviews: List<FlashcardReviewEntity> = emptyList(),
    val attemptLogs: List<ExerciseAttemptLogEntity> = emptyList(),
    val numPyProgress: List<NumPyExerciseProgressEntity> = emptyList(),
    val glossaryPrefs: List<GlossaryPrefEntity> = emptyList(),
    // v5
    val conceptReinforcements: List<ConceptReinforcementEntity> = emptyList(),
    val dailyReviewState: DailyReviewStateEntity? = null,
    val derivationProgress: List<DerivationProgressEntity> = emptyList(),
    val shapeDrillProgress: List<ShapeDrillProgressEntity> = emptyList(),
    val feynmanAttempts: List<FeynmanAttemptEntity> = emptyList(),
    val diagnosticMissions: List<DiagnosticMissionProgressEntity> = emptyList()
) {
    val completedLessonIds: Set<String> get() = lessonProgress.filter { it.completed }.map { it.lessonId }.toSet()
    val bookmarkedIds: Set<String> get() = bookmarks.map { it.lessonId }.toSet()
    val bookmarkedExerciseIds: Set<String> get() = exerciseBookmarks.map { it.exerciseId }.toSet()
    val completedExperimentIds: Set<String> get() = experiments.filter { it.completed }.map { it.experimentId }.toSet()
    val knownFlashcardIds: Set<String> get() = flashcards.filter { it.known }.map { it.cardId }.toSet()
    val savedFlashcardIds: Set<String> get() = flashcardReviews.filter { it.saved }.map { it.cardId }.toSet()
    val completedChallengeIds: Set<String> get() = challenges.filter { it.completed }.map { it.challengeId }.toSet()
    val passedNumPyIds: Set<String> get() = numPyProgress.filter { it.passed }.map { it.exerciseId }.toSet()
    val completedDerivationIds: Set<String> get() = derivationProgress.filter { it.completed }.map { it.derivationId }.toSet()
    val solvedShapeDrillIds: Set<String> get() = shapeDrillProgress.filter { it.solved }.map { it.drillId }.toSet()
    val completedMissionIds: Set<String> get() = diagnosticMissions.filter { it.completed }.map { it.missionId }.toSet()
    val favoriteGlossaryIds: Set<String> get() = glossaryPrefs.filter { it.favorite }.map { it.termId }.toSet()
    val recentGlossaryIds: List<String> get() = glossaryPrefs.filter { it.lastViewedAt > 0L }.sortedByDescending { it.lastViewedAt }.map { it.termId }.take(12)
    val recentLessonIds: List<String> get() = lessonProgress.sortedByDescending { it.lastVisitedAt }.map { it.lessonId }.take(4)
}

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val prefsRepo = PreferencesRepository(app)
    private val db = AppDatabase.getInstance(app)
    private val learningRepo = LearningRepository(db.learningDao(), db.studioDao(), db.aiDao(), db.v4Dao(), db.v5Dao())
    val keyVault = AndroidSecureKeyVault(app)
    private val aiRouter = AIRouter(keyVault)
    private val updateChecker = GitHubUpdateChecker()

    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateCheckState: StateFlow<UpdateCheckState> = _updateCheckState.asStateFlow()

    private val _updateDownloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val updateDownloadState: StateFlow<DownloadState> = _updateDownloadState.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    @Volatile
    private var startupCheckDone = false
    private var pendingUpdateJob: Job? = null

    private val studioFlow = combine(
        learningRepo.projects,
        learningRepo.runs,
        learningRepo.challenges
    ) { p, r, c -> Triple(p, r, c) }

    private val aiDataFlow = combine(
        combine(learningRepo.aiConversations, learningRepo.aiMessages) { c, m -> c to m },
        combine(learningRepo.generatedLessons, learningRepo.generatedPaths, learningRepo.generatedExercises) { l, p, e -> Triple(l, p, e) },
        combine(learningRepo.conceptMastery, learningRepo.exerciseSessions, learningRepo.exerciseBookmarks) { m, s, b -> Triple(m, s, b) }
    ) { cm, lpe, msb -> Triple(cm, lpe, msb) }

    private val v4DataFlow = combine(
        combine(learningRepo.flashcardDecks, learningRepo.customFlashcards) { d, c -> d to c },
        combine(learningRepo.flashcardReviews, learningRepo.attemptLogs) { r, a -> r to a },
        combine(learningRepo.numPyProgress, learningRepo.glossaryPrefs) { n, g -> n to g }
    ) { dc, ra, ng -> Triple(dc, ra, ng) }

    private val v5DataFlow = combine(
        combine(learningRepo.conceptReinforcements, learningRepo.dailyReviewState) { c, d -> c to d },
        combine(learningRepo.derivationProgress, learningRepo.shapeDrillProgress) { drv, shp -> drv to shp },
        combine(learningRepo.feynmanAttempts, learningRepo.diagnosticMissions) { f, m -> f to m }
    ) { cd, ds, fm -> Triple(cd, ds, fm) }

    private val baseStateFlow = combine(
        prefsRepo.preferencesFlow,
        combine(learningRepo.lessonProgress, learningRepo.exerciseAttempts) { l, e -> l to e },
        combine(learningRepo.bookmarks, learningRepo.notes, learningRepo.experiments) { b, n, e -> Triple(b, n, e) },
        combine(learningRepo.flashcards, studioFlow) { f, s -> f to s },
        aiDataFlow
    ) { prefs, le, bne, fs, ai ->
        AppUiState(
            prefsLoaded = true,
            prefs = prefs,
            lessonProgress = le.first,
            exerciseAttempts = le.second,
            bookmarks = bne.first,
            notes = bne.second,
            experiments = bne.third,
            flashcards = fs.first,
            projects = fs.second.first,
            runs = fs.second.second,
            challenges = fs.second.third,
            aiConversations = ai.first.first,
            aiMessages = ai.first.second,
            generatedLessons = ai.second.first,
            generatedPaths = ai.second.second,
            generatedExercises = ai.second.third,
            conceptMastery = ai.third.first,
            exerciseSessions = ai.third.second,
            exerciseBookmarks = ai.third.third
        )
    }

    val uiState: StateFlow<AppUiState> = combine(baseStateFlow, v4DataFlow, v5DataFlow) { base, v4, v5 ->
        base.copy(
            flashcardDecks = v4.first.first,
            customFlashcards = v4.first.second,
            flashcardReviews = v4.second.first,
            attemptLogs = v4.second.second,
            numPyProgress = v4.third.first,
            glossaryPrefs = v4.third.second,
            conceptReinforcements = v5.first.first,
            dailyReviewState = v5.first.second,
            derivationProgress = v5.second.first,
            shapeDrillProgress = v5.second.second,
            feynmanAttempts = v5.third.first,
            diagnosticMissions = v5.third.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    // Active AI Tutor conversation session state
    private val _activeConversationId = MutableStateFlow("conv_${UUID.randomUUID().toString().take(8)}")
    val activeConversationId: StateFlow<String> = _activeConversationId.asStateFlow()

    private val _liveMessages = MutableStateFlow<List<ChatMessageUi>>(emptyList())
    val liveMessages: StateFlow<List<ChatMessageUi>> = _liveMessages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _summarizingConversationId = MutableStateFlow<String?>(null)
    val summarizingConversationId: StateFlow<String?> = _summarizingConversationId.asStateFlow()

    private var streamJob: Job? = null
    private var lastUserTurns: List<AIChatTurn> = emptyList()
    private var lastMode: TutorMode? = null
    private val manuallyRenamedConversationIds = mutableSetOf<String>()
    private val autoTitledConversationIds = mutableSetOf<String>()

    private fun resolveContextLabel(screenContext: ActiveScreenContext): String = when (screenContext) {
        is ActiveScreenContext.LessonContext -> screenContext.title
        is ActiveScreenContext.LabContext -> screenContext.title
        is ActiveScreenContext.ExerciseContext -> screenContext.title
        is ActiveScreenContext.GlossaryContext -> screenContext.term
        is ActiveScreenContext.MasteryContext -> screenContext.itemTitle
        ActiveScreenContext.General -> ""
    }

    fun newConversation() {
        stopStreaming()
        _activeConversationId.value = "conv_${UUID.randomUUID().toString().take(8)}"
        _liveMessages.value = emptyList()
    }

    fun selectConversation(conversationId: String) {
        stopStreaming()
        _activeConversationId.value = conversationId
        _liveMessages.value = uiState.value.aiMessages
            .filter { it.conversationId == conversationId }
            .sortedBy { it.timestamp }
            .map { m ->
                ChatMessageUi(
                    id = m.messageId,
                    conversationId = m.conversationId,
                    role = if (m.role == "USER") ChatRole.USER else ChatRole.ASSISTANT,
                    content = m.content,
                    timestamp = m.timestamp,
                    mode = TutorMode.entries.firstOrNull { it.id == m.modeId },
                    hasImage = m.hasImage,
                    imageWidth = m.imageWidth,
                    imageHeight = m.imageHeight,
                    providerId = m.providerId,
                    modelId = m.modelId,
                    bookmarked = m.bookmarked
                )
            }
    }

    fun stopStreaming() {
        streamJob?.cancel()
        streamJob = null
        if (_isStreaming.value) {
            _isStreaming.value = false
            _liveMessages.value = _liveMessages.value.map {
                if (it.isStreaming) it.copy(isStreaming = false) else it
            }
        }
    }

    fun sendTutorMessage(
        text: String,
        mode: TutorMode?,
        images: List<ImageAttachment>,
        screenContext: ActiveScreenContext
    ) {
        val state = uiState.value
        val convId = _activeConversationId.value
        val userMsgId = "msg_${UUID.randomUUID().toString().take(8)}"
        val assistantMsgId = "msg_${UUID.randomUUID().toString().take(8)}"

        val userMsg = ChatMessageUi(
            id = userMsgId,
            conversationId = convId,
            role = ChatRole.USER,
            content = text.ifBlank { if (images.isNotEmpty()) "[Image attached]" else "" },
            mode = mode,
            hasImage = images.isNotEmpty(),
            imageWidth = images.firstOrNull()?.width,
            imageHeight = images.firstOrNull()?.height
        )
        val placeholder = ChatMessageUi(
            id = assistantMsgId,
            conversationId = convId,
            role = ChatRole.ASSISTANT,
            content = "",
            mode = mode,
            providerId = state.prefs.activeProvider.id,
            modelId = state.prefs.activeModelId,
            isStreaming = true
        )

        val priorTurns = _liveMessages.value
            .filter { it.error == null && it.content.isNotBlank() }
            .map { AIChatTurn(it.role, it.content) }
        val newTurns = priorTurns + AIChatTurn(ChatRole.USER, text.ifBlank { "Please analyze the attached math image." }, images)
        val trimmedTurns = AIContextEngine.trimHistory(newTurns, state.prefs.aiPermissions.includeHistory)
        lastUserTurns = trimmedTurns
        lastMode = mode

        _liveMessages.value = _liveMessages.value + userMsg + placeholder

        // Persist conversation & user message locally if allowed (NO API keys!)
        if (state.prefs.aiPermissions.storeConversations) {
            viewModelScope.launch {
                val existing = uiState.value.aiConversations.firstOrNull { it.conversationId == convId }
                val fallbackTitle = ConversationHelpers.heuristicTitle(
                    userText = text,
                    hasImages = images.isNotEmpty(),
                    imageFallback = tr(state.prefs.language, "Image question", "Domanda su immagine")
                )
                val resolvedContextLabel = resolveContextLabel(screenContext).ifBlank { existing?.contextLabel.orEmpty() }
                learningRepo.upsertConversation(
                    AIConversationEntity(
                        conversationId = convId,
                        title = existing?.title ?: fallbackTitle,
                        contextType = existing?.contextType ?: (screenContext::class.simpleName ?: "GENERAL"),
                        contextId = existing?.contextId.orEmpty(),
                        contextLabel = resolvedContextLabel,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                learningRepo.upsertMessage(
                    AIMessageEntity(
                        messageId = userMsgId,
                        conversationId = convId,
                        role = "USER",
                        content = userMsg.content,
                        modeId = mode?.id,
                        hasImage = userMsg.hasImage,
                        imageWidth = userMsg.imageWidth,
                        imageHeight = userMsg.imageHeight
                    )
                )
            }
        }

        launchStream(assistantMsgId, convId, trimmedTurns, mode, screenContext)
    }

    fun regenerateLast(screenContext: ActiveScreenContext) {
        if (lastUserTurns.isEmpty()) return
        val convId = _activeConversationId.value
        val assistantMsgId = "msg_${UUID.randomUUID().toString().take(8)}"
        val list = _liveMessages.value.dropLastWhile { it.role == ChatRole.ASSISTANT }
        val placeholder = ChatMessageUi(
            id = assistantMsgId,
            conversationId = convId,
            role = ChatRole.ASSISTANT,
            content = "",
            mode = lastMode,
            providerId = uiState.value.prefs.activeProvider.id,
            modelId = uiState.value.prefs.activeModelId,
            isStreaming = true
        )
        _liveMessages.value = list + placeholder
        launchStream(assistantMsgId, convId, lastUserTurns, lastMode, screenContext)
    }

    private fun launchStream(
        assistantMsgId: String,
        convId: String,
        turns: List<AIChatTurn>,
        mode: TutorMode?,
        screenContext: ActiveScreenContext
    ) {
        stopStreaming()
        _isStreaming.value = true
        val state = uiState.value
        val ctxPreview = AIContextEngine.buildContext(
            language = state.prefs.language,
            mode = mode,
            screenContext = screenContext,
            permissions = state.prefs.aiPermissions,
            profile = state.prefs.learningProfile,
            mastery = state.conceptMastery,
            completedLessonsCount = state.completedLessonIds.size,
            totalLessonsCount = allLessons.size,
            userQuery = turns.lastOrNull()?.text.orEmpty()
        )
        streamJob = viewModelScope.launch {
            val acc = StringBuilder()
            aiRouter.streamChat(state.prefs, ctxPreview.systemPrompt, turns).collect { event ->
                when (event) {
                    is AIStreamEvent.Delta -> {
                        acc.append(event.text)
                        _liveMessages.value = _liveMessages.value.map {
                            if (it.id == assistantMsgId) it.copy(content = acc.toString(), isStreaming = true) else it
                        }
                    }
                    is AIStreamEvent.Done -> {
                        val finalText = event.fullText.ifBlank { acc.toString() }
                        _isStreaming.value = false
                        _liveMessages.value = _liveMessages.value.map {
                            if (it.id == assistantMsgId) it.copy(content = finalText, isStreaming = false, modelId = event.modelId) else it
                        }
                        if (state.prefs.aiPermissions.storeConversations && finalText.isNotBlank()) {
                            learningRepo.upsertMessage(
                                AIMessageEntity(
                                    messageId = assistantMsgId,
                                    conversationId = convId,
                                    role = "ASSISTANT",
                                    content = finalText,
                                    modeId = mode?.id,
                                    providerId = state.prefs.activeProvider.id,
                                    modelId = event.modelId
                                )
                            )
                            val firstUserText = turns.firstOrNull { it.role == ChatRole.USER }?.text.orEmpty()
                            maybeAutoTitleConversation(
                                convId = convId,
                                userText = firstUserText,
                                assistantText = finalText,
                                screenContext = screenContext,
                                prefs = state.prefs
                            )
                        }
                    }
                    is AIStreamEvent.Failed -> {
                        _isStreaming.value = false
                        _liveMessages.value = _liveMessages.value.map {
                            if (it.id == assistantMsgId) it.copy(isStreaming = false, error = event.error) else it
                        }
                    }
                }
            }
            _isStreaming.value = false
        }
    }

    private fun maybeAutoTitleConversation(
        convId: String,
        userText: String,
        assistantText: String,
        screenContext: ActiveScreenContext,
        prefs: com.example.core.persistence.UserPreferences
    ) {
        if (convId in manuallyRenamedConversationIds || convId in autoTitledConversationIds) return
        autoTitledConversationIds.add(convId)
        val completedAssistantCount = _liveMessages.value.count {
            it.conversationId == convId && it.role == ChatRole.ASSISTANT && !it.isStreaming && it.content.isNotBlank() && it.error == null
        }
        if (completedAssistantCount > 1) return

        viewModelScope.launch {
            val (sys, user) = ConversationHelpers.buildAutoTitlePrompt(userText, assistantText, prefs.language)
            val result = runCatching {
                aiRouter.generateOnce(
                    prefs = prefs,
                    systemPrompt = sys,
                    userPrompt = user,
                    jsonMode = false,
                    task = AITaskType.GENERAL_TUTOR
                )
            }.getOrNull()
            val generated = result?.getOrNull()?.text.orEmpty()
            if (generated.isBlank() || convId in manuallyRenamedConversationIds) return@launch
            val existing = uiState.value.aiConversations.firstOrNull { it.conversationId == convId } ?: return@launch
            val newTitle = ConversationHelpers.cleanGeneratedTitle(generated, existing.title)
            if (newTitle.isNotBlank() && newTitle != existing.title) {
                learningRepo.upsertConversation(
                    existing.copy(title = newTitle, updatedAt = System.currentTimeMillis())
                )
            }
        }
    }

    fun renameConversation(id: String, newTitle: String) = viewModelScope.launch {
        val trimmed = newTitle.replace(Regex("\\s+"), " ").trim().take(64)
        if (trimmed.isBlank()) return@launch
        val existing = uiState.value.aiConversations.firstOrNull { it.conversationId == id } ?: return@launch
        manuallyRenamedConversationIds.add(id)
        learningRepo.upsertConversation(
            existing.copy(title = trimmed, updatedAt = System.currentTimeMillis())
        )
    }

    fun summarizeConversationIntoNewChat(sourceConvId: String) {
        if (_summarizingConversationId.value != null) return
        _summarizingConversationId.value = sourceConvId
        viewModelScope.launch {
            try {
                val state = uiState.value
                val lang = state.prefs.language
                val sourceConv = state.aiConversations.firstOrNull { it.conversationId == sourceConvId }
                val sourceTitle = sourceConv?.title ?: tr(lang, "Conversation", "Conversazione")

                val savedMsgs = state.aiMessages
                    .filter { it.conversationId == sourceConvId }
                    .sortedBy { it.timestamp }
                    .map { it.role to it.content }
                val messagePairs = if (savedMsgs.isNotEmpty()) {
                    savedMsgs
                } else if (_activeConversationId.value == sourceConvId) {
                    _liveMessages.value
                        .filter { it.error == null && it.content.isNotBlank() }
                        .map { (if (it.role == ChatRole.USER) "USER" else "ASSISTANT") to it.content }
                } else {
                    emptyList()
                }

                val summaryText = if (messagePairs.isEmpty()) {
                    ConversationHelpers.buildOfflineSummary(sourceTitle, emptyList(), lang)
                } else {
                    val (sys, user) = ConversationHelpers.buildSummaryPrompt(sourceTitle, messagePairs, lang)
                    val aiRes = runCatching {
                        aiRouter.generateOnce(
                            prefs = state.prefs,
                            systemPrompt = sys,
                            userPrompt = user,
                            jsonMode = false,
                            task = AITaskType.GENERAL_TUTOR
                        )
                    }.getOrNull()?.getOrNull()?.text?.trim().orEmpty()
                    aiRes.ifBlank { ConversationHelpers.buildOfflineSummary(sourceTitle, messagePairs, lang) }
                }

                val newConvId = "conv_${UUID.randomUUID().toString().take(8)}"
                val summaryTitle = ConversationHelpers.cleanGeneratedTitle(
                    trFmt(lang, "Summary: {0}", "Riepilogo: {0}", sourceTitle),
                    sourceTitle
                )
                val summaryMsgId = "msg_${UUID.randomUUID().toString().take(8)}"
                val now = System.currentTimeMillis()
                autoTitledConversationIds.add(newConvId)
                manuallyRenamedConversationIds.add(newConvId)

                stopStreaming()
                _activeConversationId.value = newConvId
                _liveMessages.value = listOf(
                    ChatMessageUi(
                        id = summaryMsgId,
                        conversationId = newConvId,
                        role = ChatRole.ASSISTANT,
                        content = summaryText,
                        timestamp = now,
                        providerId = state.prefs.activeProvider.id,
                        modelId = tr(lang, "Chat summary", "Riepilogo chat")
                    )
                )
                lastUserTurns = listOf(AIChatTurn(ChatRole.USER, "Continue from summary of: $sourceTitle"))
                lastMode = null

                if (state.prefs.aiPermissions.storeConversations) {
                    learningRepo.upsertConversation(
                        AIConversationEntity(
                            conversationId = newConvId,
                            title = summaryTitle,
                            contextType = "SUMMARY",
                            contextId = sourceConvId,
                            contextLabel = sourceTitle,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                    learningRepo.upsertMessage(
                        AIMessageEntity(
                            messageId = summaryMsgId,
                            conversationId = newConvId,
                            role = "ASSISTANT",
                            content = summaryText,
                            providerId = state.prefs.activeProvider.id,
                            modelId = tr(lang, "Chat summary", "Riepilogo chat"),
                            timestamp = now
                        )
                    )
                }
            } finally {
                _summarizingConversationId.value = null
            }
        }
    }

    fun deleteConversation(id: String) = viewModelScope.launch {
        manuallyRenamedConversationIds.remove(id)
        autoTitledConversationIds.remove(id)
        learningRepo.deleteConversation(id)
        if (_activeConversationId.value == id) newConversation()
    }

    fun clearAllConversations() = viewModelScope.launch {
        manuallyRenamedConversationIds.clear()
        autoTitledConversationIds.clear()
        learningRepo.clearAllConversations()
        newConversation()
    }

    fun toggleMessageBookmark(messageId: String, bookmarked: Boolean) = viewModelScope.launch {
        _liveMessages.value = _liveMessages.value.map { if (it.id == messageId) it.copy(bookmarked = bookmarked) else it }
        learningRepo.setMessageBookmarked(messageId, bookmarked)
    }

    // Content generation actions (strictly respect allowPersonalization)
    private fun generationPersonalization(): String? {
        val prefs = uiState.value.prefs
        return if (prefs.aiPermissions.allowPersonalization) {
            AIContextEngine.personalizationSnippet(prefs.learningProfile)
        } else null
    }

    suspend fun generateLesson(topic: String, subject: String, difficulty: String, includeNumPy: Boolean): Result<ContentSchemas.GeneratedLessonData> {
        val (sys, user) = ContentGenerationPipeline.buildLessonPrompt(
            topic, subject, difficulty, uiState.value.prefs.language, includeNumPy, generationPersonalization()
        )
        val raw = aiRouter.generateOnce(uiState.value.prefs, sys, user, jsonMode = true, task = AITaskType.CONTENT_GENERATION)
        return raw.fold(
            onSuccess = { ContentGenerationPipeline.parseAndValidateLesson(it.text) },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun generateOutline(goal: String, difficulty: String, count: Int): Result<ContentSchemas.GeneratedPathOutline> {
        val (sys, user) = ContentGenerationPipeline.buildPathOutlinePrompt(
            goal, difficulty, count, uiState.value.prefs.language, generationPersonalization()
        )
        val raw = aiRouter.generateOnce(uiState.value.prefs, sys, user, jsonMode = true, task = AITaskType.CONTENT_GENERATION)
        return raw.fold(
            onSuccess = { ContentGenerationPipeline.parseAndValidateOutline(it.text) },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun generateExercises(topic: String, subject: String, difficulty: String, count: Int, includeNumPy: Boolean): Result<List<ContentSchemas.GeneratedExerciseData>> {
        val (sys, user) = ContentGenerationPipeline.buildExercisesPrompt(
            topic, subject, difficulty, count, includeNumPy, uiState.value.prefs.language, generationPersonalization()
        )
        val raw = aiRouter.generateOnce(uiState.value.prefs, sys, user, jsonMode = true, task = AITaskType.CONTENT_GENERATION)
        return raw.fold(
            onSuccess = { ContentGenerationPipeline.parseAndValidateExercises(it.text) },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun generateFlashcardDeck(topic: String, subject: String, difficulty: String, cardCount: Int): Result<ContentSchemas.GeneratedFlashcardDeckData> {
        val (sys, user) = ContentGenerationPipeline.buildFlashcardDeckPrompt(
            topic, subject, difficulty, cardCount, uiState.value.prefs.language, generationPersonalization()
        )
        val raw = aiRouter.generateOnce(uiState.value.prefs, sys, user, jsonMode = true, task = AITaskType.CONTENT_GENERATION)
        return raw.fold(
            onSuccess = { ContentGenerationPipeline.parseAndValidateFlashcardDeck(it.text) },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun testProviderConnection(
        provider: AIProviderType,
        modelId: String,
        baseUrl: String,
        apiKeyInput: String
    ): Result<String> {
        val key = apiKeyInput.ifBlank { keyVault.getKey(provider).orEmpty() }
        val custom = uiState.value.prefs.customEndpoint
        return aiRouter.testConnection(
            provider = provider,
            modelId = modelId,
            baseUrl = baseUrl,
            apiKey = key,
            allowInsecureHttp = custom.allowInsecureHttp,
            extraHeaderName = if (provider == AIProviderType.CUSTOM_OPENAI) custom.extraHeaderName else "",
            extraHeaderValue = if (provider == AIProviderType.CUSTOM_OPENAI) custom.extraHeaderValue else ""
        )
    }

    suspend fun fetchModelsForProvider(
        provider: AIProviderType,
        baseUrl: String,
        apiKeyInput: String
    ): Result<List<AIModelInfo>> {
        val key = apiKeyInput.ifBlank { keyVault.getKey(provider).orEmpty() }
        val custom = uiState.value.prefs.customEndpoint
        val result = aiRouter.listModels(
            provider = provider,
            baseUrl = baseUrl,
            apiKey = key,
            allowInsecureHttp = custom.allowInsecureHttp,
            extraHeaderName = if (provider == AIProviderType.CUSTOM_OPENAI) custom.extraHeaderName else "",
            extraHeaderValue = if (provider == AIProviderType.CUSTOM_OPENAI) custom.extraHeaderValue else ""
        )
        result.getOrNull()?.let { models ->
            if (models.isNotEmpty()) {
                prefsRepo.saveCachedModels(provider, models)
            }
        }
        return result
    }

    // Generated content CRUD
    fun saveGeneratedLesson(e: GeneratedLessonEntity) = viewModelScope.launch { learningRepo.upsertGeneratedLesson(e) }
    fun deleteGeneratedLesson(id: String) = viewModelScope.launch { learningRepo.deleteGeneratedLesson(id) }
    fun saveGeneratedPath(p: GeneratedPathEntity) = viewModelScope.launch { learningRepo.upsertGeneratedPath(p) }
    fun saveGeneratedExercises(list: List<GeneratedExerciseEntity>) = viewModelScope.launch {
        list.forEach { learningRepo.upsertGeneratedExercise(it) }
    }
    fun saveGeneratedFlashcardDeck(deck: GeneratedFlashcardDeckEntity, cards: List<CustomFlashcardEntity>) =
        viewModelScope.launch { learningRepo.saveGeneratedFlashcardDeck(deck, cards) }
    fun deleteFlashcardDeck(deckId: String) = viewModelScope.launch { learningRepo.deleteFlashcardDeck(deckId) }
    fun clearGeneratedContent() = viewModelScope.launch { learningRepo.clearGeneratedContent() }

    // Preferences
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    fun setAccentHex(hex: String) = viewModelScope.launch { prefsRepo.setAccentHex(hex) }
    fun setFontChoice(font: FontChoice) = viewModelScope.launch { prefsRepo.setFontChoice(font) }
    fun setFontScale(scale: Float) = viewModelScope.launch { prefsRepo.setFontScale(scale) }
    fun setReducedMotion(enabled: Boolean) = viewModelScope.launch { prefsRepo.setReducedMotion(enabled) }
    fun setExpressiveAnimations(enabled: Boolean) = viewModelScope.launch { prefsRepo.setExpressiveAnimations(enabled) }
    fun setLiquidGlassNavBar(enabled: Boolean) = viewModelScope.launch { prefsRepo.setLiquidGlassNavBar(enabled) }
    fun setLiquidGlassTransparency(transparency: Float) = viewModelScope.launch { prefsRepo.setLiquidGlassTransparency(transparency) }
    fun setOnboardingCompleted(completed: Boolean = true) = viewModelScope.launch { prefsRepo.setOnboardingCompleted(completed) }
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(lang) }
    fun setShowDerivations(show: Boolean) = viewModelScope.launch { prefsRepo.setShowDerivations(show) }
    fun setEnableHints(enabled: Boolean) = viewModelScope.launch { prefsRepo.setEnableHints(enabled) }
    fun setDefaultDifficulty(d: Difficulty) = viewModelScope.launch { prefsRepo.setDefaultDifficulty(d) }
    fun setExplanationDepth(d: ExplanationDepth) = viewModelScope.launch { prefsRepo.setExplanationDepth(d) }
    fun setFeedbackStyle(f: FeedbackStyle) = viewModelScope.launch { prefsRepo.setFeedbackStyle(f) }
    fun setAutoScrollNext(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAutoScrollNext(enabled) }
    fun setSessionLength(len: Int) = viewModelScope.launch { prefsRepo.setSessionLength(len) }
    fun setShowWorkedAuto(show: Boolean) = viewModelScope.launch { prefsRepo.setShowWorkedAuto(show) }
    fun setNumericTolerance(tol: Float) = viewModelScope.launch { prefsRepo.setNumericTolerance(tol) }

    fun setActiveProvider(provider: AIProviderType, modelId: String = provider.defaultModel) = viewModelScope.launch {
        prefsRepo.setActiveProvider(provider, modelId)
    }
    fun setCustomEndpoint(cfg: CustomEndpointConfig) = viewModelScope.launch { prefsRepo.setCustomEndpoint(cfg) }
    fun setAIPermissions(p: AIPermissions) = viewModelScope.launch { prefsRepo.setAIPermissions(p) }
    fun setLearningProfile(prof: LearningProfile) = viewModelScope.launch { prefsRepo.setLearningProfile(prof) }
    fun acceptPrivacyAndEnableAI() = viewModelScope.launch {
        prefsRepo.setAIPermissions(uiState.value.prefs.aiPermissions.copy(aiEnabled = true, privacyNoticeAccepted = true))
    }

    fun resetSettings() = viewModelScope.launch { prefsRepo.resetDefaults() }

    // Learning progress
    fun markLessonVisited(id: String) = viewModelScope.launch { learningRepo.markLessonVisited(id) }
    fun setLessonCompleted(id: String, completed: Boolean) = viewModelScope.launch { learningRepo.setLessonCompleted(id, completed) }
    fun setLessonCheckPassed(id: String, passed: Boolean) = viewModelScope.launch { learningRepo.setLessonCheckPassed(id, passed) }
    fun recordExerciseAttempt(
        id: String,
        correct: Boolean,
        topicId: String? = null,
        topicLabel: String? = null,
        difficulty: String = "BEGINNER",
        hintsUsed: Int = 0,
        answerPreview: String = ""
    ) = viewModelScope.launch {
        learningRepo.recordExerciseAttempt(id, correct, topicId, topicLabel, difficulty, hintsUsed, answerPreview)
    }
    fun toggleBookmark(id: String) = viewModelScope.launch {
        learningRepo.toggleBookmark(id, id in uiState.value.bookmarkedIds)
    }
    fun toggleExerciseBookmark(id: String) = viewModelScope.launch {
        learningRepo.toggleExerciseBookmark(id, id in uiState.value.bookmarkedExerciseIds)
    }
    fun saveNote(lessonId: String, text: String) = viewModelScope.launch { learningRepo.saveNote(lessonId, text) }
    fun setExperimentCompleted(id: String, done: Boolean) = viewModelScope.launch { learningRepo.setExperimentCompleted(id, done) }
    fun setFlashcardKnown(id: String, known: Boolean) = viewModelScope.launch { learningRepo.setFlashcardKnown(id, known) }
    fun rateFlashcard(id: String, rating: String) = viewModelScope.launch { learningRepo.rateFlashcard(id, rating) }
    fun toggleFlashcardSaved(id: String) = viewModelScope.launch { learningRepo.toggleFlashcardSaved(id) }
    fun saveNumPyProgress(exerciseId: String, code: String, passed: Boolean, hintsUsed: Int, lastError: String = "") =
        viewModelScope.launch { learningRepo.saveNumPyProgress(exerciseId, code, passed, hintsUsed, lastError) }
    fun saveNumPyDraft(exerciseId: String, code: String) =
        viewModelScope.launch { learningRepo.saveNumPyDraft(exerciseId, code) }
    fun toggleGlossaryFavorite(termId: String) = viewModelScope.launch { learningRepo.toggleGlossaryFavorite(termId) }
    fun markGlossaryViewed(termId: String) = viewModelScope.launch { learningRepo.markGlossaryViewed(termId) }

    // v5 Mastery Systems
    fun recordConceptReinforcementResult(lessonId: String, topicLabel: String, correct: Boolean, questionIndex: Int) =
        viewModelScope.launch { learningRepo.recordConceptReinforcementResult(lessonId, topicLabel, correct, questionIndex) }

    fun saveDailyReviewState(state: DailyReviewStateEntity) =
        viewModelScope.launch { learningRepo.saveDailyReviewState(state) }

    fun recordDerivationProgress(
        derivationId: String,
        completed: Boolean,
        currentStep: Int,
        mistakesDelta: Int,
        hintsDelta: Int,
        topicId: String,
        topicLabel: String
    ) = viewModelScope.launch {
        learningRepo.recordDerivationProgress(derivationId, completed, currentStep, mistakesDelta, hintsDelta, topicId, topicLabel)
    }

    fun recordShapeDrillResult(drillId: String, correct: Boolean, topicId: String, topicLabel: String) =
        viewModelScope.launch { learningRepo.recordShapeDrillResult(drillId, correct, topicId, topicLabel) }

    fun saveFeynmanAttempt(
        promptId: String,
        response: String,
        coveredCount: Int,
        totalCheckpoints: Int,
        confidenceBand: String,
        aiFeedback: String,
        topicId: String,
        topicLabel: String
    ) = viewModelScope.launch {
        learningRepo.saveFeynmanAttempt(promptId, response, coveredCount, totalCheckpoints, confidenceBand, aiFeedback, topicId, topicLabel)
    }

    suspend fun evaluateFeynmanWithAI(
        promptQuestion: String,
        learnerResponse: String,
        checkpoints: List<String>,
        lessonContextTitle: String
    ): Result<String> {
        val prefs = uiState.value.prefs
        val sys = buildString {
            appendLine("You are an ML Forge educator evaluating a student's concise Feynman explanation.")
            appendLine("Respond in ${prefs.language.englishName} using structured headings:")
            appendLine("1. What you understood well")
            appendLine("2. Missing conceptual elements")
            appendLine("3. Potential misconceptions or imprecisions")
            appendLine("4. Targeted explanation")
            appendLine("5. Suggested crisp 2-3 sentence answer")
            appendLine("6. Concepts to revisit")
            appendLine("Do not reward length; value precision and intuition.")
            if (prefs.aiPermissions.allowPersonalization) {
                appendLine(AIContextEngine.personalizationSnippet(prefs.learningProfile))
            }
        }
        val user = buildString {
            appendLine("Concept Context: $lessonContextTitle")
            appendLine("Prompt: $promptQuestion")
            appendLine("Expected Conceptual Checkpoints:")
            checkpoints.forEach { appendLine("- $it") }
            appendLine()
            appendLine("Learner's Explanation:")
            appendLine(learnerResponse)
        }
        return aiRouter.generateOnce(prefs, sys, user, jsonMode = false, task = AITaskType.GENERAL_TUTOR)
            .map { it.text }
    }

    fun recordDiagnosticMission(
        missionId: String,
        completed: Boolean,
        score: Int,
        chosenFixId: String,
        topicId: String,
        topicLabel: String
    ) = viewModelScope.launch {
        learningRepo.recordDiagnosticMission(missionId, completed, score, chosenFixId, topicId, topicLabel)
    }

    // Studio & Challenges
    fun upsertProject(project: MLProjectEntity) = viewModelScope.launch { learningRepo.upsertProject(project) }
    fun deleteProject(projectId: String) = viewModelScope.launch { learningRepo.deleteProject(projectId) }
    fun clearAllProjects() = viewModelScope.launch { learningRepo.clearAllProjects() }
    fun recordRun(run: MLRunEntity) = viewModelScope.launch { learningRepo.recordRun(run) }
    fun recordChallengeResult(id: String, completed: Boolean, score: Double) = viewModelScope.launch {
        learningRepo.recordChallengeResult(id, completed, score)
    }

    fun resetAllProgress() = viewModelScope.launch { learningRepo.resetAllProgress() }
    fun clearBookmarks() = viewModelScope.launch { learningRepo.clearAllBookmarks() }
    fun clearNotes() = viewModelScope.launch { learningRepo.clearAllNotes() }
    fun clearMastery() = viewModelScope.launch { learningRepo.clearMastery() }

    suspend fun exportBackupJson(): String = learningRepo.exportBackupJson(uiState.value.prefs)
    suspend fun exportNotesText(): String = learningRepo.exportNotesText()

    suspend fun importBackupJson(json: String): Result<Boolean> {
        val res = learningRepo.importBackupJson(json)
        if (res.isSuccess) {
            res.getOrNull()?.let { prefsRepo.applyAll(it) }
            return Result.success(true)
        }
        return Result.failure(res.exceptionOrNull() ?: IllegalArgumentException("Invalid backup"))
    }

    // ---- GitHub App Updates ----
    fun setAutoCheckUpdates(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setAutoCheckUpdates(enabled)
    }

    fun triggerStartupUpdateCheckIfEnabled() {
        if (startupCheckDone) return
        val prefs = uiState.value.prefs
        if (!prefs.autoCheckUpdates) return
        startupCheckDone = true
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean) {
        if (_updateCheckState.value is UpdateCheckState.Checking) return
        val prefs = uiState.value.prefs
        _updateCheckState.value = UpdateCheckState.Checking
        _updateDownloadState.value = DownloadState.Idle
        pendingUpdateJob?.cancel()
        pendingUpdateJob = viewModelScope.launch {
            val output = updateChecker.checkForUpdates(
                installedVersionName = BuildConfig.VERSION_NAME,
                cachedEtag = prefs.cachedReleaseEtag.ifBlank { null },
                cachedReleaseJson = prefs.cachedReleaseJson.ifBlank { null }
            )
            prefsRepo.saveUpdateCheckCache(
                etag = output.updatedEtag,
                releaseJson = output.updatedReleaseJson,
                checkedAtMs = output.checkedAtMs
            )
            _updateCheckState.value = output.state
            val avail = output.state as? UpdateCheckState.UpdateAvailable
            if (avail != null) {
                val dismissed = prefs.dismissedUpdateVersion.trim()
                val tag = avail.release.tagName.trim()
                val showPopup = manual || !tag.equals(dismissed, ignoreCase = true)
                if (showPopup) {
                    _showUpdateDialog.value = true
                }
            }
        }
    }

    fun openUpdateDialog() {
        if (_updateCheckState.value is UpdateCheckState.UpdateAvailable) {
            _showUpdateDialog.value = true
        }
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun neverShowUpdateForVersion(versionTag: String) = viewModelScope.launch {
        prefsRepo.setDismissedUpdateVersion(versionTag)
        _showUpdateDialog.value = false
    }

    fun downloadAndPrepareUpdate() {
        val avail = _updateCheckState.value as? UpdateCheckState.UpdateAvailable ?: return
        val asset = avail.compatibleAsset ?: return
        if (_updateDownloadState.value is DownloadState.Downloading || _updateDownloadState.value is DownloadState.Verifying) {
            return
        }
        viewModelScope.launch {
            val app = getApplication<Application>()
            ApkInstallerHelper.cleanOldApks(app)
            val result = ApkInstallerHelper.downloadAndVerifyApk(
                context = app,
                asset = asset,
                checksumAsset = avail.checksumAsset,
                fallbackReleaseUrl = avail.release.htmlUrl,
                onProgress = { _updateDownloadState.value = it }
            )
            _updateDownloadState.value = result
            if (result is DownloadState.ReadyToInstall) {
                ApkInstallerHelper.launchSystemInstaller(app, result.apkFile)
                    .onFailure { err ->
                        _updateDownloadState.value = DownloadState.Failed(
                            err.message ?: "Could not open Android package installer.",
                            avail.release.htmlUrl
                        )
                    }
            }
        }
    }

    fun launchPendingInstaller() {
        val ready = _updateDownloadState.value as? DownloadState.ReadyToInstall ?: return
        val avail = _updateCheckState.value as? UpdateCheckState.UpdateAvailable
        ApkInstallerHelper.launchSystemInstaller(getApplication(), ready.apkFile)
            .onFailure { err ->
                _updateDownloadState.value = DownloadState.Failed(
                    err.message ?: "Could not open Android package installer.",
                    avail?.release?.htmlUrl ?: com.example.core.update.AppLinks.RELEASES_URL
                )
            }
    }

    fun openUnknownSourcesSettings() {
        ApkInstallerHelper.openInstallUnknownAppsSettings(getApplication())
    }
}
