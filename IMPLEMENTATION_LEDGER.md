# ML Forge — Implementation Ledger

**Date:** 2026-12-21  
**Baseline State:** Room v4 (`ml_forge_offline.db`, 23 tables), DataStore (`ml_forge_prefs`), 8-language localization, 15 bundled fonts, 40 `LabRoute` labs, 14 modules (119 lessons), 125 glossary terms, 104 flashcards + SM-2/Leitner persistence, 48 practice exercises + `AdaptiveExerciseEngine`, 52 executable NumPy exercises (`NumPyRuntime`), 52 passing tests.  
**Implemented State:** Room v5 (`ml_forge_offline.db`, 29 tables + `MIGRATION_4_5`), 41 `LabRoute` labs (+Live Autograd Graph), 66 executable NumPy exercises (including 14 `BUG_HUNT` tasks), 24 Tensor Shape Drills across 4 tiers, 5 Guided Step-by-Step Derivations (with 5-level progressive hints), 12 Feynman prompts + 14 Misconception Traps, 11 Case-Study Diagnostic Missions, Unified Daily Review Queue + 3/7/21d spacing checkpoints, **72/72 passing tests** (17 test classes, 0 skipped, 0 failures).

**Environment Constraint:** No Android Emulator or ADB is available in this container; verification used `compile_applet` and `./gradlew :app:testDebugUnitTest --console=plain` (JVM unit tests + Robolectric SDK 36 Room/Compose UI tests). Live device/emulator visual screenshots were not executed in this environment.

---

## Mastery Systems Summary (Features 1–6)

| Feature | Existing Reusable Parts | Implemented Additions | Status |
|---|---|---|---|
| **F1: Unified Daily Review Queue** | `FlashcardReviewEntity` (`nextReviewAt`, SM-2/Leitner), `ExerciseAttemptEntity`, `ExerciseAttemptLogEntity`, `ConceptMasteryEntity`, `AdaptiveExerciseEngine` | `completedAt` on `lesson_progress`, `ConceptReinforcementEntity` (3/7/21d), `DailyReviewStateEntity`, `DailyReviewEngine`, Home "Today's Review" card, multi-modal `DailyReviewScreen` with pause/resume | **Implemented & Tested** |
| **F2: Step-by-Step Derivation Builder** | `FormulaBlock`/`LatexFormulaBox` LaTeX renderer, `Lesson.derivation` | `DerivationCatalog` (5 proofs: Backprop, OLS, Bayes, Softmax+CE, LogReg BCE), `DerivationBuilderScreen` with invalid-step detection, 5-level hints, `DerivationProgressEntity` | **Implemented & Tested** |
| **F3: NumPy Bug Hunts & Tensor Shape Drills** | `NumPyRuntime.kt`, `NDArray.kt`, `NumPyLabScreen.kt`, `NumPyExerciseProgressEntity`, 52 NumPy exercises | `NumPyCategory.BUG_HUNT` + 14 buggy ML scripts (`NumPyBugHuntsCatalog`), `NumPyLabScreen` filter/inspection banners, 24 `TensorShapeDrillsCatalog` drills across 4 tiers, `TensorShapeDrillsScreen` diagram + `ShapeDrillProgressEntity` | **Implemented & Tested** |
| **F4: Live Autograd Computational Graph Lab** | `LabRoute`, `LabsHubScreen`, `LabHostScreen`, `Canvas` lab conventions, `MotionTokens` | `AutogradEngine` (5 presets + finite-diff check + gradient accumulation), `AutogradLab` Canvas DAG + fwd/bwd stepper + node inspector + live parameter sliders, `LabRoute.AUTOGRAD_GRAPH` | **Implemented & Tested** |
| **F5: Explain It Back (Feynman) & Misconception Checks** | `AIContextEngine`, `AIRouter`, `AIPermissions` (`allowPersonalization`), `Lesson.commonMistake` | `FeynmanCatalog` (12 prompts, 14 misconception probes), `FeynmanEvaluator` (substance + repetition gates + misconception triggers), `FeynmanScreen` + optional privacy-gated AI critique | **Implemented & Tested** |
| **F6: Case-Study Diagnostic Missions** | Canvas charts in existing ML labs, confusion/loss metrics math | `DiagnosticMissionsEngine` (11 ML debugging cases with probes, live-recalculated interventions & valid trade-offs), `DiagnosticMissionsScreen`, `DiagnosticMissionProgressEntity` | **Implemented & Tested** |

