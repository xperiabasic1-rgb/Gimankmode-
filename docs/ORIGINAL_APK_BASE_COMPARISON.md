# Original APK Base Comparison

## Purpose

Compare the two previously inspected Oplus Game Assistant APK releases without modifying either source APK. The tool creates a machine-readable JSON inventory and a Markdown comparison report. It does not choose a base automatically.

## Inputs

Place both private source APKs in a local/private CI workspace:

- `input/apks/OplusGames.apk` — `com.oplus.games` 10.41.21.
- `input/apks/base.apk` — `com.oplus.games` 11.0.9.

These are alternative builds of the same package name. Do not install or package them as two companion applications.

Do not commit proprietary APK binaries to the public repository unless redistribution rights are established. The public workflow is prepared to run when the files are present, but its current public-repository run will intentionally skip the comparison because the APK binaries are not stored here.

## Local invocation

With Android build-tools available on PATH:

```bash
python3 tools/original_apk_compare.py \
  --candidate-a input/apks/OplusGames.apk \
  --candidate-b input/apks/base.apk \
  --output-json reports/game-assistant-base-comparison.json \
  --output-md reports/game-assistant-base-comparison.md
```

The script records:

- package/version/minimum and target SDK metadata;
- DEX file count and class descriptor sets;
- candidate UI/game-related class names;
- resource-group counts and resource names likely related to game UI;
- native library names and ABI folders;
- declared permissions;
- signing certificate SHA-256 fingerprints;
- coarse OEM API string occurrence counts.

The class descriptor scan is a static ZIP/DEX byte scan, not a decompiler or call-graph analysis. Resource-name matching is heuristic. The report must be followed by targeted resource inspection, decompiled call-site analysis, and runtime tests.

## Base-selection criteria

Do not select solely by version number, APK size, class count, or number of native libraries. The selected base must preserve the original home screen, game library, in-game dock/sidebar, FPS assistant page, settings, and their resource/navigation flows. Also inspect COSA/Oiface/Colorx call sites, native linker dependencies, certificate/shared-UID/signature permission assumptions, Android 17 install restrictions, and actual launch behavior on the ColorOS reference device.

The selection decision remains open until those checks are reviewed.
