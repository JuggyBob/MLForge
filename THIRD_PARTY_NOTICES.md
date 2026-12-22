# Third-Party Notices

This document records the open-source libraries, bundled typefaces, datasets, and platform assets distributed with or compiled into **ML Forge** (`com.aistudio.mlforge.kqrxvz`).

**Audit date:** 2026-12-21  
**Audit method:** `./gradlew :app:dependencies --configuration releaseRuntimeClasspath --console=plain`  
**Copyleft check:** **No GPL, AGPL, or incompatible copyleft dependencies** were found in the release runtime classpath.

---

## 1. Direct & Key Transitive Runtime Dependencies

| Group / Artifact | Resolved Version | License | Compatibility with MIT |
|---|---|---|---|
| `androidx.activity:activity-compose` (and `activity`, `activity-ktx`) | `1.10.1` | Apache License 2.0 | Compatible |
| `androidx.annotation:annotation` (`annotation-jvm`, `annotation-experimental`) | `1.9.1` / `1.4.1` | Apache License 2.0 | Compatible |
| `androidx.arch.core:core-common` / `core-runtime` | `2.2.0` | Apache License 2.0 | Compatible |
| `androidx.autofill:autofill` | `1.0.0` | Apache License 2.0 | Compatible |
| `androidx.collection:collection` (`collection-jvm`, `collection-ktx`) | `1.5.0` | Apache License 2.0 | Compatible |
| `androidx.compose:compose-bom` | `2026.06.01` | Apache License 2.0 | Compatible |
| `androidx.compose.animation:*` (`animation`, `animation-core`) | `1.11.4` | Apache License 2.0 | Compatible |
| `androidx.compose.foundation:*` (`foundation`, `foundation-layout`) | `1.11.4` | Apache License 2.0 | Compatible |
| `androidx.compose.material:material-icons-core` / `material-icons-extended` | `1.7.8` | Apache License 2.0 | Compatible |
| `androidx.compose.material:material-ripple` | `1.11.4` | Apache License 2.0 | Compatible |
| `androidx.compose.material3:material3` | `1.4.0` | Apache License 2.0 | Compatible |
| `androidx.compose.runtime:*` (`runtime`, `runtime-annotation`, `runtime-retain`, `runtime-saveable`) | `1.11.4` | Apache License 2.0 | Compatible |
| `androidx.compose.ui:*` (`ui`, `ui-geometry`, `ui-graphics`, `ui-text`, `ui-tooling-preview`, `ui-unit`, `ui-util`) | `1.11.4` | Apache License 2.0 | Compatible |
| `androidx.concurrent:concurrent-futures` | `1.1.0` | Apache License 2.0 | Compatible |
| `androidx.core:core` / `androidx.core:core-ktx` | `1.18.0` | Apache License 2.0 | Compatible |
| `androidx.datastore:datastore-preferences` (and `datastore`, `datastore-core`, `datastore-core-okio`) | `1.1.7` | Apache License 2.0 | Compatible |
| `androidx.datastore:datastore-preferences-external-protobuf` | `1.1.7` | BSD 3-Clause (Protobuf) | Compatible |
| `androidx.emoji2:emoji2` | `1.4.0` | Apache License 2.0 | Compatible |
| `androidx.graphics:graphics-path` | `1.0.1` | Apache License 2.0 | Compatible |
| `androidx.lifecycle:lifecycle-*` (`common`, `runtime-compose`, `runtime-ktx`, `viewmodel-compose`, `viewmodel-savedstate`, etc.) | `2.9.4` (BOM-aligned) | Apache License 2.0 | Compatible |
| `androidx.navigation:navigation-compose` (`common`, `runtime`) | `2.8.9` | Apache License 2.0 | Compatible |
| `androidx.profileinstaller:profileinstaller` | `1.4.0` | Apache License 2.0 | Compatible |
| `androidx.room:room-runtime`, `room-ktx`, `room-common` | `2.7.0` | Apache License 2.0 | Compatible |
| `androidx.savedstate:savedstate*` | `1.3.2` | Apache License 2.0 | Compatible |
| `androidx.sqlite:sqlite`, `sqlite-framework` | `2.5.0` | Apache License 2.0 | Compatible |
| `androidx.startup:startup-runtime` | `1.1.1` | Apache License 2.0 | Compatible |
| `androidx.tracing:tracing` | `1.2.0` | Apache License 2.0 | Compatible |
| `androidx.transition:transition` | `1.6.0` | Apache License 2.0 | Compatible |
| `androidx.window:window`, `window-core` | `1.5.0` | Apache License 2.0 | Compatible |
| `com.google.guava:listenablefuture` | `1.0` | Apache License 2.0 | Compatible |
| `com.squareup.okio:okio` / `okio-jvm` | `3.4.0` | Apache License 2.0 | Compatible |
| `org.jetbrains:annotations` | `23.0.0` | Apache License 2.0 | Compatible |
| `org.jetbrains.kotlin:kotlin-stdlib` (and `stdlib-common`, `jdk7`, `jdk8`) | `2.4.21` | Apache License 2.0 | Compatible |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` / `core` | `1.10.2` | Apache License 2.0 | Compatible |
| `org.jetbrains.kotlinx:kotlinx-serialization-core` | `1.7.3` | Apache License 2.0 | Compatible |
| `org.jspecify:jspecify` | `1.0.0` | Apache License 2.0 | Compatible |

*Test-only dependencies (not bundled in the release APK):* JUnit 4.13.2 (EPL-1.0), Robolectric 4.16.1 (MIT), `androidx.test:*` (Apache-2.0), `kotlinx-coroutines-test` (Apache-2.0), `androidx.compose.ui:ui-test-*` (Apache-2.0).

---

## 2. Bundled Offline Typefaces (`app/src/main/res/font/`)

All 15 fonts bundled in the APK are redistributed under **SIL Open Font License 1.1 (OFL-1.1)** or **Apache License 2.0**, both of which allow commercial and non-commercial redistribution inside applications.

| File | Font Family | License |
|---|---|---|
| `dm_sans.ttf` | DM Sans | SIL OFL 1.1 |
| `fira_code.ttf` | Fira Code | SIL OFL 1.1 |
| `ibm_plex_sans.ttf` | IBM Plex Sans | SIL OFL 1.1 |
| `inter.ttf` | Inter | SIL OFL 1.1 |
| `jetbrains_mono.ttf` | JetBrains Mono | SIL OFL 1.1 |
| `lato.ttf` | Lato | SIL OFL 1.1 |
| `manrope.ttf` | Manrope | SIL OFL 1.1 |
| `merriweather.ttf` | Merriweather | SIL OFL 1.1 |
| `montserrat.ttf` | Montserrat | SIL OFL 1.1 |
| `nunito_sans.ttf` | Nunito Sans | SIL OFL 1.1 |
| `open_sans.ttf` | Open Sans | SIL OFL 1.1 |
| `plus_jakarta_sans.ttf` | Plus Jakarta Sans | SIL OFL 1.1 |
| `poppins.ttf` | Poppins | SIL OFL 1.1 |
| `roboto.ttf` | Roboto | Apache License 2.0 |
| `source_sans_3.ttf` | Source Sans 3 | SIL OFL 1.1 |

> Note: Keep font license notices when redistributing font files standalone; OFL-1.1 permits bundling inside MIT-licensed apps without relicensing the application source code.

---

## 3. Icons, Math Rendering & Datasets

- **Material Icons (`material-icons-core` / `material-icons-extended`):** Copyright Google LLC, Apache License 2.0.
- **Native LaTeX Math Renderer:** Original ML Forge implementation in Kotlin & Jetpack Compose (MIT).
- **Datasets:**
  - Fisher's Iris sample subset: Public Domain / CC0.
  - Synthetic educational ML datasets (regression, classification, clustering, anomaly, NLP): Original ML Forge code/data (MIT).
- **Optional External AI Providers:** ML Forge does **not** bundle any proprietary AI SDKs or API keys. Optional HTTP requests are sent directly to the provider configured by the user.

---

## 4. Automated Verification

The GitHub Actions workflow (`.github/workflows/ci.yml`) runs a Gradle dependency-license audit step inspecting `releaseRuntimeClasspath` so unexpected dependencies are flagged automatically before release.
