# Feature-to-dependency map

This document converts the supplied APK's static findings into implementation boundaries. It is an engineering hypothesis map, not a claim that any feature has been made compatible.

## Evidence labels

- **Manifest-confirmed**: component, permission, or feature declaration is present in the supplied APK manifest.
- **Static-reference**: DEX strings or native ELF dependency names indicate a relationship; runtime invocation is not yet proven.
- **Runtime-unverified**: no target-device probe has confirmed availability, permission access, or correct behavior.

## Initial map

| User-visible area | Known dependency evidence | AOSP treatment | Current status |
|---|---|---|---|
| Game Assistant app shell | `com.oplus.games` package, Android activities/resources | Retain original UI where licensing and package compatibility permit; isolate service calls behind adapters | Adaptable, unverified |
| Game dock / floating panel | GameDock and FloatWindow manager services in manifest | Requires service-contract and window-policy analysis; do not assume overlay permission is equivalent | OEM-dependent, unverified |
| Game event reporting | COSA GameEventService and COSA Binder interface references | Map exact AIDL/API and event semantics before writing a replacement | OEM-dependent, unverified |
| Performance / HyperBoost | COSA HyperBoost services and Oplus HyperBoost interface references | No-op capability fallback until a documented target implementation exists | OEM-dependent, unverified |
| Oiface / device tuning | Oplus Oiface API references in Game Assistant DEX | Identify service, caller checks, and vendor backend; never guess tuning commands | OEM-dependent, unverified |
| Colorx effects | Required Oplus feature flag, protected provider/activity, game-inference vendor HAL dependency | Keep optional and disable cleanly when the HAL is absent | OEM-dependent, unverified |
| Basic app settings and navigation | Android app resources and components | Candidate for portable reuse after OEM calls are separated | Adaptable, unverified |

## Compatibility contract

The app must not label a feature as working based only on any of these signals:

- root access succeeds;
- the Oplus package name is installed;
- an Oplus class is visible;
- a Binder service name appears in `service list`;
- a native library file exists.

A feature can be marked **AVAILABLE** only after its specific probe succeeds and a safe functional test confirms the expected behavior. Distinguish **MISSING**, **BLOCKED**, **UNKNOWN**, and **NOT_APPLICABLE** in the UI.

## Implementation order

1. Preserve the original app shell and map all service entry points.
2. Implement read-only capability detection for classes, packages, Binder service presence, and native ABI.
3. Select one target ROM/device and verify its actual service and permission state.
4. Build one narrow adapter at a time, beginning with a feature that has a documented public Android equivalent.
5. Keep vendor performance, thermal, touch, and game-inference controls disabled until their contracts and safe operating limits are independently verified.

## Immediate blockers

- The public repository intentionally does not contain proprietary APK binaries.
- The previous static report is retained as documentation, but the CI workflow needs APKs in `input/apks/` to regenerate fresh reports.
- Target ROM, Android version, and device must be specified before runtime compatibility can be claimed.
