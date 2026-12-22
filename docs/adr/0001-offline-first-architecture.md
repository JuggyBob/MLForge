# ADR 0001: Offline-First Local Architecture

- **Status:** Accepted
- **Date:** 2026-12-21

## Context
ML Forge is an educational Android application meant to work reliably on commutes, flights, and low-connectivity environments without forcing learners to create accounts or pay for a hosted backend.

## Decision
1. Persist all structured curriculum state, exercises, flashcard scheduling, derivation history, mission progress, AI generation caches, and daily review records locally in **Room v5** (`ml_forge_offline.db`, 29 tables).
2. Store lightweight user preferences (theme, font, language, reduced motion, AI provider toggles, update check ETag cache, dismissed update tag) in **Preferences DataStore** (`ml_forge_prefs`).
3. Keep all core features — lessons, LaTeX math, 66 NumPy exercises, shape drills, interactive labs, flashcards, and daily review — 100% functional without network access or API keys.
4. Keep cloud AI strictly opt-in using user-supplied keys or endpoints.

## Consequences
- **Positive:** Zero mandatory backend cost, instant startup, strong user privacy, works offline everywhere.
- **Negative:** Cross-device sync is manual (via local backup export/import), and APK updates use GitHub Releases rather than a hosted backend.
