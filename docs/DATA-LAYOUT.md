# Data and asset layout

Everything needed for this project lives under the repository root. Files are separated by purpose, not scattered into developer-specific folders.

| Path | Purpose | Git policy |
|---|---|---|
| `app/src/main/` | Production Kotlin code, small required assets and app resources | Commit |
| `.agents/skills/` | Project-local PICO Spatial development guidance (18 Skills) | Commit; each Skill declares Apache-2.0 |
| `.agents/local/` | Host-specific PICO CLI agent instructions/configuration | Local-only; ignored |
| `app/src/debug/` | Synthetic demo data and debug-only resources | Commit only synthetic/non-sensitive fixtures |
| `app/src/test/` | JVM unit tests | Commit |
| `app/src/androidTest/` | Device/instrumentation tests | Commit test code, never original personal photos |
| `assets/debug/campus/` | Optional large local 3D campus models and build metadata | Local-only; ignored |
| `assets/vendor-unreviewed/` | Unused third-party/sample assets retained locally and excluded from Git | Local-only; ignored |
| `qa-photo/samples/` | Local original photo samples for EXIF regression | Local-only; ignored |
| `qa-photo/reports/` | Local photo QA reports | Local-only; ignored |
| `qa-artifacts/` | Screenshots, recordings and temporary QA reports | Local-only; ignored |
| `docs/` | Architecture, specifications, development and release notes | Commit after removing local paths and personal data |
| `scripts/` | Reproducible environment/build/test helpers | Commit |

## Data classes

1. **Production resources**: only assets required for the default app. Keep small and license-cleared.
2. **Demo fixtures**: synthetic, clearly labelled data in the `debug` source set. Never mix them with real schedules or production APIs.
3. **Personal user data**: photos, EXIF, memory records and derived media. Store only in app-private device storage; never in the repository or APK fixtures.
4. **QA data**: original test files and reports stay in ignored local folders. A public test manifest may describe synthetic cases, but must not disclose real GPS, timestamps, serial numbers or personal filenames.
5. **Large/uncleared assets**: keep under `assets/` locally and out of public Git until provenance and redistribution rights are confirmed.

## Before adding a file

Ask: Is this source code, a required public asset, synthetic fixture, local QA artifact, personal data or third-party material? Put it in the corresponding location. Do not use `git add .` until `git status --ignored` and the public-release checklist have been reviewed.
