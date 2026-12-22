# Screenshot Capture Guide

This guide describes how to capture authentic, consistent screenshots for the 12 reserved slots in [`README.md`](../README.md). Never commit fabricated mockups or heavily altered UI renders.

## Recommended Capture Settings

- **Device / Emulator:** Pixel 8 or similar portrait phone (`1080 × 2400` or `1080 × 2340`, `420 dpi`–`440 dpi`)
- **Theme:** Mix of Light and Dark themes (or consistent Dark/Teal showcase — avoid mixing inconsistent font scales)
- **Status Bar:** Enable Android Demo Mode (`9:41`, full battery, clean Wi-Fi, no distracting notifications)
- **Format:** PNG, saved directly into `docs/assets/screenshots/`
- **File Naming:** Exact filenames listed below so the commented block in `README.md` works as-is

## Shot List (12 Reserved Slots)

| File | Screen / State to Capture | Key Detail to Show |
| :--- | :--- | :--- |
| `feature-01.png` | Home Dashboard | Daily Review Queue card, progress bar with clean rounded end (no stray dot), streak/XP summary |
| `feature-02.png` | Prerequisite Map | Connected graph showing foundational and advanced nodes |
| `feature-03.png` | Lesson Reader | Native Compose LaTeX equation rendering inside a rich ML lesson |
| `feature-04.png` | NumPy Lab — Problem tab | Clear task prompt, constraints, and Bug-Hunt symptom banner |
| `feature-05.png` | NumPy Lab — Code tab | Token-highlighted Python editor, line numbers, snippet bar, horizontal scroll |
| `feature-06.png` | NumPy Lab — Output tab | Structured test results, stdout, and array shape comparisons |
| `feature-07.png` | Tensor Shape Drills | Interactive drill with crisp 1:1 square jump tiles in the horizontal bar |
| `feature-08.png` | Live Autograd Lab | Computational graph with forward/backward values |
| `feature-09.png` | Derivation Builder | Multi-step interactive proof sequence |
| `feature-10.png` | Feynman Mode | Explain It Back prompt with square number jump tiles |
| `feature-11.png` | AI Tutor / Generator | Context-aware tutor drawer or custom lesson generation screen |
| `feature-12.png` | Settings — About / Support | About updater card (version `1.0.1`) or Support creator links |

## Publishing Screenshots

1. Verify every PNG contains **no personal API keys, emails, or debug overlays**.
2. Save files to `docs/assets/screenshots/feature-01.png` … `feature-12.png`.
3. Update the status column in the `README.md` table and uncomment the `<p align="center">` image gallery block.
4. Optionally compress large PNGs losslessly (`optipng` or `pngquant`) to keep repo size lean.
