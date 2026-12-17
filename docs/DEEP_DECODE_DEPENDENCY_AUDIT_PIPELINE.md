# Deep Decode Pipeline — 2026-12-17

## What changed

The APK Analysis workflow now has a decompilation stage for private local inputs. When both original Game Assistant candidates are supplied in `input/apks/`, the workflow:

1. Installs apktool and JADX on the ephemeral GitHub Actions runner.
2. Decodes each APK's binary manifest and resources with apktool.
3. Decompiles DEX into Java-like source with JADX.
4. Runs `tools/decoded_dependency_audit.py` against each decoded tree.
5. Produces JSON and Markdown dependency audits as workflow artifacts.
6. Also audits COSA when `input/apks/COSA.apk` is supplied.

The source APKs and decoded workspaces are not committed to the repository. The decoded directories live only in the workflow workspace and are uploaded as short-lived analysis artifacts; avoid sharing those artifacts publicly because they contain proprietary application material.

## Audit output

Each candidate report includes:

- manifest package and Application metadata;
- activities, aliases, services, receivers, providers, permissions, process names and intent-filter actions/categories;
- OEM-specific permission names;
- UI-named resource candidates;
- decompiled source matches for startup, launcher, COSA binding, Oiface, Game Dock, floating windows, FPS/GPU, native loading, and reflection/dynamic loading;
- source file and line references for manual follow-up.

The audit deliberately does not infer runtime success from a string match. A match for `bindService`, an Oplus class, or a GPU method name is only a lead. Binder transaction IDs, permission enforcement, actual service resolution, and runtime behavior still need separate verification.

## How to run

The workflow is triggered by a push affecting the analysis workflow/tool or by manual dispatch. Private APK files must be present in the runner's `input/apks/` directory for the decode stage. They must not be added to the public repository. A run without both Game Assistant APKs completes setup/syntax checks and explicitly skips decompilation.

## Current limitations

- JADX output is best-effort and may contain incomplete decompilation for obfuscated or native-backed code.
- Resource names are only candidates; actual UI ownership requires tracing resource IDs from Activity/Fragment/View code.
- The audit does not modify or re-sign either APK.
- No installability or AOSP compatibility claim is made by this pipeline.
- The pipeline does not call undocumented boost, thermal, GPU clock, or frame-insertion setters.

## Next engineering gate

Run the decode pipeline with private APK inputs, then manually trace `business.GameSpaceApplication` → `StartActivity` → `JumpSpaceActivity`. From that trace, identify startup-critical OEM dependencies separately from optional dock, FPS, voice, and visual-effect dependencies. Only then define a minimal original-APK patch.