---

## Granular Requirement & Subtask Tracker

| ID | Feature / Area | Requirement | Target Files | Status | Notes |
|---|---|---|---|---|---|
| M01 | Persistence | Room `v4 → v5` (`MIGRATION_4_5`), `completedAt` on `lesson_progress`, 6 new v5 tables, v5 backup JSON | `AppDatabase.kt`, `LearningRepository.kt`, `MainViewModel.kt` | **Done** | Tested in `DatabaseMigration4To5Test` |
| M02 | F1: Daily Review Engine | Prioritizer mixing due flashcards, 3/7/21d lesson concept checks, mistake/weak exercises, derivation/Feynman probes; smart empty states | `DailyReviewEngine.kt` | **Done** | Tested in `DailyReviewEngineTest` |
| M03 | F1: Home & Session UI | Compact Home Today's Review card + cohesive multi-modal `DailyReviewScreen` with pause/resume & summary | `HomeScreen.kt`, `DailyReviewScreen.kt`, `MLForgeApp.kt` | **Done** | Compose tested in `MasteryFlowComposeTest` |
| M04 | F2: Derivation Builder | 5 rigorous derivations (Backprop, OLS, Bayes, Softmax+CE, LogReg), invalid-step detection, 5-level hints, LaTeX UI | `DerivationCatalog.kt`, `DerivationBuilderScreen.kt` | **Done** | Verified hint counts & flow in unit + Compose tests |
| M05 | F3: NumPy Bug Hunts | `NumPyCategory.BUG_HUNT` + 14 realistic defective scripts tested via `evaluateSync` (starter fails, solution passes) | `NumPyBugHuntsCatalog.kt`, `NumPyExerciseCatalog.kt`, `NumPyExerciseCatalogPart2.kt`, `NumPyLabScreen.kt` | **Done** | All 66 NumPy solutions + 14 broken starters verified |
| M06 | F3: Tensor Shape Drills | 24 progressive shape & param-count drills (basic, matmul, Conv2D, MHA, NN) + visual dimension diagram | `TensorShapeDrills.kt`, `TensorShapeDrillsScreen.kt` | **Done** | Unit + Compose verified |
| M07 | F4: Autograd Engine & Lab | Reverse-mode autograd engine (`AutogradOp`), 5 presets, finite-diff check, Canvas DAG + step controls | `AutogradEngine.kt`, `AutogradLab.kt`, `Models.kt`, `LabsHubScreen.kt` | **Done** | Gradients match finite diff < 1e-4 across all presets |
| M08 | F5: Feynman & Misconceptions | 12 Feynman prompts, conservative offline checkpoint evaluator, 14 misconception probes, optional privacy-gated AI critique | `FeynmanCatalog.kt`, `FeynmanEvaluator.kt`, `FeynmanScreen.kt` | **Done** | Substance gate & misconceptions tested |
| M09 | F6: Diagnostic Missions | Deterministic simulation engine + 11 ML engineer missions with live recalculation | `DiagnosticMissionsEngine.kt`, `DiagnosticMissionsScreen.kt` | **Done** | All 11 missions scored & UI tested |
| M10 | Cross-Integration | Wire all 6 features into Home, Practice Hub, Lesson Detail, Labs Hub (41 labs), Progress Milestones, AI Tutor Context (`MasteryContext`) | `PracticeRedesignScreens.kt`, `LearnAndLessonScreens.kt`, `PracticeAndProgressScreens.kt`, `AIModels.kt`, `AIContextEngine.kt`, `AITutorSheet.kt`, `MLForgeApp.kt` | **Done** | Verified across full navigation |
| M11 | Verification | 6 new test files + updated count checks: **72/72 tests pass**, `compile_applet` **BUILD SUCCESSFUL** | `AutogradEngineTest.kt`, `NumPyBugHuntsAndShapesTest.kt`, `FeynmanAndMissionsTest.kt`, `DailyReviewEngineTest.kt`, `DatabaseMigration4To5Test.kt`, `MasteryFlowComposeTest.kt` | **Done** | 0 failures, 0 errors, 0 skipped |

---

