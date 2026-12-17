# GimankMode

**GimankMode is a compatibility port of the original Oplus Game Assistant APK for AOSP-based ROMs.** The original Oplus app is the product/UI source of truth. Preserve its home screen, game-side assistant, resources, navigation, and feature flows wherever technically possible; do not rebuild a generic lookalike.

## Progress

See [`docs/PROJECT_PROGRESS.md`](docs/PROJECT_PROGRESS.md) for the milestone-weighted estimate. Current end-to-end estimate: **15%**; the original APK base is not selected and no modified original APK has been built.

## Current state

The repository contains a diagnostic Android harness, APK inspection tools, and GitHub Actions workflows. The harness is for engineering diagnostics only, not the product UI.

The private source archive was previously inspected. A read-only ColorOS 17 baseline was collected on Redmi Note 10 Pro (`sweet`). The original Game Assistant base (10.41.21 vs 11.0.9) remains unselected. No modified original APK has yet been confirmed to install and launch.

## Engineering rules

1. Preserve original Oplus UI, resources, and interaction flows.
2. Adapt only the OEM dependencies that block compatibility.
3. Keep OEM service calls behind narrow adapters.
4. Mark a feature available only after its own functional test succeeds.
5. Keep initial telemetry read-only and use measured values only.
6. Distinguish measured game FPS from frame-insertion target FPS and display refresh rate.
7. Do not guess Binder transactions or invoke undocumented performance/thermal/GPU setters.
8. Do not commit proprietary APKs/native libraries without redistribution rights.

## Build

Open **Actions → Build GimankMode** and download **GimankMode-debug** after a successful run. This is still the diagnostic harness, not an Oplus port.

## Repository map

- `app/` — diagnostic harness only.
- `.github/workflows/build.yml` — debug APK build.
- `.github/workflows/apk-analysis.yml` — private APK inventory and comparison workflow.
- `tools/original_apk_compare.py` — side-by-side APK comparison tool.
- `tools/` — APK inspection and read-only device probe utilities.
- `docs/` — static analysis, runtime baseline, compatibility map, and port plans.
- `input/apks/` — local/private APK analysis inputs; do not commit proprietary binaries.

## Next milestone

Run the comparison for Game Assistant 10.41.21 and 11.0.9, review original UI/resource coverage and OEM call sites, then select a base and create an installability-only modified-original-APK experiment.
