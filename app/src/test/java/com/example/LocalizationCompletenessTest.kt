package com.example

import com.example.core.data.DerivationCatalog
import com.example.core.data.DiagnosticMissionsEngine
import com.example.core.data.FeynmanCatalog
import com.example.core.data.TensorShapeDrillsCatalog
import com.example.core.data.allGlossaryTermsExpanded
import com.example.core.data.allLessons
import com.example.core.data.allModules
import com.example.core.data.glossaryRichDetails
import com.example.core.data.richFlashcardsCatalog
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalizationCatalog
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.numpy.allNumPyExercises
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalizationCompletenessTest {

    private val nonEnglishLanguages: List<AppLanguage> =
        AppLanguage.entries.filter { it != AppLanguage.EN }

    private val placeholderRegex = Regex("""\{\d+\}""")

    private fun readRawJsonPack(lang: AppLanguage): Map<String, String> {
        val path = "l10n/${lang.code}.json"
        val stream = javaClass.classLoader?.getResourceAsStream(path)
            ?: Thread.currentThread().contextClassLoader?.getResourceAsStream(path)
        assertNotNull("Missing bundled localization pack: $path", stream)
        val raw = stream!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val json = JSONObject(raw)
        val map = LinkedHashMap<String, String>(json.length())
        val keys = json.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = json.getString(k)
        }
        return map
    }

    @Test
    fun allNonEnglishPacksHaveExactSameStringCountAndKeySet() {
        assertEquals("Expected 8 total supported languages", 8, AppLanguage.entries.size)
        assertEquals("Expected 7 non-English language packs", 7, nonEnglishLanguages.size)

        val rawPacks = nonEnglishLanguages.associateWith { readRawJsonPack(it) }
        val referenceLang = AppLanguage.ES
        val referenceKeys = rawPacks.getValue(referenceLang).keys

        assertTrue(
            "Expected at least 5550 keys in reference pack (${referenceLang.code}), found ${referenceKeys.size}",
            referenceKeys.size >= 5550
        )

        val rawCounts = rawPacks.mapValues { it.value.size }
        assertEquals(
            "Raw JSON string counts must match across all non-English languages: $rawCounts",
            1,
            rawCounts.values.toSet().size
        )

        val loadedCounts = nonEnglishLanguages.associateWith { lang ->
            LocalizationCatalog.loadedKeysCount(lang)
        }
        assertEquals(
            "LocalizationCatalog.loadedKeysCount must match across all non-English languages: $loadedCounts",
            1,
            loadedCounts.values.toSet().size
        )
        assertEquals(
            "Loaded pack count must match raw JSON count",
            referenceKeys.size,
            loadedCounts.getValue(referenceLang)
        )

        nonEnglishLanguages.forEach { lang ->
            val keys = rawPacks.getValue(lang).keys
            val missing = referenceKeys - keys
            val extra = keys - referenceKeys
            assertTrue(
                "Language '${lang.code}' is missing ${missing.size} keys (sample: ${missing.take(5)})",
                missing.isEmpty()
            )
            assertTrue(
                "Language '${lang.code}' has ${extra.size} extra keys (sample: ${extra.take(5)})",
                extra.isEmpty()
            )

            val catalogPack = LocalizationCatalog.packFor(lang)
            assertEquals(
                "Catalog pack size mismatch for '${lang.code}'",
                referenceKeys.size,
                catalogPack.size
            )
            assertEquals(
                "Catalog pack keys mismatch for '${lang.code}'",
                referenceKeys,
                catalogPack.keys
            )
        }
    }

    @Test
    fun allNonEnglishPacksHaveZeroBlankValuesAndPlaceholderParity() {
        val blankIssues = mutableListOf<String>()
        val placeholderIssues = mutableListOf<String>()

        nonEnglishLanguages.forEach { lang ->
            val pack = readRawJsonPack(lang)
            pack.forEach { (enKey, value) ->
                if (value.isBlank()) {
                    blankIssues.add("[${lang.code}] blank value for key: ${enKey.take(60)}")
                }
                val expectedPlaceholders = placeholderRegex.findAll(enKey).map { it.value }.sorted().toList()
                val actualPlaceholders = placeholderRegex.findAll(value).map { it.value }.sorted().toList()
                if (expectedPlaceholders != actualPlaceholders) {
                    placeholderIssues.add(
                        "[${lang.code}] placeholder mismatch expected=$expectedPlaceholders actual=$actualPlaceholders key='${enKey.take(60)}'"
                    )
                }
            }
        }

        assertTrue(
            "Found ${blankIssues.size} blank translation values (sample: ${blankIssues.take(10)})",
            blankIssues.isEmpty()
        )
        assertTrue(
            "Found ${placeholderIssues.size} placeholder mismatches (sample: ${placeholderIssues.take(10)})",
            placeholderIssues.isEmpty()
        )
    }

    @Test
    fun allUiAndDatasetCatalogsResolveNonEmptyAcrossAllEightLanguages() {
        val missingTranslations = mutableListOf<String>()

        fun checkKey(lang: AppLanguage, label: String, enText: String) {
            if (enText.isBlank()) return
            val resolved = tr(lang, enText)
            assertTrue("Blank resolved text for $label in ${lang.code}", resolved.isNotBlank())
            if (lang != AppLanguage.EN) {
                val pack = LocalizationCatalog.packFor(lang)
                if (!pack.containsKey(enText)) {
                    missingTranslations.add("[${lang.code}] $label: '${enText.take(60)}'")
                }
            }
        }

        AppLanguage.entries.forEach { lang ->
            // Core UI Strings sanity checks
            val uiSamples = listOf(
                UiStrings.navLearn(lang),
                UiStrings.navPractice(lang),
                UiStrings.navLabs(lang),
                UiStrings.navSettings(lang)
            )
            uiSamples.forEach { assertTrue("Blank UI string in ${lang.code}", it.isNotBlank()) }
            if (lang != AppLanguage.EN) {
                assertNotEquals(
                    "navLearn should be translated for ${lang.code}",
                    UiStrings.navLearn(AppLanguage.EN),
                    UiStrings.navLearn(lang)
                )
            }

            // Curriculum modules & lessons
            allModules.forEach { mod ->
                assertTrue(mod.title.get(lang).isNotBlank())
                assertTrue(mod.subtitle.get(lang).isNotBlank())
            }
            allLessons.forEach { lesson ->
                assertTrue(lesson.chapter.get(lang).isNotBlank())
                assertTrue(lesson.title.get(lang).isNotBlank())
                assertTrue(lesson.summary.get(lang).isNotBlank())
                assertTrue(lesson.intuition.get(lang).isNotBlank())
                assertTrue(lesson.analogy.get(lang).isNotBlank())
                assertTrue(lesson.mlConnection.get(lang).isNotBlank())
                assertTrue(lesson.commonMistake.get(lang).isNotBlank())
                lesson.derivation?.let { assertTrue(it.get(lang).isNotBlank()) }
                lesson.objectives.forEach { assertTrue(it.get(lang).isNotBlank()) }
                lesson.keyTakeaways.forEach { assertTrue(it.get(lang).isNotBlank()) }
            }

            // Glossary & rich details
            allGlossaryTermsExpanded.forEach { term ->
                assertTrue(term.term.get(lang).isNotBlank())
                assertTrue(term.category.get(lang).isNotBlank())
                assertTrue(term.shortDef.get(lang).isNotBlank())
                if (lang != AppLanguage.EN) {
                    checkKey(lang, "glossary.${term.id}.shortDef", term.shortDef.en)
                }
            }
            glossaryRichDetails.forEach { (id, detail) ->
                checkKey(lang, "glossaryDetail.$id.formalDef", detail.formalDef)
                checkKey(lang, "glossaryDetail.$id.commonMisconception", detail.commonMisconception)
                checkKey(lang, "glossaryDetail.$id.whyItMatters", detail.whyItMatters)
                checkKey(lang, "glossaryDetail.$id.mlConnection", detail.mlConnection)
            }

            // Flashcards
            richFlashcardsCatalog.forEach { card ->
                checkKey(lang, "flashcard.${card.id}.front", card.front)
                checkKey(lang, "flashcard.${card.id}.back", card.back)
                card.hint?.let { checkKey(lang, "flashcard.${card.id}.hint", it) }
            }

            // NumPy exercises & bug hunts
            allNumPyExercises.forEach { ex ->
                checkKey(lang, "numpy.${ex.id}.title", ex.title)
                checkKey(lang, "numpy.${ex.id}.prompt", ex.prompt)
                checkKey(lang, "numpy.${ex.id}.explanation", ex.explanation)
                checkKey(lang, "numpy.${ex.id}.mathConcept", ex.mathConcept)
                checkKey(lang, "numpy.${ex.id}.mlConnection", ex.mlConnection)
                checkKey(lang, "numpy.${ex.id}.bugSymptom", ex.bugSymptom)
                checkKey(lang, "numpy.${ex.id}.expectedBehavior", ex.expectedBehavior)
                ex.hints.forEachIndexed { idx, hint ->
                    checkKey(lang, "numpy.${ex.id}.hint.$idx", hint)
                }
            }

            // Derivations
            DerivationCatalog.allDerivations.forEach { d ->
                assertTrue(d.title.get(lang).isNotBlank())
                assertTrue(d.subtitle.get(lang).isNotBlank())
                assertTrue(d.topicLabel.get(lang).isNotBlank())
                assertTrue(d.prerequisitesNote.get(lang).isNotBlank())
                d.steps.forEach { s ->
                    assertTrue(s.title.get(lang).isNotBlank())
                    assertTrue(s.taskPrompt.get(lang).isNotBlank())
                    assertTrue(s.explanation.get(lang).isNotBlank())
                    s.options.forEach { o ->
                        assertTrue(o.diagnosticFeedback.get(lang).isNotBlank())
                    }
                    s.hints.forEach { h ->
                        assertTrue(h.get(lang).isNotBlank())
                    }
                }
            }

            // Tensor Shape Drills
            TensorShapeDrillsCatalog.allDrills.forEach { drill ->
                assertTrue(drill.title.get(lang).isNotBlank())
                assertTrue(drill.prompt.get(lang).isNotBlank())
                assertTrue(drill.explanation.get(lang).isNotBlank())
            }

            // Feynman prompts & misconceptions
            FeynmanCatalog.allPrompts.forEach { p ->
                assertTrue(p.title.get(lang).isNotBlank())
                assertTrue(p.prompt.get(lang).isNotBlank())
                assertTrue(p.targetAudienceHint.get(lang).isNotBlank())
                assertTrue(p.modelExplanation.get(lang).isNotBlank())
                p.checkpoints.forEach { cp -> assertTrue(cp.label.get(lang).isNotBlank()) }
                p.misconceptionTriggers.forEach { mt -> assertTrue(mt.warning.get(lang).isNotBlank()) }
            }
            FeynmanCatalog.allMisconceptions.forEach { m ->
                assertTrue(m.claimTitle.get(lang).isNotBlank())
                assertTrue(m.statementClaim.get(lang).isNotBlank())
                assertTrue(m.counterExample.get(lang).isNotBlank())
                assertTrue(m.coreCorrection.get(lang).isNotBlank())
                m.options.forEach { opt -> assertTrue(opt.get(lang).isNotBlank()) }
            }

            // Diagnostic Missions
            DiagnosticMissionsEngine.allMissions.forEach { mission ->
                assertTrue(mission.title.get(lang).isNotBlank())
                assertTrue(mission.domainTag.get(lang).isNotBlank())
                assertTrue(mission.scenario.get(lang).isNotBlank())
                mission.probes.forEach { probe ->
                    assertTrue(probe.label.get(lang).isNotBlank())
                    assertTrue(probe.findingOutput.get(lang).isNotBlank())
                }
                mission.interventions.forEach { inv ->
                    assertTrue(inv.label.get(lang).isNotBlank())
                    assertTrue(inv.explanation.get(lang).isNotBlank())
                    assertTrue(inv.tradeOffNote.get(lang).isNotBlank())
                }
                mission.rootCauseOptions.forEach { opt -> assertTrue(opt.get(lang).isNotBlank()) }
            }
        }

        assertFalse(
            "Dataset catalog strings missing from non-English packs (${missingTranslations.size}): ${missingTranslations.take(15)}",
            missingTranslations.isNotEmpty()
        )
    }
}
