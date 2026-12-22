package com.example.core.ai

import com.example.core.persistence.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Central AI request router handling:
 * - Privacy/enablement gating
 * - Provider/model task routing (general / vision / content generation)
 * - Capability checks (never silently drop image attachments on non-vision models)
 * - HTTPS validation for custom endpoints
 * - Duplicate-request guard
 * - Connection test & model listing
 */
class AIRouter(private val keyVault: ApiKeyVault) {
    private val requestInFlight = AtomicBoolean(false)

    data class ResolvedEndpoint(
        val provider: AIProviderType,
        val modelId: String,
        val baseUrl: String,
        val allowInsecureHttp: Boolean,
        val extraHeaderName: String,
        val extraHeaderValue: String,
        val capabilities: ModelCapabilities
    )

    fun resolveEndpoint(prefs: UserPreferences, task: AITaskType, hasImages: Boolean): ResolvedEndpoint {
        val provider = when {
            hasImages && prefs.visionProvider != null -> prefs.visionProvider
            task == AITaskType.VISION_MATH && prefs.visionProvider != null -> prefs.visionProvider
            task == AITaskType.CONTENT_GENERATION && prefs.generationProvider != null -> prefs.generationProvider
            else -> prefs.activeProvider
        }
        val modelId = when {
            hasImages && prefs.visionProvider != null && prefs.visionModelId.isNotBlank() -> prefs.visionModelId
            task == AITaskType.VISION_MATH && prefs.visionProvider != null && prefs.visionModelId.isNotBlank() -> prefs.visionModelId
            task == AITaskType.CONTENT_GENERATION && prefs.generationProvider != null && prefs.generationModelId.isNotBlank() -> prefs.generationModelId
            provider == AIProviderType.CUSTOM_OPENAI && prefs.customEndpoint.modelId.isNotBlank() -> prefs.customEndpoint.modelId
            else -> prefs.activeModelId.ifBlank { provider.defaultModel }
        }
        val baseUrl = if (provider == AIProviderType.CUSTOM_OPENAI) {
            prefs.customEndpoint.baseUrl.ifBlank { provider.defaultBaseUrl }
        } else {
            provider.defaultBaseUrl
        }
        return ResolvedEndpoint(
            provider = provider,
            modelId = modelId,
            baseUrl = baseUrl,
            allowInsecureHttp = prefs.customEndpoint.allowInsecureHttp,
            extraHeaderName = if (provider == AIProviderType.CUSTOM_OPENAI) prefs.customEndpoint.extraHeaderName else "",
            extraHeaderValue = if (provider == AIProviderType.CUSTOM_OPENAI) prefs.customEndpoint.extraHeaderValue else "",
            capabilities = ModelCapabilityRegistry.inferCapabilities(provider, modelId)
        )
    }

    fun preflightCheck(
        prefs: UserPreferences,
        endpoint: ResolvedEndpoint,
        hasImages: Boolean
    ): AIError? {
        if (!prefs.aiPermissions.aiEnabled) {
            return AIError(AIErrorCode.DISABLED, "Enable AI features in Settings → AI Preferences & Privacy to send messages.")
        }
        val urlErr = AIHttpClient.validateBaseUrl(endpoint.provider, endpoint.baseUrl, endpoint.allowInsecureHttp)
        if (urlErr != null) return urlErr

        val apiKey = keyVault.getKey(endpoint.provider).orEmpty()
        if (endpoint.provider != AIProviderType.CUSTOM_OPENAI && apiKey.isBlank()) {
            return AIError(
                AIErrorCode.MISSING_API_KEY,
                "No API key saved for ${endpoint.provider.displayName}. Add one in Settings → AI Providers."
            )
        }
        if (hasImages && endpoint.capabilities.vision == CapabilityState.UNSUPPORTED) {
            return AIError(
                AIErrorCode.VISION_NOT_SUPPORTED,
                "${endpoint.modelId} does not support image attachments. Switch to a vision-capable model in Settings → AI Providers."
            )
        }
        return null
    }

    fun streamChat(
        prefs: UserPreferences,
        systemPrompt: String,
        turns: List<AIChatTurn>
    ): Flow<AIStreamEvent> {
        val hasImages = turns.any { it.images.isNotEmpty() }
        val endpoint = resolveEndpoint(prefs, if (hasImages) AITaskType.VISION_MATH else AITaskType.GENERAL_TUTOR, hasImages)
        preflightCheck(prefs, endpoint, hasImages)?.let { err ->
            return flowOf(AIStreamEvent.Failed(err))
        }
        if (!requestInFlight.compareAndSet(false, true)) {
            return flowOf(AIStreamEvent.Failed(AIError(AIErrorCode.DUPLICATE_REQUEST, "A request is already running. Stop it or wait for completion.")))
        }
        val req = AIRequest(
            provider = endpoint.provider,
            modelId = endpoint.modelId,
            baseUrl = endpoint.baseUrl,
            apiKey = keyVault.getKey(endpoint.provider).orEmpty(),
            systemPrompt = systemPrompt,
            messages = turns,
            temperature = prefs.aiPermissions.temperature,
            maxTokens = prefs.aiPermissions.maxTokens,
            extraHeaderName = endpoint.extraHeaderName,
            extraHeaderValue = endpoint.extraHeaderValue
        )
        val rawFlow = when (endpoint.provider.protocol) {
            AIProtocol.GEMINI_NATIVE -> GeminiAdapter.stream(req)
            AIProtocol.ANTHROPIC_NATIVE -> AnthropicAdapter.stream(req)
            AIProtocol.OPENAI_COMPATIBLE -> OpenAIStyleAdapter.stream(req)
        }
        return kotlinx.coroutines.flow.flow {
            try {
                rawFlow.collect { emit(it) }
            } finally {
                requestInFlight.set(false)
            }
        }
    }

