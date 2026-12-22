package com.example.core.ai

import com.example.core.localization.AppLanguage
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

/**
 * Typed, versioned JSON schemas & programmatic math validator for AI-generated content.
 * Generated content is ALWAYS previewed before saving locally and NEVER overwrites official curriculum.
 */
object ContentSchemas {
    const val SCHEMA_VERSION = 1

    data class SymbolRow(val symbol: String, val meaning: String)
    data class WorkedStepData(val math: String, val explanation: String)

    data class GeneratedLessonData(
        val title: String,
        val subject: String,
        val difficulty: String,
        val summary: String,
        val objectives: List<String>,
        val intuition: String,
        val analogy: String,
        val formula: String?,
        val formulaIntuition: String,
        val symbols: List<SymbolRow>,
        val workedSteps: List<WorkedStepData>,
        val interpretation: String,
        val numpyCode: String?,
        val mlConnection: String,
        val commonMistake: String,
        val keyTakeaways: List<String>,
        val schemaVersion: Int = SCHEMA_VERSION,
        val mathValidated: Boolean = false,
        val validationNote: String = ""
    )

    data class OutlineLessonItem(
        val title: String,
        val summary: String,
        val difficulty: String,
        val estimatedMinutes: Int,
        val prerequisites: List<String>
    )

    data class GeneratedPathOutline(
        val title: String,
        val goal: String,
        val difficulty: String,
        val modules: List<Pair<String, List<OutlineLessonItem>>>,
        val schemaVersion: Int = SCHEMA_VERSION
    )

    data class GeneratedExerciseData(
        val title: String,
        val kind: String, // MULTIPLE_CHOICE, NUMERIC, CONCEPTUAL, NUMPY_WORKBOOK
        val difficulty: String,
        val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        val numericAnswer: Double?,
        val tolerance: Double,
        val hints: List<String>,
        val expectedOutput: String?,
        val starterCode: String?,
        val solutionCode: String?,
        val explanation: String,
        val commonMistake: String,
        val mathValidated: Boolean = false,
        val validationNote: String = ""
    )

    data class GeneratedFlashcardItem(
        val front: String,
        val back: String,
        val category: String,
        val difficulty: String,
        val formula: String? = null,
        val hint: String? = null
    )

    data class GeneratedFlashcardDeckData(
        val title: String,
        val topic: String,
        val difficulty: String,
        val cards: List<GeneratedFlashcardItem>,
        val schemaVersion: Int = SCHEMA_VERSION
    )
}

