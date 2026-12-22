package com.example.core.ai

import com.example.core.localization.AppLanguage
import com.example.core.localization.LText
import com.example.core.localization.tr

enum class AIProviderType(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val supportsModelListing: Boolean,
    val protocol: AIProtocol,
    val description: LText,
    val keyHint: String
) {
    GEMINI(
        id = "gemini",
        displayName = "Google Gemini",
        defaultBaseUrl = "https://generativelanguage.googleapis.com",
        defaultModel = "gemini-3.8-flash",
        supportsModelListing = true,
        protocol = AIProtocol.GEMINI_NATIVE,
        description = LText(
            "Native Gemini generateContent & SSE streaming API with vision & structured JSON.",
            "API nativa Gemini generateContent e streaming SSE con visione e JSON strutturato."
        ),
        keyHint = "AIza..."
    ),
    OPENAI(
        id = "openai",
        displayName = "OpenAI",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-6-luna",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "OpenAI Chat Completions API with streaming, vision & JSON mode.",
            "API OpenAI Chat Completions con streaming, visione e modalità JSON."
        ),
        keyHint = "sk-..."
    ),
    ANTHROPIC(
        id = "anthropic",
        displayName = "Anthropic Claude",
        defaultBaseUrl = "https://api.anthropic.com",
        defaultModel = "claude-sonnet-5-5",
        supportsModelListing = true,
        protocol = AIProtocol.ANTHROPIC_NATIVE,
        description = LText(
            "Native Anthropic Messages API with x-api-key header, model discovery, vision & SSE streaming.",
            "API nativa Anthropic Messages con header x-api-key, elenco modelli, visione e streaming SSE."
        ),
        keyHint = "sk-ant-..."
    ),
    XAI(
        id = "xai",
        displayName = "xAI (Grok)",
        defaultBaseUrl = "https://api.x.ai/v1",
        defaultModel = "grok-4.3",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "xAI API endpoint with streaming and multimodal vision support.",
            "Endpoint API xAI con supporto streaming e visione multimodale."
        ),
        keyHint = "xai-..."
    ),
    GROQ(
        id = "groq",
        displayName = "Groq",
        defaultBaseUrl = "https://api.groq.com/openai/v1",
        defaultModel = "openai/gpt-oss-120b",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "Ultra-fast inference API for open-weights models.",
            "API ad alta velocità per modelli open-weights."
        ),
        keyHint = "gsk_..."
    ),
    MISTRAL(
        id = "mistral",
        displayName = "Mistral AI",
        defaultBaseUrl = "https://api.mistral.ai/v1",
        defaultModel = "mistral-small-4-0-26-03",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "Mistral AI chat completions with multimodal vision and structured JSON support.",
            "Chat completions Mistral AI con visione multimodale e supporto JSON strutturato."
        ),
        keyHint = "..."
    ),
    OPENROUTER(
        id = "openrouter",
        displayName = "OpenRouter",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "openai/gpt-6-luna",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "Unified gateway to multiple model providers with live model catalog.",
            "Gateway unificato per più provider di modelli con catalogo aggiornato."
        ),
        keyHint = "sk-or-..."
    ),
    CUSTOM_OPENAI(
        id = "custom_openai",
        displayName = "Custom OpenAI-Compatible",
        defaultBaseUrl = "https://localhost:11434/v1",
        defaultModel = "llama3.2",
        supportsModelListing = true,
        protocol = AIProtocol.OPENAI_COMPATIBLE,
        description = LText(
            "Custom endpoint (Ollama, LM Studio, vLLM, self-hosted gateway). HTTPS recommended.",
            "Endpoint personalizzato (Ollama, LM Studio, vLLM, server privato). HTTPS consigliato."
        ),
        keyHint = "Optional / custom key"
    );

    companion object {
        fun fromId(id: String?): AIProviderType =
            entries.firstOrNull { it.id == id || it.name == id } ?: GEMINI
    }
}

enum class AIProtocol { GEMINI_NATIVE, ANTHROPIC_NATIVE, OPENAI_COMPATIBLE }

enum class CapabilityState { SUPPORTED, UNSUPPORTED, UNKNOWN }

enum class ModelLifecycle(val labelEn: String, val labelIt: String) {
    RECOMMENDED("Recommended", "Consigliato"),
    ACTIVE("Active", "Attivo"),
    PREVIEW("Preview", "Anteprima"),
    LEGACY("Legacy", "Legacy"),
    DEPRECATED("Deprecated", "Deprecato"),
    RETIRED("Retired", "Ritirato"),
    UNKNOWN("Custom / Unverified", "Personalizzato");

    fun label(lang: AppLanguage): String = tr(lang, labelEn, labelIt)
    val isWarning: Boolean get() = this == DEPRECATED || this == RETIRED || this == LEGACY
    val isUnavailable: Boolean get() = this == RETIRED
}

enum class ModelRole(val labelEn: String, val labelIt: String) {
    DEFAULT("Balanced Default", "Predefinito Bilanciato"),
    FAST("Fast / Economical", "Veloce / Economico"),
    CAPABLE("Flagship Reasoning", "Massima Capacità"),
    MULTIMODAL("Multimodal / Vision", "Multimodale / Visione"),
    ALTERNATIVE("Alternative", "Alternativa"),
    EXAMPLE("Starter Example", "Esempio Iniziale");

    fun label(lang: AppLanguage): String = tr(lang, labelEn, labelIt)
}

