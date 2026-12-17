# GimankMode — Project Status

## Objective

Adapt the original Oplus Game Assistant APK for AOSP-based ROMs while preserving its original UI, in-game interface, resources, navigation, and feature flows wherever technically possible. GimankMode is not a replacement assistant built from scratch.

## Target matrix

- OEM reference: Redmi Note 10 Pro (`sweet`) running user-confirmed ColorOS 17 / Android 17.
- System identity: CPH2573 / OP595DL1; vendor identity: Xiaomi `sweet`.
- AOSP validation target: Android 16 or 17; candidate ROMs crDroid or Evolution X.
- Root: KernelSU.
- Build workflow: GitHub Actions; phone-first development.
- Android 13+ is a compatibility ambition, not a verified support claim.

## Current phase

**Phase 1C — original APK base selection and runtime dependency mapping.**

The current Android application in `app/` is a diagnostic harness only. It is not the GimankMode product UI.

## Completed evidence and tooling

- Private source archive previously inspected: Game Assistant 10.41.21 and 11.0.9, COSA 17.0.36, Colorx 17.0.31.
- Static manifest, DEX, native-library, component, and selected method-signature findings documented.
- Original FPS assistant classes and COSA FPS/GPU API declarations identified.
- User's read-only device probe collected and documented in `docs/COLOROS17_RUNTIME_BASELINE.md`.
- Original-APK preservation blueprint added in `docs/ORIGINAL_APK_PORT_EXECUTION_BLUEPRINT.md`.
- New side-by-side comparison tool added: `tools/original_apk_compare.py`.
- Comparison procedure documented in `docs/ORIGINAL_APK_BASE_COMPARISON.md`.
- APK Analysis workflow updated to generate JSON and Markdown comparison reports when both private Game Assistant APK inputs are present.

## ColorOS 17 runtime facts

- System identity reports CPH2573 / OP595DL1 / Android 17 SDK 37; vendor identity reports Xiaomi Redmi Note 10 Pro / `sweet`.
- `init.svc.cos_oiface_fps` is running.
- `init.svc.oiface` is stopped and `persist.sys.oiface.enable` is 0.
- KGSL maximum GPU clock metadata: 800 MHz; live GPU frequency/load not captured.
- CPU0 current-frequency sample: 1804800 kHz.
- Measured per-game FPS was not captured. A 120 frame-rate property is not measured game FPS.

## Original APK candidates

- `OplusGames.apk`: `com.oplus.games` 10.41.21.
- `base.apk`: `com.oplus.games` 11.0.9.
- `COSA.apk`: `com.oplus.cosa` 17.0.36.
- `Colorx.apk`: `com.oplus.colorx` 17.0.31.

The two Game Assistant APKs are alternatives with the same package name. Neither is selected as the base yet. The comparison tool records DEX class descriptors, likely UI/game resources, manifest permissions, native libraries, SDK metadata, and signing certificates. Heuristic matches require manual review.

## Next engineering gates

1. Run the new comparison on the private APK files and review the generated JSON/Markdown.
2. Inspect original layouts, drawables, navigation resources, and owning Activity/Fragment/View classes.
3. Map exact COSA/Oiface call sites, permission checks, and service binding behavior.
4. Capture original UI and in-game panel behavior on ColorOS.
5. Select one original APK base only after evidence review.
6. Build an installability-only modified-original-APK experiment; do not claim feature support yet.
7. Validate portable read-only CPU/GPU/FPS sources independently, then repeat on the selected AOSP ROM.

## Evidence and safety rules

- Preserve original Oplus UI/resources; do not replace them with a lookalike.
- Keep OEM calls behind narrow compatibility boundaries.
- A feature is available only after a safe functional test succeeds.
- Distinguish measured game FPS, frame-insertion target FPS, and display refresh rate.
- Do not guess Binder transactions or invoke undocumented boost, thermal, GPU-frequency, or frame-insertion setters.
- KernelSU does not supply missing framework classes, Binder services, permission definitions, HALs, or vendor libraries.
- Do not commit proprietary APKs/native libraries to the public repository without redistribution rights.

## Current validation state

Static analysis and the ColorOS runtime baseline exist. The initial APK base remains unselected. No modified original APK has yet been confirmed to install and launch, and no AOSP runtime validation has been completed.
## Latest CI verification

- APK Analysis workflow run #9 completed successfully, including Python syntax validation for all four analysis scripts.
- The workflow correctly skipped the two-APK comparison because `input/apks/OplusGames.apk` and `input/apks/base.apk` are not present in the public repository workspace.
- The uploaded report artifact therefore contains skip/input-required notices only; it is not a comparison result and does not select a base.
- The current Android debug APK build remains the diagnostic harness. It must not be presented as a testable original-Oplus port.

## Blocking input for the next build stage

The original private archive `0.zip` is not mounted in the current working session. Reattach the original archive so the actual APK resources, binary manifest, DEX call sites, signing data, and native libraries can be inspected and the installability experiment can be built from the real original APK. Do not substitute a newly written lookalike UI.
