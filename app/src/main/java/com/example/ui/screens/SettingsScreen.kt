package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.data.Difficulty
import com.example.core.data.allLessons
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.core.persistence.DEFAULT_ACCENT_HEX
import com.example.core.persistence.ExplanationDepth
import com.example.core.persistence.FeedbackStyle
import com.example.core.persistence.FontChoice
import com.example.core.persistence.ThemeMode
import com.example.ui.AppUiState
import com.example.ui.components.ColorWheelDialog
import com.example.ui.components.FontPreviewCard
import com.example.ui.components.FontPreviewSheet
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeGroupedSection
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeSectionHeader
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.LabeledSlider
import com.example.ui.components.LatexFormulaBox
import com.example.ui.components.LiquidGlassPreviewStrip
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MetricChip
import com.example.ui.components.MotionTokens
import com.example.ui.components.OutlinedForgeButton
import com.example.ui.components.PrimaryForgeButton
import com.example.ui.components.SelectablePill
import com.example.BuildConfig
import com.example.core.update.AppLinks
import com.example.core.update.UpdateCheckState
import com.example.ui.theme.AccentPresets
import com.example.ui.theme.ClassColorB
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SemanticSuccess
import com.example.ui.theme.normalizeHexColor
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.launch

enum class SettingsRoute {
    OVERVIEW,
    APPEARANCE,
    LANGUAGE,
    LEARNING,
    ACCESSIBILITY,
    AI_PROVIDERS,
    AI_PRIVACY,
    LEARNING_PROFILE,
    EXERCISE_PREFS,
    DATA_STORAGE,
    BACKUP,
    SUPPORT,
    ABOUT
}

