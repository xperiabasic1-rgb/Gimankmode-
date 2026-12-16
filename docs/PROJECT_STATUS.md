# GimankMode — Project Status

## Objective
Explore compatibility of the original Oplus Game Assistant experience with AOSP-based Android ROMs. The goal is to adapt the original stack where feasible, not merely reproduce its appearance.

## Initial environment
- Target platform: AOSP-based ROM; exact device and ROM remain to be confirmed.
- Root solution: KernelSU.
- Build system: GitHub Actions.

## Current phase
**Phase 0 complete: diagnostic application scaffold builds.**

- Android diagnostic app source is in the repository.
- GitHub Actions debug build completed successfully on 2026-12-16.
- Artifact: GimankMode-debug (workflow run 49936205618).
- The app reports device/build details, visible OEM-related packages, filtered Android services, and root identity check on explicit user action.
- Diagnostics do not change system settings or apply game optimizations.
- Compatibility architecture is documented in docs/COMPATIBILITY_ARCHITECTURE.md.

This build is a diagnostic scaffold, not an Oplus Game Assistant port. No Oplus feature is currently marked as working.

## Next phase: original APK analysis
1. Inspect manifests, package identities, SDK levels, permissions, exported components, and signing certificates.
2. Compare overlapping APKs by classes, resources, and signing identity.
3. Resolve DEX references into real call sites, including reflection and dynamic loading.
4. Map Binder services, AIDL contracts, caller permissions, native dependencies, and vendor interfaces.
5. Classify each feature as portable, adaptable, OEM-dependent, unverified, or out of scope.

The original analysis archive (previously named 0.zip) is not currently present in the active workspace or repository. It must be supplied again before this phase can be completed. The archive should remain an analysis input; do not commit proprietary APKs unless redistribution rights are confirmed.

## Important constraint
KernelSU can grant privileged access when authorized, but it does not itself provide missing Oplus framework classes, Binder services, vendor libraries, HAL implementations, or device-specific interfaces.

## Validation rule
No feature is marked working until it has been built and tested on the confirmed target ROM/device. Package-name matches, static DEX strings, and successful root identity checks are not proof of feature compatibility.
