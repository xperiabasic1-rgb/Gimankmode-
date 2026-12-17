# Original APK Archive Recheck — 2026-12-17

## Inputs and integrity

The user-provided `0.zip` was inspected locally. The archive contains four APKs plus three VDEX files:

- `OplusGames/OplusGames.apk` — 163,176,218 bytes; SHA-256 `c55f7395be08dcf9a2d002efa27a681695dab6a98bad5a81a598685ad3f69e3e`
- `base.apk` — 172,528,197 bytes; SHA-256 `c645a413deda7d53f86695b11640eec63603e4c67027966692ea8b2c14442ff0`
- `COSA/COSA.apk` — 12,564,811 bytes; SHA-256 `f8123eb2b1ec9e9486b09f5d52b77053857d0e7c034ff9a0d24ef1c03df35d3d`
- `Colorx/Colorx.apk` — 23,374,495 bytes; SHA-256 `e0051bc0398fb1655d914ea84fe40e221644cdce9959d8db423579f59d58e88f`

Do not commit these proprietary APK binaries to the public repository.

## Game Assistant manifest comparison

Both Game Assistant APKs declare package `com.oplus.games`, min SDK 33, target SDK 36, and application class `business.GameSpaceApplication`. They are alternative versions of the same package and must not be installed together.

| Manifest item | 10.41.21 (`OplusGames.apk`) | 11.0.9 (`base.apk`) |
|---|---:|---:|
| DEX files | 9 | 12 |
| Resource files | 4,852 | 5,512 |
| Assets | 183 | 211 |
| ARM64 native libraries | 13 | 14 |
| Declared permissions | 86 | 90 |
| Activities | 146 | 137 |
| Activity aliases | 13 | 5 |
| Services | 52 | 46 |
| Receivers | 24 | 26 |
| Providers | 38 | 38 |
| Oplus/Oppo/ColorOS permission declarations | 34 | 37 |

The component counts show that 11.0.9 is not simply a superset of 10.41.21: it has more resources, assets, DEX files, and native libraries, but fewer declared activities, aliases, and services. A larger APK alone is not a sound base-selection criterion.

Both manifests still declare OEM-protected permissions such as `oppo.permission.OPPO_COMPONENT_SAFE`, `com.oplus.permission.safe.GAME`, and other Oplus/Oppo permissions. Several core service declarations are protected by those permissions. This is a major AOSP compatibility barrier: copying or renaming the APK does not grant those signature/privileged permissions.

## FPS and in-game component evidence

A targeted DEX string scan found the following occurrences. These are static string/reference indicators, not proof that a method is called successfully at runtime.

| Symbol | 10.41.21 | 11.0.9 |
|---|---:|---:|
| `FpsAssistantFeature` | 13 | 6 |
| `FpsAssistantFragment` | 31 | 10 |
| `FpsAssistantView` | 17 | 4 |
| `FpsAssistantManager` | 4 | 0 |
| `GameDockService` | 15 | 14 |
| `FloatWindowManagerService` | 8 | 5 |
| `GameSpaceInterfaceService` | 6 | 6 |
| `ICOSASDKManager` | 12 | 9 |
| `getCurGpuFreq` | 6 | 7 |
| `getFrameInsertFps` | 8 | 8 |
| `IEffectiveFpsListener` | 0 | 10 |

Both versions retain identifiable FPS assistant, game dock, floating-window, COSA SDK, GPU-frequency, and frame-insertion-related symbols. The 10.41.21 build contains more references to several FPS assistant class names, while 11.0.9 contains the `IEffectiveFpsListener` symbol. This does not establish which implementation is more complete; method bodies, call sites, runtime service bindings, and resource wiring still need inspection.

## Companion APKs

| APK | Package | Version | min SDK | target SDK | Manifest components |
|---|---|---|---:|---:|---|
| COSA | `com.oplus.cosa` | 17.0.36 | 33 | 37 | 1 activity, 11 services, 1 receiver, 6 providers |
| Colorx | `com.oplus.colorx` | 17.0.31 | 34 | 37 | 2 activities, 0 services, 1 receiver, 2 providers |

COSA declares multiple Oplus-protected permissions and is a significant service dependency. Colorx is a separate dependency with a higher minimum SDK (34) and native components; its presence in the archive does not prove it is required for the core Game Assistant home screen or FPS overlay.

## Current engineering decision

**Do not lock the base APK yet.** Both Game Assistant versions preserve important feature markers, but their manifest and DEX differences need a proper decompilation-level comparison before selecting one. The next required work is:

1. Decode both binary manifests and resources with a full Android APK toolchain.
2. Compare launchable activities, intent filters, application metadata, and the exact permissions protecting core components.
3. Inspect the FPS assistant and game-dock class implementations and call paths in both versions.
4. Map the Game Assistant-to-COSA Binder interfaces and determine which calls are read-only and which require unavailable OEM services.
5. Build a private, re-signed compatibility experiment only after the manifest/signature implications are understood.

No modified or installable GimankMode APK has been produced by this recheck. The existing diagnostic harness is not the product APK.


## Launcher entry point

Both APKs expose the same launcher alias set, all targeting `business.module.desktop.JumpSpaceActivity`:

- `com.oplus.assistant.activity.StartActivity` is enabled and is the active launcher entry.
- `SpeedUpStartActivity`, `GameManagerStartActivity`, `WelfareAStartActivity`, and `WelfareBStartActivity` are disabled by default.
- `WelfareBStartActivity` additionally declares the OEM-protected `oppo.permission.OPPO_COMPONENT_SAFE`.

This gives the port a concrete original entry point to preserve. It does not mean the target Activity can launch on AOSP: its initialization path may still require Oplus framework services, permissions, providers, or COSA.