@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onAccentHex: (String) -> Unit,
    onFontChoice: (FontChoice) -> Unit,
    onFontScale: (Float) -> Unit,
    onReducedMotion: (Boolean) -> Unit,
    onExpressiveAnimations: (Boolean) -> Unit = {},
    onLiquidGlassNavBar: (Boolean) -> Unit = {},
    onLiquidGlassTransparency: (Float) -> Unit = {},
    onLanguage: (AppLanguage) -> Unit,
    onShowDerivations: (Boolean) -> Unit,
    onEnableHints: (Boolean) -> Unit,
    onDefaultDifficulty: (Difficulty) -> Unit,
    onExplanationDepth: (ExplanationDepth) -> Unit,
    onFeedbackStyle: (FeedbackStyle) -> Unit,
    onAutoScrollNext: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onExportNotes: suspend () -> String,
    onImportJson: suspend (String) -> Result<Boolean>,
    onResetProgress: () -> Unit,
    onClearBookmarks: () -> Unit,
    onClearNotes: () -> Unit,
    onClearProjects: () -> Unit,
    onResetSettings: () -> Unit,
    onLanguageClick: () -> Unit,
    initialRoute: SettingsRoute = SettingsRoute.OVERVIEW,
    keyVault: com.example.core.ai.ApiKeyVault? = null,
    onSelectAIProvider: (com.example.core.ai.AIProviderType, String) -> Unit = { _, _ -> },
    onSaveCustomEndpoint: (com.example.core.ai.CustomEndpointConfig) -> Unit = {},
    onUpdateAIPermissions: (com.example.core.ai.AIPermissions) -> Unit = {},
    onSaveLearningProfile: (com.example.core.ai.LearningProfile) -> Unit = {},
    onClearConversations: () -> Unit = {},
    onClearMastery: () -> Unit = {},
    onSessionLength: (Int) -> Unit = {},
    onShowWorkedAuto: (Boolean) -> Unit = {},
    onNumericTolerance: (Float) -> Unit = {},
    onTestConnection: suspend (com.example.core.ai.AIProviderType, String, String, String) -> Result<String> = { _, _, _, _ -> Result.failure(IllegalStateException("Not wired")) },
    onFetchModels: suspend (com.example.core.ai.AIProviderType, String, String) -> Result<List<com.example.core.ai.AIModelInfo>> = { _, _, _ -> Result.success(emptyList()) },
    updateCheckState: UpdateCheckState = UpdateCheckState.Idle,
    onAutoCheckUpdates: (Boolean) -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
    onOpenUpdateDialog: () -> Unit = {}
) {
    val lang = state.prefs.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var route by remember(initialRoute) { mutableStateOf(initialRoute) }
    var showColorWheel by remember { mutableStateOf(false) }
    var previewFont by remember { mutableStateOf<FontChoice?>(null) }
    var confirmAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = route != SettingsRoute.OVERVIEW) {
        route = SettingsRoute.OVERVIEW
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                }.onSuccess {
                    statusMessage = tr(lang, "Backup exported successfully.", "Backup esportato con successo.")
                }.onFailure {
                    statusMessage = tr(lang, "Could not export backup.", "Impossibile esportare il backup.")
                }
            }
        }
    }

    val exportNotesLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val txt = onExportNotes()
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(txt) }
                }.onSuccess {
                    statusMessage = tr(lang, "Notes exported.", "Appunti esportati.")
                }.onFailure {
                    statusMessage = tr(lang, "Could not export notes.", "Impossibile esportare gli appunti.")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val raw = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                }.getOrDefault("")
                val res = onImportJson(raw)
                statusMessage = if (res.isSuccess) tr(lang, "Backup restored offline!", "Backup ripristinato offline!")
                else tr(lang, "Invalid backup file.", "File di backup non valido.")
            }
        }
    }

    val headerTitle = when (route) {
        SettingsRoute.OVERVIEW -> UiStrings.navSettings(lang)
        SettingsRoute.APPEARANCE -> UiStrings.appearance(lang)
        SettingsRoute.LANGUAGE -> UiStrings.chooseLanguage(lang)
        SettingsRoute.LEARNING -> UiStrings.learningPrefs(lang)
        SettingsRoute.ACCESSIBILITY -> UiStrings.accessibility(lang)
        SettingsRoute.AI_PROVIDERS -> tr(lang, "AI Providers", "Provider IA")
        SettingsRoute.AI_PRIVACY -> tr(lang, "AI Preferences & Privacy", "Preferenze e Privacy IA")
        SettingsRoute.LEARNING_PROFILE -> tr(lang, "Learning Profile", "Profilo Personale")
        SettingsRoute.EXERCISE_PREFS -> tr(lang, "Exercise Preferences", "Preferenze Esercizi")
        SettingsRoute.DATA_STORAGE -> UiStrings.dataAndStorage(lang)
        SettingsRoute.BACKUP -> UiStrings.progressAndBackup(lang)
        SettingsRoute.SUPPORT -> tr(lang, "Support", "Supporto")
        SettingsRoute.ABOUT -> UiStrings.about(lang)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = headerTitle,
            onBack = { if (route == SettingsRoute.OVERVIEW) onBack() else route = SettingsRoute.OVERVIEW },
            language = lang,
            onLanguageClick = onLanguageClick
        )

        val effectiveReduced = LocalReducedMotion.current
        val expressive = LocalExpressiveMotion.current
        AnimatedContent(
            targetState = route,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                if (effectiveReduced) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else if (expressive) {
                    val enteringSub = targetState != SettingsRoute.OVERVIEW
                    val slideIn = slideInHorizontally(tween(MotionTokens.STANDARD_MS, easing = MotionTokens.StandardEasing)) { w ->
                        if (enteringSub) w / 12 else -w / 12
                    }
                    val slideOut = slideOutHorizontally(tween(MotionTokens.QUICK_MS, easing = MotionTokens.StandardEasing)) { w ->
                        if (enteringSub) -w / 14 else w / 14
                    }
                    (fadeIn(tween(MotionTokens.STANDARD_MS)) + slideIn) togetherWith
                        (fadeOut(tween(MotionTokens.QUICK_MS)) + slideOut)
                } else {
                    fadeIn(tween(MotionTokens.QUICK_MS)) togetherWith fadeOut(tween(MotionTokens.QUICK_MS))
                }
            },
            label = "settings_route_transition"
        ) { activeRoute ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().imePadding().testTag("settings_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeRoute) {
                    SettingsRoute.OVERVIEW -> {
                    item {
                        ForgeSectionHeader(title = tr(lang, "Personalization", "Personalizzazione"))
                        Spacer(Modifier.height(6.dp))
                        ForgeGroupedSection {
                            val localizedTheme = when (state.prefs.themeMode) {
                                ThemeMode.LIGHT -> UiStrings.themeLight(lang)
                                ThemeMode.DARK -> UiStrings.themeDark(lang)
                                ThemeMode.AMOLED -> UiStrings.themeAmoled(lang)
                            }
                            SettingsGroupRow(
                                icon = Icons.Default.ColorLens,
                                title = UiStrings.appearance(lang),
                                subtitle = tr(lang, "Theme, accent color & 15 bundled fonts", "Tema, colore accento e 15 font inclusi"),
                                summary = "$localizedTheme · ${state.prefs.fontChoice.displayName}",
                                onClick = { route = SettingsRoute.APPEARANCE },
                                testTag = "settings_row_appearance"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Language,
                                title = UiStrings.chooseLanguage(lang),
                                subtitle = tr(lang, "Switch interface & all lessons offline", "Cambia lingua e lezioni offline"),
                                summary = lang.nativeName,
                                onClick = { route = SettingsRoute.LANGUAGE },
                                testTag = "settings_row_language"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.AccessibilityNew,
                                title = UiStrings.accessibility(lang),
                                subtitle = tr(lang, "Text size & reduced motion", "Dimensione testo e animazioni"),
                                summary = "${(state.prefs.fontScale * 100).toInt()}%",
                                onClick = { route = SettingsRoute.ACCESSIBILITY },
                                testTag = "settings_row_accessibility"
                            )
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "Learning & Practice", "Studio ed Esercizi"))
                        Spacer(Modifier.height(6.dp))
                        ForgeGroupedSection {
                            SettingsGroupRow(
                                icon = Icons.Default.School,
                                title = UiStrings.learningPrefs(lang),
                                subtitle = tr(lang, "Depth, difficulty, derivations & hints", "Livello, difficoltà, derivazioni e indizi"),
                                summary = state.prefs.explanationDepth.name.lowercase().replaceFirstChar { it.uppercase() },
                                onClick = { route = SettingsRoute.LEARNING },
                                testTag = "settings_row_learning"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Quiz,
                                title = tr(lang, "Exercise Preferences", "Preferenze Esercizi"),
                                subtitle = tr(lang, "Session length, solutions & tolerance", "Sessione, soluzioni e tolleranza"),
                                summary = "${state.prefs.defaultSessionLength}",
                                onClick = { route = SettingsRoute.EXERCISE_PREFS },
                                testTag = "settings_row_exercises"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Person,
                                title = tr(lang, "Learning Profile", "Profilo Personale"),
                                subtitle = tr(lang, "Background, goals & mastery tracker", "Basi, obiettivi e padronanza"),
                                summary = "${state.conceptMastery.size}",
                                onClick = { route = SettingsRoute.LEARNING_PROFILE },
                                testTag = "settings_row_profile"
                            )
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "AI Assistant", "Assistente IA"))
                        Spacer(Modifier.height(6.dp))
                        ForgeGroupedSection {
                            SettingsGroupRow(
                                icon = Icons.Default.AutoAwesome,
                                title = tr(lang, "AI Providers", "Provider IA"),
                                subtitle = tr(lang, "8 providers, Keystore keys & model selection", "8 provider, chiavi Keystore e modelli"),
                                summary = state.prefs.activeProvider.displayName,
                                onClick = { route = SettingsRoute.AI_PROVIDERS },
                                testTag = "settings_row_ai_providers"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Security,
                                title = tr(lang, "AI Preferences & Privacy", "Preferenze e Privacy IA"),
                                subtitle = tr(lang, "Master toggle, context permissions & speech", "Controllo principale, contesto e voce"),
                                summary = if (state.prefs.aiPermissions.aiEnabled) tr(lang, "On", "Attivo") else tr(lang, "Off", "Spento"),
                                onClick = { route = SettingsRoute.AI_PRIVACY },
                                testTag = "settings_row_ai_privacy"
                            )
                        }
                    }

                    item {
                        ForgeSectionHeader(title = tr(lang, "Storage, Backup & Info", "Archivio, Backup e Info"))
                        Spacer(Modifier.height(6.dp))
                        ForgeGroupedSection {
                            SettingsGroupRow(
                                icon = Icons.Default.Storage,
                                title = UiStrings.dataAndStorage(lang),
                                subtitle = tr(lang, "Offline database & local projects", "Database offline e progetti locali"),
                                summary = "${state.projects.size} ${tr(lang, "projects", "progetti")} · ${state.notes.size} ${tr(lang, "notes", "note")}",
                                onClick = { route = SettingsRoute.DATA_STORAGE },
                                testTag = "settings_row_storage"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Backup,
                                title = UiStrings.progressAndBackup(lang),
                                subtitle = tr(lang, "Export/import JSON (keys excluded)", "Backup JSON (chiavi escluse)"),
                                summary = "${state.completedLessonIds.size}/${allLessons.size}",
                                onClick = { route = SettingsRoute.BACKUP },
                                testTag = "settings_row_backup"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Favorite,
                                title = tr(lang, "Support", "Supporto"),
                                subtitle = tr(lang, "YouTube channels, GitHub & star ML Forge", "YouTube, GitHub e supporto"),
                                summary = "@JuggyBob",
                                onClick = { route = SettingsRoute.SUPPORT },
                                testTag = "settings_row_support"
                            )
                            HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            SettingsGroupRow(
                                icon = Icons.Default.Info,
                                title = UiStrings.about(lang),
                                subtitle = tr(lang, "Version, updates, offline core & licenses", "Versione, aggiornamenti e licenze"),
                                summary = "v${BuildConfig.VERSION_NAME}",
                                onClick = { route = SettingsRoute.ABOUT },
                                testTag = "settings_row_about"
                            )
                        }
                    }
                }

                SettingsRoute.AI_PROVIDERS -> aiProvidersSubscreen(
                    state = state,
                    keyVault = keyVault,
                    onSelectProvider = onSelectAIProvider,
                    onSaveCustomEndpoint = onSaveCustomEndpoint,
                    onTestConnection = onTestConnection,
                    onFetchModels = onFetchModels
                )

                SettingsRoute.AI_PRIVACY -> aiPrivacySubscreen(
                    state = state,
                    onUpdatePermissions = onUpdateAIPermissions,
                    onClearConversations = onClearConversations
                )

                SettingsRoute.LEARNING_PROFILE -> learningProfileSubscreen(
                    state = state,
                    onSaveProfile = onSaveLearningProfile,
                    onClearMastery = onClearMastery
                )

                SettingsRoute.EXERCISE_PREFS -> exercisePrefsSubscreen(
                    state = state,
                    onSessionLength = onSessionLength,
                    onShowWorkedAuto = onShowWorkedAuto,
                    onNumericTolerance = onNumericTolerance
                )

                SettingsRoute.APPEARANCE -> {
                    item {
                        ForgeCard {
                            Text(UiStrings.themeMode(lang), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                SelectablePill(UiStrings.themeLight(lang), state.prefs.themeMode == ThemeMode.LIGHT, { onThemeMode(ThemeMode.LIGHT) }, testTag = "theme_light")
                                SelectablePill(UiStrings.themeDark(lang), state.prefs.themeMode == ThemeMode.DARK, { onThemeMode(ThemeMode.DARK) }, testTag = "theme_dark")
                                SelectablePill(UiStrings.themeAmoled(lang), state.prefs.themeMode == ThemeMode.AMOLED, { onThemeMode(ThemeMode.AMOLED) }, testTag = "theme_amoled")
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                tr(
                                    lang,
                                    "Dark uses a neutral charcoal surface; AMOLED uses true #000000 black.",
                                    "Scuro usa antracite neutro; AMOLED usa nero assoluto #000000."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        var hexDraft by remember(state.prefs.accentHex) { mutableStateOf(state.prefs.accentHex) }
                        val normalizedDraft = normalizeHexColor(hexDraft)
                        val isHexError = hexDraft.isNotBlank() && normalizedDraft == null
                        val previewColor = normalizedDraft?.let { parseHexColor(it) } ?: parseHexColor(state.prefs.accentHex)

                        ForgeCard {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(UiStrings.accentColor(lang), style = MaterialTheme.typography.titleMedium)
                                Text(state.prefs.accentHex, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                AccentPresets.forEach { (name, hex) ->
                                    val c = parseHexColor(hex)
                                    val active = state.prefs.accentHex.equals(hex, ignoreCase = true)
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable { onAccentHex(hex) },
                                        shape = CircleShape,
                                        color = c,
                                        border = BorderStroke(if (active) 2.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline)
                                    ) {
                                        if (active) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Default.Check, contentDescription = name, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                                SelectablePill(
                                    label = UiStrings.customColor(lang),
                                    selected = false,
                                    onClick = { showColorWheel = true },
                                    leadingDot = parseHexColor(state.prefs.accentHex),
                                    testTag = "open_color_wheel"
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                OutlinedTextField(
                                    value = hexDraft,
                                    onValueChange = { raw ->
                                        hexDraft = raw.filter { it == '#' || it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
                                            .take(7)
                                            .uppercase()
                                    },
                                    label = { Text(tr(lang, "Custom Hex Color", "Colore Hex Personalizzato")) },
                                    placeholder = { Text("#10B981", fontFamily = JetBrainsMonoFontFamily) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(previewColor)
                                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                        )
                                    },
                                    isError = isHexError,
                                    supportingText = if (isHexError) {
                                        { Text(tr(lang, "Enter 3 or 6 hex digits (e.g. #10B981)", "Inserisci 3 o 6 cifre esadecimali (es. #10B981)")) }
                                    } else null,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (normalizedDraft != null) {
                                                onAccentHex(normalizedDraft)
                                                hexDraft = normalizedDraft
                                            }
                                        }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("appearance_hex_input")
                                )
                                PrimaryForgeButton(
                                    label = UiStrings.apply(lang),
                                    onClick = {
                                        if (normalizedDraft != null) {
                                            onAccentHex(normalizedDraft)
                                            hexDraft = normalizedDraft
                                        }
                                    },
                                    enabled = normalizedDraft != null,
                                    modifier = Modifier.padding(top = 6.dp),
                                    testTag = "appearance_apply_hex_btn"
                                )
                            }
                        }
                    }
                    item {
                        ForgeCard(modifier = Modifier.testTag("appearance_font_card")) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(UiStrings.fontFamily(lang), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${FontChoice.entries.size} ${tr(lang, "fonts", "font")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                tr(lang, "Swipe through all bundled offline typefaces and tap any card to preview with live text & LaTeX.", "Scorri i caratteri offline inclusi e toccane uno per vedere l'anteprima con testo e LaTeX."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp), spacing = 10) {
                                FontChoice.entries.forEach { fc ->
                                    FontPreviewCard(
                                        font = fc,
                                        selected = state.prefs.fontChoice == fc,
                                        language = lang,
                                        onClick = { previewFont = fc }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        ForgeCard(modifier = Modifier.testTag("appearance_motion_card")) {
                            Text(
                                tr(lang, "Motion & Animations", "Movimento e Animazioni"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            SettingToggleRow(
                                label = tr(lang, "Material 3 Expressive animations", "Animazioni espressive Material 3"),
                                checked = state.prefs.expressiveAnimations && !state.prefs.reducedMotion,
                                onCheckedChange = { onExpressiveAnimations(it) }
                            )
                            Text(
                                tr(
                                    lang,
                                    "Spring transitions for overlays, sheets, flashcards, and progress bars. Automatically pauses when Reduced Motion or Android system accessibility settings disable animations.",
                                    "Transizioni elastiche per schermate, schede, flashcard e barre di progresso. Si disattivano automaticamente con Movimento Ridotto o le impostazioni di sistema."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                tr(lang, "Live progress bar preview", "Anteprima barra di progresso"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            ForgeProgressBar(
                                progress = 0.64f,
                                heightDp = 7,
                                reducedMotion = state.prefs.reducedMotion || effectiveReduced,
                                expressive = state.prefs.expressiveAnimations && !state.prefs.reducedMotion && !effectiveReduced
                            )
                            if (state.prefs.reducedMotion) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    tr(lang, "Reduced Motion is currently overriding expressive animations.", "Movimento Ridotto sta disabilitando le animazioni espressive."),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ClassColorB
                                )
                            }
                        }
                    }
                    item {
                        val effectiveReducedGlass = state.prefs.reducedMotion || effectiveReduced
                        ForgeCard(modifier = Modifier.testTag("appearance_liquid_glass_card")) {
                            Text(
                                tr(lang, "Navigation Bar", "Barra di navigazione"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(6.dp))
                            SettingToggleRow(
                                label = tr(lang, "Liquid glass floating bar", "Barra flottante in vetro liquido"),
                                checked = state.prefs.liquidGlassNavBar,
                                onCheckedChange = onLiquidGlassNavBar,
                                testTag = "appearance_liquid_glass_toggle"
                            )
                            Text(
                                tr(
                                    lang,
                                    "Floating frosted glass capsule with a draggable lens that distorts edge icons as you scrub between tabs.",
                                    "Capsula flottante in vetro satinato con lente trascinabile che distorce le icone laterali mentre scorri tra le schede."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AnimatedVisibility(
                                visible = state.prefs.liquidGlassNavBar,
                                enter = if (effectiveReducedGlass) {
                                    fadeIn(tween(0))
                                } else {
                                    expandVertically(
                                        animationSpec = spring(
                                            dampingRatio = 0.72f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) + fadeIn(tween(220))
                                },
                                exit = if (effectiveReducedGlass) {
                                    fadeOut(tween(0))
                                } else {
                                    shrinkVertically(
                                        animationSpec = tween(200)
                                    ) + fadeOut(tween(140))
                                }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 14.dp)
                                        .testTag("appearance_liquid_glass_controls"),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LiquidGlassPreviewStrip(
                                        themeMode = state.prefs.themeMode,
                                        transparency = state.prefs.liquidGlassTransparency
                                    )
                                    LabeledSlider(
                                        label = tr(lang, "Glass transparency", "Trasparenza vetro"),
                                        value = state.prefs.liquidGlassTransparency,
                                        onValueChange = onLiquidGlassTransparency,
                                        range = 0.15f..0.90f,
                                        valueText = "${(state.prefs.liquidGlassTransparency * 100).toInt()}%"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            tr(lang, "Frosted", "Satinato"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            tr(lang, "Crystal", "Cristallino"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsRoute.LANGUAGE -> {
                    item {
                        ForgeCard {
                            Text(UiStrings.languageSubtitle(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                AppLanguage.entries.forEach { l ->
                                    val active = l == lang
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onLanguage(l) }
                                            .testTag("settings_lang_${l.code}"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                    ) {
                                        Row(
                                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Image(
                                                    painterResource(l.flagRes),
                                                    contentDescription = l.nativeName,
                                                    modifier = Modifier.size(width = 30.dp, height = 20.dp).clip(RoundedCornerShape(3.dp))
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(l.nativeName, style = MaterialTheme.typography.titleMedium)
                                                    if (l.englishName != l.nativeName) {
                                                        Text(
                                                            "${l.englishName} · ${l.code.uppercase()}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                            if (active) Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                SettingsRoute.LEARNING -> {
                    item {
                        ForgeCard {
                            Text(tr(lang, "Explanation depth", "Profondità spiegazioni"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                SelectablePill(tr(lang, "Simple", "Semplice"), state.prefs.explanationDepth == ExplanationDepth.SIMPLE, { onExplanationDepth(ExplanationDepth.SIMPLE) })
                                SelectablePill(tr(lang, "Balanced", "Bilanciata"), state.prefs.explanationDepth == ExplanationDepth.BALANCED, { onExplanationDepth(ExplanationDepth.BALANCED) })
                                SelectablePill(tr(lang, "Mathematical", "Matematica"), state.prefs.explanationDepth == ExplanationDepth.MATHEMATICAL, { onExplanationDepth(ExplanationDepth.MATHEMATICAL) })
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(tr(lang, "Preferred difficulty", "Difficoltà preferita"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                Difficulty.entries.forEach { d ->
                                    SelectablePill(d.label.get(lang), state.prefs.defaultDifficulty == d, { onDefaultDifficulty(d) })
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(tr(lang, "Exercise feedback", "Feedback esercizi"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                SelectablePill(tr(lang, "Immediate colors", "Colori immediati"), state.prefs.feedbackStyle == FeedbackStyle.IMMEDIATE, { onFeedbackStyle(FeedbackStyle.IMMEDIATE) })
                                SelectablePill(tr(lang, "Summary only", "Solo riepilogo"), state.prefs.feedbackStyle == FeedbackStyle.AFTER_CHECK, { onFeedbackStyle(FeedbackStyle.AFTER_CHECK) })
                            }
                        }
                    }
                    item {
                        ForgeCard {
                            SettingToggleRow(UiStrings.showDerivations(lang), state.prefs.showDerivations, onShowDerivations)
                            SettingToggleRow(UiStrings.enableHints(lang), state.prefs.enableHints, onEnableHints)
                            SettingToggleRow(tr(lang, "Scroll to top on next lesson", "Torna in cima alla nuova lezione"), state.prefs.autoScrollNext, onAutoScrollNext)
                        }
                    }
                }

                SettingsRoute.ACCESSIBILITY -> {
                    item {
                        ForgeCard {
                            LabeledSlider(
                                label = UiStrings.textSize(lang),
                                valueText = "${(state.prefs.fontScale * 100).toInt()}%",
                                value = state.prefs.fontScale,
                                range = 0.85f..1.25f,
                                onValueChange = onFontScale
                            )
                            Spacer(Modifier.height(6.dp))
                            SettingToggleRow(UiStrings.reducedMotion(lang), state.prefs.reducedMotion, onReducedMotion)
                        }
                    }
                    item {
                        ForgeCard {
                            Text(tr(lang, "Live reading preview", "Anteprima lettura dal vivo"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                tr(
                                    lang,
                                    "Attention lets every token weigh every other token using scaled dot products.",
                                    "L'attenzione permette a ogni token di pesare tutti gli altri con prodotti scalari scalati."
                                ),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(10.dp))
                            LatexFormulaBox(
                                latex = "\\Attention(Q,K,V) = \\softmax\\left(\\frac{QK^T}{\\sqrt{d_k}}\\right)V",
                                fontSize = (15f * state.prefs.fontScale).sp
                            )
                        }
                    }
                }

                SettingsRoute.DATA_STORAGE -> {
                    item {
                        ForgeCard {
                            Text(tr(lang, "Local Room database summary", "Riepilogo database locale Room"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            HorizontalOptionRow(contentPadding = PaddingValues(0.dp)) {
                                MetricChip(tr(lang, "Lessons", "Lezioni"), "${state.lessonProgress.size}")
                                MetricChip(tr(lang, "Exercises", "Esercizi"), "${state.exerciseAttempts.size}")
                                MetricChip(tr(lang, "Notes", "Note"), "${state.notes.size}")
                                MetricChip(tr(lang, "Projects", "Progetti"), "${state.projects.size}")
                                MetricChip(tr(lang, "Runs", "Run"), "${state.runs.size}")
                                MetricChip(tr(lang, "Challenges", "Sfide"), "${state.challenges.size}")
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                tr(
                                    lang,
                                    "All data is stored exclusively inside ML Forge's private offline database on your device. No cloud sync or external servers are used.",
                                    "Tutti i dati restano esclusivamente nel database privato offline del dispositivo. Nessun cloud o server esterno."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        ForgeCard {
                            Text(tr(lang, "Storage cleanup", "Pulizia archiviazione"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedForgeButton(UiStrings.clearBookmarks(lang), { confirmAction = UiStrings.clearBookmarks(lang) to onClearBookmarks }, Modifier.fillMaxWidth())
                                OutlinedForgeButton(UiStrings.clearNotes(lang), { confirmAction = UiStrings.clearNotes(lang) to onClearNotes }, Modifier.fillMaxWidth())
                                OutlinedForgeButton(UiStrings.clearProjects(lang), { confirmAction = UiStrings.clearProjects(lang) to onClearProjects }, Modifier.fillMaxWidth())
                            }
                        }
                    }
                }

                SettingsRoute.BACKUP -> {
                    item {
                        ForgeCard {
                            Text(tr(lang, "Backups & exports", "Backup ed esportazioni"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                PrimaryForgeButton(
                                    label = UiStrings.exportBackup(lang),
                                    icon = Icons.Default.Download,
                                    onClick = { exportJsonLauncher.launch("ml_forge_backup.json") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedForgeButton(
                                    label = UiStrings.importBackup(lang),
                                    icon = Icons.Default.Upload,
                                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedForgeButton(
                                    label = UiStrings.exportNotes(lang),
                                    icon = Icons.Default.Download,
                                    onClick = { exportNotesLauncher.launch("ml_forge_notes.txt") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            statusMessage?.let {
                                Spacer(Modifier.height(8.dp))
                                Text(it, style = MaterialTheme.typography.bodySmall, color = SemanticSuccess)
                            }
                        }
                    }
                    item {
                        ForgeCard {
                            Text(tr(lang, "Reset options", "Opzioni di ripristino"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedForgeButton(UiStrings.resetProgress(lang), { confirmAction = UiStrings.resetProgress(lang) to onResetProgress }, Modifier.fillMaxWidth())
                                OutlinedForgeButton(UiStrings.resetSettings(lang), { confirmAction = UiStrings.resetSettings(lang) to onResetSettings }, Modifier.fillMaxWidth())
                            }
                        }
                    }
                }

                SettingsRoute.SUPPORT -> supportSubscreen(
                    language = lang,
                    onLinkFeedback = { msg -> statusMessage = msg }
                )

                SettingsRoute.ABOUT -> {
                    item {
                        ForgeCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("ML Forge", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = SemanticSuccess.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        tr(lang, "Offline Core · Optional AI", "Core Offline · IA Opzionale"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SemanticSuccess,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        "MIT License",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                tr(
                                    lang,
                                    "Core lessons, interactive laboratories, LaTeX math rendering, datasets, ML Project Studio, NumPy sandbox, and exercises work 100% offline. Optional AI Tutor & Studio connect directly only to your chosen provider using keys encrypted in Android Keystore. Zero accounts, zero analytics.",
                                    "Lezioni, laboratori, rendering LaTeX, dataset, ML Project Studio, sandbox NumPy ed esercizi funzionano offline al 100%. Il Tutor IA opzionale si collega solo al provider scelto usando chiavi cifrate in Android Keystore. Zero account, zero tracciamento."
                                ),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedForgeButton(
                                    label = tr(lang, "GitHub Repo", "Repository"),
                                    onClick = { AppLinks.openExternalUrl(context, AppLinks.REPO_URL) },
                                    modifier = Modifier.weight(1f),
                                    testTag = "about_open_repo_btn"
                                )
                                OutlinedForgeButton(
                                    label = tr(lang, "Support", "Supporto"),
                                    onClick = { route = SettingsRoute.SUPPORT },
                                    modifier = Modifier.weight(1f),
                                    testTag = "about_open_support_btn"
                                )
                            }
                        }
                    }

                    // Application Updates card (GitHub Releases API, ETag cached)
                    item {
                        ForgeCard(modifier = Modifier.testTag("about_updates_card")) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(tr(lang, "Updates", "Aggiornamenti"), style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(Modifier.height(6.dp))
                            SettingToggleRow(
                                label = tr(lang, "Check for updates on app startup", "Controlla aggiornamenti all'avvio"),
                                checked = state.prefs.autoCheckUpdates,
                                onCheckedChange = onAutoCheckUpdates
                            )
                            Text(
                                tr(
                                    lang,
                                    "Off by default to keep ML Forge fully offline until you opt in. Checks github.com/JuggyBob/MLForge releases without an account.",
                                    "Disattivato di default per restare completamente offline. Controlla i rilasci su github.com/JuggyBob/MLForge senza account."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))

                            if (updateCheckState is UpdateCheckState.Checking) {
                                ForgeWavyLoadingBar(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
                            }

                            val (statusTitle, statusDetail, statusColor) = when (val st = updateCheckState) {
                                UpdateCheckState.Idle -> Triple(
                                    tr(lang, "Ready to check", "Pronto al controllo"),
                                    if (state.prefs.lastUpdateCheckAtMs > 0L) {
                                        val mins = ((System.currentTimeMillis() - state.prefs.lastUpdateCheckAtMs) / 60_000L).coerceAtLeast(0L)
                                        trFmt(lang, "Last checked {0} min ago", "Ultimo controllo {0} min fa", mins)
                                    } else tr(lang, "No update check run yet.", "Nessun controllo eseguito."),
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                UpdateCheckState.Checking -> Triple(
                                    tr(lang, "Checking GitHub Releases…", "Controllo rilasci GitHub…"),
                                    AppLinks.REPO_URL,
                                    MaterialTheme.colorScheme.primary
                                )
                                is UpdateCheckState.UpdateAvailable -> Triple(
                                    trFmt(lang, "Update available: {0}", "Aggiornamento disponibile: {0}", st.release.tagName),
                                    st.release.summaryLine.ifBlank { tr(lang, "Tap below to read release notes and install.", "Tocca sotto per note e installazione.") },
                                    SemanticSuccess
                                )
                                is UpdateCheckState.UpToDate -> Triple(
                                    tr(lang, "You are up to date", "App aggiornata"),
                                    trFmt(lang, "Installed v{0} (latest {1})", "Installata v{0} (ultima {1})", st.installedVersion, st.latestTag),
                                    SemanticSuccess
                                )
                                is UpdateCheckState.NoReleasesYet -> Triple(
                                    tr(lang, "No published releases yet", "Nessun rilascio pubblicato"),
                                    tr(lang, "The repository does not have a published stable release yet.", "Il repository non ha ancora un rilascio stabile."),
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                UpdateCheckState.Offline -> Triple(
                                    tr(lang, "Offline — cannot check right now", "Offline — impossibile controllare"),
                                    tr(lang, "Connect to the internet and try again.", "Connettiti a internet e riprova."),
                                    ClassColorB
                                )
                                is UpdateCheckState.RateLimited -> Triple(
                                    tr(lang, "GitHub rate limit reached", "Limite richieste GitHub raggiunto"),
                                    tr(lang, "Too many unauthenticated checks. Please retry later.", "Troppe richieste recenti. Riprova più tardi."),
                                    ClassColorB
                                )
                                is UpdateCheckState.ServerUnavailable -> Triple(
                                    trFmt(lang, "GitHub unavailable (HTTP {0})", "GitHub non disponibile (HTTP {0})", st.httpCode),
                                    tr(lang, "Please try again in a few minutes.", "Riprova tra qualche minuto."),
                                    ClassColorB
                                )
                                is UpdateCheckState.InvalidReleaseData -> Triple(
                                    tr(lang, "Invalid release data", "Dati di rilascio non validi"),
                                    st.reason,
                                    ClassColorB
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = statusColor.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth().testTag("about_update_status_banner")
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(statusTitle, style = MaterialTheme.typography.labelLarge, color = statusColor)
                                    Text(statusDetail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                PrimaryForgeButton(
                                    label = tr(lang, "Check for updates", "Controlla aggiornamenti"),
                                    icon = Icons.Default.Refresh,
                                    enabled = updateCheckState !is UpdateCheckState.Checking,
                                    onClick = onCheckForUpdates,
                                    modifier = Modifier.weight(1f),
                                    testTag = "about_check_updates_btn"
                                )
                                if (updateCheckState is UpdateCheckState.UpdateAvailable) {
                                    OutlinedForgeButton(
                                        label = tr(lang, "Release Notes", "Note"),
                                        onClick = onOpenUpdateDialog,
                                        testTag = "about_open_update_dialog_btn"
                                    )
                                }
                            }
                        }
                    }

                    item {
                        ForgeCard {
                            Text(tr(lang, "Bundled licenses & credits", "Licenze e crediti inclusi"), style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                trFmt(
                                    lang,
                                    "• Typefaces ({0} offline bundled): {1} (SIL OFL 1.1 / Apache 2.0), stored locally in res/font.\n• Math Rendering: Built-in native Jetpack Compose LaTeX AST parser & renderer.\n• Datasets: Fisher's Iris sample (Public Domain / CC0) & ML Forge educational synthetic datasets.\n• Libraries: Kotlin Coroutines, Jetpack Compose, Material 3, Room, DataStore (see THIRD_PARTY_NOTICES.md in repo).",
                                    "• Font ({0} inclusi offline): {1} (SIL OFL 1.1 / Apache 2.0), salvati in res/font.\n• Rendering matematico: Parser e renderer LaTeX nativo in Jetpack Compose.\n• Dataset: campione Iris di Fisher (Pubblico dominio / CC0) e dataset didattici sintetici ML Forge.\n• Librerie: Kotlin Coroutines, Jetpack Compose, Material 3, Room, DataStore (vedi THIRD_PARTY_NOTICES.md).",
                                    FontChoice.entries.size,
                                    FontChoice.entries.joinToString(", ") { it.displayName }
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
    }

    if (showColorWheel) {
        ColorWheelDialog(
            initialHex = state.prefs.accentHex,
            language = lang,
            onSelectHex = onAccentHex,
            onRestoreDefault = { onAccentHex(DEFAULT_ACCENT_HEX) },
            onDismiss = { showColorWheel = false }
        )
    }

    previewFont?.let { font ->
        FontPreviewSheet(
            font = font,
            isSelected = state.prefs.fontChoice == font,
            language = lang,
            onApply = { onFontChoice(font) },
            onDismiss = { previewFont = null }
        )
    }

    confirmAction?.let { (title, action) ->
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text(title) },
            text = { Text(UiStrings.destructiveWarning(lang)) },
            confirmButton = {
                TextButton(onClick = { action(); confirmAction = null }) {
                    Text(UiStrings.confirm(lang), color = ClassColorB)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) {
                    Text(UiStrings.cancel(lang))
                }
            }
        )
    }
}

@Composable
private fun SettingsGroupRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    summary: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ) {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Text(summary, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
