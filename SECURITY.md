# Security Policy

## Supported Versions

ML Forge is prepared for its initial public release (`v3.2.0` development line). Security fixes will target the latest published release on `main`.

| Version | Supported |
|---|---|
| Latest published release | Yes |
| Unreleased `main` branch | Best effort |
| Older releases | No |

## Reporting a Vulnerability

**Please do not report security vulnerabilities through public GitHub Issues.**

Use **GitHub Private Vulnerability Reporting** on this repository:
1. Go to `https://github.com/JuggyBob/MLForge/security`
2. Click **Report a vulnerability**
3. Provide a clear description, affected version/component, reproduction steps, and potential impact.

If private vulnerability reporting is not yet enabled on the repository, open a minimal GitHub Discussion note asking the maintainer (`@JuggyBob`) to enable it without posting exploit details publicly.

## Security Design Notes

- **Secrets & API Keys:** Optional AI provider keys are stored encrypted using Android Keystore (`AndroidSecureKeyVault`) and are never logged, committed, or exported in backups.
- **Release Integrity & Updates:** The built-in GitHub update checker uses HTTPS-only requests, validates SHA-256 checksums when published on the release, verifies the APK `packageName` matches `com.mlforge`, and delegates installation to Android's system package installer (`FileProvider` + `REQUEST_INSTALL_PACKAGES`). ML Forge never performs silent background installs.
- **Release Notes Rendering:** GitHub release notes are rendered natively in Jetpack Compose without `WebView` or JavaScript execution; raw HTML tags are stripped and only `https://` links may be opened externally.
- **Network Surface:** Core features run 100% offline. Startup update checking is **off by default** until explicitly enabled in **Settings → About**.
