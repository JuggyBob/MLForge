# Contributing to ML Forge

Thank you for your interest in contributing to **ML Forge**!

## Ways to Contribute

- **Report bugs** or **suggest features** using our structured GitHub Issue Templates.
- **Improve lessons & explanations** (mathematical rigor, clarity, worked examples, or translations across our 8 supported languages).
- **Add or refine exercises** (NumPy coding drills, Bug Hunts, Tensor Shape Drills, derivations, or diagnostic missions).
- **Submit UI/UX, accessibility, or performance improvements** while preserving offline-first operation.

## Development Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/JuggyBob/MLForge.git
   cd MLForge
   ```
2. Open the project in Android Studio (JDK 11+ / Gradle wrapper included). Do **not** commit `local.properties`, `.env`, or keystores.
3. Run the local JVM & Robolectric test suite (no emulator required):
   ```bash
   ./gradlew :app:testDebugUnitTest --console=plain
   ```
4. Verify Android compilation:
   ```bash
   ./gradlew :app:assembleDebug --console=plain
   ```

## Architectural Expectations

- **100% Offline Core:** All curriculum content, math rendering, labs, exercises, Room persistence, and NumPy execution must work with zero network connection and zero accounts.
- **Security & Privacy:** Never hardcode API keys or secrets. User-supplied AI keys belong strictly in Android Keystore (`AndroidSecureKeyVault`).
- **UI & Accessibility:** Follow Material 3 tokens from `Theme.kt`, preserve `48.dp` minimum touch targets, add `contentDescription` on meaningful icons/images, respect `LocalReducedMotion` and `LocalExpressiveMotion`, and keep `testTag` values descriptive in `snake_case`.
- **Database Changes:** Never silently break Room schema migrations. Add explicit migrations and Robolectric migration tests.
- **AI & Dependencies:** Do not add new third-party runtime dependencies without checking license compatibility (MIT/Apache-2.0/BSD/OFL) and updating `THIRD_PARTY_NOTICES.md`.

## Pull Request Process

1. Fork the repository and create a branch from `main`.
2. Make focused, well-scoped changes.
3. Add or update unit/Robolectric tests for behavior changes.
4. Confirm `./gradlew :app:testDebugUnitTest --console=plain` and `./gradlew :app:assembleDebug --console=plain` succeed locally.
5. Open a PR using `.github/pull_request_template.md` and link related issues.