data class ModelCapabilities(
    val text: CapabilityState = CapabilityState.SUPPORTED,
    val streaming: CapabilityState = CapabilityState.SUPPORTED,
    val vision: CapabilityState = CapabilityState.UNKNOWN,
    val audioInput: CapabilityState = CapabilityState.UNKNOWN,
    val structuredOutput: CapabilityState = CapabilityState.UNKNOWN,
    val toolCalling: CapabilityState = CapabilityState.UNKNOWN,
    val contextWindowTokens: Int? = null,
    val maxOutputTokens: Int? = null
)

data class AIModelInfo(
    val id: String,
    val displayName: String,
    val provider: AIProviderType,
    val capabilities: ModelCapabilities = ModelCapabilities(),
    val lifecycle: ModelLifecycle = ModelLifecycle.UNKNOWN,
    val role: ModelRole? = null,
    val shortDescription: String = "",
    val inputPricePerM: Double? = null,
    val outputPricePerM: Double? = null,
    val replacementModelId: String? = null,
    val deprecationNote: String? = null,
    val docsUrl: String? = null,
    val lastVerifiedDate: String? = null,
    val isManuallyEntered: Boolean = false
) {
    val isDeprecatedOrRetired: Boolean
        get() = lifecycle == ModelLifecycle.DEPRECATED || lifecycle == ModelLifecycle.RETIRED
}

object ModelCapabilityRegistry {
    const val CATALOG_VERIFIED_DATE = "2026-12-21"

