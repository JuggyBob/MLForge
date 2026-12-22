package com.example.core.persistence

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.ai.AIModelInfo
import com.example.core.ai.AIPermissions
import com.example.core.ai.AIProviderType
import com.example.core.ai.CustomEndpointConfig
import com.example.core.ai.LearningProfile
import com.example.core.ai.ModelCapabilityRegistry
import com.example.core.data.Difficulty
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ml_forge_prefs")

enum class ThemeMode { LIGHT, DARK, AMOLED }

enum class FontChoice(
    val displayName: String,
    val categoryEn: String,
    val categoryIt: String
) {
    POPPINS("Poppins", "Geometric Sans", "Sans Geometrico"),
    INTER("Inter", "UI Sans", "Sans UI"),
    ROBOTO("Roboto", "Classic Android", "Classico Android"),
    PLUS_JAKARTA_SANS("Plus Jakarta Sans", "Modern Sans", "Sans Moderno"),
    LATO("Lato", "Warm Humanist", "Umanistico Caldo"),
    NUNITO_SANS("Nunito Sans", "Friendly Rounded", "Arrotondato Leggibile"),
    OPEN_SANS("Open Sans", "Clean Editorial", "Editoriale Pulito"),
    MONTSERRAT("Montserrat", "Crisp Display", "Display Nitido"),
    MANROPE("Manrope", "Modern Geometric", "Geometrico Moderno"),
    DM_SANS("DM Sans", "Low-Contrast Sans", "Sans Basso Contrasto"),
    SOURCE_SANS_3("Source Sans 3", "Technical Docs", "Documentazione Tecnica"),
    IBM_PLEX_SANS("IBM Plex Sans", "Engineering Sans", "Sans Ingegneristico"),
    MERRIWEATHER("Merriweather", "Reading Serif", "Serif da Lettura"),
    JETBRAINS_MONO("JetBrains Mono", "Coding Monospace", "Monospazio Codice"),
    FIRA_CODE("Fira Code", "Ligature Monospace", "Monospazio Tecnico");

    fun category(lang: AppLanguage): String = tr(lang, categoryEn, categoryIt)
}

enum class ExplanationDepth { SIMPLE, BALANCED, MATHEMATICAL }

enum class FeedbackStyle { IMMEDIATE, AFTER_CHECK }

const val DEFAULT_ACCENT_HEX = "#10B981" // Crisp Emerald

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentHex: String = DEFAULT_ACCENT_HEX,
    val fontChoice: FontChoice = FontChoice.POPPINS,
    val fontScale: Float = 1.0f,
    val reducedMotion: Boolean = false,
    val expressiveAnimations: Boolean = true,
    val liquidGlassNavBar: Boolean = true,
    val liquidGlassTransparency: Float = 0.55f,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.systemDefault(),
    val showDerivations: Boolean = true,
    val enableHints: Boolean = true,
    val defaultDifficulty: Difficulty = Difficulty.BEGINNER,
    val explanationDepth: ExplanationDepth = ExplanationDepth.BALANCED,
    val feedbackStyle: FeedbackStyle = FeedbackStyle.IMMEDIATE,
    val autoScrollNext: Boolean = true,
    // Exercise preferences
    val defaultSessionLength: Int = 5,
    val showWorkedSolutionsAuto: Boolean = false,
    val defaultNumericTolerance: Float = 0.05f,
    // AI provider selection (keys are NEVER stored in DataStore — only in AndroidSecureKeyVault!)
    val activeProvider: AIProviderType = AIProviderType.GEMINI,
    val activeModelId: String = AIProviderType.GEMINI.defaultModel,
    val visionProvider: AIProviderType? = null,
    val visionModelId: String = "",
    val generationProvider: AIProviderType? = null,
    val generationModelId: String = "",
    val customEndpoint: CustomEndpointConfig = CustomEndpointConfig(),
    val aiPermissions: AIPermissions = AIPermissions(),
    val learningProfile: LearningProfile = LearningProfile(),
    val cachedModelsJson: String = "{}",
    val cachedModelsTsJson: String = "{}",
    // GitHub update checker (offline-first: auto-check defaults to false)
    val autoCheckUpdates: Boolean = false,
    val dismissedUpdateVersion: String = "",
    val cachedReleaseEtag: String = "",
    val cachedReleaseJson: String = "",
    val lastUpdateCheckAtMs: Long = 0L
) {
    fun cachedModelsFor(provider: AIProviderType): List<AIModelInfo> =
        decodeCachedModels(provider, cachedModelsJson)

    fun cachedRefreshAtFor(provider: AIProviderType): Long? =
        runCatching {
            val obj = JSONObject(cachedModelsTsJson.ifBlank { "{}" })
            if (obj.has(provider.id)) obj.optLong(provider.id).takeIf { it > 0L } else null
        }.getOrNull()
}