## Application-Wide UI/UX, Animation & AI Model Catalogue Overhaul (v3.2)

**Date:** 2026-12-21  
**Verified Build & Tests:** `compile_applet` **BUILD SUCCESSFUL** · `./gradlew :app:testDebugUnitTest --console=plain` **81/81 passed** (19 suites, 0 failed, 0 errors, 0 skipped).  
**Environment Constraint:** No Android Emulator or ADB is present in this container; live emulator visual screenshots could not be captured.

### 1. Progress & Loading Indicator Migration (`material3:1.4.0` Note)
- Verified directly inside `material3-android/1.4.0/material3.aar` (resolved by pinned `composeBom = "2026.06.01"`) that official `LinearWavyProgressIndicator` / `CircularWavyProgressIndicator` APIs are **not** included in Material 3 `1.4.0` (they are introduced in `1.5.0-alpha`).
- Built matching M3 Expressive–spec **custom Compose `Canvas` wavy indicators** centrally in `CommonComponents.kt`, preserving all pinned BOM/dependency versions and honoring `expressiveAnimations`, `reducedMotion`, and `ANIMATOR_DURATION_SCALE`:
  - `ForgeProgressBar`: Determinate sinusoidal wavy bar with rounded cap, gap, stop-indicator dot, and smooth amplitude taper near 0% and 100%; falls back to a calm flat bar when `reducedMotion || !expressive`.
  - `ForgeWavyLoadingBar`: Indeterminate dual-segment travelling sinusoidal wave; falls back to M3 `LinearProgressIndicator`.
  - `ForgeCircularLoadingIndicator`: Indeterminate rotating wavy ring with breathing arc sweep; falls back to M3 `CircularProgressIndicator`.
- Upgraded every indicator site across the app: `AITutorSheet.kt`, `AILearningStudioScreen.kt`, `NumPyLabScreen.kt`, `SettingsAISubscreens.kt` (loading + mastery snapshot), `PracticeRedesignScreens.kt` (FocusedSession), `FeynmanScreen.kt`, `SettingsScreen.kt` (live motion preview), plus all existing `ForgeProgressBar` consumers (`HomeScreen`, `LearnAndLessonScreens`, `PracticeAndProgressScreens`, `FlashcardsScreen`, `CurriculumMapScreen`, `DerivationBuilderScreen`, `TensorShapeDrillsScreen`, `DiagnosticMissionsScreen`, `DailyReviewScreen`).

### 2. Critical Duplicate Bugs & UI/UX Polish Fixed
| File | Issue Fixed |
|---|---|
| `MainViewModel.kt` | Removed duplicate v5 Mastery Systems methods (lines 672–750) |
| `NumPyExerciseCatalogPart2.kt` | Removed duplicate `+ numPyBugHunts` concatenation (restored 66 unique exercises) |
| `HomeScreen.kt` | Removed duplicate "Today's Review" card & duplicate "Mastery Systems" strip; cleaned unused import |
| `PracticeRedesignScreens.kt` | Removed duplicate imports & duplicate "Mastery Systems" section; switched FocusedSession to wavy `ForgeProgressBar` |
| `PracticeAndProgressScreens.kt` | Removed duplicate "Mastery Systems" card & duplicate `MasteryBreakdownRow`; cleaned unused import |
| `LearnAndLessonScreens.kt` | Removed duplicate "Go Deeper with Mastery Systems" block; cleaned unused import |
| `MLForgeApp.kt` | Added subtle directional horizontal slide to `TopTab` `AnimatedContent` honoring motion prefs |
| `SettingsScreen.kt` | Wrapped `when (route)` in directional `AnimatedContent`, unified version to `v3.2` / `v3.2.0`, added live wavy `ForgeProgressBar` preview in Motion & Animations |
| `GlossaryScreen.kt` / `NumPyLabScreen.kt` / `FlashcardsScreen.kt` | Added `minimumInteractiveComponentSize()` and `.clip(...)` before `.clickable` for 48.dp clipped ripples |
| `AIModels.kt` | Fixed circular `lazy` initialization between `curatedCatalog` (`CUSTOM_OPENAI` examples) and `inferCapabilities` |