    private val curatedCatalog: Map<AIProviderType, List<AIModelInfo>> by lazy {
        mapOf(
            AIProviderType.GEMINI to listOf(
                AIModelInfo(
                    id = "gemini-3.8-flash",
                    displayName = "Gemini 3.8 Flash",
                    provider = AIProviderType.GEMINI,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Balanced tutoring default with 1M context, thinking levels, and multimodal support.",
                    inputPricePerM = 0.75,
                    outputPricePerM = 3.75,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.SUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_048_576,
                        maxOutputTokens = 65_536
                    ),
                    docsUrl = "https://ai.google.dev/gemini-api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gemini-3.5-flash-lite",
                    displayName = "Gemini 3.5 Flash-Lite",
                    provider = AIProviderType.GEMINI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.FAST,
                    shortDescription = "Fast, economical multimodal model for quick explanations, drills, and flashcards.",
                    inputPricePerM = 0.30,
                    outputPricePerM = 2.50,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.SUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_048_576,
                        maxOutputTokens = 65_536
                    ),
                    docsUrl = "https://ai.google.dev/gemini-api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gemini-4-neon",
                    displayName = "Gemini 4 Neon",
                    provider = AIProviderType.GEMINI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "High-efficiency frontier reasoning model for deep proofs, derivations, and complex ML debugging.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.SUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://ai.google.dev/gemini-api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gemini-4-carbon",
                    displayName = "Gemini 4 Carbon",
                    provider = AIProviderType.GEMINI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Top frontier model for advanced mathematics, scientific derivations, and deep reasoning.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.SUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://ai.google.dev/gemini-api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.OPENAI to listOf(
                AIModelInfo(
                    id = "gpt-6-luna",
                    displayName = "GPT-6 Luna",
                    provider = AIProviderType.OPENAI,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Fast, low-cost 1.05M context model with vision and structured JSON output.",
                    inputPricePerM = 0.10,
                    outputPricePerM = 0.50,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_050_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://developers.openai.com/api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gpt-6.2-sol",
                    displayName = "GPT-6.2 Sol",
                    provider = AIProviderType.OPENAI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.MULTIMODAL,
                    shortDescription = "Balanced coding, mathematics, and vision model with 1.05M context window.",
                    inputPricePerM = 2.00,
                    outputPricePerM = 10.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_050_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://developers.openai.com/api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gpt-6.3-astra",
                    displayName = "GPT-6.3 Astra",
                    provider = AIProviderType.OPENAI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "Flagship reasoning model for the hardest proofs, multi-step math, and system design.",
                    inputPricePerM = 8.00,
                    outputPricePerM = 40.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_050_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://developers.openai.com/api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "gpt-5",
                    displayName = "GPT-5",
                    provider = AIProviderType.OPENAI,
                    lifecycle = ModelLifecycle.LEGACY,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Previous-generation active model (400K context); prefer GPT-6 Luna or Sol for new setups.",
                    inputPricePerM = 1.25,
                    outputPricePerM = 10.00,
                    replacementModelId = "gpt-6.2-sol",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 400_000
                    ),
                    docsUrl = "https://developers.openai.com/api/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.ANTHROPIC to listOf(
                AIModelInfo(
                    id = "claude-sonnet-5-5",
                    displayName = "Claude Sonnet 5.5",
                    provider = AIProviderType.ANTHROPIC,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Balanced tutoring & coding model with 1M context, vision, and adaptive thinking.",
                    inputPricePerM = 2.00,
                    outputPricePerM = 10.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://platform.claude.com/docs/en/models/overview",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "claude-haiku-5-5",
                    displayName = "Claude Haiku 5.5",
                    provider = AIProviderType.ANTHROPIC,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.FAST,
                    shortDescription = "Ultra-fast, economical Claude model with 1M context and vision support.",
                    inputPricePerM = 0.10,
                    outputPricePerM = 0.50,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://platform.claude.com/docs/en/models/overview",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "claude-opus-5-5",
                    displayName = "Claude Opus 5.5",
                    provider = AIProviderType.ANTHROPIC,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "Flagship Claude model for deep conceptual reasoning, derivations, and math synthesis.",
                    inputPricePerM = 4.00,
                    outputPricePerM = 20.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000,
                        maxOutputTokens = 128_000
                    ),
                    docsUrl = "https://platform.claude.com/docs/en/models/overview",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "claude-fable-5-2",
                    displayName = "Claude Fable 5.2",
                    provider = AIProviderType.ANTHROPIC,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Specialized advanced reasoning model from Anthropic's 5.x family.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://platform.claude.com/docs/en/models/overview",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.XAI to listOf(
                AIModelInfo(
                    id = "grok-4.3",
                    displayName = "Grok 4.3",
                    provider = AIProviderType.XAI,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Cost-effective 1M context Grok default with text and image understanding.",
                    inputPricePerM = 1.25,
                    outputPricePerM = 2.50,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://docs.x.ai/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "grok-4.7",
                    displayName = "Grok 4.7",
                    provider = AIProviderType.XAI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "Higher-capability flagship Grok model (500K context) with vision support.",
                    inputPricePerM = 2.00,
                    outputPricePerM = 6.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 500_000
                    ),
                    docsUrl = "https://docs.x.ai/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "grok-4.6",
                    displayName = "Grok 4.6",
                    provider = AIProviderType.XAI,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Strong general-purpose 500K context Grok model with multimodal vision.",
                    inputPricePerM = 2.00,
                    outputPricePerM = 6.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 500_000
                    ),
                    docsUrl = "https://docs.x.ai/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.GROQ to listOf(
                AIModelInfo(
                    id = "openai/gpt-oss-120b",
                    displayName = "GPT-OSS 120B (Groq)",
                    provider = AIProviderType.GROQ,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Fast open-weight text flagship (~500 tps) for tutoring & code. Text-only (no vision).",
                    inputPricePerM = 0.15,
                    outputPricePerM = 0.60,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNSUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 131_072,
                        maxOutputTokens = 65_536
                    ),
                    docsUrl = "https://console.groq.com/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "openai/gpt-oss-20b",
                    displayName = "GPT-OSS 20B (Groq)",
                    provider = AIProviderType.GROQ,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.FAST,
                    shortDescription = "Ultra-fast economical open-weight model (~1000 tps). Text-only (no vision).",
                    inputPricePerM = 0.075,
                    outputPricePerM = 0.30,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNSUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 131_072,
                        maxOutputTokens = 65_536
                    ),
                    docsUrl = "https://console.groq.com/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "qwen/qwen3.8-27b",
                    displayName = "Qwen 3.8 27B Vision (Groq)",
                    provider = AIProviderType.GROQ,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.MULTIMODAL,
                    shortDescription = "Multimodal Groq option supporting handwritten math photos & diagram analysis.",
                    inputPricePerM = 0.80,
                    outputPricePerM = 4.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 131_072,
                        maxOutputTokens = 16_384
                    ),
                    docsUrl = "https://console.groq.com/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "llama-3.3-70b-versatile",
                    displayName = "Llama 3.3 70B Versatile",
                    provider = AIProviderType.GROQ,
                    lifecycle = ModelLifecycle.LEGACY,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Active text-only Llama 3.3 model (no vision); prefer GPT-OSS 120B for newer deployments.",
                    replacementModelId = "openai/gpt-oss-120b",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNSUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 131_072
                    ),
                    docsUrl = "https://console.groq.com/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "llama-3.1-8b-instant",
                    displayName = "Llama 3.1 8B Instant",
                    provider = AIProviderType.GROQ,
                    lifecycle = ModelLifecycle.LEGACY,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Compact fast text-only model; prefer GPT-OSS 20B for higher quality.",
                    replacementModelId = "openai/gpt-oss-20b",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNSUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 131_072
                    ),
                    docsUrl = "https://console.groq.com/docs/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.MISTRAL to listOf(
                AIModelInfo(
                    id = "mistral-small-4-0-26-03",
                    displayName = "Mistral Small 4.0",
                    provider = AIProviderType.MISTRAL,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Balanced multimodal generalist with vision, hybrid reasoning, and strong coding.",
                    inputPricePerM = 0.15,
                    outputPricePerM = 0.60,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 262_144
                    ),
                    docsUrl = "https://docs.mistral.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "mistral-large-4-0",
                    displayName = "Mistral Large 4.0",
                    provider = AIProviderType.MISTRAL,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "Flagship 1M context multimodal MoE model for deep ML and math tutoring.",
                    inputPricePerM = 0.70,
                    outputPricePerM = 2.10,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://docs.mistral.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "mistral-5-flash",
                    displayName = "Mistral 5 Flash",
                    provider = AIProviderType.MISTRAL,
                    lifecycle = ModelLifecycle.PREVIEW,
                    role = ModelRole.FAST,
                    shortDescription = "Fast newer Mistral alias; pricing and context vary by provider tier.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNKNOWN,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = null
                    ),
                    docsUrl = "https://docs.mistral.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.OPENROUTER to listOf(
                AIModelInfo(
                    id = "openai/gpt-6-luna",
                    displayName = "GPT-6 Luna (OpenRouter)",
                    provider = AIProviderType.OPENROUTER,
                    lifecycle = ModelLifecycle.RECOMMENDED,
                    role = ModelRole.DEFAULT,
                    shortDescription = "Economical 1.05M context multimodal default across OpenRouter.",
                    inputPricePerM = 0.10,
                    outputPricePerM = 0.50,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_050_000
                    ),
                    docsUrl = "https://openrouter.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "google/gemini-3.8-flash",
                    displayName = "Gemini 3.8 Flash (OpenRouter)",
                    provider = AIProviderType.OPENROUTER,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.MULTIMODAL,
                    shortDescription = "Balanced ~1M context multimodal model for visual math & long lessons.",
                    inputPricePerM = 0.75,
                    outputPricePerM = 3.75,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.SUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_048_576
                    ),
                    docsUrl = "https://openrouter.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "anthropic/claude-sonnet-5.5",
                    displayName = "Claude Sonnet 5.5 (OpenRouter)",
                    provider = AIProviderType.OPENROUTER,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.CAPABLE,
                    shortDescription = "Top balanced model for explanations, NumPy coding, and visual math.",
                    inputPricePerM = 2.00,
                    outputPricePerM = 10.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://openrouter.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "anthropic/claude-opus-5.5",
                    displayName = "Claude Opus 5.5 (OpenRouter)",
                    provider = AIProviderType.OPENROUTER,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Flagship reasoning option via OpenRouter.",
                    inputPricePerM = 4.00,
                    outputPricePerM = 20.00,
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNSUPPORTED,
                        structuredOutput = CapabilityState.SUPPORTED,
                        toolCalling = CapabilityState.SUPPORTED,
                        contextWindowTokens = 1_000_000
                    ),
                    docsUrl = "https://openrouter.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                ),
                AIModelInfo(
                    id = "openrouter/auto",
                    displayName = "OpenRouter Auto Router",
                    provider = AIProviderType.OPENROUTER,
                    lifecycle = ModelLifecycle.ACTIVE,
                    role = ModelRole.ALTERNATIVE,
                    shortDescription = "Automatically routes prompts to an available model based on OpenRouter policies.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.SUPPORTED,
                        vision = CapabilityState.UNKNOWN,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.UNKNOWN,
                        toolCalling = CapabilityState.UNKNOWN,
                        contextWindowTokens = null
                    ),
                    docsUrl = "https://openrouter.ai/models",
                    lastVerifiedDate = CATALOG_VERIFIED_DATE
                )
            ),
            AIProviderType.CUSTOM_OPENAI to listOf(
                AIModelInfo(
                    id = "llama3.2",
                    displayName = "llama3.2 (example)",
                    provider = AIProviderType.CUSTOM_OPENAI,
                    lifecycle = ModelLifecycle.UNKNOWN,
                    role = ModelRole.EXAMPLE,
                    shortDescription = "Starter example ID for Ollama / local OpenAI-compatible servers. Edit freely.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.UNKNOWN,
                        vision = CapabilityState.UNKNOWN,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.UNKNOWN,
                        toolCalling = CapabilityState.UNKNOWN
                    )
                ),
                AIModelInfo(
                    id = "qwen2.5:7b",
                    displayName = "qwen2.5:7b (example)",
                    provider = AIProviderType.CUSTOM_OPENAI,
                    lifecycle = ModelLifecycle.UNKNOWN,
                    role = ModelRole.EXAMPLE,
                    shortDescription = "Starter example ID for local math & coding servers. Edit freely.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.UNKNOWN,
                        vision = CapabilityState.UNKNOWN,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.UNKNOWN,
                        toolCalling = CapabilityState.UNKNOWN
                    )
                ),
                AIModelInfo(
                    id = "llava",
                    displayName = "llava (vision example)",
                    provider = AIProviderType.CUSTOM_OPENAI,
                    lifecycle = ModelLifecycle.UNKNOWN,
                    role = ModelRole.EXAMPLE,
                    shortDescription = "Starter example ID for local vision-capable servers. Edit freely.",
                    capabilities = ModelCapabilities(
                        text = CapabilityState.SUPPORTED,
                        streaming = CapabilityState.UNKNOWN,
                        vision = CapabilityState.SUPPORTED,
                        audioInput = CapabilityState.UNKNOWN,
                        structuredOutput = CapabilityState.UNKNOWN,
                        toolCalling = CapabilityState.UNKNOWN
                    )
                )
            )
        )
    }

    private data class DeprecatedRule(
        val lifecycle: ModelLifecycle,
        val replacementId: String,
        val note: String
    )

    private fun deprecatedRule(provider: AIProviderType, modelId: String): DeprecatedRule? {
        val m = modelId.trim().lowercase()
        if (provider == AIProviderType.CUSTOM_OPENAI) return null
        return when (provider) {
            AIProviderType.GEMINI -> when {
                m.startsWith("gemini-2.0") || m.startsWith("gemini-1.5") || m.startsWith("gemini-1.0") ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "gemini-3.8-flash", "Retired Gemini generation. Switch to Gemini 3.8 Flash or 3.5 Flash-Lite.")
                m.startsWith("gemini-2.5-pro") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "gemini-3.8-flash", "Deprecated / auto-rerouted by Google to Gemini 3.8 Flash.")
                m.startsWith("gemini-2.5-flash") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "gemini-3.5-flash-lite", "Deprecated / auto-rerouted by Google to Gemini 3.5 Flash-Lite.")
                else -> null
            }
            AIProviderType.OPENAI -> when {
                m.startsWith("gpt-3.5") || m == "gpt-4" || m.startsWith("gpt-4-turbo") || m.startsWith("gpt-4-0") ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "gpt-6-luna", "Legacy OpenAI model retiring/retired. Switch to GPT-6 Luna or GPT-6.2 Sol.")
                m.startsWith("gpt-4o") || m.startsWith("gpt-4.1") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "gpt-6-luna", "Superseded by the GPT-6 family (GPT-6 Luna / Sol / Astra).")
                else -> null
            }
            AIProviderType.ANTHROPIC -> when {
                m.contains("claude-3-5") || m.contains("claude-3-7") || m.contains("claude-3-") || m == "claude-3" ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "claude-sonnet-5-5", "Retired by Anthropic. Switch to Claude Sonnet 5.5 or Haiku 5.5.")
                m.contains("claude-sonnet-4-0") || m.contains("claude-opus-4-0") || m.startsWith("claude-sonnet-4-2025") || m.startsWith("claude-opus-4-2025") ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "claude-sonnet-5-5", "Retired June 2026. Switch to Claude Sonnet 5.5.")
                m.contains("claude-sonnet-4-5") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "claude-sonnet-5-5", "Deprecated Sep 2026. Switch to Claude Sonnet 5.5.")
                m.contains("claude-opus-4-5") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "claude-opus-5-5", "Deprecated Nov 2026 (retires Jan 2027). Switch to Claude Opus 5.5.")
                else -> null
            }
            AIProviderType.XAI -> when {
                m.startsWith("grok-2") || m.startsWith("grok-3") || m == "grok-4-0709" || m.startsWith("grok-4-fast") || m.startsWith("grok-4-1-fast") || m == "grok-code-fast-1" ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "grok-4.3", "Retired / redirected by xAI to Grok 4.3.")
                else -> null
            }
            AIProviderType.GROQ -> when {
                m == "groq/compound" || m == "groq/compound-mini" || m == "qwen/qwen3.6-27b" || m.contains("deepseek-r1-distill-llama-70b") || m == "llama-guard-3-8b" ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "openai/gpt-oss-120b", "Decommissioned on Groq. Switch to GPT-OSS 120B (or Qwen 3.8 27B for vision).")
                else -> null
            }
            AIProviderType.MISTRAL -> when {
                m.startsWith("mistral-medium-3-5") || m == "mistral-medium-latest" || m == "mistral-large-2512" || m.startsWith("pixtral-12b-2409") ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "mistral-small-4-0-26-03", "Deprecated / retiring; absorbed into Mistral Small 4.0 & Large 4.0.")
                else -> null
            }
            AIProviderType.OPENROUTER -> when {
                m == "openai/gpt-4o-mini" || m == "openai/gpt-4o" ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "openai/gpt-6-luna", "Superseded by openai/gpt-6-luna on OpenRouter.")
                m == "anthropic/claude-3.5-sonnet" || m == "anthropic/claude-3.7-sonnet" ->
                    DeprecatedRule(ModelLifecycle.RETIRED, "anthropic/claude-sonnet-5.5", "Retired upstream. Switch to anthropic/claude-sonnet-5.5.")
                m == "google/gemini-2.5-flash" || m == "google/gemini-2.5-pro" || m == "google/gemini-2.0-flash" ->
                    DeprecatedRule(ModelLifecycle.DEPRECATED, "google/gemini-3.8-flash", "Superseded by google/gemini-3.8-flash on OpenRouter.")
                else -> null
            }
            AIProviderType.CUSTOM_OPENAI -> null
        }
    }

    fun inferCapabilities(provider: AIProviderType, modelId: String): ModelCapabilities {
        curatedCatalog[provider]?.firstOrNull { it.id.equals(modelId.trim(), ignoreCase = true) }?.let {
            return it.capabilities
        }
        val m = modelId.lowercase()
        return when (provider) {
            AIProviderType.GEMINI -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("embedding") || m.contains("tts")) CapabilityState.UNSUPPORTED else CapabilityState.SUPPORTED,
                audioInput = if (m.contains("gemini-2") || m.contains("gemini-3") || m.contains("gemini-4")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                structuredOutput = CapabilityState.SUPPORTED,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = if (m.contains("pro") || m.contains("flash") || m.contains("gemini-4")) 1_000_000 else null
            )
            AIProviderType.OPENAI -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("gpt-6") || m.contains("gpt-5") || m.contains("4o") || m.contains("gpt-4.1") || m.contains("o1") || m.contains("o3") || m.contains("o4")) CapabilityState.SUPPORTED
                else if (m.contains("3.5") || m.contains("embedding")) CapabilityState.UNSUPPORTED else CapabilityState.UNKNOWN,
                audioInput = if (m.contains("audio")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                structuredOutput = if (m.contains("gpt-6") || m.contains("gpt-5") || m.contains("4o") || m.contains("4.1")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = when {
                    m.contains("gpt-6") -> 1_050_000
                    m.contains("gpt-5") -> 400_000
                    m.contains("4o") || m.contains("4-turbo") -> 128_000
                    else -> null
                }
            )
            AIProviderType.ANTHROPIC -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("claude-3") || m.contains("claude-4") || m.contains("claude-5") || m.contains("sonnet") || m.contains("opus") || m.contains("haiku") || m.contains("fable")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                audioInput = CapabilityState.UNSUPPORTED,
                structuredOutput = CapabilityState.SUPPORTED,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = if (m.contains("5-5") || m.contains("5-2")) 1_000_000 else 200_000
            )
            AIProviderType.XAI -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("vision") || m.contains("grok-4")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                audioInput = CapabilityState.UNSUPPORTED,
                structuredOutput = CapabilityState.SUPPORTED,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = when {
                    m.startsWith("grok-4.3") -> 1_000_000
                    m.startsWith("grok-4.7") || m.startsWith("grok-4.6") -> 500_000
                    else -> null
                }
            )
            AIProviderType.GROQ -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("vision") || m.contains("scout") || m.contains("maverick") || m.contains("qwen3.8")) CapabilityState.SUPPORTED else CapabilityState.UNSUPPORTED,
                audioInput = if (m.contains("whisper")) CapabilityState.SUPPORTED else CapabilityState.UNSUPPORTED,
                structuredOutput = CapabilityState.SUPPORTED,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = if (m.contains("gpt-oss") || m.contains("70b") || m.contains("8b") || m.contains("qwen3.8")) 131_072 else null
            )
            AIProviderType.MISTRAL -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("pixtral") || m.contains("mistral-small-3") || m.contains("mistral-small-4") || m.contains("mistral-large-4")) CapabilityState.SUPPORTED
                else if (m.contains("mistral-5-flash")) CapabilityState.UNKNOWN
                else CapabilityState.UNSUPPORTED,
                audioInput = CapabilityState.UNSUPPORTED,
                structuredOutput = CapabilityState.SUPPORTED,
                toolCalling = CapabilityState.SUPPORTED,
                contextWindowTokens = when {
                    m.contains("large-4") -> 1_000_000
                    m.contains("small-4") -> 262_144
                    else -> null
                }
            )
            AIProviderType.OPENROUTER -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.SUPPORTED,
                vision = if (m.contains("vision") || m.contains("4o") || m.contains("gpt-6") || m.contains("claude") || m.contains("gemini") || m.contains("pixtral") || m.contains("qwen3.8")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                audioInput = CapabilityState.UNKNOWN,
                structuredOutput = CapabilityState.UNKNOWN,
                toolCalling = CapabilityState.UNKNOWN,
                contextWindowTokens = null
            )
            AIProviderType.CUSTOM_OPENAI -> ModelCapabilities(
                text = CapabilityState.SUPPORTED,
                streaming = CapabilityState.UNKNOWN,
                vision = if (m.contains("vl") || m.contains("vision") || m.contains("llava") || m.contains("gemma3") || m.contains("4o")) CapabilityState.SUPPORTED else CapabilityState.UNKNOWN,
                audioInput = CapabilityState.UNKNOWN,
                structuredOutput = CapabilityState.UNKNOWN,
                toolCalling = CapabilityState.UNKNOWN,
                contextWindowTokens = null
            )
        }
    }

    fun enrichModel(provider: AIProviderType, raw: AIModelInfo): AIModelInfo {
        val curated = curatedCatalog[provider]?.firstOrNull { it.id.equals(raw.id.trim(), ignoreCase = true) }
        val dep = deprecatedRule(provider, raw.id)
        if (curated != null) {
            return curated.copy(
                capabilities = curated.capabilities.copy(
                    contextWindowTokens = raw.capabilities.contextWindowTokens ?: curated.capabilities.contextWindowTokens
                )
            )
        }
        return raw.copy(
            capabilities = if (raw.capabilities.contextWindowTokens != null) {
                inferCapabilities(provider, raw.id).copy(contextWindowTokens = raw.capabilities.contextWindowTokens)
            } else inferCapabilities(provider, raw.id),
            lifecycle = dep?.lifecycle ?: if (provider == AIProviderType.CUSTOM_OPENAI) ModelLifecycle.UNKNOWN else ModelLifecycle.ACTIVE,
            replacementModelId = dep?.replacementId ?: raw.replacementModelId,
            deprecationNote = dep?.note ?: raw.deprecationNote
        )
    }

    fun lookup(provider: AIProviderType, modelId: String): AIModelInfo {
        val trimmed = modelId.trim()
        curatedCatalog[provider]?.firstOrNull { it.id.equals(trimmed, ignoreCase = true) }?.let { return it }
        val dep = deprecatedRule(provider, trimmed)
        return AIModelInfo(
            id = trimmed,
            displayName = trimmed.ifBlank { provider.defaultModel },
            provider = provider,
            capabilities = inferCapabilities(provider, trimmed),
            lifecycle = dep?.lifecycle ?: ModelLifecycle.UNKNOWN,
            replacementModelId = dep?.replacementId,
            deprecationNote = dep?.note,
            isManuallyEntered = true
        )
    }

    fun isDeprecatedOrRetired(provider: AIProviderType, modelId: String): Boolean {
        val info = lookup(provider, modelId)
        return info.isDeprecatedOrRetired
    }

    fun replacementFor(provider: AIProviderType, modelId: String): String? =
        lookup(provider, modelId).replacementModelId

    fun suggestedModels(provider: AIProviderType): List<AIModelInfo> =
        curatedCatalog[provider].orEmpty()

    /**
     * Merges live-fetched API models with curated metadata while placing recommended/active curated models first
     * and omitting retired models from the normal selection list (unless explicitly preserved as the user's current choice).
     */
    fun mergeWithCatalog(
        provider: AIProviderType,
        fetched: List<AIModelInfo>,
        preserveModelId: String? = null
    ): List<AIModelInfo> {
        val curated = suggestedModels(provider)
        val byId = LinkedHashMap<String, AIModelInfo>()
        curated.forEach { byId[it.id.lowercase()] = it }
        fetched.forEach { raw ->
            val enriched = enrichModel(provider, raw)
            if (!enriched.lifecycle.isUnavailable || enriched.id.equals(preserveModelId, ignoreCase = true)) {
                byId.putIfAbsent(enriched.id.lowercase(), enriched)
            }
        }
        return byId.values.sortedWith(
            compareBy<AIModelInfo>(
                {
                    when {
                        it.lifecycle == ModelLifecycle.RECOMMENDED -> 0
                        it.role == ModelRole.FAST -> 1
                        it.role == ModelRole.MULTIMODAL -> 2
                        it.role == ModelRole.CAPABLE -> 3
                        it.lifecycle == ModelLifecycle.ACTIVE -> 4
                        it.lifecycle == ModelLifecycle.PREVIEW -> 5
                        it.lifecycle == ModelLifecycle.LEGACY -> 6
                        it.lifecycle == ModelLifecycle.UNKNOWN -> 7
                        it.lifecycle == ModelLifecycle.DEPRECATED -> 8
                        else -> 9
                    }
                },
                { it.displayName.lowercase() }
            )
        )
    }
}

