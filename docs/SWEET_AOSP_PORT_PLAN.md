# Redmi Note 10 Pro (sweet) — AOSP Port Validation Plan

## Target scope

This plan applies to the current working target:
- Device: Xiaomi Redmi Note 10 Pro, codename `sweet`.
- Android: 16 or 17.
- Candidate ROMs: crDroid or Evolution X for device validation.
- AOSP-family references: PixelOS and LineageOS.
- Root: KernelSU.

The exact installed ROM, build fingerprint, kernel, vendor image, and Android release must be recorded from the test device before runtime conclusions are made. A ROM family name alone is not a reproducible test environment.

## Why device-specific validation is mandatory

The supplied Oplus stack is not self-contained. Game Assistant references COSA/Oiface APIs, while COSA exposes Binder services and native/vendor dependencies. AOSP ROMs can differ in:
- kernel configuration and exported read-only telemetry nodes;
- vendor partition contents and vendor HAL availability;
- SELinux policy and service-manager visibility;
- Android API level and hidden-API restrictions;
- overlay/window permission behavior;
- package visibility and background execution restrictions.

KernelSU may grant selected privileged access when the user authorizes it. It cannot create missing Oplus framework APIs, Binder implementations, vendor HALs, native libraries, or permission definitions.

## Compatibility work order

### Gate 0 — Record the exact test image
Record these values from the device before testing:
- Android version and SDK level;
- ROM name, build date, and build fingerprint;
- device codename and vendor build;
- kernel version and architecture;
- KernelSU version and whether its manager reports root correctly.

Do not infer these from the intended ROM choice.

### Gate 1 — Select the original Game Assistant base
The archive contains two distinct `com.oplus.games` builds:
- `OplusGames.apk` 10.41.21;
- `base.apk` 11.0.9.

Compare their original UI/resource coverage, manifest declarations, DEX dependencies, native libraries, and COSA compatibility. Select one as the initial base only after this comparison. Do not install both side by side because they share the same package name.

### Gate 2 — Preserve original app surface
Inventory original activities, fragments, layouts, drawables, strings, fonts, and navigation flows. Keep original resources and UI code where licensing and technical constraints permit. Replace OEM calls behind adapters rather than replacing the UI with a new generic screen.

### Gate 3 — Split dependencies by feature
Classify each dependency into:
1. app launch and initialization;
2. game list and game session detection;
3. sidebar/overlay window;
4. original FPS assistant screen and view;
5. CPU/GPU/FPS telemetry;
6. audio/voice and other optional tools;
7. Colorx or other visual effects;
8. performance controls.

Each dependency must be marked as portable, replaceable, OEM-only, optional, or unresolved. A missing optional feature must not crash the core app.

### Gate 4 — Installability experiment
First prove only that a legally supplied, modified test build can install and launch on the selected AOSP ROM. Capture package-manager and logcat failures. Do not claim overlay, FPS, GPU, or performance functions work at this gate.

### Gate 5 — Overlay and telemetry
Test overlay permission and window behavior independently from Oplus FloatWindow APIs. For telemetry:
- CPU: use read-only kernel/Android sources and label the sampling interval.
- GPU load/frequency: use only device-verified read-only sources; do not assume a sysfs path exists.
- Game FPS: require a source that attributes frame production to the foreground game.
- Display refresh rate: label separately from game FPS.
- Frame-insertion target: never label as measured native game FPS.

If no reliable source exists, show “Unavailable” and record why. Never synthesize values.

### Gate 6 — Regression matrix
Once one ROM build passes, repeat on the second candidate ROM and the other Android version. Keep results per build fingerprint; do not generalize a pass on one ROM to every AOSP ROM.

## Safe investigation boundaries

Initial investigation is read-only. Do not replay guessed Binder transactions, call undocumented setters, change GPU clocks, alter thermal policies, enable frame insertion, or issue unknown vendor boost commands. These are not required to establish whether the original UI and read-only telemetry can be adapted.

## Required test evidence

For every feature, store:
- device and ROM fingerprint;
- app and supporting APK version;
- permission/service availability result;
- relevant logcat excerpt with timestamps;
- source/provider used for any metric;
- expected versus observed behavior;
- pass, fail, blocked, or not tested status.

## Current blockers

- Exact Android 16/17 build and ROM installed on `sweet` not yet specified.
- The two Game Assistant APK variants have not yet been selected as the adaptation base.
- Original UI resource mapping and full call-site dependency map are not yet complete.
- No AOSP runtime validation has been performed for COSA/Oiface, overlay, GPU telemetry, or per-game FPS.
