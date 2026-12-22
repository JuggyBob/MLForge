package com.example

import com.example.core.ai.AIContextEngine
import com.example.core.ai.AIChatTurn
import com.example.core.ai.AIErrorCode
import com.example.core.ai.AIHttpClient
import com.example.core.ai.AIPermissions
import com.example.core.ai.AIProviderType
import com.example.core.ai.AIRequest
import com.example.core.ai.AIRouter
import com.example.core.ai.AITaskType
import com.example.core.ai.ActiveScreenContext
import com.example.core.ai.AnthropicAdapter
import com.example.core.ai.CapabilityState
import com.example.core.ai.ChatRole
import com.example.core.ai.ContentGenerationPipeline
import com.example.core.ai.ConversationHelpers
import com.example.core.ai.GeminiAdapter
import com.example.core.ai.ImageAttachment
import com.example.core.ai.InMemoryApiKeyVault
import com.example.core.ai.LearningProfile
import com.example.core.ai.ModelCapabilityRegistry
import com.example.core.ai.OpenAIStyleAdapter
import com.example.core.ai.StreamingMathBuffer
import com.example.core.ai.TutorMode
import com.example.core.ai.maskSecretKey
import com.example.core.data.ExerciseGrader
import com.example.core.data.allLessons
import com.example.core.data.allModules
import com.example.core.data.allRichExercises
import com.example.core.data.curatedRichExercises
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalizationCatalog
import com.example.core.localization.UiStrings
import com.example.core.persistence.UserPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AITutorAndGenerationUnitTest {

    @Test
    fun geminiNativeRequestAndSseParsing() {
        val img = ImageAttachment("i1", "AAAA", "image/jpeg", 100, 100, 100)
        val req = AIRequest(
            provider = AIProviderType.GEMINI,
            modelId = "gemini-3.8-flash",
            baseUrl = AIProviderType.GEMINI.defaultBaseUrl,
            apiKey = "test-key",
            systemPrompt = "Be rigorous.",
            messages = listOf(AIChatTurn(ChatRole.USER, "Explain dot product", listOf(img))),
            jsonMode = true
        )
        val body = GeminiAdapter.buildRequestBodyJson(req)
        assertTrue(body.has("system_instruction"))
        val genCfg = body.getJSONObject("generationConfig")
        assertEquals("application/json", genCfg.getString("responseMimeType"))
        assertFalse("Gemini 3.x thinking models should omit forced temperature", genCfg.has("temperature"))
        val parts = body.getJSONArray("contents").getJSONObject(0).getJSONArray("parts")
        assertEquals(2, parts.length())
        assertTrue(parts.getJSONObject(1).has("inline_data"))

        val sse = """data: {"candidates":[{"content":{"parts":[{"thought":true,"text":"internal"},{"text":"Hello math"}]}}]}"""
        assertEquals("Hello math", GeminiAdapter.parseSseLine(sse))
    }

    @Test
    fun anthropicNativeRequestAndSseParsing() {
        val img = ImageAttachment("i1", "BBBB", "image/jpeg", 120, 80, 120)
        val req = AIRequest(
            provider = AIProviderType.ANTHROPIC,
            modelId = "claude-sonnet-5-5",
            baseUrl = AIProviderType.ANTHROPIC.defaultBaseUrl,
            apiKey = "sk-ant-test",
            systemPrompt = "Top level system",
            messages = listOf(AIChatTurn(ChatRole.USER, "Solve this", listOf(img)))
        )
        val body = AnthropicAdapter.buildRequestBodyJson(req, stream = true)
        assertEquals("Top level system", body.getString("system"))
        assertTrue(body.getBoolean("stream"))
        assertFalse("Claude 5.5 models must omit temperature", body.has("temperature"))
        val content = body.getJSONArray("messages").getJSONObject(0).getJSONArray("content")
        assertEquals("image", content.getJSONObject(0).getString("type"))
        assertEquals("base64", content.getJSONObject(0).getJSONObject("source").getString("type"))

        val sse = """data: {"type":"content_block_delta","delta":{"type":"text_delta","text":"Step 1"}}"""
        assertEquals("Step 1", AnthropicAdapter.parseSseLine(sse))
    }

    @Test
    fun openaiCompatibleHeadersAndSseParsing() {
        val req = AIRequest(
            provider = AIProviderType.OPENROUTER,
            modelId = "openai/gpt-6-luna",
            baseUrl = AIProviderType.OPENROUTER.defaultBaseUrl,
            apiKey = "sk-or-secret123",
            systemPrompt = "Tutor",
            messages = listOf(AIChatTurn(ChatRole.USER, "Hi"))
        )
        val headers = OpenAIStyleAdapter.buildHeaders(req)
        assertEquals("Bearer sk-or-secret123", headers["Authorization"])
        assertEquals("ML Forge", headers["X-Title"])

        val openAiReq = req.copy(provider = AIProviderType.OPENAI, modelId = "gpt-6-luna")
        val openAiBody = OpenAIStyleAdapter.buildRequestBodyJson(openAiReq, stream = false)
        assertTrue("OpenAI requests must use max_completion_tokens", openAiBody.has("max_completion_tokens"))
        assertFalse("OpenAI requests must not send deprecated max_tokens", openAiBody.has("max_tokens"))

        val sse = """data: {"choices":[{"delta":{"content":"Eigen"}}]}"""
        assertEquals("Eigen", OpenAIStyleAdapter.parseSseLine(sse))
        assertNull(OpenAIStyleAdapter.parseSseLine("data: [DONE]"))
    }

    @Test
    fun httpSecurityAndKeyRedaction() {
        val blocked = AIHttpClient.validateBaseUrl(AIProviderType.CUSTOM_OPENAI, "http://192.168.1.5:11434/v1", allowInsecureHttp = false)
        assertEquals(AIErrorCode.INSECURE_ENDPOINT_BLOCKED, blocked?.code)
        assertNull(AIHttpClient.validateBaseUrl(AIProviderType.CUSTOM_OPENAI, "http://192.168.1.5:11434/v1", allowInsecureHttp = true))
        assertNull(AIHttpClient.validateBaseUrl(AIProviderType.OPENAI, "https://api.openai.com/v1", allowInsecureHttp = false))

        val secret = "sk-1234567890abcdef"
        assertFalse(AIHttpClient.sanitizeMessage("Error with $secret token", secret).contains(secret))
        assertEquals("sk-1••••••cdef", maskSecretKey(secret))
    }

    @Test
    fun routerEnforcesPrivacyAndVisionCapability() {
        val vault = InMemoryApiKeyVault()
        val router = AIRouter(vault)
        val prefsDisabled = UserPreferences(aiPermissions = AIPermissions(aiEnabled = false))
        val ep = router.resolveEndpoint(prefsDisabled, AITaskType.GENERAL_TUTOR, false)
        assertEquals(AIErrorCode.DISABLED, router.preflightCheck(prefsDisabled, ep, false)?.code)

        vault.saveKey(AIProviderType.GROQ, "gsk_test123")
        val prefsGroqText = UserPreferences(
            activeProvider = AIProviderType.GROQ,
            activeModelId = "llama-3.3-70b-versatile",
            aiPermissions = AIPermissions(aiEnabled = true)
        )
        assertEquals(CapabilityState.UNSUPPORTED, ModelCapabilityRegistry.inferCapabilities(AIProviderType.GROQ, "llama-3.3-70b-versatile").vision)
        val epGroq = router.resolveEndpoint(prefsGroqText, AITaskType.VISION_MATH, hasImages = true)
        assertEquals(AIErrorCode.VISION_NOT_SUPPORTED, router.preflightCheck(prefsGroqText, epGroq, hasImages = true)?.code)
    }

    @Test
    fun contextEngineStrictlyRespectsPrivacyToggles() {
        val profile = LearningProfile(displayName = "UniqueLearner99", mathBackground = "SecretBackgroundXYZ")
        val lessonCtx = ActiveScreenContext.LessonContext("l1", "SecretLessonTitle", "Math", "y=mx+b", "Slope summary")
        val allOff = AIPermissions(
            allowPersonalization = false,
            includeLessonContext = false,
            includeExperimentContext = false,
            includeExerciseAttempts = false,
            includeProgress = false,
            includeHistory = false
        )
        val preview = AIContextEngine.buildContext(
            language = AppLanguage.EN,
            mode = TutorMode.STEP_BY_STEP,
            screenContext = lessonCtx,
            permissions = allOff,
            profile = profile,
            mastery = emptyList(),
            completedLessonsCount = 5,
            totalLessonsCount = 49,
            userQuery = "SecretLessonTitle"
        )
        assertFalse(preview.systemPrompt.contains("UniqueLearner99"))
        assertFalse(preview.systemPrompt.contains("SecretBackgroundXYZ"))
        assertFalse(preview.systemPrompt.contains("SecretLessonTitle"))
        assertFalse(preview.systemPrompt.contains("5 / 49"))

        val trimmed = AIContextEngine.trimHistory(
            listOf(AIChatTurn(ChatRole.USER, "old"), AIChatTurn(ChatRole.ASSISTANT, "ans"), AIChatTurn(ChatRole.USER, "latest")),
            includeHistory = false
        )
        assertEquals(1, trimmed.size)
        assertEquals("latest", trimmed.first().text)
    }

    @Test
    fun streamingMathBufferProtectsIncompleteDelimiters() {
        val incompleteDisplay = StreamingMathBuffer.splitForSafeRender("Here is \\[\\frac{1}{2", isStreaming = true)
        assertEquals("Here is ", incompleteDisplay.stable)
        assertEquals("\\[\\frac{1}{2", incompleteDisplay.pendingRaw)

        val completeDisplay = StreamingMathBuffer.splitForSafeRender("Here is \\[\\frac{1}{2}\\] done.", isStreaming = true)
        assertEquals("Here is \\[\\frac{1}{2}\\] done.", completeDisplay.stable)
        assertEquals("", completeDisplay.pendingRaw)

        val incompleteCode = StreamingMathBuffer.splitForSafeRender("Text\n```python\nimport numpy", isStreaming = true)
        assertEquals("Text\n", incompleteCode.stable)
        assertTrue(incompleteCode.pendingRaw.startsWith("```python"))
    }

    @Test
    fun contentGenerationPipelineValidatesAndCatchesMathMismatch() {
        val rawLesson = """
            ```json
            {
              "schemaVersion": 1,
              "title": "Dot Products",
              "subject": "Linear Algebra",
              "difficulty": "BEGINNER",
              "summary": "Measure alignment.",
              "objectives": ["Compute dot products"],
              "intuition": "Multiply matching entries and add them together to measure alignment.",
              "analogy": "Weighted shopping bill",
              "formula": "\\mathbf{a} \\cdot \\mathbf{b}",
              "formulaIntuition": "Sum of products",
              "symbols": [{"symbol": "a", "meaning": "first vector"}],
              "workedSteps": [{"math": "1*2 + 3*4 = 14", "explanation": "sum"}],
              "interpretation": "Positive means aligned.",
              "numpyCode": "np.dot(a, b)",
              "mlConnection": "Dense layers",
              "commonMistake": "Confusing with cross product",
              "keyTakeaways": ["Scalar output"]
            }
            ```
        """.trimIndent()
        val parsedLesson = ContentGenerationPipeline.parseAndValidateLesson(rawLesson)
        assertTrue(parsedLesson.isSuccess)
        assertTrue(parsedLesson.getOrThrow().mathValidated)

        val badExercises = """
            {
              "schemaVersion": 1,
              "exercises": [
                {
                  "title": "Wrong dot",
                  "kind": "NUMERIC",
                  "prompt": "Compute [1, 2] · [3, 4]",
                  "numericAnswer": 99.0,
                  "explanation": "Incorrect answer"
                },
                {
                  "title": "Duplicate",
                  "kind": "NUMERIC",
                  "prompt": "Compute [1, 2] · [3, 4]",
                  "numericAnswer": 11.0,
                  "explanation": "Dup"
                },
                {
                  "title": "Broken MCQ",
                  "kind": "MULTIPLE_CHOICE",
                  "prompt": "Pick one valid answer here",
                  "options": ["Only one"],
                  "correctIndex": 2
                }
              ]
            }
        """.trimIndent()
        val exRes = ContentGenerationPipeline.parseAndValidateExercises(badExercises).getOrThrow()
        assertEquals(1, exRes.size) // duplicate & broken MCQ rejected!
        assertFalse(exRes.first().mathValidated) // catches 99 != 11 mismatch!
    }

    @Test
    fun exerciseGradersAndCurriculumIntegrity() {
        assertTrue(ExerciseGrader.gradeNumeric("3,14", 3.14159, 0.01))
        assertFalse(ExerciseGrader.gradeNumeric("3.5", 3.14, 0.05))
        assertTrue(ExerciseGrader.gradeMatrix2x2(listOf("7", "10", "15", "22"), listOf(7.0, 10.0, 15.0, 22.0)))
        assertTrue(ExerciseGrader.gradeOutputPrediction("[13  24]", "[13 24]"))

        // Verify unique IDs, expanded 116+ lesson count, bilingual depth, and acyclic prerequisite DAG
        val ids = allLessons.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue("Expected >= 115 lessons, found ${allLessons.size}", allLessons.size >= 115)
        assertTrue("Expected >= 14 modules, found ${allModules.size}", allModules.size >= 14)

        val byId = allLessons.associateBy { it.id }
        val visitState = mutableMapOf<String, Int>() // 0/null = unvisited, 1 = visiting, 2 = done
        fun checkAcyclic(id: String) {
            when (visitState[id]) {
                1 -> error("Prerequisite cycle detected involving lesson '$id'")
                2 -> return
            }
            visitState[id] = 1
            val lesson = byId.getValue(id)
            lesson.prerequisites.forEach { pre ->
                assertNotNull("Missing prerequisite '$pre' in ${lesson.id}", byId[pre])
                checkAcyclic(pre)
            }
            visitState[id] = 2
        }

        allLessons.forEach { lesson ->
            assertTrue("Blank EN/IT title on ${lesson.id}", lesson.title.en.isNotBlank() && lesson.title.it.isNotBlank())
            assertTrue("Blank EN/IT intuition on ${lesson.id}", lesson.intuition.en.isNotBlank() && lesson.intuition.it.isNotBlank())
            assertTrue("Empty objectives on ${lesson.id}", lesson.objectives.isNotEmpty())
            assertTrue("Empty keyTakeaways on ${lesson.id}", lesson.keyTakeaways.isNotEmpty())
            checkAcyclic(lesson.id)
        }
        assertTrue(curatedRichExercises.size >= 28)
        assertTrue(allRichExercises().size >= 40)
    }

    @Test
    fun allFifteenFontsAndMessageBlockParserWork() {
        assertEquals(15, com.example.core.persistence.FontChoice.entries.size)
        com.example.core.persistence.FontChoice.entries.forEach { font ->
            val typo = com.example.ui.theme.buildAppTypography(font, 1.0f)
            assertNotNull(typo.bodyLarge.fontFamily)
        }

        val md = """
            ## Intuition
            > Keep shapes clear.
            ```python
            import numpy as np
            print(np.dot(a, b))
            ```
            | Symbol | Meaning |
            | --- | --- |
            | w | weight |
            \[
            \frac{a}{b}
            \]
        """.trimIndent()
        val blocks = com.example.ui.components.parseMessageBlocks(md)
        assertTrue(blocks.any { it is com.example.ui.components.MessageBlock.Heading })
        assertTrue(blocks.any { it is com.example.ui.components.MessageBlock.Quote })
        assertTrue(blocks.any { it is com.example.ui.components.MessageBlock.Code && it.language == "python" })
        assertTrue(blocks.any { it is com.example.ui.components.MessageBlock.Table && it.headers == listOf("Symbol", "Meaning") })
        assertTrue(blocks.any { it is com.example.ui.components.MessageBlock.MathDisplay && it.latex.contains("\\frac") })
    }

    @Test
    fun studioPromptGatingRespectsPersonalizationFlag() {
        val (sysOff, _) = ContentGenerationPipeline.buildLessonPrompt(
            topic = "Eigenvalues",
            subject = "Linear Algebra",
            difficulty = "BEGINNER",
            lang = AppLanguage.EN,
            includeNumPy = true,
            personalizationContext = null
        )
        assertFalse(sysOff.contains("SecretMathGoal"))

        val (sysOn, _) = ContentGenerationPipeline.buildLessonPrompt(
            topic = "Eigenvalues",
            subject = "Linear Algebra",
            difficulty = "BEGINNER",
            lang = AppLanguage.EN,
            includeNumPy = true,
            personalizationContext = "Learner profile goal: SecretMathGoal"
        )
        assertTrue(sysOn.contains("SecretMathGoal"))
    }

    @Test
    fun fullSixAdditionalLanguagesLocalizationAndContentCoverage() {
        assertEquals(8, AppLanguage.entries.size)
        val extraLanguages = listOf(
            AppLanguage.ES,
            AppLanguage.FR,
            AppLanguage.DE,
            AppLanguage.RU,
            AppLanguage.ZH,
            AppLanguage.JA
        )
        val firstModule = allModules.first()
        val firstLesson = allLessons.first()

        extraLanguages.forEach { lang ->
            val keysLoaded = LocalizationCatalog.loadedKeysCount(lang)
            assertTrue(
                "Expected >= 3100 keys for ${lang.code}, found $keysLoaded",
                keysLoaded >= 3100
            )
            assertNotEquals(
                "UiStrings.navLearn should be translated for ${lang.code}",
                UiStrings.navLearn(AppLanguage.EN),
                UiStrings.navLearn(lang)
            )
            assertNotEquals(
                "UiStrings.navSettings should be translated for ${lang.code}",
                UiStrings.navSettings(AppLanguage.EN),
                UiStrings.navSettings(lang)
            )
            assertNotEquals(
                "Module title should be translated for ${lang.code}",
                firstModule.title.en,
                firstModule.title.get(lang)
            )
            assertNotEquals(
                "Lesson title should be translated for ${lang.code}",
                firstLesson.title.en,
                firstLesson.title.get(lang)
            )
            assertNotEquals(
                "Lesson intuition should be translated for ${lang.code}",
                firstLesson.intuition.en,
                firstLesson.intuition.get(lang)
            )
            assertNotEquals(
                "TutorMode instruction should be translated for ${lang.code}",
                TutorMode.EXPLAIN_SIMPLY.instruction(AppLanguage.EN),
                TutorMode.EXPLAIN_SIMPLY.instruction(lang)
            )

            val ctx = AIContextEngine.buildContext(
                language = lang,
                mode = TutorMode.EXPLAIN_SIMPLY,
                screenContext = ActiveScreenContext.General,
                permissions = AIPermissions(aiEnabled = true, includeProgress = true),
                profile = LearningProfile(),
                mastery = emptyList(),
                completedLessonsCount = 3,
                totalLessonsCount = 116,
                userQuery = "What is gradient descent?"
            )
            assertTrue(
                "System prompt should reference ${lang.englishName} or ${lang.nativeName} for ${lang.code}",
                ctx.systemPrompt.contains(lang.englishName) || ctx.systemPrompt.contains(lang.nativeName)
            )

            val (sysPrompt, _) = ContentGenerationPipeline.buildLessonPrompt(
                topic = "Eigenvalues",
                subject = "Linear Algebra",
                difficulty = "BEGINNER",
                lang = lang,
                includeNumPy = true,
                personalizationContext = null
            )
            assertTrue(
                "Generated lesson prompt should include language instruction for ${lang.code}",
                sysPrompt.contains(lang.englishName) || sysPrompt.contains(lang.nativeName)
            )
        }
    }

    @Test
    fun conversationHelpersCleanTitleSummaryAndRelativeTime() {
        assertEquals(
            "Gradient Descent Intuition",
            ConversationHelpers.cleanGeneratedTitle("Title: \"**Gradient Descent Intuition.**\"", "Fallback")
        )
        assertEquals(
            "Fallback",
            ConversationHelpers.cleanGeneratedTitle("   \"\"   ", "Fallback")
        )
        assertEquals(
            "Image question",
            ConversationHelpers.heuristicTitle("   ", hasImages = true, imageFallback = "Image question")
        )
        val summary = ConversationHelpers.buildOfflineSummary(
            title = "Dot Product",
            messages = listOf(
                "USER" to "What does dot product equal zero mean?",
                "ASSISTANT" to "Two non-zero vectors with zero dot product are orthogonal (90 degrees apart)."
            ),
            language = AppLanguage.EN
        )
        assertTrue(summary.contains("Summary: Dot Product"))
        assertTrue(summary.contains("orthogonal"))
        val now = 1_700_000_000_000L
        assertEquals("Just now", ConversationHelpers.formatRelativeTime(now - 20_000L, now, AppLanguage.EN))
        assertEquals("5m ago", ConversationHelpers.formatRelativeTime(now - 5 * 60_000L, now, AppLanguage.EN))
        assertEquals("2h ago", ConversationHelpers.formatRelativeTime(now - 2 * 3_600_000L, now, AppLanguage.EN))
        assertEquals("Yesterday", ConversationHelpers.formatRelativeTime(now - 30 * 3_600_000L, now, AppLanguage.EN))
    }
}