enum class AITaskType(val label: LText) {
    GENERAL_TUTOR(LText("General Tutor", "Tutor Generale")),
    VISION_MATH(LText("Image / Vision", "Immagine / Visione")),
    CONTENT_GENERATION(LText("Lesson & Exercise Gen", "Generazione Contenuti"))
}

enum class TutorMode(val id: String, val label: LText, val instructionEn: String, val instructionIt: String) {
    EXPLAIN_SIMPLY(
        "simple",
        LText("Explain simply", "Spiega semplice"),
        "Use clear, jargon-free language and concrete everyday analogies before introducing any equation.",
        "Usa un linguaggio chiaro e semplice con analogie quotidiane concrete prima di introdurre formule."
    ),
    DETAILED(
        "detailed",
        LText("Detailed", "Dettagliata"),
        "Give a thorough, structured explanation connecting intuition, exact notation, symbols, and edge cases.",
        "Fornisci una spiegazione completa e strutturata collegando intuizione, notazione esatta, simboli e casi limite."
    ),
    STEP_BY_STEP(
        "steps",
        LText("Step-by-step", "Passo passo"),
        "Break the solution down into clearly numbered small steps. Show each intermediate calculation explicitly.",
        "Suddividi la soluzione in piccoli passaggi numerati. Mostra esplicitamente ogni calcolo intermedio."
    ),
    GUIDED_HINTS(
        "hints",
        LText("Guided hints", "Suggerimenti"),
        "Do NOT give the full answer right away. Ask one guiding question or give one small hint to help the learner think through the next step.",
        "NON dare subito la risposta completa. Fai una domanda guida o dai un piccolo suggerimento per aiutare lo studente."
    ),
    CHECK_UNDERSTANDING(
        "check",
        LText("Check understanding", "Verifica"),
        "Ask 1-2 short diagnostic questions to verify whether the learner truly grasps the concept rather than memorizing it.",
        "Fai 1-2 brevi domande diagnostiche per verificare se lo studente ha davvero capito il concetto."
    ),
    FIND_MISTAKE(
        "mistake",
        LText("Find my mistake", "Trova l'errore"),
        "Carefully examine the learner's work or reasoning, pinpoint the exact first step where an error occurs, explain why, and show the corrected step.",
        "Esamina attentamente il ragionamento dello studente, individua il primo errore esatto, spiega il perché e mostra il passo corretto."
    ),
    ANOTHER_EXAMPLE(
        "example",
        LText("Another example", "Altro esempio"),
        "Create a fresh worked example with small, easy-to-verify numbers and walk through every calculation.",
        "Crea un nuovo esempio svolto con numeri piccoli e facili da verificare, spiegando ogni calcolo."
    ),
    CONNECT_ML(
        "ml",
        LText("Connect to ML", "Collega al ML"),
        "Explain concretely where and why this mathematical or conceptual idea appears in real machine learning models or neural networks.",
        "Spiega concretamente dove e perché questo concetto matematico compare nei veri modelli di machine learning o nelle reti neurali."
    ),
    GENERATE_EXERCISES(
        "exercises",
        LText("Generate exercises", "Crea esercizi"),
        "Create 2-3 targeted practice problems matching the learner's current level. Keep solutions clearly separated at the end.",
        "Crea 2-3 esercizi mirati al livello attuale dello studente. Separa chiaramente le soluzioni alla fine."
    );

