# APK Analysis — Archive 0.zip

## Scope and method

Archive inspected: `0.zip` (152,929,294 bytes). The archive contains four APKs and three ARM64 VDEX files. This report records facts extracted from APK ZIP contents, binary Android manifests, DEX string tables, and native-library paths.

**Important limitation:** DEX string-table hits are static references, not proof that a method is invoked at runtime. This pass does not yet decompile method bodies, validate Binder transactions, verify APK signatures, or test on a device.

## APK inventory

| APK | Package | Version | minSdk | targetSdk | DEX | ARM64 native libs |
|---|---|---:|---:|---:|---:|---:|
| COSA/COSA.apk | com.oplus.cosa | 17.0.36 | 33 | 37 | 2 | 2 |
| Colorx/Colorx.apk | com.oplus.colorx | 17.0.31 | 34 | 37 | 1 | 6 |
| OplusGames/OplusGames.apk | com.oplus.games | 10.41.21 | 33 | 36 | 9 | 13 |
| base.apk | com.oplus.games | 11.0.9 | 33 | 36 | 12 | 14 |

All four APKs include ARM64 native libraries. The supplied archive includes VDEX files for COSA, Colorx, and OplusGames; it does not include a VDEX alongside base.apk.

## Key finding: two different Game Assistant releases

`OplusGames.apk` and `base.apk` both declare package `com.oplus.games`, but they are not identical APK copies:

- OplusGames.apk: version 10.41.21, 9 DEX files, 13 ARM64 native libraries.
- base.apk: version 11.0.9, 12 DEX files, 14 ARM64 native libraries.
- The DEX descriptor scan found 49,318 descriptors in common, 36,568 only in OplusGames.apk, and 9,286 only in base.apk.

This is consistent with two distinct releases/builds with substantial code overlap. The archive alone does not establish which one is intended for the target ROM, nor whether either is a complete install set.

## Manifest and component findings

### COSA — com.oplus.cosa 17.0.36

Declared components: 11 services, 6 providers, 1 receiver, and 1 activity.

Notable services:
- `com.oplus.cosa.service.COSAService`
- `com.oplus.cosa.service.GameEventService`
- `com.oplus.cosa.service.GameDaemonService`
- `com.oplus.cosa.gamemanagersdk.HyperBoostService`
- `com.oplus.cosa.gamemanagersdk.CosaHyperBoostService`
- `com.oplus.cosa.gamemanagersdk.CosaGameSdkService`
- `com.oplus.cosa.gamemanagersdk.CosaAMTService`
- `com.oplus.cosa.gpalibrary.service.GPAService`

The manifest declares Oplus permissions including `com.oplus.permission.safe.GAME`, `SECURITY`, `POWER`, `WINDOW`, `SETTINGS`, `KEY_EVENT`, and `PERSISTENT`. Several COSA services/providers are protected by Oplus-defined permissions.

DEX strings include Binder interface names such as `ICOSAHBService`, `ICosaGameSdkService`, `IOplusHyperBoostService`, `ICOSAService`, and callback/listener interfaces. They also include the action `com.oplus.cosa.statsd` and property key `persist.vendor.oplus.radio.linkgame.accelerate_mode`.

### Game Assistant — com.oplus.games

Both releases declare many OEM-specific permissions, including `oppo.permission.OPPO_COMPONENT_SAFE`, `com.oplus.permission.safe.GAME`, `WINDOW`, `SETTINGS`, `POWER`, `KEY_EVENT`, and other Oplus/Oppo permission families.

The 10.41.21 manifest declares 52 services, 146 activities, 13 activity aliases, 38 providers, and 24 receivers. The 11.0.9 manifest declares 46 services, 137 activities, 5 activity aliases, 38 providers, and 26 receivers.

Notable service declarations include:
- `com.oplus.games.gamedock.GameDockService`
- `com.oplus.games.module.floatwindow.FloatWindowManagerService`
- `com.coloros.gamespaceui.module.floatwindow.FloatWindowManagerService`
- `com.coloros.gamespaceui.bridge.GameSpaceInterfaceService`
- `com.oplus.games.service.GameEventService`
- `com.coloros.gamespaceui.module.magicalvoice.MagicVoiceService`

