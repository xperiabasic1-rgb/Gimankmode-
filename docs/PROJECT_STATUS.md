# GimankMode — Project Status

## Objective
Explore compatibility of the original Oplus Game Assistant experience with AOSP-based Android ROMs. The goal is to adapt the original stack where feasible, not merely reproduce its appearance.

## Initial environment
- Target platform: AOSP-based ROM; exact device and ROM remain to be confirmed.
- Root solution: KernelSU.
- Build system: GitHub Actions.

## Completed
- Diagnostic Android app scaffold builds successfully through GitHub Actions (debug artifact run 49936205618).
- Initial diagnostic app inventories visible OEM-related packages and Android services, and checks root identity only after explicit user action.
- Compatibility architecture documented in docs/COMPATIBILITY_ARCHITECTURE.md.
- Supplied archive 0.zip inspected; first-pass manifest, DEX string, component, and native-library report committed in docs/APK_ANALYSIS_RESULTS.md.

## Current phase
**Phase 1: dependency mapping and call-site verification.**

## Confirmed findings
- Archive contains COSA 17.0.36, Colorx 17.0.31, Game Assistant 10.41.21, and another Game Assistant build 11.0.9.
- Both Game Assistant APKs declare package com.oplus.games but are distinct releases with substantial DEX overlap.
- Game Assistant references COSA SDK and Oiface interfaces; COSA declares HyperBoost/Game SDK services and Oplus-defined permissions.
- Colorx declares an Oplus-specific required device feature and protected provider/activity.
- All supplied APKs contain ARM64 native libraries; the 35 packaged .so files scanned are ELF64 AArch64.
- Colorx native libraries directly depend on Oplus-specific components, including vendor.oplus.hardware.gameinference-V1-ndk.so, libocenter.so, libostatslog.so, and ocenter-aidl-cpp.so.

## Next work
1. Resolve DEX references into actual call sites and inspect service binding paths.
2. Compare the two Game Assistant releases and identify the intended install set.
3. Inspect native ELF dependencies and vendor symbol requirements.
4. Map each feature to required packages, permissions, Binder services, and vendor interfaces.
5. Implement only adapters supported by evidence and test on the confirmed target ROM/device.

## Important constraint
KernelSU can grant privileged access when authorized, but it does not itself provide missing Oplus framework classes, Binder services, permission definitions, vendor libraries, HAL implementations, or device-specific interfaces.

## Validation rule
No feature is marked working until built and tested on the confirmed target ROM/device. Static DEX strings, package-name matches, and successful root identity checks are not proof of feature compatibility. Proprietary APKs are analysis inputs and are not committed to this repository.