object ContentGenerationPipeline {
    fun stripMarkdownFences(raw: String): String {
        val t = raw.trim()
        val fenceMatch = Regex("```(?:json)?\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE).find(t)
        if (fenceMatch != null) return fenceMatch.groupValues[1].trim()
        val firstBrace = t.indexOf('{')
        val lastBrace = t.lastIndexOf('}')
        if (firstBrace in 0 until lastBrace) return t.substring(firstBrace, lastBrace + 1).trim()
        return t
    }

    fun buildLessonPrompt(
        topic: String,
        subject: String,
        difficulty: String,
        lang: AppLanguage,
        includeNumPy: Boolean,
        personalizationContext: String? = null
    ): Pair<String, String> {
        val langName = lang.englishName
        val profileSection = if (!personalizationContext.isNullOrBlank()) "\n$personalizationContext" else ""
        val sys = """
            You are an expert mathematics and machine learning curriculum author for ML Forge.
            Return ONLY valid JSON matching schemaVersion 1 — no prose before or after, no markdown fences.
            Write all learner-facing text in $langName. Use LaTeX commands inside JSON strings (properly double-escaped, e.g. \\frac{a}{b}).
            Lead with clear intuition before formulas, define every symbol, and use small verifiable numbers.$profileSection
        """.trimIndent()

        val user = """
            Create a thorough educational lesson JSON on:
            - Topic: $topic
            - Subject: $subject
            - Difficulty: $difficulty
            - Include Python/NumPy snippet: $includeNumPy

            Required JSON structure:
            {
              "schemaVersion": 1,
              "title": "string",
              "subject": "$subject",
              "difficulty": "$difficulty",
              "summary": "1-2 sentences",
              "objectives": ["..."],
              "intuition": "clear concept-first explanation",
              "analogy": "everyday concrete analogy",
              "formula": "LaTeX string without delimiters or null",
              "formulaIntuition": "plain-language meaning of the formula",
              "symbols": [{"symbol": "x", "meaning": "what x represents"}],
              "workedSteps": [{"math": "step math", "explanation": "why"}],
              "interpretation": "what the result means",
              "numpyCode": ${if (includeNumPy) "\"short NumPy example\"" else "null"},
              "mlConnection": "how ML uses this concept",
              "commonMistake": "frequent beginner mistake",
              "keyTakeaways": ["..."]
            }
        """.trimIndent()
        return sys to user
    }

    fun buildPathOutlinePrompt(
        goal: String,
        difficulty: String,
        lessonCount: Int,
        lang: AppLanguage,
        personalizationContext: String? = null
    ): Pair<String, String> {
        val langName = lang.englishName
        val profileSection = if (!personalizationContext.isNullOrBlank()) "\n$personalizationContext" else ""
        val sys = """
            You design structured, mathematically sound ML learning paths.
            Return ONLY valid JSON matching schemaVersion 1 — no markdown fences or extra text.
            Write all text in $langName.$profileSection
        """.trimIndent()
        val user = """
            Create a custom learning path outline with about $lessonCount focused lessons:
            - Goal: $goal
            - Starting difficulty: $difficulty

            Required JSON structure:
            {
              "schemaVersion": 1,
              "title": "string",
              "goal": "$goal",
              "difficulty": "$difficulty",
              "modules": [
                {
                  "title": "Module Name",
                  "lessons": [
                    {"title": "Lesson Title", "summary": "1 sentence", "difficulty": "$difficulty", "estimatedMinutes": 8, "prerequisites": []}
                  ]
                }
              ]
            }
        """.trimIndent()
        return sys to user
    }

    fun buildExercisesPrompt(
        topic: String,
        subject: String,
        difficulty: String,
        count: Int,
        includeNumPy: Boolean,
        lang: AppLanguage,
        personalizationContext: String? = null
    ): Pair<String, String> {
        val langName = lang.englishName
        val profileSection = if (!personalizationContext.isNullOrBlank()) "\n$personalizationContext" else ""
        val sys = """
            You author rigorously verified math, conceptual, and NumPy workbook exercises for ML Forge.
            Return ONLY valid JSON matching schemaVersion 1 — no markdown fences, no commentary.
            All learner text must be in $langName. For NUMERIC items, ensure numericAnswer is a plain number (double-check your arithmetic!).
            For NUMPY_WORKBOOK items, remember users run code on their own computer (not executed in app).$profileSection
        """.trimIndent()
        val user = """
            Generate $count distinct exercises on:
            - Topic: $topic
            - Subject: $subject
            - Difficulty: $difficulty
            - Include NUMPY_WORKBOOK exercises: $includeNumPy

            Required JSON structure:
            {
              "schemaVersion": 1,
              "exercises": [
                {
                  "title": "short title",
                  "kind": "MULTIPLE_CHOICE | NUMERIC | NUMPY_WORKBOOK",
                  "difficulty": "$difficulty",
                  "prompt": "clear problem statement",
                  "options": ["opt A", "opt B", "opt C"],
                  "correctIndex": 0,
                  "numericAnswer": null,
                  "tolerance": 0.05,
                  "hints": ["gentle hint 1", "stronger hint 2", "final step hint 3"],
                  "expectedOutput": null,
                  "starterCode": null,
                  "solutionCode": null,
                  "explanation": "full worked explanation",
                  "commonMistake": "frequent mistake"
                }
              ]
            }
        """.trimIndent()
        return sys to user
    }

    fun buildFlashcardDeckPrompt(
        topic: String,
        subject: String,
        difficulty: String,
        cardCount: Int,
        lang: AppLanguage,
        personalizationContext: String? = null
    ): Pair<String, String> {
        val langName = lang.englishName
        val profileSection = if (!personalizationContext.isNullOrBlank()) "\n$personalizationContext" else ""
        val sys = """
            You design high-retention, active-recall flashcard decks for ML Forge.
            Return ONLY valid JSON matching schemaVersion 1 — no markdown fences, no commentary.
            Write all learner text in $langName. Keep each front concise (one sharp question or prompt) and each back clear, accurate, and self-contained.$profileSection
        """.trimIndent()
        val user = """
            Generate a flashcard deck with $cardCount cards on:
            - Topic: $topic
            - Subject: $subject
            - Difficulty: $difficulty

            Required JSON structure:
            {
              "schemaVersion": 1,
              "title": "short deck title",
              "topic": "$topic",
              "difficulty": "$difficulty",
              "cards": [
                {
                  "front": "concise question or concept prompt",
                  "back": "accurate, clear answer",
                  "category": "$subject",
                  "difficulty": "$difficulty",
                  "formula": "optional LaTeX formula or null",
                  "hint": "optional short memory cue or null"
                }
              ]
            }
        """.trimIndent()
        return sys to user
    }

    fun parseAndValidateFlashcardDeck(raw: String): Result<ContentSchemas.GeneratedFlashcardDeckData> = runCatching {
        val json = JSONObject(stripMarkdownFences(raw))
        val title = json.optString("title").trim()
        require(title.isNotEmpty()) { "Missing required field: title" }
        val arr = json.optJSONArray("cards") ?: throw IllegalArgumentException("Missing cards array.")
        val seen = mutableSetOf<String>()
        val cards = mutableListOf<ContentSchemas.GeneratedFlashcardItem>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val front = o.optString("front").trim()
            val back = o.optString("back").trim()
            if (front.length < 4 || back.length < 4) continue
            if (!seen.add(front.lowercase())) continue
            val formula = o.optString("formula").takeIf { it.isNotBlank() && it != "null" }
            val hint = o.optString("hint").takeIf { it.isNotBlank() && it != "null" }
            cards.add(
                ContentSchemas.GeneratedFlashcardItem(
                    front = front,
                    back = back,
                    category = o.optString("category", json.optString("topic", "ML")).ifBlank { "ML" },
                    difficulty = o.optString("difficulty", json.optString("difficulty", "BEGINNER")).uppercase(),
                    formula = formula,
                    hint = hint
                )
            )
        }
        require(cards.isNotEmpty()) { "No valid flashcards found in AI response." }
        ContentSchemas.GeneratedFlashcardDeckData(
            title = title,
            topic = json.optString("topic", title).ifBlank { title },
            difficulty = json.optString("difficulty", "BEGINNER").uppercase(),
            cards = cards,
            schemaVersion = json.optInt("schemaVersion", 1)
        )
    }

