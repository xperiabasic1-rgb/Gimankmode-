# GimankMode

**Project goal:** investigate and adapt the original Oplus Game Assistant experience for AOSP-based Android ROMs, rather than building a generic game overlay with a similar appearance.

## Current state

The repository currently contains an Android diagnostic application and GitHub Actions build workflows. The diagnostic app inventories visible OEM-related packages and Android services, and can request a root identity check after the user taps the button.

**This is not yet an Oplus Game Assistant port.** No proprietary Oplus API, Binder service, native library, or game optimization feature is assumed to work until it has been identified and tested.

## Engineering principles

1. Preserve the original Oplus user experience where technically and legally possible.
2. Separate portable Android functionality from Oplus/ColorOS-specific integrations.
3. Use explicit capability checks; never treat the presence of root as proof that an OEM framework is available.
4. Keep initial diagnostics read-only. Any future privileged operation must have a narrow purpose, explicit user consent, and a safe failure path.
5. Do not redistribute proprietary APKs or libraries without the necessary rights.

## Build

Open **Actions → Build GimankMode** and download the **GimankMode-debug** artifact after a successful run.

## Repository map

- app/ — Android diagnostic application.
- .github/workflows/build.yml — debug APK build.
- .github/workflows/apk-analysis.yml — metadata inventory for supplied APKs.
- tools/ — APK inspection utilities.
- docs/ — project status, preliminary findings, and architecture notes.
- input/apks/ — local analysis input location; proprietary APKs are not committed.

## Next milestone

Re-run the APK inventory and inspect manifests, package identities, signing certificates, DEX references, native dependencies, and service/API call sites. Then classify each feature as portable, adaptable, OEM-dependent, or unavailable on a given AOSP build.