private fun decodeCachedModels(provider: AIProviderType, rawJson: String): List<AIModelInfo> =
    runCatching {
        val root = JSONObject(rawJson.ifBlank { "{}" })
        val arr = root.optJSONArray(provider.id) ?: return emptyList()
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                if (id.isBlank()) continue
                val displayName = obj.optString("name", id)
                val ctx = obj.optInt("ctx", 0).takeIf { it > 0 }
                add(
                    ModelCapabilityRegistry.enrichModel(
                        provider,
                        AIModelInfo(
                            id = id,
                            displayName = displayName,
                            provider = provider,
                            capabilities = ModelCapabilityRegistry.inferCapabilities(provider, id)
                                .copy(contextWindowTokens = ctx)
                        )
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val EXPRESSIVE_ANIMATIONS = booleanPreferencesKey("expressive_animations")
        val LIQUID_GLASS_NAV = booleanPreferencesKey("liquid_glass_nav_bar")
        val LIQUID_GLASS_TRANSPARENCY = floatPreferencesKey("liquid_glass_transparency")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LANGUAGE = stringPreferencesKey("language")
        val SHOW_DERIVATIONS = booleanPreferencesKey("show_derivations")
        val ENABLE_HINTS = booleanPreferencesKey("enable_hints")
        val DEFAULT_DIFFICULTY = stringPreferencesKey("default_difficulty")
        val EXPLANATION_DEPTH = stringPreferencesKey("explanation_depth")
        val FEEDBACK_STYLE = stringPreferencesKey("feedback_style")
        val AUTO_SCROLL_NEXT = booleanPreferencesKey("auto_scroll_next")

        val SESSION_LEN = intPreferencesKey("default_session_length")
        val SHOW_WORKED_AUTO = booleanPreferencesKey("show_worked_solutions_auto")
        val NUMERIC_TOLERANCE = floatPreferencesKey("default_numeric_tolerance")

        val ACTIVE_PROVIDER = stringPreferencesKey("active_ai_provider")
        val ACTIVE_MODEL = stringPreferencesKey("active_ai_model")
        val VISION_PROVIDER = stringPreferencesKey("vision_ai_provider")
        val VISION_MODEL = stringPreferencesKey("vision_ai_model")
        val GEN_PROVIDER = stringPreferencesKey("gen_ai_provider")
        val GEN_MODEL = stringPreferencesKey("gen_ai_model")

        val CUSTOM_NAME = stringPreferencesKey("custom_ai_name")
        val CUSTOM_URL = stringPreferencesKey("custom_ai_url")
        val CUSTOM_MODEL = stringPreferencesKey("custom_ai_model")
        val CUSTOM_HEADER_NAME = stringPreferencesKey("custom_ai_hdr_name")
        val CUSTOM_HEADER_VAL = stringPreferencesKey("custom_ai_hdr_val")
        val CUSTOM_ALLOW_HTTP = booleanPreferencesKey("custom_ai_allow_http")

        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_PRIVACY_ACCEPTED = booleanPreferencesKey("ai_privacy_accepted")
        val AI_ALLOW_PERSONALIZATION = booleanPreferencesKey("ai_allow_personalization")
        val AI_INC_LESSON = booleanPreferencesKey("ai_inc_lesson")
        val AI_INC_LAB = booleanPreferencesKey("ai_inc_lab")
        val AI_INC_EXERCISE = booleanPreferencesKey("ai_inc_exercise")
        val AI_INC_PROGRESS = booleanPreferencesKey("ai_inc_progress")
        val AI_INC_HISTORY = booleanPreferencesKey("ai_inc_history")
        val AI_STORE_CONV = booleanPreferencesKey("ai_store_conv")
        val AI_SHOW_CTX_PREVIEW = booleanPreferencesKey("ai_show_ctx_preview")
        val AI_AUTO_SPEAK = booleanPreferencesKey("ai_auto_speak")
        val AI_SPEECH_RATE = floatPreferencesKey("ai_speech_rate")
        val AI_TEMPERATURE = floatPreferencesKey("ai_temperature")
        val AI_MAX_TOKENS = intPreferencesKey("ai_max_tokens")
        val AI_CUSTOM_HINT = stringPreferencesKey("ai_custom_hint")

        val PROF_NAME = stringPreferencesKey("prof_name")
        val PROF_MATH = stringPreferencesKey("prof_math")
        val PROF_LA = stringPreferencesKey("prof_la")
        val PROF_CALC = stringPreferencesKey("prof_calc")
        val PROF_STATS = stringPreferencesKey("prof_stats")
        val PROF_PYTHON = stringPreferencesKey("prof_python")
        val PROF_GOALS = stringPreferencesKey("prof_goals")
        val PROF_STYLE = stringPreferencesKey("prof_style")
        val PROF_STRUGGLE = stringPreferencesKey("prof_struggle")
        val PROF_STRONG = stringPreferencesKey("prof_strong")
        val CACHED_MODELS_JSON = stringPreferencesKey("cached_ai_models_json")
        val CACHED_MODELS_TS_JSON = stringPreferencesKey("cached_ai_models_ts_json")

        val UPDATE_AUTO_CHECK = booleanPreferencesKey("update_auto_check")
        val UPDATE_DISMISSED_VER = stringPreferencesKey("update_dismissed_version")
        val UPDATE_CACHED_ETAG = stringPreferencesKey("update_cached_etag")
        val UPDATE_CACHED_JSON = stringPreferencesKey("update_cached_release_json")
        val UPDATE_LAST_CHECK_MS = stringPreferencesKey("update_last_check_ms")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { p ->
        val activeProv = AIProviderType.fromId(p[Keys.ACTIVE_PROVIDER])
        val defProf = LearningProfile()
        UserPreferences(
            themeMode = ThemeMode.entries.firstOrNull { it.name == p[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            accentHex = p[Keys.ACCENT_HEX] ?: DEFAULT_ACCENT_HEX,
            fontChoice = FontChoice.entries.firstOrNull { it.name == p[Keys.FONT_CHOICE] } ?: FontChoice.POPPINS,
            fontScale = (p[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            expressiveAnimations = p[Keys.EXPRESSIVE_ANIMATIONS] ?: true,
            liquidGlassNavBar = p[Keys.LIQUID_GLASS_NAV] ?: true,
            liquidGlassTransparency = (p[Keys.LIQUID_GLASS_TRANSPARENCY] ?: 0.55f).coerceIn(0.15f, 0.90f),
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            language = p[Keys.LANGUAGE]?.let { AppLanguage.fromCode(it) } ?: AppLanguage.systemDefault(),
            showDerivations = p[Keys.SHOW_DERIVATIONS] ?: true,
            enableHints = p[Keys.ENABLE_HINTS] ?: true,
            defaultDifficulty = Difficulty.entries.firstOrNull { it.name == p[Keys.DEFAULT_DIFFICULTY] } ?: Difficulty.BEGINNER,
            explanationDepth = ExplanationDepth.entries.firstOrNull { it.name == p[Keys.EXPLANATION_DEPTH] } ?: ExplanationDepth.BALANCED,
            feedbackStyle = FeedbackStyle.entries.firstOrNull { it.name == p[Keys.FEEDBACK_STYLE] } ?: FeedbackStyle.IMMEDIATE,
            autoScrollNext = p[Keys.AUTO_SCROLL_NEXT] ?: true,
            defaultSessionLength = (p[Keys.SESSION_LEN] ?: 5).coerceIn(3, 20),
            showWorkedSolutionsAuto = p[Keys.SHOW_WORKED_AUTO] ?: false,
            defaultNumericTolerance = (p[Keys.NUMERIC_TOLERANCE] ?: 0.05f).coerceIn(0.001f, 0.5f),
            activeProvider = activeProv,
            activeModelId = p[Keys.ACTIVE_MODEL]?.takeIf { it.isNotBlank() } ?: activeProv.defaultModel,
            visionProvider = p[Keys.VISION_PROVIDER]?.takeIf { it.isNotBlank() }?.let { AIProviderType.fromId(it) },
            visionModelId = p[Keys.VISION_MODEL] ?: "",
            generationProvider = p[Keys.GEN_PROVIDER]?.takeIf { it.isNotBlank() }?.let { AIProviderType.fromId(it) },
            generationModelId = p[Keys.GEN_MODEL] ?: "",
            customEndpoint = CustomEndpointConfig(
                displayName = p[Keys.CUSTOM_NAME] ?: "Custom Endpoint",
                baseUrl = p[Keys.CUSTOM_URL] ?: "",
                modelId = p[Keys.CUSTOM_MODEL] ?: "",
                extraHeaderName = p[Keys.CUSTOM_HEADER_NAME] ?: "",
                extraHeaderValue = p[Keys.CUSTOM_HEADER_VAL] ?: "",
                allowInsecureHttp = p[Keys.CUSTOM_ALLOW_HTTP] ?: false
            ),
            aiPermissions = AIPermissions(
                aiEnabled = p[Keys.AI_ENABLED] ?: false,
                privacyNoticeAccepted = p[Keys.AI_PRIVACY_ACCEPTED] ?: false,
                allowPersonalization = p[Keys.AI_ALLOW_PERSONALIZATION] ?: true,
                includeLessonContext = p[Keys.AI_INC_LESSON] ?: true,
                includeExperimentContext = p[Keys.AI_INC_LAB] ?: true,
                includeExerciseAttempts = p[Keys.AI_INC_EXERCISE] ?: true,
                includeProgress = p[Keys.AI_INC_PROGRESS] ?: false,
                includeHistory = p[Keys.AI_INC_HISTORY] ?: true,
                storeConversations = p[Keys.AI_STORE_CONV] ?: true,
                showContextPreview = p[Keys.AI_SHOW_CTX_PREVIEW] ?: true,
                autoSpeakResponses = p[Keys.AI_AUTO_SPEAK] ?: false,
                speechRate = (p[Keys.AI_SPEECH_RATE] ?: 1.0f).coerceIn(0.6f, 1.8f),
                temperature = (p[Keys.AI_TEMPERATURE] ?: 0.4f).coerceIn(0.0f, 1.2f),
                maxTokens = (p[Keys.AI_MAX_TOKENS] ?: 1400).coerceIn(256, 4096),
                customSystemHint = p[Keys.AI_CUSTOM_HINT] ?: ""
            ),
            learningProfile = LearningProfile(
                displayName = p[Keys.PROF_NAME] ?: defProf.displayName,
                mathBackground = p[Keys.PROF_MATH] ?: defProf.mathBackground,
                linearAlgebraLevel = p[Keys.PROF_LA] ?: defProf.linearAlgebraLevel,
                calculusLevel = p[Keys.PROF_CALC] ?: defProf.calculusLevel,
                statsLevel = p[Keys.PROF_STATS] ?: defProf.statsLevel,
                pythonLevel = p[Keys.PROF_PYTHON] ?: defProf.pythonLevel,
                mlGoals = p[Keys.PROF_GOALS] ?: defProf.mlGoals,
                preferredStyle = p[Keys.PROF_STYLE] ?: defProf.preferredStyle,
                struggleTopics = p[Keys.PROF_STRUGGLE] ?: defProf.struggleTopics,
                strongestTopics = p[Keys.PROF_STRONG] ?: defProf.strongestTopics
            ),
            cachedModelsJson = p[Keys.CACHED_MODELS_JSON] ?: "{}",
            cachedModelsTsJson = p[Keys.CACHED_MODELS_TS_JSON] ?: "{}",
            autoCheckUpdates = p[Keys.UPDATE_AUTO_CHECK] ?: false,
            dismissedUpdateVersion = p[Keys.UPDATE_DISMISSED_VER] ?: "",
            cachedReleaseEtag = p[Keys.UPDATE_CACHED_ETAG] ?: "",
            cachedReleaseJson = p[Keys.UPDATE_CACHED_JSON] ?: "",
            lastUpdateCheckAtMs = p[Keys.UPDATE_LAST_CHECK_MS]?.toLongOrNull() ?: 0L
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) = context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setAccentHex(hex: String) = context.dataStore.edit { it[Keys.ACCENT_HEX] = hex.uppercase() }
    suspend fun setFontChoice(font: FontChoice) = context.dataStore.edit { it[Keys.FONT_CHOICE] = font.name }
    suspend fun setFontScale(scale: Float) = context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    suspend fun setReducedMotion(enabled: Boolean) = context.dataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    suspend fun setExpressiveAnimations(enabled: Boolean) = context.dataStore.edit { it[Keys.EXPRESSIVE_ANIMATIONS] = enabled }
    suspend fun setLiquidGlassNavBar(enabled: Boolean) = context.dataStore.edit { it[Keys.LIQUID_GLASS_NAV] = enabled }
    suspend fun setLiquidGlassTransparency(transparency: Float) = context.dataStore.edit {
        it[Keys.LIQUID_GLASS_TRANSPARENCY] = transparency.coerceIn(0.15f, 0.90f)
    }
    suspend fun setOnboardingCompleted(completed: Boolean) = context.dataStore.edit {
        it[Keys.ONBOARDING_COMPLETED] = completed
    }
    suspend fun setLanguage(lang: AppLanguage) = context.dataStore.edit { it[Keys.LANGUAGE] = lang.code }
    suspend fun setShowDerivations(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_DERIVATIONS] = show }
    suspend fun setEnableHints(enabled: Boolean) = context.dataStore.edit { it[Keys.ENABLE_HINTS] = enabled }
    suspend fun setDefaultDifficulty(d: Difficulty) = context.dataStore.edit { it[Keys.DEFAULT_DIFFICULTY] = d.name }
    suspend fun setExplanationDepth(d: ExplanationDepth) = context.dataStore.edit { it[Keys.EXPLANATION_DEPTH] = d.name }
    suspend fun setFeedbackStyle(f: FeedbackStyle) = context.dataStore.edit { it[Keys.FEEDBACK_STYLE] = f.name }
    suspend fun setAutoScrollNext(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_SCROLL_NEXT] = enabled }

    suspend fun setSessionLength(len: Int) = context.dataStore.edit { it[Keys.SESSION_LEN] = len.coerceIn(3, 20) }
    suspend fun setShowWorkedAuto(show: Boolean) = context.dataStore.edit { it[Keys.SHOW_WORKED_AUTO] = show }
    suspend fun setNumericTolerance(tol: Float) = context.dataStore.edit { it[Keys.NUMERIC_TOLERANCE] = tol.coerceIn(0.001f, 0.5f) }

    suspend fun setActiveProvider(provider: AIProviderType, modelId: String = provider.defaultModel) =
        context.dataStore.edit {
            it[Keys.ACTIVE_PROVIDER] = provider.id
            it[Keys.ACTIVE_MODEL] = modelId
        }

    suspend fun setVisionOverride(provider: AIProviderType?, modelId: String) =
        context.dataStore.edit {
            it[Keys.VISION_PROVIDER] = provider?.id ?: ""
            it[Keys.VISION_MODEL] = modelId
        }

    suspend fun setGenerationOverride(provider: AIProviderType?, modelId: String) =
        context.dataStore.edit {
            it[Keys.GEN_PROVIDER] = provider?.id ?: ""
            it[Keys.GEN_MODEL] = modelId
        }

    suspend fun setCustomEndpoint(cfg: CustomEndpointConfig) = context.dataStore.edit {
        it[Keys.CUSTOM_NAME] = cfg.displayName
        it[Keys.CUSTOM_URL] = cfg.baseUrl.trim()
        it[Keys.CUSTOM_MODEL] = cfg.modelId.trim()
        it[Keys.CUSTOM_HEADER_NAME] = cfg.extraHeaderName.trim()
        it[Keys.CUSTOM_HEADER_VAL] = cfg.extraHeaderValue.trim()
        it[Keys.CUSTOM_ALLOW_HTTP] = cfg.allowInsecureHttp
    }

    suspend fun saveCachedModels(provider: AIProviderType, models: List<AIModelInfo>, timestampMs: Long = System.currentTimeMillis()) =
        context.dataStore.edit { p ->
            val root = runCatching { JSONObject((p[Keys.CACHED_MODELS_JSON] ?: "{}").ifBlank { "{}" }) }.getOrDefault(JSONObject())
            val arr = JSONArray()
            models.take(200).forEach { m ->
                arr.put(
                    JSONObject()
                        .put("id", m.id)
                        .put("name", m.displayName)
                        .put("ctx", m.capabilities.contextWindowTokens ?: 0)
                )
            }
            root.put(provider.id, arr)
            val tsRoot = runCatching { JSONObject((p[Keys.CACHED_MODELS_TS_JSON] ?: "{}").ifBlank { "{}" }) }.getOrDefault(JSONObject())
            tsRoot.put(provider.id, timestampMs)
            p[Keys.CACHED_MODELS_JSON] = root.toString()
            p[Keys.CACHED_MODELS_TS_JSON] = tsRoot.toString()
        }

    suspend fun setAutoCheckUpdates(enabled: Boolean) = context.dataStore.edit {
        it[Keys.UPDATE_AUTO_CHECK] = enabled
    }

    suspend fun setDismissedUpdateVersion(versionTag: String) = context.dataStore.edit {
        it[Keys.UPDATE_DISMISSED_VER] = versionTag.trim()
    }

    suspend fun saveUpdateCheckCache(etag: String?, releaseJson: String?, checkedAtMs: Long) =
        context.dataStore.edit { p ->
            if (etag != null) p[Keys.UPDATE_CACHED_ETAG] = etag
            if (releaseJson != null) p[Keys.UPDATE_CACHED_JSON] = releaseJson
            p[Keys.UPDATE_LAST_CHECK_MS] = checkedAtMs.toString()
        }

    suspend fun setAIPermissions(p: AIPermissions) = context.dataStore.edit {
        it[Keys.AI_ENABLED] = p.aiEnabled
        it[Keys.AI_PRIVACY_ACCEPTED] = p.privacyNoticeAccepted
        it[Keys.AI_ALLOW_PERSONALIZATION] = p.allowPersonalization
        it[Keys.AI_INC_LESSON] = p.includeLessonContext
        it[Keys.AI_INC_LAB] = p.includeExperimentContext
        it[Keys.AI_INC_EXERCISE] = p.includeExerciseAttempts
        it[Keys.AI_INC_PROGRESS] = p.includeProgress
        it[Keys.AI_INC_HISTORY] = p.includeHistory
        it[Keys.AI_STORE_CONV] = p.storeConversations
        it[Keys.AI_SHOW_CTX_PREVIEW] = p.showContextPreview
        it[Keys.AI_AUTO_SPEAK] = p.autoSpeakResponses
        it[Keys.AI_SPEECH_RATE] = p.speechRate.coerceIn(0.6f, 1.8f)
        it[Keys.AI_TEMPERATURE] = p.temperature.coerceIn(0.0f, 1.2f)
        it[Keys.AI_MAX_TOKENS] = p.maxTokens.coerceIn(256, 4096)
        it[Keys.AI_CUSTOM_HINT] = p.customSystemHint
    }

    suspend fun setLearningProfile(prof: LearningProfile) = context.dataStore.edit {
        it[Keys.PROF_NAME] = prof.displayName
        it[Keys.PROF_MATH] = prof.mathBackground
        it[Keys.PROF_LA] = prof.linearAlgebraLevel
        it[Keys.PROF_CALC] = prof.calculusLevel
        it[Keys.PROF_STATS] = prof.statsLevel
        it[Keys.PROF_PYTHON] = prof.pythonLevel
        it[Keys.PROF_GOALS] = prof.mlGoals
        it[Keys.PROF_STYLE] = prof.preferredStyle
        it[Keys.PROF_STRUGGLE] = prof.struggleTopics
        it[Keys.PROF_STRONG] = prof.strongestTopics
    }

    suspend fun applyAll(prefs: UserPreferences) = context.dataStore.edit {
        it[Keys.THEME_MODE] = prefs.themeMode.name
        it[Keys.ACCENT_HEX] = prefs.accentHex
        it[Keys.FONT_CHOICE] = prefs.fontChoice.name
        it[Keys.FONT_SCALE] = prefs.fontScale
        it[Keys.REDUCED_MOTION] = prefs.reducedMotion
        it[Keys.EXPRESSIVE_ANIMATIONS] = prefs.expressiveAnimations
        it[Keys.LIQUID_GLASS_NAV] = prefs.liquidGlassNavBar
        it[Keys.LIQUID_GLASS_TRANSPARENCY] = prefs.liquidGlassTransparency
        it[Keys.LANGUAGE] = prefs.language.code
        it[Keys.SHOW_DERIVATIONS] = prefs.showDerivations
        it[Keys.ENABLE_HINTS] = prefs.enableHints
        it[Keys.DEFAULT_DIFFICULTY] = prefs.defaultDifficulty.name
        it[Keys.EXPLANATION_DEPTH] = prefs.explanationDepth.name
        it[Keys.FEEDBACK_STYLE] = prefs.feedbackStyle.name
        it[Keys.AUTO_SCROLL_NEXT] = prefs.autoScrollNext
        it[Keys.SESSION_LEN] = prefs.defaultSessionLength
        it[Keys.SHOW_WORKED_AUTO] = prefs.showWorkedSolutionsAuto
        it[Keys.NUMERIC_TOLERANCE] = prefs.defaultNumericTolerance
        it[Keys.ACTIVE_PROVIDER] = prefs.activeProvider.id
        it[Keys.ACTIVE_MODEL] = prefs.activeModelId
        it[Keys.VISION_PROVIDER] = prefs.visionProvider?.id ?: ""
        it[Keys.VISION_MODEL] = prefs.visionModelId
        it[Keys.GEN_PROVIDER] = prefs.generationProvider?.id ?: ""
        it[Keys.GEN_MODEL] = prefs.generationModelId
        it[Keys.CUSTOM_NAME] = prefs.customEndpoint.displayName
        it[Keys.CUSTOM_URL] = prefs.customEndpoint.baseUrl
        it[Keys.CUSTOM_MODEL] = prefs.customEndpoint.modelId
        it[Keys.CUSTOM_HEADER_NAME] = prefs.customEndpoint.extraHeaderName
        it[Keys.CUSTOM_HEADER_VAL] = prefs.customEndpoint.extraHeaderValue
        it[Keys.CUSTOM_ALLOW_HTTP] = prefs.customEndpoint.allowInsecureHttp
    }.also {
        setAIPermissions(prefs.aiPermissions)
        setLearningProfile(prefs.learningProfile)
    }

    suspend fun resetDefaults() = applyAll(UserPreferences(onboardingCompleted = true))
}
