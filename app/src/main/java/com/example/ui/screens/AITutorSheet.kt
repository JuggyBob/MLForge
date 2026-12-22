package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.ai.AIContextEngine
import com.example.core.ai.AIImageProcessor
import com.example.core.ai.AIProviderType
import com.example.core.ai.ActiveScreenContext
import com.example.core.ai.CapabilityState
import com.example.core.ai.ChatMessageUi
import com.example.core.ai.ChatRole
import com.example.core.ai.ImageAttachment
import com.example.core.ai.ModelCapabilityRegistry
import com.example.core.ai.TutorMode
import com.example.core.ai.TutorSpeechHelper
import com.example.core.ai.VoiceInputHelper
import com.example.core.data.allLessons
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.components.AIMessageBody
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.SemanticSuccess
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AITutorScreen(
    state: AppUiState,
    activeContext: ActiveScreenContext,
    messages: List<ChatMessageUi>,
    activeConversationId: String,
    isStreaming: Boolean,
    summarizingConversationId: String? = null,
    hasSavedKeyForActive: Boolean,
    onBack: () -> Unit,
    onSend: (text: String, mode: TutorMode?, images: List<ImageAttachment>, context: ActiveScreenContext) -> Unit,
    onStopStreaming: () -> Unit,
    onRegenerateLast: (ActiveScreenContext) -> Unit,
    onNewConversation: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onRenameConversation: (String, String) -> Unit = { _, _ -> },
    onSummarizeConversation: (String) -> Unit = {},
    onDeleteConversation: (String) -> Unit,
    onToggleMessageBookmark: (String, Boolean) -> Unit,
    onSaveMessageToNote: (lessonId: String, text: String) -> Unit,
    onAcceptPrivacyAndEnable: () -> Unit,
    onOpenAISettings: () -> Unit,
    onOpenAIStudio: (Int) -> Unit = {},
    onLanguageClick: () -> Unit
) {
    val lang = state.prefs.language
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val composerBringIntoView = remember { BringIntoViewRequester() }

    var draft by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf<TutorMode?>(null) }
    var attachedImages by remember { mutableStateOf<List<ImageAttachment>>(emptyList()) }
    var showContextPreview by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showModeSheet by remember { mutableStateOf(false) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }
    var mediaStatus by remember { mutableStateOf<String?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var transcriptDraft by remember { mutableStateOf("") }
    var showTranscriptDialog by remember { mutableStateOf(false) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    val speechHelper = remember(context) { TutorSpeechHelper(context) }
    val voiceHelper = remember(context) {
        VoiceInputHelper(
            context = context,
            onPartial = { transcriptDraft = it },
            onFinal = { text ->
                transcriptDraft = text
                showTranscriptDialog = true
            },
            onError = { mediaStatus = it },
            onListeningChanged = { isListening = it }
        )
    }
    DisposableEffect(Unit) {
        onDispose {
            voiceHelper.stop()
            speechHelper.shutdown()
        }
    }

    BackHandler(onBack = onBack)

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            AIImageProcessor.prepareAttachment(context, uri, "gallery.jpg")
                .onSuccess {
                    attachedImages = attachedImages + it
                    mediaStatus = null
                }
                .onFailure { mediaStatus = it.message ?: "Failed to attach image." }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) {
            AIImageProcessor.prepareAttachment(context, uri, "camera.jpg")
                .onSuccess {
                    attachedImages = attachedImages + it
                    mediaStatus = null
                }
                .onFailure { mediaStatus = it.message ?: "Failed to read camera photo." }
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) voiceHelper.start(lang)
        else mediaStatus = tr(lang, "Microphone permission denied. You can still type questions.", "Permesso microfono negato. Puoi comunque scrivere.")
    }

    val contextPreview = remember(
        lang, selectedMode, activeContext, state.prefs.aiPermissions,
        state.prefs.learningProfile, state.conceptMastery, state.completedLessonIds, draft
    ) {
        AIContextEngine.buildContext(
            language = lang,
            mode = selectedMode,
            screenContext = activeContext,
            permissions = state.prefs.aiPermissions,
            profile = state.prefs.learningProfile,
            mastery = state.conceptMastery,
            completedLessonsCount = state.completedLessonIds.size,
            totalLessonsCount = allLessons.size,
            userQuery = draft
        )
    }

    val suggestedPrompts = remember(activeContext, lang) {
        AIContextEngine.suggestedPrompts(activeContext, lang)
    }

    val conversationMessageCounts = remember(state.aiMessages) {
        state.aiMessages.groupingBy { it.conversationId }.eachCount()
    }

    val activeVisionCaps = remember(
        state.prefs.visionProvider, state.prefs.visionModelId,
        state.prefs.activeProvider, state.prefs.activeModelId
    ) {
        val prov = state.prefs.visionProvider ?: state.prefs.activeProvider
        val model = if (state.prefs.visionProvider != null && state.prefs.visionModelId.isNotBlank()) {
            state.prefs.visionModelId
        } else {
            state.prefs.activeModelId
        }
        ModelCapabilityRegistry.inferCapabilities(prov, model).vision
    }

    val contextLabel = when (activeContext) {
        is ActiveScreenContext.LessonContext -> activeContext.title
        is ActiveScreenContext.LabContext -> activeContext.title
        is ActiveScreenContext.ExerciseContext -> activeContext.title
        is ActiveScreenContext.GlossaryContext -> activeContext.term
        is ActiveScreenContext.MasteryContext -> "${activeContext.featureLabel}: ${activeContext.itemTitle}"
        ActiveScreenContext.General -> tr(lang, "General tutor", "Tutor generale")
    }

    // Track IME height so conversation stays pinned at the latest message when keyboard opens
    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    LaunchedEffect(messages.size, isStreaming) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
    LaunchedEffect(imeBottomPx) {
        if (imeBottomPx > 0 && messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Streamlined Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("top_bar_back")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.close(lang),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "AI Tutor", "Tutor IA"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$contextLabel · ${state.prefs.activeModelId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Compact Context Preview Trigger
                    IconButton(
                        onClick = { showContextPreview = !showContextPreview },
                        modifier = Modifier.testTag("ai_context_preview_btn")
                    ) {
                        Icon(
                            Icons.Default.Visibility,
                            contentDescription = tr(lang, "Context preview", "Anteprima contesto"),
                            tint = if (showContextPreview) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // New Chat
                    IconButton(onClick = onNewConversation, modifier = Modifier.testTag("ai_new_chat_btn")) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = tr(lang, "New chat", "Nuova chat"),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Single Overflow Menu for History, Mode, AI Settings, Language
                    Box {
                        IconButton(onClick = { showHeaderMenu = true }, modifier = Modifier.testTag("ai_more_menu_btn")) {
                            Icon(Icons.Default.MoreVert, contentDescription = tr(lang, "More options", "Altre opzioni"))
                        }
                        DropdownMenu(
                            expanded = showHeaderMenu,
                            onDismissRequest = { showHeaderMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(tr(lang, "Teaching mode", "Modalità didattica")) },
                                leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
                                onClick = { showHeaderMenu = false; showModeSheet = true }
                            )
                            DropdownMenuItem(
                                text = { Text(tr(lang, "Conversations", "Conversazioni")) },
                                leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                                onClick = { showHeaderMenu = false; showHistoryDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text(tr(lang, "AI Learning Studio", "Studio di apprendimento IA")) },
                                leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null) },
                                onClick = { showHeaderMenu = false; onOpenAIStudio(0) }
                            )
                            DropdownMenuItem(
                                text = { Text(tr(lang, "AI Settings", "Impostazioni IA")) },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                onClick = { showHeaderMenu = false; onOpenAISettings() }
                            )
                            DropdownMenuItem(
                                text = { Text("${tr(lang, "Language", "Lingua")} (${lang.code.uppercase()})") },
                                leadingIcon = { Icon(Icons.Default.Language, contentDescription = null) },
                                onClick = { showHeaderMenu = false; onLanguageClick() }
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        // First-use Privacy Notice / Missing API key banner
        if (!state.prefs.aiPermissions.privacyNoticeAccepted || !state.prefs.aiPermissions.aiEnabled) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        tr(lang, "Optional Online AI Tutor", "Tutor IA Online Opzionale"),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        trFmt(
                            lang,
                            "Core lessons, labs & exercises remain 100% offline. When enabled, only your message and toggled context sections are sent directly to your chosen provider ({0}). API keys stay encrypted in Android Keystore.",
                            "Lezioni, laboratori ed esercizi restano offline al 100%. Se attivato, solo il messaggio e le sezioni autorizzate vengono inviate al tuo provider ({0}). Le chiavi restano cifrate in Android Keystore.",
                            state.prefs.activeProvider.displayName
                        ),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryForgeButton(
                            label = tr(lang, "Accept & Enable AI", "Accetta e Attiva IA"),
                            onClick = onAcceptPrivacyAndEnable,
                            modifier = Modifier.weight(1f),
                            testTag = "ai_accept_privacy_btn"
                        )
                        OutlinedForgeButton(
                            label = tr(lang, "AI Settings", "Impostazioni IA"),
                            onClick = onOpenAISettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else if (!hasSavedKeyForActive && state.prefs.activeProvider != AIProviderType.CUSTOM_OPENAI) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = ClassColorB.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, ClassColorB.copy(alpha = 0.45f))
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        trFmt(lang, "Add your {0} API key to start.", "Inserisci la chiave API di {0}.", state.prefs.activeProvider.displayName),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenAISettings) { Text(tr(lang, "Configure", "Configura")) }
                }
            }
        }

        // Structured context preview opens as a clean ModalBottomSheet via the eye icon.

        // Subtle active-mode chip ONLY when user picked a specific non-Auto mode
        if (selectedMode != null && !showContextPreview) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectablePill(
                    label = "${selectedMode!!.label.get(lang)}  ×",
                    selected = true,
                    onClick = { selectedMode = null }
                )
            }
        }

        // Subtle summarizing progress banner
        AnimatedVisibility(
            visible = summarizingConversationId != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr(lang, "Summarizing conversation into a new chat…", "Riassumendo la conversazione in una nuova chat…"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth())
                }
            }
        }

        // Main Chat Messages Viewport (Priority #1)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    trFmt(lang, "Ask about {0}", "Chiedi su {0}", contextLabel),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    tr(lang, "Clear intuition, step-by-step math & live formulas.", "Intuizione chiara, passi matematici e formule LaTeX."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StarterPromptCarousel(
                            contextPrompts = suggestedPrompts,
                            activeContext = activeContext,
                            lang = lang,
                            onSelectPrompt = { draft = it }
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tr(lang, "Generate with AI Studio", "Crea con Studio IA"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp)) {
                            SelectablePill(
                                label = tr(lang, "New lesson", "Nuova lezione"),
                                selected = false,
                                onClick = { onOpenAIStudio(0) }
                            )
                            SelectablePill(
                                label = tr(lang, "New exercises", "Nuovi esercizi"),
                                selected = false,
                                onClick = { onOpenAIStudio(2) }
                            )
                            SelectablePill(
                                label = tr(lang, "Flashcard deck", "Mazzo flashcard"),
                                selected = false,
                                onClick = { onOpenAIStudio(3) }
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                val isUser = msg.role == ChatRole.USER
                if (isUser) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            modifier = Modifier.widthIn(max = 310.dp),
                            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (msg.hasImage) {
                                    Text(
                                        trFmt(lang, "Image attached ({0}×{1})", "Immagine allegata ({0}×{1})", msg.imageWidth, msg.imageHeight),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                } else {
                    var msgMenuOpen by remember(msg.id) { mutableStateOf(false) }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (msg.error != null) ClassColorB.copy(alpha = 0.55f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = (msg.modelId ?: tr(lang, "AI Tutor", "Tutor IA")) +
                                        (msg.mode?.let { " · ${it.label.get(lang)}" } ?: ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (!msg.isStreaming && msg.content.isNotBlank() && msg.error == null) {
                                    Box {
                                        IconButton(onClick = { msgMenuOpen = true }) {
                                            Icon(
                                                Icons.Default.MoreVert,
                                                contentDescription = tr(lang, "Message actions", "Azioni messaggio"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        DropdownMenu(
                                            expanded = msgMenuOpen,
                                            onDismissRequest = { msgMenuOpen = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text(tr(lang, "Copy", "Copia")) },
                                                leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                                onClick = {
                                                    msgMenuOpen = false
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("ML Forge AI", msg.content))
                                                    toastMsg = tr(lang, "Copied", "Copiato")
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(if (msg.bookmarked) tr(lang, "Remove bookmark", "Rimuovi segnalibro") else tr(lang, "Bookmark", "Salva nei segnalibri")) },
                                                leadingIcon = {
                                                    Icon(
                                                        if (msg.bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                        contentDescription = null
                                                    )
                                                },
                                                onClick = {
                                                    msgMenuOpen = false
                                                    onToggleMessageBookmark(msg.id, !msg.bookmarked)
                                                }
                                            )
                                            if (activeContext is ActiveScreenContext.LessonContext) {
                                                DropdownMenuItem(
                                                    text = { Text(tr(lang, "Save to lesson notes", "Salva nelle note")) },
                                                    leadingIcon = { Icon(Icons.Default.NoteAdd, contentDescription = null) },
                                                    onClick = {
                                                        msgMenuOpen = false
                                                        onSaveMessageToNote(activeContext.lessonId, msg.content.take(500))
                                                        toastMsg = tr(lang, "Saved to lesson note", "Salvato nelle note")
                                                    }
                                                )
                                            }
                                            DropdownMenuItem(
                                                text = { Text(tr(lang, "Read aloud", "Leggi ad alta voce")) },
                                                leadingIcon = { Icon(Icons.Default.VolumeUp, contentDescription = null) },
                                                onClick = {
                                                    msgMenuOpen = false
                                                    speechHelper.speak(msg.content, lang, state.prefs.aiPermissions.speechRate)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text(tr(lang, "Regenerate", "Rigenera")) },
                                                leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                                                onClick = {
                                                    msgMenuOpen = false
                                                    onRegenerateLast(activeContext)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            Box(modifier = Modifier.padding(end = 8.dp)) {
                                if (msg.error != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(msg.error.localizedTitle(lang), style = MaterialTheme.typography.titleSmall, color = ClassColorB)
                                        Text(msg.error.message, style = MaterialTheme.typography.bodySmall)
                                        if (msg.error.retryable) {
                                            OutlinedForgeButton(
                                                label = tr(lang, "Retry", "Riprova"),
                                                onClick = { onRegenerateLast(activeContext) },
                                                icon = Icons.Default.Refresh
                                            )
                                        }
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AIMessageBody(text = msg.content, isStreaming = msg.isStreaming)
                                        if (msg.isStreaming) {
                                            ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth())
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Transient status / image attachments
        if (toastMsg != null) {
            Text(toastMsg!!, style = MaterialTheme.typography.labelSmall, color = SemanticSuccess, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
        }
        if (mediaStatus != null) {
            Text(mediaStatus!!, style = MaterialTheme.typography.labelSmall, color = ClassColorB, modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp))
        }
        if (attachedImages.isNotEmpty()) {
            HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                attachedImages.forEach { img ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Row(
                            Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${img.label} (${img.width}×${img.height})", style = MaterialTheme.typography.labelSmall)
                            IconButton(onClick = { attachedImages = attachedImages.filterNot { it.id == img.id } }) {
                                Icon(Icons.Default.Close, contentDescription = tr(lang, "Remove image", "Rimuovi"), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            if (activeVisionCaps == CapabilityState.UNSUPPORTED) {
                Text(
                    tr(lang, "Note: active model may not support images. Switch to a vision model in AI Settings.", "Nota: il modello attivo potrebbe non supportare immagini."),
                    style = MaterialTheme.typography.labelSmall,
                    color = ClassColorB,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
            }
        }

        // Sleek Uncluttered Composer cleanly lifted above NavigationBars + IME
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .bringIntoViewRequester(composerBringIntoView),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                if (isListening) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            trFmt(lang, "Listening… {0}", "Ascolto… {0}", transcriptDraft),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { voiceHelper.stop() }) { Text(tr(lang, "Stop", "Stop")) }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Single '+' Attach & Mode Trigger
                    Box {
                        IconButton(
                            onClick = { showAttachMenu = true },
                            modifier = Modifier.testTag("ai_attach_menu_btn")
                        ) {
                            Icon(
                                Icons.Default.AddCircleOutline,
                                contentDescription = tr(lang, "Attach or mode", "Allega o modalità"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DropdownMenu(
                            expanded = showAttachMenu,
                            onDismissRequest = { showAttachMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(tr(lang, "Photo from gallery", "Foto dalla galleria")) },
                                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                                onClick = {
                                    showAttachMenu = false
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr(lang, "Take math photo", "Scatta foto")) },
                                leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                                onClick = {
                                    showAttachMenu = false
                                    runCatching {
                                        val uri = AIImageProcessor.createTempCameraUri(context)
                                        pendingCameraUri = uri
                                        cameraLauncher.launch(uri)
                                    }.onFailure {
                                        mediaStatus = tr(lang, "Could not launch camera.", "Impossibile aprire la fotocamera.")
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr(lang, "Teaching mode", "Modalità didattica")) },
                                leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
                                onClick = {
                                    showAttachMenu = false
                                    showModeSheet = true
                                }
                            )
                        }
                    }

                    // Spacious Expanding Multiline Input
                    OutlinedTextField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            toastMsg = null
                        },
                        placeholder = { Text(tr(lang, "Ask anything…", "Chiedi qualsiasi cosa…")) },
                        minLines = 1,
                        maxLines = 5,
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusEvent { f ->
                                if (f.isFocused) {
                                    scope.launch { composerBringIntoView.bringIntoView() }
                                }
                            }
                            .testTag("ai_chat_input")
                    )

                    // Compact Voice Input button
                    IconButton(
                        onClick = {
                            if (isListening) {
                                voiceHelper.stop()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (granted) voiceHelper.start(lang)
                                else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.Mic,
                            contentDescription = tr(lang, "Voice input", "Input vocale"),
                            tint = if (isListening) ClassColorB else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Prominent Send / Stop Button
                    val canSend = draft.isNotBlank() || attachedImages.isNotEmpty()
                    if (isStreaming) {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onStopStreaming)
                                .testTag("ai_stop_btn"),
                            shape = CircleShape,
                            color = ClassColorB
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Stop,
                                    contentDescription = tr(lang, "Stop", "Ferma"),
                                    tint = MaterialTheme.colorScheme.onError,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .clip(CircleShape)
                                .then(
                                    if (canSend) Modifier.clickable {
                                        val textToSend = draft.trim()
                                        val imgs = attachedImages
                                        draft = ""
                                        attachedImages = emptyList()
                                        speechHelper.stop()
                                        onSend(textToSend, selectedMode, imgs, activeContext)
                                    } else Modifier
                                )
                                .testTag("ai_send_btn"),
                            shape = CircleShape,
                            color = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = tr(lang, "Send", "Invia"),
                                    tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Teaching Mode Bottom Sheet
    if (showModeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showModeSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr(lang, "Teaching Mode", "Modalità Didattica"), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = { showModeSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = UiStrings.close(lang))
                    }
                }
                HorizontalOptionRow(contentPadding = PaddingValues(vertical = 4.dp)) {
                    SelectablePill(
                        label = tr(lang, "Auto", "Auto"),
                        selected = selectedMode == null,
                        onClick = { selectedMode = null; showModeSheet = false }
                    )
                    TutorMode.entries.forEach { m ->
                        SelectablePill(
                            label = m.label.get(lang),
                            selected = selectedMode == m,
                            onClick = { selectedMode = m; showModeSheet = false }
                        )
                    }
                }
                val desc = selectedMode?.instruction(lang) ?: tr(
                    lang,
                    "Auto mode adapts naturally to your question and current screen.",
                    "La modalità Auto si adatta naturalmente alla tua domanda e alla schermata."
                )
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    // Structured Shared Context Preview Bottom Sheet
    if (showContextPreview) {
        val ctxSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val includedCount = contextPreview.sectionDetails.count { it.included }
        val excludedCount = contextPreview.sectionDetails.count { !it.included }
        ModalBottomSheet(
            onDismissRequest = { showContextPreview = false },
            sheetState = ctxSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .testTag("ai_context_preview_sheet"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr(lang, "What will be sent", "Dati condivisi"),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            trFmt(
                                lang,
                                "{0} active · {1} excluded · {2}",
                                "{0} attivi · {1} esclusi · {2}",
                                includedCount,
                                excludedCount,
                                selectedMode?.label?.get(lang) ?: tr(lang, "Mode: Auto", "Modo: Auto")
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showContextPreview = false }) {
                        Icon(Icons.Default.Close, contentDescription = UiStrings.close(lang))
                    }
                }

                contextPreview.sectionDetails.forEach { sec ->
                    var expanded by remember(sec.id) { mutableStateOf(false) }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = sec.payloadExcerpt.isNotBlank()) { expanded = !expanded },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sec.included) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (sec.included) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sec.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (sec.included) SemanticSuccess.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (sec.included) tr(lang, "Included", "Incluso") else tr(lang, "Excluded", "Escluso"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sec.included) SemanticSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                if (sec.payloadExcerpt.isNotBlank()) {
                                    Icon(
                                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(start = 4.dp)
                                            .size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = sec.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AnimatedVisibility(visible = expanded && sec.payloadExcerpt.isNotBlank()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = sec.payloadExcerpt,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Text(
                    tr(
                        lang,
                        "API keys and private local notes never leave your device unless explicitly toggled in AI Settings.",
                        "Le chiavi API e le note private non lasciano il dispositivo salvo attivazione esplicita."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedForgeButton(
                        label = tr(lang, "Teaching mode", "Modalità"),
                        onClick = { showContextPreview = false; showModeSheet = true },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedForgeButton(
                        label = tr(lang, "Privacy & Data", "Privacy"),
                        onClick = { showContextPreview = false; onOpenAISettings() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showTranscriptDialog) {
        AlertDialog(
            onDismissRequest = { showTranscriptDialog = false },
            title = { Text(tr(lang, "Review voice transcript", "Controlla trascrizione")) },
            text = {
                OutlinedTextField(
                    value = transcriptDraft,
                    onValueChange = { transcriptDraft = it },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    draft = if (draft.isBlank()) transcriptDraft else "$draft $transcriptDraft"
                    showTranscriptDialog = false
                }) { Text(tr(lang, "Insert into message", "Inserisci")) }
            },
            dismissButton = {
                TextButton(onClick = { showTranscriptDialog = false }) { Text(tr(lang, "Cancel", "Annulla")) }
            }
        )
    }

    if (showHistoryDialog) {
        ConversationsBottomSheet(
            conversations = state.aiConversations,
            messageCounts = conversationMessageCounts,
            activeConversationId = activeConversationId,
            summarizingConversationId = summarizingConversationId,
            lang = lang,
            onDismiss = { showHistoryDialog = false },
            onNewConversation = onNewConversation,
            onSelectConversation = onSelectConversation,
            onRenameConversation = onRenameConversation,
            onSummarizeConversation = onSummarizeConversation,
            onDeleteConversation = onDeleteConversation
        )
    }
}