### 3. Verified AI Model Catalogue (Research Date: `2026-12-21`)
| Provider | Default Model | Listing Endpoint | Compatibility & Metadata Updates |
|---|---|---|---|
| Google Gemini | `gemini-3.8-flash` | `GET /v1beta/models` | Enriched with catalog + `mergeWithCatalog`; skips `thought: true` parts; omits forced `temperature` on Gemini 3.x/4.x thinking models |
| OpenAI | `gpt-6-luna` | `GET /v1/models` | Uses `max_completion_tokens` instead of `max_tokens`; omits `temperature` for reasoning families |
| Anthropic Claude | `claude-sonnet-5-5` | `GET /v1/models?limit=100` (added) | Uses `x-api-key` & `anthropic-version: 2023-06-01`; omits `temperature` on Claude 5.x/Fable/4.7 variants |
| xAI (Grok) | `grok-4.3` | `GET /v1/models` | Enriched catalog with vision & 1M/500K context metadata |
| Groq | `openai/gpt-oss-120b` | `GET /v1/models` | Accurate text-only capability metadata (`vision = UNSUPPORTED` on `gpt-oss-*` & `llama-3.3-70b-versatile`; multimodal option `qwen/qwen3.8-27b`) |
| Mistral AI | `mistral-small-4-0-26-03` | `GET /v1/models` | Curated catalog & legacy deprecation hints |
| OpenRouter | `openai/gpt-6-luna` | `GET /v1/models` | Updated default & deprecated rules for older routes |
| Custom OpenAI-Compatible | `llama3.2` (example) | `GET /v1/models` | Preserves custom URL, headers, HTTP toggle & unverified/editable model IDs |

- **Safe Migration & Offline Cache:** Never silently overwrites user-selected models. `SettingsAISubscreens.kt` shows lifecycle badges (`Recommended`, `Active`, `Preview`, `Legacy`, `Deprecated`, `Retired`, `Custom`), search/filter pills, capability chips, a model details `ModalBottomSheet` (context, output, pricing, verified date, docs URL), a warning banner with 1-tap switch for deprecated/retired models, and DataStore-persisted cached model lists + refresh timestamps (`PreferencesRepository.kt`).
- **Router Fix:** Raised `AIRouter.testConnection` `maxTokens` from `24` to `256` so thinking tokens do not starve `"OK"` test output; wired `AIProtocol.ANTHROPIC_NATIVE` into `listModels`.
- **New/Updated Tests:** Updated `AITutorAndGenerationUnitTest.kt`; added `ModelCatalogueAndLifecycleTest.kt` and `OverhaulPolishComposeTest.kt`.

---

## NumPy Code Editor, UI Bug Fixes, GitHub Launch Preparation & Update System (v3.2.0)

**Date:** 2026-12-21  
**Verified Build, Tests & Lint:** `compile_applet` **BUILD SUCCESSFUL** · `./gradlew :app:testDebugUnitTest --console=plain` **100/100 passed** (**26 suites**, 0 failures, 0 errors, 0 skipped) · `./gradlew :app:lintDebug --console=plain` **BUILD SUCCESSFUL** (0 errors).  
**Environment Constraint:** No Android Emulator or ADB is available in this container; live device screenshots were not captured, and workspace files are not inside an initialized local `.git` repository (`git status` returns *not a git repository*).

### 1. Objective 1 — NumPy Coding Laboratories Frontend & Python Syntax Highlighting
| Component | Key Improvements | Files |
|---|---|---|
| **Token-Aware Python Lexer** | Single-pass `PythonLexer` tokenizing strings (single/double/triple/raw/f-strings & escaped quotes), comments, decorators, keywords, constants, builtins, `def`/`class` names, `import ... as <alias>` (including custom `numpy` aliases), `np.*`/`np.linalg.*` chains, calls, hex/bin/oct/sci/complex numbers, operators, and punctuation | `PythonSyntaxHighlighter.kt` |
| **Theme-Aware Palettes** | `buildPythonSyntaxPalette` tuned for Light (`#F8FAFC`), Dark (`#14181F`), AMOLED (`#06080A`, strict `< 0.002f` luminance gate), and Material You primary accents; upgraded `CodeBlock` to use `highlightPythonAnnotatedString` | `PythonSyntaxHighlighter.kt`, `CommonComponents.kt` |
| **Mobile Python Code Editor** | `BasicTextField` with `PythonSyntaxVisualTransformation` (`OffsetMapping.Identity` keeping cursor, selection, copy/paste, IME intact), synchronized line-number gutter, active & error line highlights, horizontal scroll (`widthIn(min = 640.dp)`, no soft wrap), newline auto-indent (`applyAutoIndent`), Tab/Dedent controls, quick NumPy snippets, Copy/Reset buttons, and live `Ln, Col` indicator | `PythonCodeEditor.kt` |
| **3-Tab NumPy Workspace** | Redesigned `NumPyLabScreen` into directional `AnimatedContent` **Problem \| Code \| Output** tabs with Bug-Hunt symptom card, reminder strip, persistent Run/Evaluate bar, `ForgeWavyLoadingBar`, structured Tests/Stdout/Shapes sub-tabs, prev/next exercise nav across all 66 exercises, and `imePadding()` | `NumPyLabScreen.kt` |