    fun instruction(lang: AppLanguage): String = tr(lang, instructionEn, instructionIt)
}

enum class ChatRole { USER, ASSISTANT, SYSTEM }

data class ImageAttachment(
    val id: String,
    val base64Jpeg: String,
    val mimeType: String = "image/jpeg",
    val width: Int,
    val height: Int,
    val approxBytes: Int,
    val label: String = "image.jpg"
)

data class ChatMessageUi(
    val id: String,
    val conversationId: String,
    val role: ChatRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val mode: TutorMode? = null,
    val hasImage: Boolean = false,
    val imageWidth: Int? = null,
    val imageHeight: Int? = null,
    val providerId: String? = null,
    val modelId: String? = null,
    val bookmarked: Boolean = false,
    val isStreaming: Boolean = false,
    val error: AIError? = null
)

sealed class ActiveScreenContext {
    data object General : ActiveScreenContext()
    data class LessonContext(
        val lessonId: String,
        val title: String,
        val subject: String,
        val formula: String? = null,
        val summary: String = "",
        val objectives: List<String> = emptyList(),
        val prerequisites: List<String> = emptyList(),
        val intuitionExcerpt: String = "",
        val difficulty: String = ""
    ) : ActiveScreenContext()
    data class LabContext(
        val labId: String,
        val title: String,
        val parametersSummary: String = "",
        val outputsSummary: String = ""
    ) : ActiveScreenContext()
    data class ExerciseContext(
        val exerciseId: String,
        val title: String,
        val question: String,
        val userAnswer: String = "",
        val lastCorrect: Boolean? = null,
        val hintsShown: Int = 0,
        val isCodingWorkbook: Boolean = false,
        val difficulty: String = "",
        val objective: String = "",
        val previousAttempts: Int = 0
    ) : ActiveScreenContext()
    data class GlossaryContext(
        val term: String,
        val definition: String,
        val formula: String? = null
    ) : ActiveScreenContext()
    data class MasteryContext(
        val featureLabel: String,
        val itemTitle: String,
        val currentStateSummary: String = "",
        val topicId: String = "",
        val linkedLessonId: String? = null
    ) : ActiveScreenContext()
}

