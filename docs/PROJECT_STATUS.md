# GimankMode — Project Status

## Objective
Explore compatibility of the original Oplus Game Assistant experience with AOSP-based Android ROMs. The goal is to adapt the original stack where feasible, not merely reproduce its appearance.

## Initial environment
- Target platform: AOSP-based ROM, Android 17 is the first validation target. Android 13+ remains the intended compatibility range; exact device and ROM build remain to be confirmed.
- Root solution: KernelSU.
- Build system: GitHub Actions.

## Completed
- Diagnostic Android app scaffold builds successfully through GitHub Actions (debug artifact run 49936205618).
- Initial diagnostic app inventories visible OEM-related packages and Android services, and checks root identity only after explicit user action.
- Compatibility architecture documented in docs/COMPATIBILITY_ARCHITECTURE.md.
- Supplied archive 0.zip inspected; first-pass manifest, DEX string, component, and native-library report committed in docs/APK_ANALYSIS_RESULTS.md.

## Current phase
**Phase 3: AOSP runtime foundations.**

- Android 13+ is the minimum product target.
- Real-time CPU, GPU, and per-game FPS telemetry is a core requirement; see `docs/REALTIME_TELEMETRY.md`.
- CPU utilization is sampled live from aggregate `/proc/stat` counters, read-only, at approximately one-second intervals.
- CPU frequency is optionally read from standard readable cpufreq sysfs nodes; it is shown as unavailable when the kernel does not expose a readable source.
- GPU and per-game FPS remain `N/A`; no trustworthy provider has been verified yet.
- User can select an installed launchable app and grant Android Usage Access for foreground-session event detection. This is session identification only, not FPS attribution.
- Overlay and game controls are not implemented or validated yet.

## Confirmed findings
- Archive contains COSA 17.0.36, Colorx 17.0.31, Game Assistant 10.41.21, and another Game Assistant build 11.0.9.
- Both Game Assistant APKs declare package com.oplus.games but are distinct releases with substantial DEX overlap.
- Game Assistant references COSA SDK and Oiface interfaces; COSA declares HyperBoost/Game SDK services and Oplus-defined permissions.
- Colorx declares an Oplus-specific required device feature and protected provider/activity.
- All supplied APKs contain ARM64 native libraries; the 35 packaged .so files scanned are ELF64 AArch64.
- Colorx native libraries directly depend on Oplus-specific components, including vendor.oplus.hardware.gameinference-V1-ndk.so, libocenter.so, libostatslog.so, and ocenter-aidl-cpp.so.

## Next work
1. Validate CPU sampling on physical Android 13–17 devices and improve per-core/frequency reporting only where sources are verified.
2. Add device-verified GPU telemetry providers where the kernel/vendor exposes reliable sources.
3. Add per-game FPS sampling only through interfaces that provide trustworthy frame attribution.
4. Validate user-managed game selection and Usage Access foreground event detection across Android 13–17 ROMs; then implement an explicit overlay permission flow.
5. Continue resolving original Oplus call sites and map features to verified AOSP replacements or optional OEM adapters.
6. Test on the confirmed target ROM/device; do not mark a feature working before runtime validation.

## Important constraint
KernelSU can grant privileged access when authorized, but it does not itself provide missing Oplus framework classes, Binder services, permission definitions, vendor libraries, HAL implementations, or device-specific interfaces.

## Validation rule
No feature is marked working until built and tested on the confirmed target ROM/device. Static DEX strings, package-name matches, and successful root identity checks are not proof of feature compatibility. Proprietary APKs are analysis inputs and are not committed to this repository.
