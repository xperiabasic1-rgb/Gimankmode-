# GimankMode — Project Status

## Objective

Adapt the original Oplus Game Assistant APK for AOSP-based ROMs while preserving its original application UI, in-game interface, resources, navigation, and feature flows wherever technically and legally possible. GimankMode is not a replacement assistant built from scratch.

## Confirmed target matrix

- Current OEM reference device/ROM: Redmi Note 10 Pro (`sweet`) running the user's confirmed ColorOS 17 / Android 17 environment.
- Device system identity: CPH2573 / OP595DL1; vendor identity remains Xiaomi `sweet`.
- AOSP validation target: Android 16 or 17.
- Candidate ROMs: crDroid or Evolution X. Exact build not selected.
- Root: KernelSU.
- Build system: GitHub Actions; user is phone-first.
- Intended compatibility ambition: Android 13+, subject to per-version validation. This is a target, not a verified support claim.

## Current phase

**Phase 1C — original APK base selection and runtime dependency mapping.**

The existing diagnostic Android app is an engineering harness only. It is not the product UI and must not be expanded into a generic lookalike assistant.

## Completed evidence

- Supplied private archive `0.zip` inspected. It contains Game Assistant 10.41.21 and 11.0.9, COSA 17.0.36, and Colorx 17.0.31.
- Static manifest, DEX, component, native-library, and selected method-signature findings documented in `docs/APK_ANALYSIS_RESULTS.md` and `docs/OPLUS_FPS_GPU_TRACE.md`.
- Original FPS-assistant classes and COSA FPS/GPU API declarations identified.
- Read-only device probe script added and successfully run by the user.
- Actual ColorOS 17 runtime baseline documented in `docs/COLOROS17_RUNTIME_BASELINE.md`.
- Original APK preservation and port execution plan documented in `docs/ORIGINAL_APK_PORT_EXECUTION_BLUEPRINT.md`.

## Runtime baseline — ColorOS 17 on sweet

- System identity reports CPH2573 / OP595DL1 / Android 17 SDK 37; vendor identity reports Xiaomi Redmi Note 10 Pro / `sweet`.
- Kernel: 4.14.357-openela, aarch64.
- `init.svc.cos_oiface_fps` is running.
- `init.svc.oiface` is stopped and `persist.sys.oiface.enable` is 0.
- The probe did not expose relevant Oplus package/service entries in its package/service sections; this is not proof of absence.
- Readable KGSL metadata reports maximum GPU clock 800 MHz; no live GPU frequency/load was captured.
- CPU0 current-frequency node returned 1804800 kHz at probe time.
- No measured per-game FPS value was captured. A 120 frame-rate property is not measured game FPS.

See `docs/COLOROS17_RUNTIME_BASELINE.md` for the complete interpretation and next read-only checks.

## Original APK source set

- `OplusGames.apk`: `com.oplus.games` 10.41.21.
- `base.apk`: `com.oplus.games` 11.0.9.
- `COSA.apk`: `com.oplus.cosa` 17.0.36.
- `Colorx.apk`: `com.oplus.colorx` 17.0.31.

The two Game Assistant APKs are distinct releases with the same package name. The initial adaptation base remains unselected. Compare original UI/resource coverage, component declarations, DEX call sites, native dependencies, signatures, and Android 17 compatibility before choosing.

## Required implementation principles

1. Preserve original Oplus UI/resources and original activity/fragment flows; do not replace them with a newly designed lookalike.
2. Inventory and classify each Oplus dependency before removing or substituting it.
3. Keep OEM service calls behind narrow compatibility adapters without rewriting the original UI.
4. Mark a feature available only after its own safe functional test succeeds.
5. Keep telemetry read-only. Show actual CPU/GPU/game-FPS values only when a source is verified.
6. Distinguish measured game FPS from frame-insertion target FPS and display refresh rate.
7. Do not invoke GPU-frequency setters, HyperBoost tuning, frame insertion, thermal policy writes, or unknown vendor commands during initial compatibility work.
8. KernelSU is an optional privilege mechanism, not a substitute for missing framework classes, Binder services, permission definitions, HALs, or vendor libraries.
9. Do not commit proprietary APKs or native libraries to the public repository unless redistribution rights are established.

## Next engineering deliverables

1. Produce a side-by-side base-selection report for Game Assistant 10.41.21 vs 11.0.9.
2. Inventory original UI resources and map each key screen to its Activity/Fragment/View and dependency calls.
3. Capture ColorOS logs while opening the original app and game-side panel; identify service bind failures and permission checks.
4. Verify the `cos_oiface_fps` service descriptor and relationship to the stopped `oiface` service without guessed transactions or tuning calls.
5. Build an installability experiment from the selected original APK, preserving its UI and package/signature assumptions where possible.
6. Collect the same read-only probe on the eventual AOSP test ROM.
7. Validate CPU/GPU/FPS providers independently before exposing them as live metrics.

## Validation rule

No feature is marked working until built and tested on the specified device and ROM. Static DEX strings, package-name matches, system properties, service-name visibility, root identity, and successful APK installation are not proof that a feature functions.