data class LearningProfile(
    val displayName: String = "",
    val mathBackground: String = "Comfortable with basic arithmetic, fractions, percentages, simple algebra, linear equations, parabolas, radicals, and coordinate plots.",
    val linearAlgebraLevel: String = "Beginner (learning vectors, dot products, matrices & transformations)",
    val calculusLevel: String = "Beginner (learning slopes, derivatives, gradients & chain rule)",
    val statsLevel: String = "Beginner (learning distributions, correlation & probability)",
    val pythonLevel: String = "Basic Python syntax; currently learning NumPy and arrays",
    val mlGoals: String = "Understand how machine learning and neural networks actually work from first principles and math.",
    val preferredStyle: String = "Intuition first, concrete small-number worked examples, then exact LaTeX formulas.",
    val struggleTopics: String = "",
    val strongestTopics: String = ""
)

data class AIPermissions(
    val aiEnabled: Boolean = false,
    val privacyNoticeAccepted: Boolean = false,
    val allowPersonalization: Boolean = true,
    val includeLessonContext: Boolean = true,
    val includeExperimentContext: Boolean = true,
    val includeExerciseAttempts: Boolean = true,
    val includeProgress: Boolean = false,
    val includeHistory: Boolean = true,
    val storeConversations: Boolean = true,
    val showContextPreview: Boolean = true,
    val autoSpeakResponses: Boolean = false,
    val speechRate: Float = 1.0f,
    val temperature: Float = 0.4f,
    val maxTokens: Int = 1400,
    val customSystemHint: String = ""
)

