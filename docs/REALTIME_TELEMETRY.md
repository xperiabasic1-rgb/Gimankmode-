# Real-Time Game Telemetry — GimankMode

## Product requirement
Live CPU, GPU, and FPS telemetry is a core requirement for the Game Assistant overlay. The target OS range is Android 13 and newer (including Android 17 when available on the target build).

## Telemetry contract
Every metric must carry:
- value and unit;
- sample timestamp;
- source/provider;
- confidence/availability state;
- optional explanatory reason when unavailable.

Never substitute fabricated, stale, extrapolated, or unrelated values. The UI must show `N/A` when a reliable source is unavailable and distinguish unsupported from temporarily unavailable.

## Metric acquisition strategy

### CPU
1. Prefer documented platform APIs for process/device-level data where they expose the required metric.
2. For device-wide utilization, evaluate read-only kernel accounting such as `/proc/stat`; compute utilization from two samples, not a single snapshot.
3. Read CPU frequency only from readable, verified sysfs nodes discovered on the device. CPU cluster layouts and node names vary.
4. Temperature is reported separately from utilization/frequency and must identify the sensor/source. Android thermal status is not a CPU temperature reading.

### GPU
1. There is no universal public Android API that reports GPU utilization and clock frequency for every vendor.
2. Discover only known, readable, device-specific telemetry nodes and validate their units and semantics.
3. Optional KernelSU access may read otherwise restricted telemetry sources after explicit user authorization. It is not a substitute for missing vendor drivers or telemetry interfaces.
4. Do not write sysfs nodes, alter clocks, change governors, bypass thermal controls, or force performance policies.

### FPS
1. FPS must represent the selected game's rendered frame cadence, not display refresh rate.
2. Prefer supported frame-timing/diagnostic interfaces when they expose the target process reliably.
3. SurfaceFlinger diagnostic output may be restricted, vendor-modified, or unavailable to ordinary apps; root-assisted access is optional and read-only.
4. If per-game attribution cannot be verified, report FPS as unavailable rather than presenting display refresh rate as game FPS.

## Runtime design
- A provider interface isolates platform, kernel, and optional privileged sources.
- A sampler runs only during an active, user-selected game session and stops when the session ends.
- Sampling interval is configurable and conservative; avoid high-frequency polling that itself harms frame pacing.
- Each provider has timeouts, parsing validation, unit normalization, and failure isolation.
- Overlay permission and any privileged access are explicitly requested and user-controlled.
- The app remains useful without root; unavailable OEM/vendor metrics are marked clearly.

## Compatibility
- Android 13+ is the minimum product target.
- API availability is checked at runtime so the app can run on later Android releases without assuming vendor support.
- Device-specific providers are enabled only after the source is identified and validated on that device/ROM.

## Validation gates
A metric is not considered implemented merely because a file or command returns a number. Validate:
1. source meaning and unit;
2. correct device and game attribution;
3. update cadence and staleness;
4. agreement with an independent trusted diagnostic source;
5. overhead during gameplay;
6. behavior on unsupported devices.

## Current status
Architecture and requirements only. Live CPU/GPU/FPS sampling and overlay are not yet implemented or validated. The current diagnostic APK must not be represented as a working game assistant.
