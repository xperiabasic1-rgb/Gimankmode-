# GimankMode

**GimankMode is a compatibility port of the original Oplus Game Assistant APK for AOSP-based ROMs.** The original Oplus app remains the product/UI source of truth. The project must preserve its home screen, game-side assistant, resources, navigation, and original feature flows wherever technically and legally possible; it is not a generic assistant rebuilt from scratch.

## Current state

The repository currently contains a diagnostic Android harness, APK inspection tools, and GitHub Actions workflows. The harness is for engineering diagnostics only; it is not the GimankMode product UI and must not be mistaken for an original Oplus port.

The supplied APK archive has been statically inspected. A read-only runtime probe has also been collected from the user's ColorOS 17 environment on Redmi Note 10 Pro (`sweet`). The initial Game Assistant base (10.41.21 vs 11.0.9) is not yet selected, original UI/resource inventory is incomplete, and no modified original APK has been confirmed to install and launch.

## Non-negotiable engineering rules

1. Preserve original Oplus UI, resources, and interaction flows; do not replace them with a newly designed lookalike.
2. Keep OEM service calls behind narrow compatibility adapters.
3. Classify features as portable, adaptable, OEM-dependent, or unavailable on each tested build.
4. Keep initial telemetry read-only and show unavailable when a real source is not verified.
5. Distinguish measured game FPS from frame-insertion target FPS and display refresh rate.
6. Do not guess Binder transactions or invoke undocumented performance/thermal/GPU setters.
7. Do not commit proprietary APKs or native libraries to the public repository without redistribution rights.

## Build

Open **Actions → Build GimankMode** and download the **GimankMode-debug** artifact after a successful run. This artifact is currently the diagnostic harness, not an Oplus port.

## Repository map

- `app/` — Android diagnostic harness only.
- `.github/workflows/build.yml` — debug APK build.
- `.github/workflows/apk-analysis.yml` — metadata inventory for privately supplied APKs.
- `tools/` — APK inspection and read-only device probe utilities.
- `docs/` — static APK analysis, runtime baseline, compatibility map, and original APK port blueprint.
- `input/apks/` — private/local analysis input location; proprietary APKs are not committed.

## Next milestone

Compare Game Assistant 10.41.21 and 11.0.9, select one initial base using manifest/DEX/resource/native/signature evidence, then map the original UI screens and service calls before producing an installability-only modified-original-APK experiment.
