# ADR 0003: Custom Canvas Wavy Progress Indicators

- **Status:** Accepted
- **Date:** 2026-12-21

## Context
The project uses Compose BOM `2026.06.01`, which resolves `material3:1.4.0`. That release does not expose Material 3 Expressive's official `LinearWavyProgressIndicator` or `CircularWavyProgressIndicator` composables. Additionally, an earlier custom stop-indicator `drawCircle` inside `ForgeProgressBar` produced an unwanted small filled segment at the trailing end of progress bars.

## Decision
1. Keep custom Jetpack Compose **`Canvas`** progress and loading indicators (`ForgeProgressBar`, `ForgeWavyLoadingBar`) in `CommonComponents.kt`.
2. Remove the trailing stop-indicator `drawCircle` completely so linear bars end cleanly at the active fraction, clamping track drawing (`fraction > 0.006f` / `< 0.996f`) and supporting RTL mirroring via `LayoutDirection.Rtl`.
3. Honor `LocalReducedMotion` and `LocalExpressiveMotion` by smoothly falling back to calm flat bars when reduced motion is enabled.

## Consequences
- **Positive:** Eliminates visual end-dot artifacts across the whole app, retains Expressive wavy motion, avoids downgrading or relying on unstable alpha Material 3 artifacts.
- **Negative:** Revisit when stable Material 3 ships official wavy indicator APIs in the project's Compose BOM.
