# Runtime Baseline — ColorOS 17 on sweet

## Evidence source

User-provided read-only report: `gimankmode-device-probe.txt`, collected on the current working device. This is a runtime snapshot, not an AOSP test and not proof that every Oplus component is operational.

## Device and software identity

| Field | Observed value |
|---|---|
| Product model | CPH2573 |
| Product device | OP595DL1 |
| Vendor device | `sweet` |
| Vendor model | Redmi Note 10 Pro |
| Android release / SDK | 17 / 37 |
| Build fingerprint | `OnePlus/CPH2573IN/OP595DL1:17/CP2A.260605.016/U.R4T3.22751b6_43faa1_435e14:user/release-keys` |
| Kernel | 4.14.357-openela, aarch64 |
| Build type | user |
| Security patch (system) | 2026-11-01 |
| Vendor fingerprint | Redmi/sweet_global/sweet, Android 13 vendor base |
| Vendor API level | 30 |
| Root binary | Present; probe ran as an untrusted app UID, not as root |

The device identity is layered/spoofed: system properties identify an OP595DL1 / CPH2573 OnePlus-family system, while vendor properties identify Xiaomi `sweet` / Redmi Note 10 Pro. The user confirms the installed ROM is ColorOS 17. Record both system and vendor identities in every future test; do not treat the system fingerprint alone as the hardware identity.

## Oplus runtime signals

| Signal | Observed value | Interpretation |
|---|---|---|
| `init.svc.cos_oiface_fps` | running | Oplus FPS-related service is started |
| `init.svc.oiface` | stopped | Main Oiface service is not running |
| `persist.sys.oiface.enable` | 0 | Oiface enable property reports disabled |
| `persist.sys.oiface.feature` | `oiface:1f,oifaceim:ffffffff` | Feature property is present; semantics still need source verification |
| `ro.build.version.oplus.api` | 40 | Oplus API property is present |
| `ro.build.version.oplusrom` | V17.0.0 | Oplus ROM property is present |

The probe did not list installed Oplus packages or relevant Binder services in its package/service sections. That means they were not visible to this probe; it does not prove they are absent. The presence of Oplus properties and one running service also does not prove that the Game Assistant APK can bind to the service or pass its permission checks.

## Read-only telemetry evidence

### GPU

- Readable KGSL node: `/sys/class/kgsl/kgsl-3d0`.
- Reported `max_gpuclk`: 800000000 (800 MHz).
- No current GPU frequency or GPU load value was exposed in the captured output.
- `/sys/class/devfreq` did not yield a reported usable metric.

**Status:** GPU maximum clock metadata found; live GPU frequency/load remain unverified.

### CPU

- Readable `cpu0/cpufreq/scaling_cur_freq`: 1804800 kHz (1804.8 MHz) at probe time.
- Available frequencies and governor were also readable.
- This is one point-in-time CPU0 sample, not an all-core utilization measurement.

**Status:** a standard read-only CPU frequency node is available. A production sampler still needs per-core/policy handling, sampling validation, and permission-failure reporting.

### FPS and display

- `cos_oiface_fps` service is running.
- SurfaceFlinger property reports a game default frame-rate override of 120.
- Display-related properties include frame-rate threshold values.
- No measured per-game FPS value was collected.

**Status:** no game FPS measurement was captured. A 120 Hz/120 frame-rate policy property is not evidence that a game is rendering at 120 FPS.

## What this baseline changes

1. ColorOS 17 on `sweet` is now the **OEM reference environment** for studying original Oplus behavior.
2. It is not the AOSP compatibility target. The AOSP test must be collected separately on the exact crDroid or Evolution X build.
3. The split state of `cos_oiface_fps` and `oiface` is a priority for service/permission investigation.
4. The available KGSL and CPU nodes provide a starting point for read-only telemetry experiments, but not enough evidence to claim live GPU or game-FPS support.

## Next read-only checks

- On ColorOS, inspect package visibility with explicit package-manager queries for `com.oplus.games`, `com.oplus.cosa`, and `com.oplus.colorx`.
- Capture the exact Binder service names and descriptors visible to the app/shell, without issuing guessed transactions.
- Collect a short logcat window while opening the original Game Assistant UI and launching a game; redact personal data before sharing.
- Compare the same probe on the eventual AOSP ROM, using the same script and recording its exact build fingerprint.
- Validate CPU/GPU sources with repeated samples; keep game FPS separate from display refresh and frame-insertion target rates.

## Validation status

| Area | ColorOS 17 baseline | AOSP status |
|---|---|---|
| Device identity | Captured; layered system/vendor identity | Not tested |
| Oplus FPS service | `cos_oiface_fps` running | Not tested |
| Main Oiface | stopped / enable property 0 | Not tested |
| Game Assistant package/service binding | Not established | Not tested |
| CPU frequency | CPU0 readable at sample time | Not tested |
| GPU max clock metadata | 800 MHz metadata readable | Not tested |
| Live GPU frequency/load | Not captured | Not tested |
| Measured per-game FPS | Not captured | Not tested |
| Original UI behavior | Not yet runtime-captured in this report | Not tested |
