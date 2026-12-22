# Changelog

All notable changes to **ML Forge** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.1] - 2026-12-22

### Fixed
- **Restored comfortable full-width card sizing and spacing** across Home, Learn, Labs, Practice and Progress: `ForgeCard`'s inner column fills the full card width again, with generous padding, tile dimensions and vertical spacing; the Practice metrics strip is back to full side-by-side Solved / NumPy / Mistakes cards with an overall progress bar underneath; and the Adaptive Practice Session hero card was re-laid out.
- **Curriculum Map stage headers** no longer overlap lane-0 lesson cards: hardcoded pixel offsets became density-scaled `dp` spacing with framed "Stage X" / "AI Custom" header badges and dynamically sized graph canvas bounds.

### Added
- **Raw hexadecimal accent color input**: type or paste 3-digit or 6-digit hex codes (with or without `#`, e.g. `#F59E0B`, `f59e0b`, `#0F8`) inline in Settings -> Appearance and inside the custom color wheel dialog, with live swatch preview and inline validation.
- Updated in-app changelog covering all recent improvements and fixes.

### Known issues
- Minor UI polish remains (for example inconsistent card sizing on the Home tab); these will be resolved in a following release.


## [1.0.0] - 2026-12-22

> First public GitHub release.

### Added
- **Token-aware Python Code Editor (`PythonSyntaxHighlighter` & `PythonCodeEditor`)** for all 66 NumPy coding and Bug-Hunt exercises: single-pass lexer (strings, triple quotes, escapes, raw/f-strings, comments, decorators, keywords, builtins, classes, defs, calls, `np.*` chains, numbers, operators), Light/Dark/AMOLED/dynamic-accent syntax palettes, synchronized line-number gutter, active & error line highlights, horizontal scrolling without soft-wrap, auto-indent, Tab/Dedent toolbar, and cursor-preserving snippet insertion.
- **Problem / Code / Output mobile workspace** in `NumPyLabScreen` with previous/next exercise navigation, bug-hunt symptom cards, persistent Run/Evaluate execution bar, and IME-aware scrolling.
- **GitHub Release Update Checker** in **Settings → About**: offline-first auto-check toggle (off by default), manual check button, unauthenticated GitHub REST API with ETag/304 caching, SemVer 2.0.0 comparator, safe full Compose Markdown release notes renderer (HTML sanitized, HTTPS-only links), permanent per-version dismissal, and verified APK download + SHA-256 check + `FileProvider` handoff to the Android system installer.
- **Settings → Support** screen with centralized links to JuggyCode & JuggyBob on YouTube, JuggyBob's GitHub profile, repository Discussions, issue reporting, and an honest manual "Star ML Forge on GitHub" button.
- **Public GitHub launch scaffolding**: MIT `LICENSE`, `THIRD_PARTY_NOTICES.md`, `README.md` with 12 reserved screenshot slots and Star History chart, `1280×640` social preview asset, community governance templates, Dependabot, ADRs, and SHA-pinned GitHub Actions workflows (`ci.yml`, `codeql.yml`, `release.yml`).

### Fixed
- Removed the unwanted filled stop-indicator dot drawn at the end of `ForgeProgressBar` across all progress bars in the application, while preserving the M3 Expressive wavy track, reduced-motion fallbacks, and proper RTL mirroring.
- Replaced stretched tall-rectangle numbered selector pills with guaranteed 1:1 `SquareNumberTile` controls across Tensor Shape Drills, Feynman prompts, Misconception Checks, Challenges, and Exercise Preferences session lengths, plus proportional touch-target wrapping in `SelectablePill`.
- Upgraded `CodeBlock` throughout lessons, labs, and AI tutor responses to use the shared token-aware Python lexer instead of regex overlays.

## [3.2.0] - 2026-12-21

> Pre-public development milestone recorded prior to the first tagged GitHub release. No public GitHub release tag has been published yet.

### Added
- M3 Expressive custom Compose `Canvas` wavy progress and loading indicators (`ForgeProgressBar`, `ForgeWavyLoadingBar`, `ForgeCircularLoadingIndicator`) with reduced-motion fallbacks.
- Refreshed 8-provider AI model catalogue with lifecycle badges, deprecation banners, model detail sheets, and DataStore model caching.
- Room v5 Mastery Systems: Unified Daily Review Queue, 5 Guided Step-by-Step Derivations, 14 NumPy Bug-Hunt exercises (66 total NumPy tasks), 24 Tensor Shape Drills, Live Autograd Computational Graph Lab (41st interactive lab), 12 Feynman prompts + 14 Misconception Traps, and 11 Diagnostic Missions.
- 8-language offline localization (EN, IT, ES, FR, DE, RU, ZH-CN, JA) and 15 bundled offline typefaces.
