# ADR 0002: Native Compose LaTeX and On-Device NumPy Runtime

- **Status:** Accepted
- **Date:** 2026-12-21

## Context
Embedding WebViews for math rendering (KaTeX/MathJax) or shipping a full CPython runtime would sharply inflate APK size, complicate offline dark/AMOLED/dynamic theming, increase startup latency, and introduce WebView surface area.

## Decision
1. Implement **native Jetpack Compose LaTeX rendering** driven directly by `MaterialTheme` typography and color tokens.
2. Execute the **66 structured NumPy exercises and Bug Hunts** using an on-device Kotlin **`NumPyRuntime`** that validates tensor shapes, broadcasting rules, numerical outputs, and structured error lines.
3. Build a dedicated **token-aware Python syntax highlighter** (`PythonLexer` + `PythonSyntaxVisualTransformation`) and Compose code editor (`PythonCodeEditor`) rather than relying on regex hacks or embedded WebViews.

## Consequences
- **Positive:** Instant rendering, tiny APK footprint, crisp Light/Dark/AMOLED/dynamic color integration, 100% offline reliability, zero WebView security surface.
- **Negative:** Supports the curated ML/NumPy subset rather than arbitrary CPython third-party C extensions.
