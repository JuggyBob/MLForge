package com.example

import com.example.core.ai.AIModelInfo
import com.example.core.ai.AIProviderType
import com.example.core.ai.AnthropicAdapter
import com.example.core.ai.CapabilityState
import com.example.core.ai.CustomEndpointConfig
import com.example.core.ai.ModelCapabilityRegistry
import com.example.core.ai.ModelLifecycle
import com.example.core.persistence.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ModelCatalogueAndLifecycleTest {

    @Test
    fun allEightProviderDefaultsAreActiveAndVerified() {
        assertEquals(8, AIProviderType.entries.size)
        assertEquals("gemini-3.8-flash", AIProviderType.GEMINI.defaultModel)
        assertEquals("gpt-6-luna", AIProviderType.OPENAI.defaultModel)
        assertEquals("claude-sonnet-5-5", AIProviderType.ANTHROPIC.defaultModel)
        assertEquals("grok-4.3", AIProviderType.XAI.defaultModel)
        assertEquals("openai/gpt-oss-120b", AIProviderType.GROQ.defaultModel)
        assertEquals("mistral-small-4-0-26-03", AIProviderType.MISTRAL.defaultModel)
        assertEquals("openai/gpt-6-luna", AIProviderType.OPENROUTER.defaultModel)
        assertEquals("llama3.2", AIProviderType.CUSTOM_OPENAI.defaultModel)

        AIProviderType.entries.forEach { provider ->
            assertFalse(
                "Default model for $provider must not be deprecated or retired",
                ModelCapabilityRegistry.isDeprecatedOrRetired(provider, provider.defaultModel)
            )
            val suggested = ModelCapabilityRegistry.suggestedModels(provider)
            assertTrue("Expected curated suggestions for $provider", suggested.isNotEmpty())
            if (provider != AIProviderType.CUSTOM_OPENAI) {
                assertTrue(
                    "Expected RECOMMENDED model in curated catalog for $provider",
                    suggested.any { it.lifecycle == ModelLifecycle.RECOMMENDED }
                )
            } else {
                assertTrue(
                    "Expected custom starter examples to remain unverified/custom lifecycle",
                    suggested.all { it.lifecycle == ModelLifecycle.UNKNOWN }
                )
            }
        }
    }

    @Test
    fun anthropicSupportsModelListingAndBuildsExpectedUrl() {
        assertTrue(AIProviderType.ANTHROPIC.supportsModelListing)
        val url = AnthropicAdapter.buildModelsUrl("https://api.anthropic.com/")
        assertEquals("https://api.anthropic.com/v1/models?limit=100", url)
        assertTrue(AnthropicAdapter.omitsTemperature("claude-sonnet-5-5"))
        assertTrue(AnthropicAdapter.omitsTemperature("claude-opus-5-5"))
        assertFalse(AnthropicAdapter.omitsTemperature("claude-3-7-sonnet-latest"))
    }

    @Test
    fun deprecationAndReplacementRulesIdentifyOutdatedModels() {
        assertTrue(ModelCapabilityRegistry.isDeprecatedOrRetired(AIProviderType.GEMINI, "gemini-2.5-flash"))
        assertNotNull(ModelCapabilityRegistry.replacementFor(AIProviderType.GEMINI, "gemini-2.5-flash"))

        assertTrue(ModelCapabilityRegistry.isDeprecatedOrRetired(AIProviderType.ANTHROPIC, "claude-3-5-sonnet-latest"))
        assertEquals("claude-sonnet-5-5", ModelCapabilityRegistry.replacementFor(AIProviderType.ANTHROPIC, "claude-3-5-sonnet-latest"))

        assertTrue(ModelCapabilityRegistry.isDeprecatedOrRetired(AIProviderType.XAI, "grok-2-latest"))
        assertEquals("grok-4.3", ModelCapabilityRegistry.replacementFor(AIProviderType.XAI, "grok-2-latest"))

        assertTrue(ModelCapabilityRegistry.isDeprecatedOrRetired(AIProviderType.OPENAI, "gpt-4o-mini"))
        assertEquals("gpt-6-luna", ModelCapabilityRegistry.replacementFor(AIProviderType.OPENAI, "gpt-4o-mini"))
    }

    @Test
    fun mergeWithCatalogHidesRetiredModelsUnlessPreserved() {
        val fetched = listOf(
            AIModelInfo(
                id = "gemini-1.5-pro",
                displayName = "Gemini 1.5 Pro",
                provider = AIProviderType.GEMINI,
                capabilities = ModelCapabilityRegistry.inferCapabilities(AIProviderType.GEMINI, "gemini-1.5-pro")
            ),
            AIModelInfo(
                id = "gemini-3.8-flash",
                displayName = "Gemini 3.8 Flash",
                provider = AIProviderType.GEMINI,
                capabilities = ModelCapabilityRegistry.inferCapabilities(AIProviderType.GEMINI, "gemini-3.8-flash")
            )
        )
        val mergedDefault = ModelCapabilityRegistry.mergeWithCatalog(AIProviderType.GEMINI, fetched)
        assertFalse(
            "Retired model should be hidden from normal picker list",
            mergedDefault.any { it.id == "gemini-1.5-pro" }
        )
        assertEquals(ModelLifecycle.RECOMMENDED, mergedDefault.first().lifecycle)

        val mergedPreserved = ModelCapabilityRegistry.mergeWithCatalog(
            provider = AIProviderType.GEMINI,
            fetched = fetched,
            preserveModelId = "gemini-1.5-pro"
        )
        assertTrue(
            "Retired model explicitly selected by the user must be preserved so we warn instead of silently overwriting",
            mergedPreserved.any { it.id == "gemini-1.5-pro" }
        )
    }

    @Test
    fun customEndpointAndCachedModelsRoundTripCleanly() {
        val custom = CustomEndpointConfig(
            displayName = "Local Ollama",
            baseUrl = "http://10.0.2.2:11434/v1",
            modelId = "qwen3:8b",
            allowInsecureHttp = true
        )
        val prefs = UserPreferences(
            activeProvider = AIProviderType.CUSTOM_OPENAI,
            activeModelId = "qwen3:8b",
            customEndpoint = custom,
            cachedModelsJson = """{"custom_openai":[{"id":"qwen3:8b","name":"Qwen 3 8B","ctx":32768}]}""",
            cachedModelsTsJson = """{"custom_openai":1766300000000}"""
        )
        assertEquals("http://10.0.2.2:11434/v1", prefs.customEndpoint.baseUrl)
        assertEquals(1, prefs.cachedModelsFor(AIProviderType.CUSTOM_OPENAI).size)
        assertEquals("qwen3:8b", prefs.cachedModelsFor(AIProviderType.CUSTOM_OPENAI).first().id)
        assertEquals(32768, prefs.cachedModelsFor(AIProviderType.CUSTOM_OPENAI).first().capabilities.contextWindowTokens)
        assertEquals(1766300000000L, prefs.cachedRefreshAtFor(AIProviderType.CUSTOM_OPENAI))
        assertEquals(CapabilityState.UNSUPPORTED, ModelCapabilityRegistry.inferCapabilities(AIProviderType.GROQ, "openai/gpt-oss-120b").vision)
    }
}