### 2. Objective 2 — Horizontally Sliding Square Tile Audit & Fixes
- Audited every `LazyRow`, `horizontalScroll`, `HorizontalOptionRow`, `SelectablePill`, and numbered jump strip across the codebase.
- Fixed `HorizontalOptionRow` fade indicator alignment (`matchParentSize()`) and isolated `SelectablePill` touch target padding from the visual pill surface so pills never stretch.
- Created **`SquareNumberTile`** (`size(sizeDp.dp).aspectRatio(1f)` inside `minimumInteractiveComponentSize()` 48.dp hit target with corner status dot badge) and migrated all 5 affected horizontal rows:
  1. `TensorShapeDrillsScreen.kt` (`shape_jump_${d.id}` + directional `AnimatedContent` transitions)
  2. `FeynmanScreen.kt` Explain It Back jump row (`feynman_jump_${p.id}`)
  3. `FeynmanScreen.kt` Misconception jump row (`misconception_jump_${m.id}`)
  4. `ChallengesScreen.kt` Challenge jump row (`challenge_jump_${ch.id}`)
  5. `SettingsAISubscreens.kt` Session length selector (`session_len_$n`)

### 3. Objective 3 — Progress & Loading Bar Trailing Dot Root-Cause Fix
- **Root Cause:** `ForgeProgressBar` in `CommonComponents.kt` drew a trailing `drawCircle` stop-indicator dot inside its `Canvas` drawing block.
- **Fix:** Removed the trailing `drawCircle` completely, clamped `activeEndX` and track visibility (`fraction > 0.006f` / `< 0.996f`), added RTL mirroring (`LayoutDirection.Rtl`), and preserved M3 Expressive wavy animation + `reducedMotion` flat fallback.

### 4. Objective 4 — Public GitHub Release Preparation (`JuggyBob/MLForge`)
| Category | Delivered Files & Verification |
|---|---|
| **Legal & Licensing** | `/LICENSE` (MIT, `Copyright (c) 2026 JuggyBob`), `/THIRD_PARTY_NOTICES.md` (audited `releaseRuntimeClasspath`: 0 GPL/AGPL dependencies; 15 bundled SIL OFL / Apache 2.0 fonts verified in `app/src/main/res/font/`) |
| **Docs & Governance** | `/README.md` (12 reserved non-broken screenshot slots, Star History chart at the bottom), `/CHANGELOG.md`, `/CONTRIBUTING.md`, `/CODE_OF_CONDUCT.md`, `/SECURITY.md`, `/SUPPORT.md`, `/CODEOWNERS`, `/docs/SCREENSHOT_GUIDE.md`, `/docs/GITHUB_SETUP_CHECKLIST.md`, `/docs/adr/0001..0004` |
| **Visual Asset** | `/docs/assets/social-preview.png` generated via ImageMagick `convert` at exact `1280 × 640` px (`8-bit sRGB PNG`, ~102 KB) + `/docs/assets/screenshots/.gitkeep` |
| **Repo Templates & Hygiene** | `.github/ISSUE_TEMPLATE/{bug_report.yml,feature_request.yml,config.yml}`, `.github/pull_request_template.md`, `.github/dependabot.yml`, `.gitignore`, `.gitattributes`, `.editorconfig` |
| **SHA-Pinned Workflows** | `.github/workflows/{ci.yml,codeql.yml,release.yml}` using least-privilege `permissions:` and verified 40-char action commit SHAs (`actions/checkout@11bd7190...`, `actions/setup-java@387ac29b...`, `gradle/actions/setup-gradle@017a9eff...`, `github/codeql-action/*@107d1be7...`, `actions/upload-artifact@65462800...`); `ci.yml` includes automated GPL/AGPL POM license verification; `release.yml` enforces secret-guarded signing, APK package/version verification, and SHA-256 checksums via `gh release create` |

