# GimankMode — Project Status

## Objective
Adapt the original Oplus Game Assistant application and its supporting Oplus services for AOSP-based ROMs. Preserve the original UI, resources, and interaction flows wherever technically feasible; replace only dependencies that cannot run outside ColorOS/OxygenOS.

## Confirmed target matrix
- Device: Xiaomi Redmi Note 10 Pro, codename `sweet` (current working target; final test build still to be supplied).
- Android: Android 16 or Android 17.
- ROM families under consideration: PixelOS or LineageOS as AOSP bases.
- Candidate ROMs for actual validation: crDroid or Evolution X. The exact ROM and build are not selected yet.
- Root: KernelSU.
- Build system: GitHub Actions; user workflow is phone-first.
- Minimum intended compatibility range: Android 13+, subject to per-version validation.

## Completed
- Diagnostic Android app scaffold builds through GitHub Actions (debug artifact run 49936205618). This remains an engineering harness, not the product UI.
- Supplied archive `0.zip` inspected; first-pass manifest, DEX string, component, and native-library report is in `docs/APK_ANALYSIS_RESULTS.md`.
- Original FPS-assistant UI classes and COSA FPS/GPU API declarations identified in `docs/OPLUS_FPS_GPU_TRACE.md`.
- A device-specific validation strategy for `sweet` and the candidate ROM families is documented in `docs/SWEET_AOSP_PORT_PLAN.md`.

## Current phase
**Phase 1B: original APK compatibility mapping, before product implementation.**

The repository's existing diagnostic app is not an Oplus Game Assistant port. Do not treat its screen as the intended UI or expand it into a generic replacement.

## Confirmed static findings
- Archive contains COSA 17.0.36, Colorx 17.0.31, Game Assistant 10.41.21, and another Game Assistant build 11.0.9.
- Both Game Assistant APKs declare package `com.oplus.games` but are distinct releases with substantial DEX overlap. They must be compared and one selected as the initial adaptation base before packaging.
- Game Assistant references COSA SDK and Oiface interfaces; COSA declares HyperBoost/Game SDK services and Oplus-defined permissions.
- Colorx declares an Oplus-specific required device feature and protected provider/activity.
- All supplied APKs contain ARM64 native libraries; the 35 packaged .so files scanned are ELF64 AArch64.
- Colorx native libraries directly depend on Oplus-specific components, including `vendor.oplus.hardware.gameinference-V1-ndk.so`, `libocenter.so`, `libostatslog.so`, and `ocenter-aidl-cpp.so`.
- FPS/GPU API declarations include read paths, listener names, and separate frame-insertion APIs. Static declarations do not prove runtime availability on AOSP.

## Required implementation principles
1. Preserve original Oplus UI/resources and activity/fragment flows where possible; do not replace them with a newly designed lookalike.
2. Inventory and classify each Oplus dependency before removing or substituting it.
3. Separate portable Android components from Oplus/COSA/Oiface integrations behind explicit adapters.
4. Keep telemetry read-only. Display actual CPU/GPU/game-FPS values only when a source is verified; otherwise show unavailable rather than fabricated data.
5. Distinguish measured game FPS from frame-insertion target FPS and display refresh rate.
6. Do not invoke GPU-frequency setters, HyperBoost tuning, frame insertion, thermal policy writes, or unknown vendor commands during compatibility work.
7. KernelSU is an optional privilege mechanism, not a substitute for missing framework classes, Binder services, permissions, HALs, or vendor libraries.
8. Do not commit proprietary APKs or native libraries to the public repository unless redistribution rights are established.

## Next work
1. Compare the two `com.oplus.games` builds and select one initial base using UI/resource coverage, dependency surface, and Android 16/17 compatibility evidence.
2. Produce an exact component/API dependency map for Game Assistant → COSA/Oiface/Colorx, identifying which calls are essential to launch, UI, overlay, telemetry, and game controls.
3. Inspect original app resources and layouts so the port can retain the actual Oplus interface.
4. Implement a compatibility boundary around OEM calls; fail closed when an Oplus service or permission is absent.
5. Build an installability-only experiment before attempting overlay, telemetry, or game controls.
6. Validate on `sweet` with the exact Android 16/17 ROM build once installed. Candidate ROMs remain crDroid or Evolution X; PixelOS/LineageOS are base-family references, not a confirmed installed ROM.
7. Add CPU/GPU/FPS providers only after confirming their source and measurement semantics on the target kernel/vendor.

## Validation rule
No feature is marked working until built and tested on the confirmed target ROM/device. Static DEX strings, package-name matches, and successful root identity checks are not proof of compatibility.

## Latest engineering step — target ROM probe

A read-only runtime probe has been added for the temporary target device, Redmi Note 10 Pro (`sweet`):

- Script: [`tools/device_probe.sh`](../tools/device_probe.sh)
- Instructions: [`docs/TARGET_DEVICE_RUNTIME_PROBE.md`](TARGET_DEVICE_RUNTIME_PROBE.md)

The probe collects Android build identity, Oplus/COSA/Oiface package and Binder-service presence, relevant properties, and readable standard CPU/GPU telemetry nodes. It does not write sysfs, tune clocks, change thermal policy, or invoke undocumented vendor APIs.

**Current state:** static APK analysis is complete enough to identify major OEM dependencies; target-ROM runtime evidence is still missing. No original Oplus APK port or successful runtime compatibility claim is being made yet.
