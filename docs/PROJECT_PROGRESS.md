# GimankMode — Progress Tracker

Last updated: 2026-12-17

## Overall progress

**Estimated end-to-end project completion: 15%.**

This is a milestone-weighted estimate, not a claim that 15% of the original APK has already been ported. The diagnostic harness is engineering tooling and does not count as delivered Oplus product functionality.

| Milestone | Weight | Current completion | Contribution |
|---|---:|---:|---:|
| Original APK inventory, static analysis, runtime baseline | 20% | 75% | 15% |
| Select original APK base and complete UI/dependency map | 15% | 0% | 0% |
| Adapt original APK dependencies while preserving UI | 30% | 0% | 0% |
| Package/sign and installability experiment | 10% | 0% | 0% |
| Functional validation on ColorOS and AOSP | 20% | 0% | 0% |
| Release hardening and documentation | 5% | 0% | 0% |
| **Total** | **100%** |  | **15%** |

The first milestone is partially complete because archive inventory, candidate comparison findings, key UI entry points, dependency symbols, and a ColorOS runtime baseline are documented. The base APK is still unselected and the detailed resource/call-site audit is incomplete.

## Latest completed batch

- Added `docs/ORIGINAL_APK_BASE_DECISION_MATRIX.md`: a weighted, evidence-gated comparison framework for choosing 10.41.21 versus 11.0.9. It explicitly prevents selection from raw version, APK size, DEX count, or static string counts alone. This is an analysis/process improvement; it does not increase implementation completion.

- Enhanced the read-only Oplus runtime inventory to report each known component's fully qualified name, enabled state, exported flag, declared permission, process name, and activity-alias target where applicable. It still performs no service binding or private Binder calls.
- First CI attempt exposed Kotlin type-import and component-permission typing errors in the new inventory. Corrected the Android `ComponentInfo` import and now read permissions through `ActivityInfo` / `ServiceInfo`. A clean CI result for the correction is still pending.
- Added a weighted evidence gate for choosing the original APK base; no candidate is selected from static counts alone.
- Connected the inventory to the diagnostic screen. Package visibility and component declaration are explicitly not treated as proof of functional access.
- Normalized GPU frequency samples reported in Hz, kHz, or MHz.
- Added four JVM unit tests for GPU frequency conversion and invalid values.
- Updated GitHub Actions to run JVM tests before assembling the debug APK.
- Added workflow concurrency so newer pushes cancel superseded builds.

## Latest CI result

- Workflow run: [49947822449](https://github.com/xperiabasic1-rgb/Gimankmode-/actions/runs/49947822449)
- Result: **success**
- JVM unit tests: **success**
- Debug APK assembly: **success**
- Artifact upload: **success**
- Artifact: `GimankMode-debug`

The artifact is the diagnostic harness only. It is not a modified Oplus Game Assistant APK.

## Current blocker

The original private APK archive was analyzed in earlier work, but its binary files are not currently available to the workspace or GitHub Actions. The latest component-inventory source change initially failed compilation; the identified issues have been corrected in subsequent commits. The corrected commit's CI result has not yet been confirmed. Do not restart the analysis or ask the user to upload the same archive again by default. Binary editing, repackaging, signing, and original-APK install testing cannot be honestly completed until the APK bytes are available through a user-controlled local/private route.

## Next gates

0. Recover the private APK bytes through the user's local/private route without publishing proprietary binaries; then run the existing decode and comparison pipeline.

1. Complete the evidence-based comparison of Game Assistant 10.41.21 and 11.0.9, including UI resources, manifest contracts, signing, and OEM call sites.
2. Select one original APK base only when evidence supports the choice.
3. Build the smallest installability-only patch while preserving original UI/resources.
4. Validate original launch and game library on the ColorOS reference device.
5. Map each blocked OEM service behind a narrow adapter; do not guess Binder transactions.
6. Validate read-only telemetry and game overlay behavior on AOSP only after the original app launch path is working.

## Progress reporting rule

Every meaningful repository update should report:
- overall end-to-end progress percentage;
- current phase progress;
- what changed and what CI verified;
- what remains blocked.

Increase the percentage only when a milestone has verifiable evidence. Documentation-only changes do not automatically increase implementation progress.