    suspend fun generateOnce(
        prefs: UserPreferences,
        systemPrompt: String,
        userPrompt: String,
        jsonMode: Boolean = false,
        task: AITaskType = AITaskType.CONTENT_GENERATION
    ): Result<AIResult> {
        val endpoint = resolveEndpoint(prefs, task, hasImages = false)
        preflightCheck(prefs, endpoint, hasImages = false)?.let { err ->
            return Result.failure(AIProviderException(err))
        }
        val req = AIRequest(
            provider = endpoint.provider,
            modelId = endpoint.modelId,
            baseUrl = endpoint.baseUrl,
            apiKey = keyVault.getKey(endpoint.provider).orEmpty(),
            systemPrompt = systemPrompt,
            messages = listOf(AIChatTurn(ChatRole.USER, userPrompt)),
            temperature = if (jsonMode) 0.25f else prefs.aiPermissions.temperature,
            maxTokens = if (jsonMode) 2800 else prefs.aiPermissions.maxTokens,
            jsonMode = jsonMode,
            extraHeaderName = endpoint.extraHeaderName,
            extraHeaderValue = endpoint.extraHeaderValue
        )
        return when (endpoint.provider.protocol) {
            AIProtocol.GEMINI_NATIVE -> GeminiAdapter.generate(req)
            AIProtocol.ANTHROPIC_NATIVE -> AnthropicAdapter.generate(req)
            AIProtocol.OPENAI_COMPATIBLE -> OpenAIStyleAdapter.generate(req)
        }
    }

    suspend fun testConnection(
        provider: AIProviderType,
        modelId: String,
        baseUrl: String,
        apiKey: String,
        allowInsecureHttp: Boolean = false,
        extraHeaderName: String = "",
        extraHeaderValue: String = ""
    ): Result<String> {
        AIHttpClient.validateBaseUrl(provider, baseUrl, allowInsecureHttp)?.let {
            return Result.failure(AIProviderException(it))
        }
        if (provider != AIProviderType.CUSTOM_OPENAI && apiKey.isBlank()) {
            return Result.failure(AIProviderException(AIError(AIErrorCode.MISSING_API_KEY, "Enter an API key first.")))
        }
        val req = AIRequest(
            provider = provider,
            modelId = modelId.ifBlank { provider.defaultModel },
            baseUrl = baseUrl.ifBlank { provider.defaultBaseUrl },
            apiKey = apiKey,
            systemPrompt = "You are a connectivity check. Respond with exactly: OK",
            messages = listOf(AIChatTurn(ChatRole.USER, "Reply OK")),
            temperature = 0f,
            maxTokens = 256,
            extraHeaderName = extraHeaderName,
            extraHeaderValue = extraHeaderValue
        )
        val res = when (provider.protocol) {
            AIProtocol.GEMINI_NATIVE -> GeminiAdapter.generate(req)
            AIProtocol.ANTHROPIC_NATIVE -> AnthropicAdapter.generate(req)
            AIProtocol.OPENAI_COMPATIBLE -> OpenAIStyleAdapter.generate(req)
        }
        return res.map { "Connected to ${provider.displayName} (${it.modelId})." }
    }

    suspend fun listModels(
        provider: AIProviderType,
        baseUrl: String,
        apiKey: String,
        allowInsecureHttp: Boolean = false,
        extraHeaderName: String = "",
        extraHeaderValue: String = ""
    ): Result<List<AIModelInfo>> {
        if (!provider.supportsModelListing) {
            return Result.success(ModelCapabilityRegistry.suggestedModels(provider))
        }
        AIHttpClient.validateBaseUrl(provider, baseUrl, allowInsecureHttp)?.let {
            return Result.failure(AIProviderException(it))
        }
        return when (provider.protocol) {
            AIProtocol.GEMINI_NATIVE -> GeminiAdapter.listModels(baseUrl, apiKey)
            AIProtocol.OPENAI_COMPATIBLE -> OpenAIStyleAdapter.listModels(provider, baseUrl, apiKey, extraHeaderName, extraHeaderValue)
            AIProtocol.ANTHROPIC_NATIVE -> AnthropicAdapter.listModels(baseUrl, apiKey)
        }
    }
}
