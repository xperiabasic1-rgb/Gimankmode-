# Target Device Runtime Probe

This probe is the next evidence-gathering step for GimankMode on Redmi Note 10 Pro (`sweet`).

## Why this exists

The static APK inspection proves that Oplus Game Assistant references COSA/Oiface and exposes FPS/GPU-related interfaces. It does **not** prove that those Binder services, permissions, vendor libraries, or telemetry nodes exist on an AOSP ROM. We need a baseline from the actual target ROM before choosing an adaptation strategy.

## Safety and scope

- Read-only collection only.
- Does not install packages, change permissions, write sysfs, change CPU/GPU clocks, alter thermal policy, or call undocumented vendor methods.
- It may show fewer results when Android restricts shell access. Missing output is not proof that hardware lacks a capability.

## Run on the phone

Copy `tools/device_probe.sh` to the phone, then run:

```sh
sh device_probe.sh
```

Default output:

`/sdcard/Download/gimankmode-device-probe.txt`

If the shell cannot write there, pass a writable path:

```sh
sh device_probe.sh "$HOME/gimankmode-device-probe.txt"
```

Send the resulting text file or paste its contents into the project chat. Review it before sharing; the script intentionally avoids serial numbers and account data, but build fingerprints can identify a ROM build.

## What the report tells us

1. Exact Android API level and ROM fingerprint.
2. Whether Oplus/COSA/Oiface packages, Binder service names, or related system properties are present.
3. Which standard KGSL/devfreq GPU telemetry nodes are readable.
4. Whether standard CPU frequency telemetry is readable.
5. Whether display/frame-related services or properties are exposed.

## Decision gates

- **COSA/Oiface found:** inspect service descriptors and permissions before attempting a controlled read-only client.
- **No COSA/Oiface:** treat the original Oplus app as dependent on unavailable OEM framework services; isolate the UI/resources and replace only the missing service boundary where technically feasible.
- **GPU telemetry node found:** validate units, sampling behavior, and permission model before displaying it.
- **No GPU telemetry node:** report GPU load/frequency as unavailable; never synthesize values.
- **FPS:** distinguish measured app/game frame rate from display refresh rate. A display mode of 120 Hz is not evidence that a game is rendering at 120 FPS.

This probe is not a port and does not imply that the original Oplus APK can already run on AOSP.