### 5. Objective 5 — GitHub Update Checker & Creator Support Screen
- **Updater Core (`com.example.core.update`):**
  - `AppLinks.kt`: centralized HTTPS URLs and strict URI scheme validation (`https://` only).
  - `SemVer.kt`: SemVer 2.0.0 comparator (prerelease precedence, build metadata).
  - `GitHubUpdateChecker.kt`: unauthenticated GitHub REST API with **ETag / HTTP 304** conditional cache, `404`/empty → `NoReleasesYet`, `403`/`429` → `RateLimited`, `5xx` → `ServerUnavailable`, `IOException` → `Offline`, malformed JSON → `InvalidReleaseData`.
  - `ApkInstallerHelper.kt`: HTTPS redirect guard, 250 MB size limit, **SHA-256** verification, `PackageManager.getPackageArchiveInfo` package ID check, `canRequestPackageInstalls()` check on API 26+, and `FileProvider` install handoff (`REQUEST_INSTALL_PACKAGES` + `apk_updates` in `file_paths.xml`).
- **Safe Markdown & Dialog UI:** `ReleaseNotesMarkdown.kt` strips HTML/scripts while rendering headings, lists, task items, blockquotes, tables, code fences (preserving generics like `List<String>`), and HTTPS-only links inside `UpdateNotificationDialog.kt` (Install / Open Release / Cancel / *"Never show for this version"*).
- **Settings Integration (`SettingsScreen.kt`, `SupportScreen.kt`, `PreferencesRepository.kt`, `MainViewModel.kt`, `MLForgeApp.kt`):**
  - `versionCode = 32`, `versionName = "3.2.0"` in `app/build.gradle.kts`.
  - **Settings → About:** offline-first startup check toggle (defaults to `false`), manual **Check for updates** trigger, 9-state status banner, repo/support shortcuts.
  - **Settings → Support:** manual GitHub Star CTA, verified YouTube channels (`@JuggyCode`, `@JuggyBob`), GitHub `@JuggyBob`, repo, Discussions, and Issues links.
- **New Automated Tests (7 files, +19 test cases → 100 total):** `PythonSyntaxHighlighterTest.kt`, `NumPyEditorComposeTest.kt`, `SquareTileLayoutComposeTest.kt`, `ProgressIndicatorRegressionTest.kt`, `GitHubUpdaterUnitTest.kt`, `ReleaseNotesMarkdownTest.kt`, `SupportAndAboutRobolectricTest.kt`.

---

## Flashcards Screen UI, Hint Popover & Transition Polish (v3.2.0 Follow-Up)

- **Animated Hint Popover (`HintPopoverPopup`):** Removed the static inline hint strip inside the flashcard body and added an elevated speech-bubble popup anchored directly beneath the centered `Hint` toggle button (`flashcard_hint_btn`), complete with a `Canvas`-drawn upward caret triangle, spring/expand entrance & collapse transitions (`reducedMotion`-aware), `SemanticWarning` badge, and 48.dp dismiss button (`flashcard_hint_close_btn`).
- **Card Transitions & Deck Depth:** Added directional `AnimatedContent` horizontal slide + scale/fade transitions driven by `navDirection`, live horizontal drag translation + subtle tilt, subtle stacked backing card depth, and layered radial glow surfaces.
- **Controls & Rating Buttons:** Added spring press-scale + ripples + haptics on `NavPillIconButton` (`48.dp` touch target), `HintToggleButton`, and `RateButton` (`Again`, `Hard`, `Good`, `Easy` with interval sub-labels and previous-rating highlight) plus a deterministic `AnimatedContent` `"Saved: <Rating>"` confirmation pill beside the card counter.
- **Verification:** Added `FlashcardsPolishComposeTest.kt`; `./gradlew :app:testDebugUnitTest --console=plain` **101/101 passed** (**27 suites**, 0 failures, 0 errors, 0 skipped), `compile_applet` **BUILD SUCCESSFUL**.

