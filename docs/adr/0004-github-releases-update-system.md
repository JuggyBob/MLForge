# ADR 0004: GitHub Releases In-App Update System

- **Status:** Accepted
- **Date:** 2026-12-21

## Context
For direct public distribution via GitHub Releases (outside an app store), users benefit from an unobtrusive, verifiable way to check for new versions and review release notes without adding third-party updater SDKs or breaking offline-first defaults.

## Decision
1. Implement a lightweight, zero-extra-dependency updater in `com.example.core.update`:
   - `AppLinks`: centralized HTTPS-only URLs and strict URI scheme validation.
   - `SemVer`: SemVer 2.0.0 parsing and comparison.
   - `GitHubUpdateChecker`: unauthenticated GitHub REST API with **ETag / HTTP 304** conditional caching, injectable transport for unit testing, and explicit handling of `404`/empty (`NoReleasesYet`), `403`/`429` (`RateLimited`), `5xx` (`ServerUnavailable`), offline errors, and malformed JSON.
   - `ApkInstallerHelper`: HTTPS-only redirects, 250 MB download cap, **SHA-256 verification** (via GitHub asset `digest` or companion `.sha256` file), `packageName` verification via `getPackageArchiveInfo`, and `FileProvider` install handoff checking `canRequestPackageInstalls()` on API 26+.
2. Default **automatic startup checks to `false`** in `PreferencesRepository` so offline-first users experience zero unexpected network calls unless they opt in.
3. Render GitHub release notes using a safe native Compose Markdown renderer (`ReleaseNotesMarkdown`) that strips HTML/scripts and permits only `https://` links.

## Consequences
- **Positive:** Fully auditable, zero extra libraries, strong integrity checks, graceful empty-repo behavior before the first public release.
- **Negative:** Unauthenticated GitHub API requests share per-IP rate limits (60 req/hr), mitigated via ETag/304 conditional requests and opt-in startup checks.
