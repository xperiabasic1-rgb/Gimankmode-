# GimankMode

GimankMode is an ongoing compatibility reconstruction of the original Oplus Game Assistant for AOSP-based ROMs.

## Current build: 0.2.0-bootstrap

The launcher now opens a basic GimankMode application shell. Engineering diagnostics remain accessible from the home screen. This bootstrap is intended to provide an installable source baseline while the original APK is reconstructed.

**Important:** this is not yet decompiled Oplus source and does not claim to reproduce the original Oplus UI or functionality. The current home screen is temporary source-authored scaffolding. Original layouts, assets, navigation and feature code must be recovered from the private APK archive before a faithful port can be built.

## Architecture direction

- `app/` — Android application and temporary launcher shell.
- `app/src/main/java/com/gimankmode/compat/` — capability states and OEM compatibility inventory.
- Existing diagnostic classes — read-only device probes, not product functionality.
- `docs/` — original APK analysis, dependency maps and progress evidence.
- `tools/` — APK inventory and private archive analysis helpers.

## Build

Open **Actions → Build GimankMode**. A successful run uploads the debug APK as the `GimankMode-debug` artifact.

## Porting rules

1. Preserve original Oplus UI, assets and interaction flows when source evidence is available.
2. Keep proprietary APKs and native libraries private; do not commit them to this public repository.
3. Adapt OEM dependencies behind explicit compatibility interfaces.
4. Do not report a capability as working until it has passed a runtime test.
5. Keep initial telemetry read-only. Do not invoke undocumented performance, thermal or GPU setters.
6. Distinguish measured game FPS from display refresh rate and frame-insertion target FPS.

## Progress

See `docs/PROJECT_PROGRESS.md`. The bootstrap UI is not counted as completion of the original APK port.
