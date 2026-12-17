# GimankMode — Project Status

## Objective

Adapt the original Oplus Game Assistant APK for AOSP-based ROMs while preserving its original UI, in-game interface, resources, navigation, and feature flows wherever technically possible. GimankMode is not a replacement assistant built from scratch.

## Target matrix

- OEM reference: Redmi Note 10 Pro (`sweet`) running user-confirmed ColorOS 17 / Android 17.
- System identity: CPH2573 / OP595DL1; vendor identity: Xiaomi `sweet`.
- AOSP validation target: Android 16 or 17; candidate ROMs crDroid or Evolution X.
- Root: KernelSU.
- Build workflow: GitHub Actions; phone-first development.
- Android 13+ is a compatibility ambition, not a verified support claim.

## Current phase

**Phase 1C — original APK base selection and runtime dependency mapping.**

The current Android application in `app/` is a diagnostic harness only. It is not the GimankMode product UI.

## Completed evidence and tooling

- A prior analysis of the private `0.zip` archive is preserved in the repository reports. The archive itself is not currently available to the build runner or this workspace.
- Side-by-side manifest/resource/asset/native-library and targeted FPS symbol findings are documented in `docs/ORIGINAL_APK_ARCHIVE_RECHECK_2026-12-17.md`.
- Both Game Assistant candidates declare package `com.oplus.games`, min SDK 33, target SDK 36, and `business.GameSpaceApplication`.
- Original FPS assistant classes and COSA FPS/GPU API declarations identified.
- User's read-only device probe collected and documented in `docs/COLOROS17_RUNTIME_BASELINE.md`.
- Original-APK preservation blueprint added in `docs/ORIGINAL_APK_PORT_EXECUTION_BLUEPRINT.md`.
- Original launcher path and feature/dependency ownership matrix added in `docs/ORIGINAL_UI_ENTRYPOINT_DEPENDENCY_MAP.md`.
- New side-by-side comparison tool added: `tools/original_apk_compare.py`.
- Added `tools/decoded_dependency_audit.py` to extract manifest component/permission data and trace high-value OEM/UI source references from decoded APK trees.
- Corrected regex escaping in the audit rules so whitespace, package names, and Java call syntax are matched as intended.
- Extended the audit to connect decompiled `R.layout.*` references back to candidate original XML layouts.
- Added `tests/test_decoded_dependency_audit.py` for layout references, OEM call-site patterns, and manifest extraction; CI now runs these regression tests.
- Added `tools/native_elf_audit.py` to inspect ARM64 ELF metadata, direct `DT_NEEDED` dependencies, SONAMEs, and undefined symbols without executing native code.
- Added native ELF reports to the private APK decode workflow for both Game Assistant candidates and optional COSA.
- Added `tests/test_native_elf_audit.py` and documented the method in `docs/NATIVE_DEPENDENCY_ANALYSIS.md`.
- Fixed the CI validation step's YAML block syntax after adding the regression test command.
- APK Analysis CI now has an apktool + JADX deep-decode stage for both Game Assistant candidates and optional COSA input; it emits per-candidate JSON/Markdown dependency audits when private APK inputs are available.
- CI syntax validation and unit-test steps now run on analysis workflow changes and test-file changes.
- Deep-decode pipeline behavior and limitations documented in `docs/DEEP_DECODE_DEPENDENCY_AUDIT_PIPELINE.md`.
- Comparison procedure documented in `docs/ORIGINAL_APK_BASE_COMPARISON.md`.
- APK Analysis workflow updated to generate JSON and Markdown comparison reports when both private Game Assistant APK inputs are present.

## Archive recheck findings

- `OplusGames.apk` is version 10.41.21; `base.apk` is version 11.0.9. They are alternative builds of the same package, not companion apps.
- Version 11.0.9 has more DEX files, resources, assets, and native libraries, but fewer activities, aliases, and services than 10.41.21.
- Both versions retain identifiable FPS assistant, game dock, floating-window, COSA SDK, GPU-frequency, and frame-insertion-related symbols.
- Version 10.41.21 has more static references to several FPS assistant class names; version 11.0.9 includes `IEffectiveFpsListener` references. Static string counts are not proof of runtime behavior.
- Both manifests declare multiple Oplus/Oppo protected permissions. Repackaging alone cannot grant these permissions on AOSP.
- The base APK remains deliberately unselected pending full resource/call-site and service dependency inspection.

