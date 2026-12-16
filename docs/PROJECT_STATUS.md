# GimankMode — Project Status

## Objective
Explore compatibility of the Oplus Game Assistant experience with AOSP-based Android ROMs.

## Initial environment
- Android platform: AOSP-based ROM; exact target device and ROM remain to be confirmed.
- Root solution: KernelSU.
- Build system: GitHub Actions.

## Current phase
APK inventory and dependency analysis.

## Technical work items
1. Identify package names, manifests, permissions, exported components, and signing information for each supplied APK.
2. Map references to Oplus and ColorOS framework APIs, Binder services, system properties, native libraries, and vendor interfaces.
3. Classify features by feasibility on AOSP: native, adaptable, replaceable, or vendor-dependent.
4. Implement only the compatibility components supported by the analysis.
5. Build and validate on the confirmed target ROM; document unsupported features clearly.

## Important constraint
KernelSU grants privileged access where authorized, but does not itself provide missing Oplus framework classes, Binder services, vendor libraries, or hardware interfaces.

## Status
No feature is marked working until it has been built and tested on the target environment.
