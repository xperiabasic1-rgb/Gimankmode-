# Original UI Entry Point and Runtime Dependency Map

Date: 2026-12-17

## Purpose

This document converts the archive-level findings into a concrete inspection order for the first modified-original-APK experiment. It is not a claim that any component has been ported or tested on AOSP.

## Confirmed entry-point metadata

Both candidate APKs declare:

- Package: `com.oplus.games`
- Application class: `business.GameSpaceApplication`
- Launcher alias: `com.oplus.assistant.activity.StartActivity`
- Launcher target: `business.module.desktop.JumpSpaceActivity`

The following aliases were found disabled by default:

- `SpeedUpStartActivity`
- `GameManagerStartActivity`
- `WelfareAStartActivity`
- `WelfareBStartActivity`

The original launcher path to preserve is therefore:

`StartActivity` → `JumpSpaceActivity`

This is a manifest-level relationship only. It does not establish that Application initialization or Activity creation succeeds without Oplus framework services.

## Feature ownership map

| Original surface / capability | Known implementation markers | Known dependency markers | Port status |
|---|---|---|---|
| Home / game library | `business.module.desktop.JumpSpaceActivity` | `business.GameSpaceApplication`; package and provider initialization still need call-site inspection | Not runtime-verified |
| In-game dock/sidebar | `GameDockService`, `GameSpaceInterfaceService` | COSA SDK and protected Oplus permissions | Not runtime-verified |
| Floating assistant windows | `FloatWindowManagerService` | Window policy, service binding, overlay permissions | Not runtime-verified |
| FPS assistant page | `FpsAssistantFeature`, `FpsAssistantFragment`, `FpsAssistantUtil`, `FpsAssistantStatUtil`, `FpsAssistantManager`, `FpsAssistantView`, `FpsAssistantViewManager` | COSA FPS/GPU APIs; service and permission checks | Not runtime-verified |
| Game event routing | `GameEventService`, `GameSpaceInterfaceService` | COSA event contract and game lifecycle source | Not runtime-verified |
| Voice / audio feature | `MagicVoiceService` | OEM audio/voice components; optionality not established | Not runtime-verified |

## COSA interface evidence

The archive scan identified COSA-side service/interface families including:

- `ICOSASDKManager`
- `ICosaGameSdkService`
- `IOplusHyperBoostService`
- `ICOSAService`
- `ICOSAHBService`

FPS/GPU-related declarations include:

- `getCurGpuFreq(String, int): long`
- `getDefGpuFreq(String, int): long`
- `getGpuFreqCtrlInfo(String): ArrayList`
- `getFrameInsertFps(): int`
- `getCurFpsFrameInsertEnable(int, int): boolean`

These method declarations are not a green light to invoke every method. The first adapter should only expose verified read-only methods after the interface descriptor, transaction mapping, caller permissions, and return semantics are established. Do not call frequency-control or frame-insertion setters during initial compatibility work.

## Candidate-version signals

| Signal | 10.41.21 | 11.0.9 | Interpretation |
|---|---:|---:|---|
| `FpsAssistantFeature` references | 13 | 6 | Static string/reference count only |
| `FpsAssistantFragment` references | 31 | 10 | Static string/reference count only |
| `FpsAssistantView` references | 17 | 4 | Static string/reference count only |
| `FpsAssistantManager` references | 4 | 0 | Does not prove feature removal |
| `GameDockService` references | 15 | 14 | Present in both candidates |
| `FloatWindowManagerService` references | 8 | 5 | Present in both candidates |
| `ICOSASDKManager` references | 12 | 9 | Present in both candidates |
| `getCurGpuFreq` references | 6 | 7 | Present in both candidates |
| `IEffectiveFpsListener` references | 0 | 10 | Newer candidate has this marker |

Neither candidate can be selected from these counts. DEX disassembly and method-level call-site tracing are required.

## AOSP launch blockers to resolve

1. **Application initialization:** identify every OEM class/provider/service touched by `business.GameSpaceApplication` before the launcher Activity is created.
2. **Manifest protection:** map each core Activity, Service, Receiver, and Provider to its required permission and exported/process configuration.
3. **Package identity and signing:** inspect shared UID, signature-level permission, provider authority, and certificate assumptions before changing package name or re-signing.
4. **COSA binding:** identify the exact bind action/component, interface descriptor, caller permission, and failure path. Do not infer Binder transactions from method names.
5. **Overlay behavior:** identify the original window type, flags, lifecycle owner, and permission checks for dock and floating views.
6. **Native loading:** map JNI libraries loaded during app startup separately from libraries used only by optional effects.
7. **Resource ownership:** identify the actual home, game-list, dock, and FPS layouts and the classes inflating them before editing any UI resource.

## Required decompilation outputs

For each candidate, keep a private decoded workspace and produce:

- decoded manifest and complete intent-filter/component table;
- Application and launcher Activity initialization call graph;
- layouts/drawables/strings associated with the home and game library;
- dock and floating-window layout ownership;
- FPS page and overlay layout ownership;
- COSA/Oiface/Colorx call-site list with enclosing method names;
- native library load sites and ABI dependencies;
- certificate, shared-UID, and signature-permission comparison.

Do not commit the APKs, decoded proprietary source, or extracted native libraries to the public repository. Commit only original analysis summaries that can be shared lawfully.

## Next implementation gate

Do not patch the UI yet. First complete the Application/launcher initialization trace and the component-to-permission map. Once those are known, create a private installability-only patch that preserves the original resources and package behavior as far as signing constraints permit.

A successful install/launch test must be recorded separately for each environment. Until then, the original UI is preserved as the target, not a verified GimankMode capability.
