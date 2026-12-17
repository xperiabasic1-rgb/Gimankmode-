# Original APK Port — Execution Blueprint

## Non-negotiable product definition

GimankMode is a compatibility-modified distribution/build of the original Oplus Game Assistant application, not a newly designed game assistant. The original app's UI, resources, navigation, game-side panel, and feature flows are the reference product. New GimankMode code is limited to compatibility boundaries, missing portable services, diagnostics, and packaging glue.

The repository's current Android app is an engineering diagnostic harness only. It must not be expanded into the product UI or presented as a port.

## Source-of-truth inputs

The private source archive previously inspected contains:

- `OplusGames.apk` — `com.oplus.games`, version 10.41.21.
- `base.apk` — `com.oplus.games`, version 11.0.9.
- `COSA.apk` — `com.oplus.cosa`, version 17.0.36.
- `Colorx.apk` — `com.oplus.colorx`, version 17.0.31.

The two Game Assistant APKs share the same package name and are alternative builds, not companion packages. Do not bundle/install both as independent apps. The public repository must continue to exclude proprietary APKs and native libraries unless redistribution rights are established. Local/private CI input is the analysis source.

## Phase A — Select the original Game Assistant base

Do not select a base solely because its version number is newer. Generate a side-by-side comparison for both `com.oplus.games` builds:

1. Manifest: activities, aliases, services, receivers, providers, permissions, features, exported state, process names, and intent filters.
2. Resources: layouts, drawables, strings, fonts, navigation XML, and resource identifiers for the game home and in-game assistant.
3. DEX: class/method coverage, reflection, dynamic loading, package/class references, and call sites into COSA/Oiface/Colorx.
4. Native code: ABI, ELF dependencies, JNI registration, and linker namespace assumptions.
5. Signing: certificate identity and shared-UID/signature permission assumptions.
6. Android 17 behavior: install/launch blockers, target-SDK restrictions, foreground-service types, package visibility, and exported-component rules.

Output: `docs/GAME_ASSISTANT_BASE_SELECTION.md` with evidence and a chosen initial base. Until this comparison is complete, the base remains **unselected**.

## Phase B — Preserve the original UI

Create a UI/resource inventory from the selected APK before editing it:

- app home and game library;
- game detail/configuration screens;
- in-game sidebar/dock;
- floating windows and their layouts;
- FPS assistant page and overlay view;
- settings and optional feature pages;
- icons, fonts, animations, colors, dimensions, and localized strings.

For each screen, record its owning Activity/Fragment/View class, resource IDs, navigation entry point, and service calls. The first modified build should retain original resources and flows. Do not replace these screens with Compose or a custom lookalike.

## Phase C — Dependency boundary

Introduce a compatibility boundary around the original OEM entry points. It must not rewrite the original UI.

| Boundary | Adapter responsibility | Failure behavior |
|---|---|---|
| Package / feature detection | Detect required Oplus package and feature declarations | Hide/disable only dependent optional feature |
| COSA SDK | Bind only to verified service/interface and required permissions | Report missing or blocked; no guessed Binder transactions |
| Oiface | Verify service state, descriptor, and caller permission | No-op; never claim boost succeeded |
| Floating window | Preserve original view/layout; adapt window policy only after contract analysis | Keep feature unavailable if secure window behavior cannot be reproduced |
| Game events | Map documented event contract | Do not fabricate game lifecycle events |
| Telemetry | Provider interface for CPU, GPU, and measured game FPS | Show unavailable for each metric without a verified source |
| Colorx / effects | Optional feature detection and native dependency check | Disable optional effect cleanly if its HAL/library is missing |

Adapter results use explicit states: `AVAILABLE`, `MISSING`, `BLOCKED`, `UNKNOWN`, and `NOT_APPLICABLE`. A class/package/service string match is not a successful functional probe.

## Phase D — Installability before feature claims

Milestone 1 is deliberately narrow:

- build a test package from the selected original APK and only the minimum justified changes;
- preserve the original package identity unless a documented conflict requires a controlled package rename;
- verify signature/shared-UID implications before signing;
- install and launch on the exact ColorOS reference build first;
- record package-manager and logcat failures;
- verify that the original home screen and game-side UI still render.

This milestone does not claim that overlays, FPS, GPU, or optimization features work.

## Phase E — Feature-by-feature validation

Test in this order:

1. Original app launch and home UI.
2. Game library and game selection.
3. Original in-game sidebar and floating view.
4. Read-only CPU telemetry.
5. Read-only GPU telemetry.
6. Measured per-game FPS.
7. Optional audio/voice and visual effects.
8. Remaining game controls only where the exact API contract and safe behavior are known.

For FPS, record the provider and measurement semantics. Do not conflate:
- native game-rendered FPS;
- frame-insertion/interpolation target FPS;
- display refresh rate;
- SurfaceFlinger policy/default frame-rate values.

Performance setters, undocumented HyperBoost operations, thermal writes, GPU clock changes, and frame-insertion controls are outside the initial port and must not be used as shortcuts to make a demo look functional.

## Phase F — AOSP portability

ColorOS is the reference environment for behavior, not the final compatibility proof. After the original UI and service calls are understood on ColorOS:

- collect a baseline on the exact AOSP ROM build;
- classify each dependency as portable, adaptable, OEM-only, blocked, or unresolved;
- implement only replacements with a known contract and equivalent semantics;
- repeat tests on the second candidate ROM and another Android release.

A successful test on one crDroid/Evolution X build does not imply universal compatibility with all AOSP ROMs.

## Build and repository policy

- Keep GitHub Actions as the phone-first build path.
- Keep proprietary source APKs out of public commits.
- Store analysis reports and source-derived metadata, not copyrighted binaries.
- Every build artifact must be labelled by source APK version, compatibility patch revision, Android API target, and test ROM.
- The diagnostic harness remains separate from the original-APK product path.

## Current gate

The project has static APK analysis and a ColorOS 17 runtime baseline. The original APK base is not selected, UI/resource inventory is not complete, and no modified original APK has been shown to install or launch. The next engineering deliverable is the base-selection comparison plus original UI/resource inventory—not another replacement app screen.
