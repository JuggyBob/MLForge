# GitHub Launch Setup Checklist

Use this staged checklist when publishing **ML Forge** to `https://github.com/JuggyBob/MLForge`.

> **Environment note:** The AI Studio container workspace is not initialized as a local `.git` repository (`git status` returns *not a git repository*). Initialize Git, review your diff, and push from your local machine or via AI Studio's GitHub export/sync flow.

---

## Stage 1 — Repository Creation & Core Hygiene

- [ ] Create public repository **`JuggyBob/MLForge`** on GitHub (without pre-initializing duplicate README/LICENSE).
- [ ] Push this project to `main` (never commit `.env`, `*.jks`, `*.keystore`, `debug.keystore`, or APKs).
- [ ] Confirm **MIT License** is detected automatically from `/LICENSE`.
- [ ] Set repository **Description**:
  `Offline-first Android ML learning lab with NumPy coding editor, native LaTeX, interactive labs, and optional BYO AI tutor.`
- [ ] Add repository **Topics**:
  `android`, `kotlin`, `jetpack-compose`, `material3`, `machine-learning`, `numpy`, `latex`, `education`, `offline-first`, `room-database`, `spaced-repetition`, `ai-tutor`
- [ ] Upload **`docs/assets/social-preview.png`** (`1280 × 640` px) via:
  **Settings → General → Social preview → Edit → Upload an image**.
- [ ] Enable **Discussions** under **Settings → General → Features → Discussions** (so `config.yml` and `SUPPORT.md` links resolve cleanly).
- [ ] Verify **Issues** is enabled; keep **Wiki** and **Projects** optional.

---

## Stage 2 — Security, Branch Protection & CI Verification

- [ ] Enable **Private Vulnerability Reporting** under **Settings → Code security**.
- [ ] Enable **Dependency graph**, **Dependabot alerts**, and **Dependabot security updates**.
- [ ] Enable **Secret scanning** and **Push protection**.
- [ ] Add a **Ruleset** (or Branch protection) on `main`:
  - Require pull request before merging (even for solo work, optional bypass for owner)
  - Require status checks to pass after the first CI run:
    - `ci / Build, Test, Lint & License Audit`
    - `CodeQL / Analyze (java-kotlin)`
  - Block force pushes and deletions
- [ ] Confirm Actions permissions under **Settings → Actions → General**:
  - Set default `GITHUB_TOKEN` workflow permissions to **Read repository contents and packages permissions** (workflows request narrow write scopes only where needed).
- [ ] Run workflows once on `main` and verify green status across `ci.yml` and `codeql.yml`.
- [ ] Review `.github/dependabot.yml` PRs weekly to keep dependencies and action SHAs up to date.

---

## Stage 3 — Release Signing, Screenshots & First Public Release

- [ ] Add **Repository Secrets** for signed releases (Settings → Secrets and variables → Actions):
  - `KEYSTORE_BASE64` — base64-encoded release upload keystore (`.jks`)
  - `STORE_PASSWORD` — keystore password
  - `KEY_PASSWORD` — key password
  - *(Note: `app/build.gradle.kts` uses key alias `upload` — keep the keystore alias matching `upload`.)*
- [ ] Capture the 12 real device screenshots using [`docs/SCREENSHOT_GUIDE.md`](SCREENSHOT_GUIDE.md), upload them to `docs/assets/screenshots/`, and uncomment the gallery in `README.md`.
- [ ] Update `CHANGELOG.md` from `[Unreleased]` to the release date for `v1.0.0` (or the next chosen SemVer tag).
- [ ] Push your first annotated release tag:
  ```bash
  git tag -a v1.0.0 -m "ML Forge v1.0.0"
  git push origin v1.0.0
  ```
- [ ] Confirm `.github/workflows/release.yml` builds the release APK, verifies package ID/version/signing, generates `.sha256` checksums, and attaches both assets to the GitHub Release (never ship an unsigned release silently as signed).
- [ ] Test **Settings → About → Check for updates** against the live published release to confirm end-to-end download, SHA-256 verification, and Android installer handoff.