DEX strings in both releases include COSA SDK manager references and the Oplus Oiface API family. This indicates the Game Assistant app is designed to communicate with companion Oplus services; it is not a self-contained UI APK.

### Colorx — com.oplus.colorx 17.0.31

The manifest declares a required device feature named `oplus.software.support_gp.oplus_colorx`. Its main activity and provider are protected by `com.oplus.permission.safe.GAME`. DEX strings include `com.oplus.colorx.IColorxCallBack` and the provider authority `com.oplus.colorx.provider`.

This is a strong OEM integration dependency. Installing the APK alone on generic AOSP is not evidence that the feature will function.

## Native libraries

- COSA: `libaiunit_sdk_core.so`, `libtensorflowlite_jni.so`.
- Colorx: `libMotionEngineVk_colorx.so`, `libMotionEngine_colorx.so`, `libcolorx-loader.so`, `libcolorx.so`, `libgisbridge.so`, `libtensorflowlite_c.so`.
- OplusGames 10.41.21: 13 ARM64 libraries, including `libaiunit_sdk_core.so`, `libMMRecorder.so`, `libocstool.so`, `libopencv_java4.so`, `libpag.so`, and `libsqlcipher.so`.
- base.apk 11.0.9: the same core set plus `libmlkit_google_ocr_pipeline.so`.

The ELF dependency graph and vendor symbol requirements have not yet been inspected.

## AOSP feasibility assessment

| Area | Initial assessment | Reason |
|---|---|---|
| Main UI/resources | Potentially adaptable | Android app code and resources are present, but package dependencies and protected components must be tested |
| Game dock / floating window | OEM-dependent until proven otherwise | Services and permissions use Oplus/Oppo-specific contracts |
| Performance / HyperBoost | OEM-dependent | COSA/HyperBoost Binder interfaces and vendor properties are referenced |
| Game event / mode integration | OEM-dependent | COSA services and exported interfaces are part of the architecture |
| Oiface / thermal / touch tuning | Vendor-dependent | References exist, but the underlying service/HAL and permission requirements are not established |
| Colorx effects | OEM-dependent | Required Oplus feature flag, protected provider/activity, and native libraries |
| Basic app shell and settings UI | Potentially adaptable | Must be separated from OEM service calls and guarded by capability checks |

## Next technical steps

1. Compare the two Game Assistant manifests and class sets in detail; select the correct release for the target platform.
2. Decompile targeted call sites around COSA SDK initialization, HyperBoost, GameDock, Oiface, floating-window services, and performance-mode controls.
3. Inspect AIDL/Binder interfaces and the service names they bind to; document caller permissions and identity checks.
4. Inspect native ELF dependencies and undefined symbols for each ARM64 library.
5. Build a runtime capability matrix on the target AOSP ROM before implementing any adapter.

## Current conclusion

The original Game Assistant depends on a coordinated stack: the `com.oplus.games` app, COSA services, Oplus/Oppo permission definitions, and vendor-facing components. KernelSU root access alone cannot supply these missing APIs, Binder services, permission definitions, native libraries, or vendor implementations.

No game optimization or OEM feature is marked compatible yet.


## Native ELF dependency scan

A first-pass ELF64 dynamic-section scan was run on all 35 packaged native libraries. All 35 are ELF64 little-endian AArch64 (machine 183), matching the archive's ARM64 ABI.

The scan found the following Oplus-specific native dependencies in Colorx:

- `libgisbridge.so` → `vendor.oplus.hardware.gameinference-V1-ndk.so`
- `libcolorx.so` → `libocenter.so`, `libostatslog.so`, and `ocenter-aidl-cpp.so`

These are not generic NDK libraries. In particular, the vendor game-inference HAL dependency is direct evidence that at least part of Colorx relies on an Oplus vendor implementation. Copying the APK and its bundled libraries to a generic AOSP ROM will not create that HAL or the related system services.

Other dependencies include standard Android platform libraries such as `libbinder.so`, `libbinder_ndk.so`, `libui.so`, `libnativewindow.so`, `libEGL.so`, and `libneuralnetworks.so`. The presence of a standard library name does not guarantee ABI or linker-namespace compatibility on every Android build.

This is dependency-name inspection only; imported/undefined symbol resolution, linker namespace visibility, SELinux access, and runtime loading still need verification.
