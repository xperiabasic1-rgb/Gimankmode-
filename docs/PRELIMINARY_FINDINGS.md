# Preliminary APK Findings

These notes preserve the first-pass observations from the previously supplied archive. They are not a substitute for a fresh, reproducible manifest and call-site analysis.

## Archive inventory recorded earlier

| APK | Approx. size | DEX files | ARM64 native libraries |
|---|---:|---:|---:|
| `OplusGames.apk` | 163.2 MB | 9 | 13 |
| `COSA.apk` | 12.6 MB | 2 | 2 |
| `Colorx.apk` | 23.4 MB | 1 | 6 |
| `base.apk` | 172.5 MB | 12 | 14 |

## Preliminary DEX namespace string occurrences

| APK | `com.oplus.` | `com.coloros.` | `com.heytap.` | `com.oppo.` | `vendor.` |
|---|---:|---:|---:|---:|---:|
| `OplusGames.apk` | 1111 | 341 | 283 | 22 | 22 |
| `COSA.apk` | 176 | 2 | 3 | 1 | 1 |
| `Colorx.apk` | 3 | 0 | 1 | 1 | 0 |
| `base.apk` | 1236 | 338 | 269 | 24 | 22 |

Counts are raw namespace-string occurrences across DEX bytecode, not unique methods, confirmed runtime calls, or proof of hard dependencies.

## Notable references observed

- `OplusGames.apk` contains references to Oplus framework namespaces, `com.coloros.gamespaceui`, `com.oplus.content.OplusFeatureConfigManager`, `com.oplus.inner.view.ViewWrapper`, `com.oplus.os.OplusBuild`, and vendor properties such as `ro.vendor.oplus.exp.version`.
- `COSA.apk` contains references to `com.oplus.cosa.statsd`, `android.os.ServiceManager`, `android.os.SystemProperties`, and `persist.vendor.oplus.radio.linkgame.accelerate_mode`.
- `Colorx.apk` contains references to `com.oplus.colorx.IColorxCallBack`, `com.oplus.colorx.provider`, and `com.oplus.games`.
- `base.apk` contains GameSpace UI-related class names and references to Binder and system-property APIs.

## Initial interpretation

The APK set is not a self-contained ordinary Android app. At least some components appear to expect Oplus/ColorOS framework classes, services, or vendor integration. KernelSU may provide privileged execution for selected operations, but it cannot create absent OEM Binder services, framework classes, native libraries, or HAL implementations.

`base.apk` and `OplusGames.apk` have overlapping class and native-library indicators. Their exact relationship is still unknown. Do not assume they are interchangeable or that one is a split of the other.

## Required next verification

1. Reinspect the original APKs and record exact package names, versions, SDK levels, requested permissions, components, exported status, and signing certificate digests.
2. Compare DEX class inventories and resource tables for `base.apk` versus `OplusGames.apk`.
3. Trace Oplus API references to actual call sites and determine which are guarded by feature checks.
4. Map required Binder services and native library loading paths.
5. Test candidate features on the exact target ROM before implementing compatibility shims.

## Evidence status

The inventory and string counts above are historical first-pass scan results. The original archive is not currently present in the active analysis workspace, so those results have not yet been independently regenerated in this repository.