data class CustomEndpointConfig(
    val displayName: String = "Custom Endpoint",
    val baseUrl: String = "",
    val modelId: String = "",
    val extraHeaderName: String = "",
    val extraHeaderValue: String = "",
    val allowInsecureHttp: Boolean = false
)

enum class AIErrorCode {
    DISABLED,
    NO_PROVIDER_CONFIGURED,
    MISSING_API_KEY,
    INVALID_API_KEY,
    EXPIRED_OR_UNAUTHORIZED,
    RATE_LIMITED,
    QUOTA_EXHAUSTED,
    NETWORK_OFFLINE,
    TIMEOUT,
    SERVER_ERROR,
    UNSUPPORTED_MODEL,
    VISION_NOT_SUPPORTED,
    AUDIO_NOT_SUPPORTED,
    STRUCTURED_OUTPUT_UNSUPPORTED,
    MALFORMED_OUTPUT,
    CONTEXT_TOO_LONG,
    INSECURE_ENDPOINT_BLOCKED,
    CANCELLED,
    DUPLICATE_REQUEST,
    UNKNOWN
}

data class AIError(
    val code: AIErrorCode,
    val message: String,
    val httpStatus: Int? = null,
    val retryable: Boolean = false
) {
    fun localizedTitle(lang: AppLanguage): String = when (code) {
        AIErrorCode.DISABLED -> tr(lang, "AI is disabled", "IA disattivata")
        AIErrorCode.NO_PROVIDER_CONFIGURED -> tr(lang, "No AI provider configured", "Nessun provider configurato")
        AIErrorCode.MISSING_API_KEY -> tr(lang, "API key missing", "Chiave API mancante")
        AIErrorCode.INVALID_API_KEY, AIErrorCode.EXPIRED_OR_UNAUTHORIZED -> tr(lang, "Invalid or unauthorized API key", "Chiave API non valida o scaduta")
        AIErrorCode.RATE_LIMITED -> tr(lang, "Rate limit reached", "Limite di richieste raggiunto")
        AIErrorCode.QUOTA_EXHAUSTED -> tr(lang, "Quota exhausted", "Quota esaurita")
        AIErrorCode.NETWORK_OFFLINE -> tr(lang, "Offline / network unavailable", "Offline / rete non disponibile")
        AIErrorCode.TIMEOUT -> tr(lang, "Request timed out", "Tempo scaduto")
        AIErrorCode.SERVER_ERROR -> tr(lang, "Provider server error", "Errore del server del provider")
        AIErrorCode.UNSUPPORTED_MODEL -> tr(lang, "Unsupported model", "Modello non supportato")
        AIErrorCode.VISION_NOT_SUPPORTED -> tr(lang, "Model does not support images", "Il modello non supporta immagini")
        AIErrorCode.AUDIO_NOT_SUPPORTED -> tr(lang, "Audio not supported", "Audio non supportato")
        AIErrorCode.STRUCTURED_OUTPUT_UNSUPPORTED -> tr(lang, "Structured output unsupported", "Output strutturato non supportato")
        AIErrorCode.MALFORMED_OUTPUT -> tr(lang, "Malformed AI response", "Risposta malformata")
        AIErrorCode.CONTEXT_TOO_LONG -> tr(lang, "Context too long", "Contesto troppo lungo")
        AIErrorCode.INSECURE_ENDPOINT_BLOCKED -> tr(lang, "Insecure HTTP endpoint blocked", "Endpoint HTTP non sicuro bloccato")
        AIErrorCode.CANCELLED -> tr(lang, "Request cancelled", "Richiesta annullata")
        AIErrorCode.DUPLICATE_REQUEST -> tr(lang, "Request already in progress", "Richiesta già in corso")
        AIErrorCode.UNKNOWN -> tr(lang, "Unexpected error", "Errore imprevisto")
    }
}

sealed interface AIStreamEvent {
    data class Delta(val text: String) : AIStreamEvent
    data class Done(val fullText: String, val modelId: String) : AIStreamEvent
    data class Failed(val error: AIError) : AIStreamEvent
}

data class AIRequest(
    val provider: AIProviderType,
    val modelId: String,
    val baseUrl: String,
    val apiKey: String,
    val systemPrompt: String,
    val messages: List<AIChatTurn>,
    val temperature: Float = 0.4f,
    val maxTokens: Int = 1400,
    val jsonMode: Boolean = false,
    val extraHeaderName: String = "",
    val extraHeaderValue: String = ""
)

data class AIChatTurn(
    val role: ChatRole,
    val text: String,
    val images: List<ImageAttachment> = emptyList()
)

data class AIResult(
    val text: String,
    val modelId: String,
    val provider: AIProviderType
)