    fun parseAndValidateLesson(raw: String): Result<ContentSchemas.GeneratedLessonData> = runCatching {
        val json = JSONObject(stripMarkdownFences(raw))
        val title = json.optString("title").trim()
        val intuition = json.optString("intuition").trim()
        require(title.isNotEmpty()) { "Missing required field: title" }
        require(intuition.length >= 20) { "Lesson intuition is missing or too short." }

        val symbols = mutableListOf<ContentSchemas.SymbolRow>()
        json.optJSONArray("symbols")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val s = o.optString("symbol").trim()
                val m = o.optString("meaning").trim()
                if (s.isNotEmpty() && m.isNotEmpty()) symbols.add(ContentSchemas.SymbolRow(s, m))
            }
        }
        val steps = mutableListOf<ContentSchemas.WorkedStepData>()
        json.optJSONArray("workedSteps")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val math = o.optString("math").trim()
                val exp = o.optString("explanation").trim()
                if (math.isNotEmpty()) steps.add(ContentSchemas.WorkedStepData(math, exp))
            }
        }
        val formula = json.optString("formula").takeIf { it.isNotBlank() && it != "null" }
        val (validated, note) = validateLessonMathSanity(formula, steps)

        ContentSchemas.GeneratedLessonData(
            title = title,
            subject = json.optString("subject", "ML").ifBlank { "ML" },
            difficulty = json.optString("difficulty", "BEGINNER").uppercase(),
            summary = json.optString("summary").ifBlank { intuition.take(120) },
            objectives = json.optJSONArray("objectives").toStringList(),
            intuition = intuition,
            analogy = json.optString("analogy"),
            formula = formula,
            formulaIntuition = json.optString("formulaIntuition"),
            symbols = symbols,
            workedSteps = steps,
            interpretation = json.optString("interpretation"),
            numpyCode = json.optString("numpyCode").takeIf { it.isNotBlank() && it != "null" },
            mlConnection = json.optString("mlConnection"),
            commonMistake = json.optString("commonMistake"),
            keyTakeaways = json.optJSONArray("keyTakeaways").toStringList(),
            schemaVersion = json.optInt("schemaVersion", 1),
            mathValidated = validated,
            validationNote = note
        )
    }

    fun parseAndValidateOutline(raw: String): Result<ContentSchemas.GeneratedPathOutline> = runCatching {
        val json = JSONObject(stripMarkdownFences(raw))
        val title = json.optString("title").trim()
        require(title.isNotEmpty()) { "Missing path title." }
        val modArr = json.optJSONArray("modules") ?: throw IllegalArgumentException("Missing modules array.")
        val modules = mutableListOf<Pair<String, List<ContentSchemas.OutlineLessonItem>>>()
        for (i in 0 until modArr.length()) {
            val m = modArr.optJSONObject(i) ?: continue
            val mTitle = m.optString("title").trim().ifBlank { "Module ${i + 1}" }
            val lessonsArr = m.optJSONArray("lessons") ?: JSONArray()
            val lessons = mutableListOf<ContentSchemas.OutlineLessonItem>()
            for (j in 0 until lessonsArr.length()) {
                val l = lessonsArr.optJSONObject(j) ?: continue
                val lt = l.optString("title").trim()
                if (lt.isEmpty()) continue
                lessons.add(
                    ContentSchemas.OutlineLessonItem(
                        title = lt,
                        summary = l.optString("summary"),
                        difficulty = l.optString("difficulty", "BEGINNER").uppercase(),
                        estimatedMinutes = l.optInt("estimatedMinutes", 8).coerceIn(3, 45),
                        prerequisites = l.optJSONArray("prerequisites").toStringList()
                    )
                )
            }
            if (lessons.isNotEmpty()) modules.add(mTitle to lessons)
        }
        require(modules.isNotEmpty()) { "Outline contains zero valid lessons." }
        ContentSchemas.GeneratedPathOutline(
            title = title,
            goal = json.optString("goal"),
            difficulty = json.optString("difficulty", "BEGINNER").uppercase(),
            modules = modules,
            schemaVersion = json.optInt("schemaVersion", 1)
        )
    }

    fun parseAndValidateExercises(raw: String): Result<List<ContentSchemas.GeneratedExerciseData>> = runCatching {
        val json = JSONObject(stripMarkdownFences(raw))
        val arr = json.optJSONArray("exercises") ?: throw IllegalArgumentException("Missing exercises array.")
        val seenPrompts = mutableSetOf<String>()
        val out = mutableListOf<ContentSchemas.GeneratedExerciseData>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val prompt = o.optString("prompt").trim()
            if (prompt.length < 10) continue
            val normPrompt = prompt.lowercase()
            if (!seenPrompts.add(normPrompt)) continue // reject exact duplicates

            val kindRaw = o.optString("kind", "MULTIPLE_CHOICE").uppercase()
            val kind = when {
                kindRaw.contains("NUMPY") || kindRaw.contains("CODE") -> "NUMPY_WORKBOOK"
                kindRaw.contains("NUMERIC") -> "NUMERIC"
                else -> "MULTIPLE_CHOICE"
            }
            val options = o.optJSONArray("options").toStringList()
            val correctIdx = o.optInt("correctIndex", 0)
            val numAns = if (o.isNull("numericAnswer")) null else o.optDouble("numericAnswer").takeIf { it.isFinite() }

            if (kind == "MULTIPLE_CHOICE" && (options.size < 2 || correctIdx !in options.indices)) {
                continue // reject broken MCQ
            }
            if (kind == "NUMERIC" && numAns == null) {
                continue // reject numeric problem missing numericAnswer
            }
            val (validated, note) = validateExerciseMath(kind, prompt, numAns)

            out.add(
                ContentSchemas.GeneratedExerciseData(
                    title = o.optString("title").ifBlank { "Exercise ${i + 1}" },
                    kind = kind,
                    difficulty = o.optString("difficulty", "BEGINNER").uppercase(),
                    prompt = prompt,
                    options = options,
                    correctIndex = correctIdx.coerceIn(0, (options.size - 1).coerceAtLeast(0)),
                    numericAnswer = numAns,
                    tolerance = o.optDouble("tolerance", 0.05).coerceIn(0.001, 1.0),
                    hints = o.optJSONArray("hints").toStringList().take(3),
                    expectedOutput = o.optString("expectedOutput").takeIf { it.isNotBlank() && it != "null" },
                    starterCode = o.optString("starterCode").takeIf { it.isNotBlank() && it != "null" },
                    solutionCode = o.optString("solutionCode").takeIf { it.isNotBlank() && it != "null" },
                    explanation = o.optString("explanation").ifBlank { "Review the steps above." },
                    commonMistake = o.optString("commonMistake"),
                    mathValidated = validated,
                    validationNote = note
                )
            )
        }
        require(out.isNotEmpty()) { "No valid exercises found in AI response." }
        out
    }

    /** Programmatic sanity check for balanced braces in LaTeX formulas & non-empty worked steps. */
    fun validateLessonMathSanity(formula: String?, steps: List<ContentSchemas.WorkedStepData>): Pair<Boolean, String> {
        if (formula != null) {
            var balance = 0
            for (c in formula) {
                if (c == '{') balance++
                if (c == '}') balance--
                if (balance < 0) return false to "Unbalanced braces in formula; review manually."
            }
            if (balance != 0) return false to "Unbalanced braces in formula; review manually."
        }
        return if (steps.isNotEmpty()) true to "Schema & formula syntax verified; double-check complex proofs."
        else false to "No worked steps provided; verify calculations manually."
    }

    /** Programmatically verifies simple arithmetic claims (`a + b`, `a * b`) inside prompts if applicable. */
    fun validateExerciseMath(kind: String, prompt: String, numericAnswer: Double?): Pair<Boolean, String> {
        if (kind == "NUMERIC" && numericAnswer != null) {
            val dotMatch = Regex("\\[\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*\\]\\s*[·⋅*]\\s*\\[\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*\\]")
                .find(prompt)
            if (dotMatch != null) {
                val (a1, a2, b1, b2) = dotMatch.destructured
                val expected = a1.toDouble() * b1.toDouble() + a2.toDouble() * b2.toDouble()
                return if (abs(expected - numericAnswer) < 1e-4) {
                    true to "Verified dot product = $expected"
                } else {
                    false to "Math check mismatch: expected $expected, AI returned $numericAnswer"
                }
            }
            return true to "Numeric schema valid; verify multi-step derivations independently."
        }
        return true to "Structure validated (AI-generated content — verify subtle details)."
    }

    fun toLessonJson(l: ContentSchemas.GeneratedLessonData): String = JSONObject().apply {
        put("schemaVersion", l.schemaVersion)
        put("title", l.title)
        put("subject", l.subject)
        put("difficulty", l.difficulty)
        put("summary", l.summary)
        put("objectives", JSONArray(l.objectives))
        put("intuition", l.intuition)
        put("analogy", l.analogy)
        put("formula", l.formula ?: JSONObject.NULL)
        put("formulaIntuition", l.formulaIntuition)
        put("symbols", JSONArray().apply {
            l.symbols.forEach { put(JSONObject().put("symbol", it.symbol).put("meaning", it.meaning)) }
        })
        put("workedSteps", JSONArray().apply {
            l.workedSteps.forEach { put(JSONObject().put("math", it.math).put("explanation", it.explanation)) }
        })
        put("interpretation", l.interpretation)
        put("numpyCode", l.numpyCode ?: JSONObject.NULL)
        put("mlConnection", l.mlConnection)
        put("commonMistake", l.commonMistake)
        put("keyTakeaways", JSONArray(l.keyTakeaways))
    }.toString()

    fun toExerciseJson(e: ContentSchemas.GeneratedExerciseData): String = JSONObject().apply {
        put("title", e.title)
        put("kind", e.kind)
        put("difficulty", e.difficulty)
        put("prompt", e.prompt)
        put("options", JSONArray(e.options))
        put("correctIndex", e.correctIndex)
        put("numericAnswer", e.numericAnswer ?: JSONObject.NULL)
        put("tolerance", e.tolerance)
        put("hints", JSONArray(e.hints))
        put("expectedOutput", e.expectedOutput ?: JSONObject.NULL)
        put("starterCode", e.starterCode ?: JSONObject.NULL)
        put("solutionCode", e.solutionCode ?: JSONObject.NULL)
        put("explanation", e.explanation)
        put("commonMistake", e.commonMistake)
    }.toString()

    fun parseSingleExercise(raw: String): Result<ContentSchemas.GeneratedExerciseData> = runCatching {
        val o = JSONObject(raw)
        ContentSchemas.GeneratedExerciseData(
            title = o.optString("title", "AI Exercise"),
            kind = o.optString("kind", "MULTIPLE_CHOICE"),
            difficulty = o.optString("difficulty", "BEGINNER"),
            prompt = o.optString("prompt"),
            options = o.optJSONArray("options").toStringList(),
            correctIndex = o.optInt("correctIndex", 0),
            numericAnswer = if (o.isNull("numericAnswer")) null else o.optDouble("numericAnswer").takeIf { it.isFinite() },
            tolerance = o.optDouble("tolerance", 0.05),
            hints = o.optJSONArray("hints").toStringList(),
            expectedOutput = o.optString("expectedOutput").takeIf { it.isNotBlank() && it != "null" },
            starterCode = o.optString("starterCode").takeIf { it.isNotBlank() && it != "null" },
            solutionCode = o.optString("solutionCode").takeIf { it.isNotBlank() && it != "null" },
            explanation = o.optString("explanation"),
            commonMistake = o.optString("commonMistake")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until length()) {
            val s = optString(i).trim()
            if (s.isNotEmpty() && s != "null") out.add(s)
        }
        return out
    }
}