## ColorOS 17 runtime facts

- System identity reports CPH2573 / OP595DL1 / Android 17 SDK 37; vendor identity reports Xiaomi Redmi Note 10 Pro / `sweet`.
- `init.svc.cos_oiface_fps` is running.
- `init.svc.oiface` is stopped and `persist.sys.oiface.enable` is 0.
- KGSL maximum GPU clock metadata: 800 MHz; live GPU frequency/load not captured.
- CPU0 current-frequency sample: 1804800 kHz.
- Measured per-game FPS was not captured. A 120 frame-rate property is not measured game FPS.

## Original APK candidates

- `OplusGames.apk`: `com.oplus.games` 10.41.21.
- `base.apk`: `com.oplus.games` 11.0.9.
- `COSA.apk`: `com.oplus.cosa` 17.0.36.
- `Colorx.apk`: `com.oplus.colorx` 17.0.31.

Do not install both Game Assistant candidates together. Keep the proprietary APKs/native libraries out of the public repository unless redistribution rights are confirmed.

## Next engineering gates

1. Run the new apktool/JADX decode pipeline with private APK inputs and complete the Application/launcher initialization trace and component-to-permission map.
2. Decode and compare both APKs' resources and complete component/intent-filter metadata.
3. Inspect original layouts, drawables, navigation resources, and owning Activity/Fragment/View classes.
4. Map exact COSA/Oiface call sites, permission checks, and service binding behavior.
5. Capture original UI and in-game panel behavior on ColorOS.
6. Select one original APK base only after evidence review.
7. Build an installability-only modified-original-APK experiment; do not claim feature support yet.
8. Validate portable read-only CPU/GPU/FPS sources independently, then repeat on the selected AOSP ROM.

## Evidence and safety rules

- Preserve original Oplus UI/resources; do not replace them with a lookalike.
- Keep OEM calls behind narrow compatibility boundaries.
- A feature is available only after a safe functional test succeeds.
- Distinguish measured game FPS, frame-insertion target FPS, and display refresh rate.
- Do not guess Binder transactions or invoke undocumented boost, thermal, GPU-frequency, or frame-insertion setters.
- KernelSU does not supply missing framework classes, Binder services, permission definitions, HALs, or vendor libraries.

## Current validation state

Prior static archive analysis, a ColorOS runtime baseline, and an automated deep-decode/dependency-audit pipeline exist. The analysis reports are retained, but the original APK binaries are not currently present in the workspace or CI input folder. The latest confirmed CI run passed the Python regression tests but skipped APK inventory/decode because no private APK inputs were present. The initial APK base remains unselected. No modified original APK has yet been confirmed to install and launch, and no AOSP runtime validation has been completed.

## Latest CI verification

- The latest confirmed APK Analysis workflow run completed successfully and passed four regression tests for the dependency-audit tools.
- That run skipped APK inventory, comparison, decompilation, and native audits because `input/apks/` contained no private APK binaries.
- The current Android debug APK build remains the diagnostic harness. It must not be presented as a testable original-Oplus port.


## Continuation note — 2026-12-17

The user has already uploaded the source archive multiple times in earlier conversations and cannot upload it again at present. Do not ask for another upload as the default next step and do not restart the analysis. Continue using the retained archive findings and repository reports. Work that can be completed from those findings may proceed; binary-dependent steps (editing original DEX/resources, rebuilding, signing, and install validation) must remain explicitly blocked until the APK bytes are available through another user-controlled route. Do not claim a successful original-APK port or present the diagnostic harness as the product.


## Private APK recovery tooling — 2026-12-17

- Added `tools/export_installed_oplus_apks.sh` for read-only export of installed Oplus package APKs on the rooted phone.
- Added `tools/verify_private_apk_inputs.sh` to validate exported APK ZIP integrity and report SHA-256, package name, and SDK metadata locally.
- Added `docs/LOCAL_APK_RECOVERY.md` instructions for both steps.
- APKs remain private and are not uploaded to the public repository. Exported installed versions must be identified and compared; they are not assumed to match the archived 10.41.21 / 11.0.9 candidates.
- CI now syntax-checks both local recovery scripts. This validates script syntax only; it does not decompile or port the original APK.
