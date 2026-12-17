# Feature-to-dependency map

This document converts static APK findings and the first ColorOS runtime probe into implementation boundaries. It is an evidence map, not a claim that the listed features are already ported.

## Evidence labels

- **Manifest-confirmed**: component, permission, or feature declaration exists in the supplied APK manifest.
- **Static-reference**: DEX strings, declared methods, or native ELF dependency names indicate a relationship; runtime invocation is not proven.
- **Runtime-observed**: the user's ColorOS 17 probe reported the item at runtime.
- **Runtime-unverified**: availability, permission access, and correct feature behavior have not been functionally confirmed.

## Initial map

| User-visible area | Known dependency evidence | AOSP treatment | Current status |
|---|---|---|---|
| Original app shell/home | `com.oplus.games` package, Android activities/resources | Preserve original APK UI/resources; adapt only OEM calls | UI inventory pending |
| Game library / game detection | Original app components and Android package APIs | Retain original flow; validate Android package visibility and launch detection | Unverified |
| Game dock / floating panel | GameDock and FloatWindow manager services in manifest | Preserve original view; map exact window/service contract before adapting | OEM-dependent, unverified |
| Game event reporting | COSA GameEventService and COSA Binder interface references | Map exact AIDL/API and event semantics | OEM-dependent, unverified |
| FPS assistant page | Dedicated original FPS assistant classes and view manager | Reuse original screen and view resources | Static UI evidence; runtime not captured |
| Measured game FPS | COSA real-FPS listener / FPS-check references; ColorOS probe sees `cos_oiface_fps` running | Verify service descriptor, permissions, callback semantics, and measured-FPS meaning | Runtime signal observed; data path unverified |
| Frame-insertion FPS | Game Assistant and COSA frame-insertion API names | Keep distinct from native game FPS | Static-reference; semantics not fully established |
| GPU load/frequency | COSA `DataReader` methods; KGSL max-clock metadata seen on ColorOS | Use verified read-only source per device; do not infer current frequency from max clock | Max clock metadata observed; live values unavailable |
| CPU telemetry | Standard `/proc/stat` and cpufreq sources | Portable read-only provider with sampling validation | CPU0 frequency node observed on ColorOS |
| Performance / HyperBoost | COSA HyperBoost services and Oplus HyperBoost interface references | No-op capability fallback until documented and validated | OEM-dependent, unverified |
| Oiface | Oplus Oiface references; ColorOS `cos_oiface_fps` running, `oiface` stopped, enable property 0 | Investigate service split and caller permissions; no guessed Binder calls | Mixed runtime state; behavior unverified |
| Colorx effects | Oplus feature flag, protected provider/activity, game-inference vendor HAL dependency | Optional integration; disable cleanly when unavailable | OEM-dependent, unverified |

## ColorOS 17 runtime notes

The first device probe was collected on the user's confirmed ColorOS 17 environment on Redmi Note 10 Pro (`sweet`). System properties identify CPH2573 / OP595DL1, while vendor properties identify Xiaomi `sweet`. The system and vendor identities must both be recorded.

Observed:
- `init.svc.cos_oiface_fps=running`.
- `init.svc.oiface=stopped`.
- `persist.sys.oiface.enable=0`.
- KGSL maximum GPU clock metadata: 800 MHz.
- CPU0 current-frequency sample: 1804.8 MHz.
- No live GPU load/frequency or measured per-game FPS value was captured.

The probe did not expose relevant Oplus package/service entries in its package/service sections. Do not treat that as definitive absence. See `docs/COLOROS17_RUNTIME_BASELINE.md`.

## Compatibility contract

A feature is **AVAILABLE** only after its own safe functional probe succeeds and a functional test confirms expected behavior. Do not infer availability from:
- root access;
- an Oplus package name;
- a visible Oplus class;
- a Binder service name or init service state;
- an Oplus system property;
- a native library file;
- a display refresh-rate property.

Use explicit states: `AVAILABLE`, `MISSING`, `BLOCKED`, `UNKNOWN`, and `NOT_APPLICABLE`.

## Implementation order

1. Select the original Game Assistant APK base after comparing 10.41.21 and 11.0.9.
2. Inventory and preserve original app UI/resources.
3. Map service calls and permission contracts by feature.
4. Validate the original app on ColorOS before attempting AOSP adaptation.
5. Implement narrow compatibility adapters, starting with portable read-only functions.
6. Validate each adapter on a named AOSP build.
7. Keep vendor performance, thermal, touch, frame-insertion, and game-inference controls disabled until their contracts and safe behavior are independently established.

## Immediate blockers

- Original Game Assistant base is not yet selected.
- Original UI/resource inventory and call-site map are incomplete.
- ColorOS service state is partially observed, but Binder descriptor, permission, and client-binding behavior remain unverified.
- No AOSP runtime probe or modified-original-APK install/launch test has been completed.
- Proprietary APK binaries remain excluded from the public repository.
