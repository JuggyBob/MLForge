<div align="center">

<img src="docs/assets/app-icon.png" alt="ML Forge - Offline-first machine learning lab on Android" width="160" />

# ML Forge

**A free, offline-first Android study lab for mastering math, NumPy, machine learning, and modern AI — right from your pocket.**

Built with Kotlin, Jetpack Compose, Material Design 3, Room, and an on-device NumPy & LaTeX engine. No ads, no paywalls, no account required — with optional bring-your-own-key AI tutoring when you want an extra nudge.

[![License: MIT](https://img.shields.io/badge/License-MIT-0D9488.svg)](LICENSE)
[![Platform: Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84.svg)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF.svg)](gradle/libs.versions.toml)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.06.01-4285F4.svg)](gradle/libs.versions.toml)
[![Offline First](https://img.shields.io/badge/Core-100%25%20Offline-0F172A.svg)](docs/adr/0001-offline-first-architecture.md)
[![Latest Release](https://img.shields.io/github/v/release/JuggyBob/MLForge?label=Release&color=6366F1)](https://github.com/JuggyBob/MLForge/releases)

[Features](#features) · [Screenshots](#screenshots) · [Build & Test](#build--test) · [Updates](#in-app-updates) · [Contributing](CONTRIBUTING.md) · [Support](SUPPORT.md)

</div>

---

## Why ML Forge?

Learning ML is tough when your options are passive lecture slides, scattered YouTube tabs, or apps locked behind subscriptions. **ML Forge** gives you a complete study companion that works on the bus, in a lecture hall with shaky Wi-Fi, or late at night before an exam — with the full curriculum, spaced-repetition review queue, interactive visual labs, native LaTeX equations, and a **66-exercise NumPy coding lab** running 100% offline on your phone.

No mandatory sign-ups, no ads, and no tracking. And whenever you're stuck on a tricky proof or bug and want step-by-step hints, you can optionally plug in your own AI provider API key (or a local/custom OpenAI-compatible server) under **Settings → AI Providers**.

---

## Features

### Learn the Math & Actually Remember It
- **Complete Math-to-ML Curriculum** — Bite-sized, structured lessons taking you from linear algebra, calculus, probability, and statistics all the way through optimization, classical ML, neural networks, transformers, and modern AI engineering.
- **Crisp Offline LaTeX Equations** — Native Compose rendering for matrices, fractions, summations, integrals, subscripts, superscripts, and Greek symbols across lessons, derivations, and quizzes — no internet needed.
- **Visual Prerequisite Map** — See how every topic connects so you always know what to study next (and what to brush up on if something isn't clicking yet).
- **Glossary & Smart Flashcards** — Look up confusing terms fast and lock formulas into long-term memory with SM-2-style spaced repetition and your **Unified Daily Review Queue**.

### Practice by Doing, Not Just Reading
- **66 Hands-On NumPy Coding Exercises** — Write, run, and test real code on your phone via the bundled `NumPyRuntime`, including **NumPy Bug-Hunt** challenges that train you to catch silent shape and broadcasting mistakes.
- **Mobile-Friendly Python Editor** — Syntax highlighting (`PythonSyntaxHighlighter`) tuned for Light, Dark, AMOLED, and Material You themes, line numbers, active/error line highlights, horizontal scrolling, auto-indent, a handy Tab/Dedent/snippet bar, and clean **Problem | Code | Output** tabs.
- **Tensor Shape Drills** — Quick, addictive broadcasting, matmul, transpose, and reshape reps with instant feedback so tensor dimensions become second nature.
- **Interactive Visual Labs** — Tweak parameters and watch math come alive in the live computational graph / autograd lab, math visualizations, and interactive ML algorithm labs.
- **Step-by-Step Derivation Builder** — Build proofs one move at a time instead of staring at a wall of algebra.
- **Explain It Back (Feynman Mode) & Misconception Checks** — Practice explaining ideas in plain English and dodge the classic traps students miss on exams.
- **Case-Study Diagnostic Missions** — Walk through realistic ML debugging scenarios modeled after real-world model failures.

### Optional AI Study Buddy (BYO Key)
- **Context-Aware AI Tutor** — Explains the exact lesson you're reading, breaks down failing NumPy tests, and gives feedback on your Feynman explanations when you connect an API key or local endpoint.
- **Custom Study Material** — Generate extra lessons, practice questions, and flashcard decks tailored to whatever you're studying.
- **Completely Optional** — Every core lesson, lab, drill, quiz, and review queue works 100% offline with no API key required.

### Built for Comfort & Accessibility
- **8 Full Languages** — Study in English, Italian, Spanish, French, German, Russian, Simplified Chinese, or Japanese.
- **15 Bundled Offline Fonts** — Pick the font that's easiest on your eyes (`Inter`, `DM Sans`, `Fira Code`, `IBM Plex Sans`, `JetBrains Mono`, `Lato`, `Manrope`, `Merriweather`, `Montserrat`, `Nunito Sans`, `Open Sans`, `Plus Jakarta Sans`, `Poppins`, `Roboto`, `Source Sans 3`).
- **Material Design 3 & Motion Preferences** — Dynamic color, Light/Dark/AMOLED themes for late-night studying, custom wavy progress bars, snappy bottom-nav feedback, and full **Reduced Motion** support.
- **Your Progress Stays Yours** — Local-only storage via Room v5 (`ml_forge_offline.db`, 29 tables) and Preferences DataStore (`ml_forge_prefs`), with built-in local backup/import.

---

## Screenshots

> **Live device captures** taken on a real Android device (POCO X4 GT, Android 14) following [`docs/SCREENSHOT_GUIDE.md`](docs/SCREENSHOT_GUIDE.md). No fabricated mockups.

| Slot | Planned File | Screen / Feature | Status |
| :---: | :--- | :--- | :---: |
| 01 | `docs/assets/screenshots/feature-01.png` | Home Dashboard & Daily Review Queue | Captured |
| 02 | `docs/assets/screenshots/feature-02.png` | Interactive Curriculum Prerequisite Map | Captured |
| 03 | `docs/assets/screenshots/feature-03.png` | Lesson Reader with Native LaTeX Rendering | Captured |
| 04 | `docs/assets/screenshots/feature-04.png` | NumPy Lab — Problem Tab & Bug-Hunt Banner | Captured |
| 05 | `docs/assets/screenshots/feature-05.png` | NumPy Lab — Python Editor with Syntax Highlighting | Captured |
| 06 | `docs/assets/screenshots/feature-06.png` | NumPy Lab — Structured Test Output & Shapes | Captured |
| 07 | `docs/assets/screenshots/feature-07.png` | Tensor Shape Drills (Square Jump Tiles) | Captured |
| 08 | `docs/assets/screenshots/feature-08.png` | Live Autograd / Computational Graph Lab | Captured |
| 09 | `docs/assets/screenshots/feature-09.png` | Step-by-Step Derivation Builder | Captured |
| 10 | `docs/assets/screenshots/feature-10.png` | Feynman Mode & Misconception Checks | Captured |
| 11 | `docs/assets/screenshots/feature-11.png` | AI Tutor & Custom Content Generation | Captured |
| 12 | `docs/assets/screenshots/feature-12.png` | Settings — Appearance, About Updater & Support | Captured |

<p align="center">
  <img src="docs/assets/screenshots/feature-01.png" width="30%" alt="Home Dashboard & Daily Review Queue" />
  <img src="docs/assets/screenshots/feature-02.png" width="30%" alt="Interactive Curriculum Prerequisite Map" />
  <img src="docs/assets/screenshots/feature-03.png" width="30%" alt="Lesson Reader with Native LaTeX Rendering" />
</p>
<p align="center">
  <img src="docs/assets/screenshots/feature-04.png" width="30%" alt="NumPy Lab — Problem Tab" />
  <img src="docs/assets/screenshots/feature-05.png" width="30%" alt="NumPy Lab — Python Editor" />
  <img src="docs/assets/screenshots/feature-06.png" width="30%" alt="NumPy Lab — Output Tab" />
</p>
<p align="center">
  <img src="docs/assets/screenshots/feature-07.png" width="30%" alt="Tensor Shape Drills" />
  <img src="docs/assets/screenshots/feature-08.png" width="30%" alt="Live Autograd Lab" />
  <img src="docs/assets/screenshots/feature-09.png" width="30%" alt="Step-by-Step Derivation Builder" />
</p>
<p align="center">
  <img src="docs/assets/screenshots/feature-10.png" width="30%" alt="Feynman Mode & Misconception Checks" />
  <img src="docs/assets/screenshots/feature-11.png" width="30%" alt="AI Tutor & Content Generation" />
  <img src="docs/assets/screenshots/feature-12.png" width="30%" alt="Settings - About Updater & Support" />
</p>

---

## Tech Stack & Architecture

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.4.21` (JVM target 11) |
| **UI Toolkit** | Jetpack Compose BOM `2026.06.01`, Material 3, Navigation Compose `2.8.9` |
| **State & Async** | `ViewModel`, `StateFlow` / `collectAsStateWithLifecycle`, Kotlin Coroutines `1.10.2` |
| **Local Storage** | Room `2.7.0` (KSP `2.3.14`), Preferences DataStore `1.1.7` |
| **Android SDK** | `minSdk 24` · `targetSdk 37` · `compileSdk 37` |
| **Testing** | JUnit 4, Robolectric `4.16.1` (pinned SDK 36), Compose UI Test, Coroutines Test |
| **Build System** | AGP `9.1.1`, Gradle Kotlin DSL, Version Catalog (`gradle/libs.versions.toml`) |

Key design decisions are documented as ADRs in [`docs/adr/`](docs/adr/):
- [0001 — Offline-First Local Architecture](docs/adr/0001-offline-first-architecture.md)
- [0002 — Native Compose LaTeX and On-Device NumPy Runtime](docs/adr/0002-native-compose-latex-and-numpy-runtime.md)
- [0003 — Custom Canvas Wavy Progress Indicators](docs/adr/0003-custom-canvas-wavy-indicators.md)
- [0004 — GitHub Releases In-App Update System](docs/adr/0004-github-releases-update-system.md)

---

## Build & Test

### Prerequisites
- JDK **17** (or compatible Gradle toolchain matching AGP `9.1.1`)
- Android SDK with **API 37** platform installed
- **No API keys or Firebase project required** to build or run the core app.

### Common Commands

```bash
# Run all local JVM & Robolectric unit/Compose tests
./gradlew :app:testDebugUnitTest --console=plain

# Build a debug APK
./gradlew :app:assembleDebug --console=plain

# Run Android Lint checks
./gradlew :app:lintDebug --console=plain
```

### Optional Secrets (`.env`)
Copy `.env.example` to `.env` if you configure optional build-time variables. Never commit `.env` or any keystore files — both are ignored in `.gitignore`. End users normally enter their own AI provider keys inside the app (**Settings → AI Providers**).

---

## In-App Updates

ML Forge includes an optional, privacy-respecting **GitHub Releases update checker** under **Settings → About**:

- **Off by default** to honor offline-first principles (toggle **Check on startup** when desired).
- Uses the **unauthenticated GitHub REST API** with **ETag / HTTP 304** conditional caching to avoid unnecessary bandwidth and rate limits.
- Handles repositories with no published releases (`404` / empty list) cleanly as *"No releases published yet"*.
- Renders release notes safely in Jetpack Compose Markdown (HTML stripped, `https://`-only links).
- Downloads APKs only over HTTPS (max 250 MB guard), verifies **SHA-256** checksums (via asset digest or companion `.sha256` file), checks `packageName` compatibility via `PackageManager.getPackageArchiveInfo`, and hands off to Android's system package installer via `FileProvider`.

---

## Support the Project

If ML Forge helps you ace a class, nail an interview, or finally make backpropagation click:
- ⭐ **Star this repository** on GitHub (or tap **Settings → Support** in the app) — it really helps other students find it!
- 💬 Share study tips, questions, or ideas in [GitHub Discussions](https://github.com/JuggyBob/MLForge/discussions)
- 🐛 Found a bug or have a feature idea? Open a note using our [issue templates](https://github.com/JuggyBob/MLForge/issues/new/choose)
- 📺 Watch creator videos on YouTube: [@JuggyCode](https://www.youtube.com/@JuggyCode) & [@JuggyBob](https://www.youtube.com/@JuggyBob)
- 🔗 Check out more projects on GitHub: [@JuggyBob](https://github.com/JuggyBob)

---

## Documentation & Governance

- [Changelog](CHANGELOG.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Code of Conduct](CODE_OF_CONDUCT.md)
- [Security Policy](SECURITY.md)
- [Support Guide](SUPPORT.md)
- [Third-Party Notices](THIRD_PARTY_NOTICES.md)
- [Screenshot Capture Guide](docs/SCREENSHOT_GUIDE.md)
- [GitHub Launch Setup Checklist](docs/GITHUB_SETUP_CHECKLIST.md)

---

## License

ML Forge is released under the **MIT License**. See [LICENSE](LICENSE) for full details.

Copyright © 2026 JuggyBob.

---

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=JuggyBob/MLForge&type=Date)](https://star-history.com/#JuggyBob/MLForge&Date)
