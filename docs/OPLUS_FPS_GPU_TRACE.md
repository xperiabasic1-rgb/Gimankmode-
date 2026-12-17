# Static FPS and GPU Trace — Archive 0.zip

## Scope

This note records static DEX string and class-descriptor evidence from the supplied APKs. It is **not** a decompiled call graph: a string or method name in DEX does not prove that the path is executed on a target device. No Binder transaction has been replayed and no runtime metric has been validated on AOSP.

## Game Assistant UI and overlay classes

In `OplusGames.apk` (package `com.oplus.games`, version `10.41.21`), the DEX files contain these FPS-assistant classes:

- `business.module.fpsassistant.FpsAssistantFeature`
- `business.module.fpsassistant.FpsAssistantFragment`
- `business.module.fpsassistant.FpsAssistantUtil`
- `business.module.fpsassistant.stat.FpsAssistantStatUtil`
- `business.module.fpsassistant.viewmanager.FpsAssistantManager`
- `business.module.fpsassistant.viewmanager.FpsAssistantView`
- `business.module.fpsassistant.viewmanager.FpsAssistantViewManager`
- `com.oplus.games.feature.fpsassistant.IFeatureFpsAssistant`

The APK also contains the resource/path string `/page-small/fps_assistant` and an FPS assistant service registration string. This confirms the original app contains a dedicated FPS-assistant settings and view subsystem; it is not necessary to recreate that UI from scratch.

## Game Assistant to COSA API surface

DEX strings in Game Assistant reference `com.oplus.cosa.COSASDKManager` operations including:

- `getFrameInsertFps`
- `getCurFpsFrameInsertEnable`
- `getCurGpuFreq`
- `getDefGpuFreq`
- `getGpuFreqCtrlInfo`
- `isSupportGpuFreqCtrlPanel`
- `setGurGpuFreq`

The names indicate both read and write/control operations exist. GimankMode's initial compatibility layer should only investigate and expose read-only telemetry. It must not call GPU-frequency setters or frame-insertion controls as part of telemetry.

## Method-signature confirmation

A minimal DEX class-data parser confirmed that these are declared methods, not just arbitrary log strings:

- `ICOSASDKManager.getCurGpuFreq(String, int): long`
- `ICOSASDKManager.getDefGpuFreq(String, int): long`
- `ICOSASDKManager.getGpuFreqCtrlInfo(String): ArrayList`
- `ICOSASDKManager.getFrameInsertFps(): int`
- `ICOSASDKManager.getCurFpsFrameInsertEnable(int, int): boolean`
- `FpsAssistantView.getWindowLayoutParam(): WindowManager.LayoutParams`
- `FpsAssistantViewManager` / `FpsAssistantManager` declare view add/remove and presentation-setting methods.

In COSA, the declared `DataReader` methods include `readGpuLoad(): float`, `readCurrentGpuFreq(): long`, and `readGpuFreqLimiter(): long[]`. `COSAExportedImpl` declares `getFrameInsertFps(): int` and `getCurFpsFrameInsertEnable(int, int): boolean`. This confirms the existence and return types of these APIs in the supplied DEX, but does not establish their runtime behavior or the underlying sysfs/vendor source.

## COSA-side FPS/GPU evidence

In `COSA.apk` (package `com.oplus.cosa`, version `17.0.36`), DEX strings include:

- `getGpuLoad` and `readGpuLoad`
- `readCurrentGpuFreq` and `readGpuFreqLimiter`
- `getFrameInsertFps`
- `checkGameFPS` and `checkGameFpsExternal`
- `realFPSChanged`
- `register realFpsListener`
- `CosaHyperBoostService`
- `IOplusHyperBoostService`
- `ICosaGameSdkService`
- `ICosaAMTService`
- `IFrameInsertStateListener`

This is strong static evidence that the original Oplus stack has a vendor-integrated path for game FPS and GPU load/frequency. It does **not** establish that these methods return usable data on AOSP, or that their interfaces are accessible without the Oplus permission definitions and service implementations.

## Important distinction: real FPS vs frame-insertion target

The strings include both `realFps` / `realFPSChanged` and `targetFrameInsertFPS` / `getFrameInsertFps`. These names must not be treated as interchangeable:

- A measured FPS value describes observed frame production.
- A target/interpolated frame-insertion rate describes a requested or generated presentation target and may differ from the game's native frame rate.

The exact semantics and units of each API still require method-body inspection and runtime verification.

## AOSP implementation implications

1. Preserve the original FPS-assistant screen and floating-view resources when adapting the original application.
2. Put all COSA calls behind an interface such as `GameTelemetryProvider`; report the provider state explicitly.
3. Probe for the exact COSA/Oiface services and permission access. Do not infer availability from root access or package presence.
4. On AOSP, investigate independent read-only providers for per-game FPS and GPU load/frequency. Validate each source against a known frame-rate test and device telemetry before displaying it as live data.
5. Keep GPU frequency setters, HyperBoost tuning, frame insertion, thermal policy writes, and vendor boost commands disabled until their contracts and safety constraints are independently established.

## Current status

| Metric or feature | Static evidence | AOSP status |
|---|---|---|
| FPS-assistant UI | Dedicated classes and view manager in Game Assistant | Original UI can be preserved; runtime not tested |
| Real game FPS | COSA real-FPS listener and FPS-check strings | Vendor path found; AOSP provider not verified |
| Frame-insertion FPS | Game Assistant and COSA API names | Semantics not fully established; do not display as native game FPS |
| GPU load | COSA `getGpuLoad` / `readGpuLoad` strings | Vendor path found; AOSP provider not verified |
| GPU frequency | COSA SDK read methods and GPU-frequency control config | Read path needs verification; write path excluded from telemetry |
| CPU usage | Separate standard Android/Linux read-only implementation | Not covered by these Oplus APIs |

No FPS or GPU metric is marked as working until it is read from a validated provider on the target AOSP device.
