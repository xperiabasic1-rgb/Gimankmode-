# Original Game Assistant Base — Decision Matrix

Date: 2026-12-17
Status: OPEN — neither candidate is selected.

## Decision objective

Choose exactly one original `com.oplus.games` APK as the source for a preservation-first AOSP compatibility port. The selected candidate must retain the original app shell, game library, in-game dock, floating windows, FPS assistant UI, settings, and navigation. This is not a decision about which version has the larger APK or newer version number.

Candidates:
- Candidate A: `OplusGames.apk`, version 10.41.21.
- Candidate B: `base.apk`, version 11.0.9.

They are alternative builds of the same package. They must not be installed or packaged as companion apps.

## Weighted review matrix

Score each candidate from 0 to 5 for each criterion only after the required evidence exists. A missing result is **UNKNOWN**, not zero. Do not calculate a final score while any critical criterion is unknown.

| Criterion | Weight | Required evidence |
|---|---:|---|
| Original home and game-library preservation | 20 | Resource ownership traced from launcher Activity/Fragment to layouts, drawables, strings, adapters, and navigation |
| In-game dock and floating-window preservation | 15 | Service/view ownership, layouts, window configuration, lifecycle, and permission path |
| FPS assistant UI and data-flow preservation | 15 | FPS page/view ownership, listener registration, data model, and distinction between measured FPS and frame-insertion FPS |
| Startup compatibility surface | 15 | `Application` → launcher alias → launcher Activity initialization trace; startup-critical OEM calls and failure handling |
| COSA/Oiface integration boundary | 10 | Exact interface descriptors, binding component/action, caller permissions, transaction/callback semantics, and call sites |
| Native library and ABI compatibility | 10 | ELF dependencies, JNI load sites, ABI coverage, linker namespace requirements, and startup criticality |
| Manifest, signing, and package assumptions | 10 | Component/exported state, permissions/protection levels, shared UID, provider authorities, signature checks, certificate constraints |
| Reference-device install and launch | 5 | Reproducible install/launch test on the ColorOS reference build with logs and screenshots |
| **Total** | **100** | |

## Known evidence — not sufficient for selection

| Evidence | 10.41.21 | 11.0.9 | Decision impact |
|---|---|---|---|
| Package | `com.oplus.games` | `com.oplus.games` | Same package identity |
| Application class | `business.GameSpaceApplication` | `business.GameSpaceApplication` | Startup trace still required |
| Launcher path | `StartActivity` → `JumpSpaceActivity` | Same declared path | Manifest metadata only |
| FPS assistant markers | More static references for several legacy class names | Includes `IEffectiveFpsListener` markers | Neither proves runtime completeness |
| Game dock markers | Present | Present | Call sites and service contracts unknown |
| Floating-window markers | Present | Present | Actual window behavior unverified |
| COSA/GPU markers | Present | Present | Exact API use and permission behavior unverified |
| Protected Oplus permissions | Present | Present | Re-signing may break privileged/signature assumptions |
| Native libraries | ARM64 libraries identified | ARM64 libraries identified | Full startup load graph still required |

## Critical blockers

1. The private APK binaries are not present in the current workspace or public CI input directory. Historical archive findings are retained, but they cannot substitute for decoding the actual binary.
2. The complete `GameSpaceApplication` initialization path has not been traced.
3. Home/game-library, dock, floating-window, and FPS layouts have not been mapped from owning code to resource IDs.
4. COSA/Oiface service binding, permission enforcement, and callback contracts have not been verified.
5. Signing/shared-UID/provider assumptions have not been compared in full.
6. No modified original APK has been installed and launched.

## Decision rule

Do not select a candidate until:
- all four UI-preservation criteria are reviewed;
- startup-critical dependencies are separated from optional feature dependencies;
- signing and manifest constraints are understood;
- no unresolved critical unknown is being hidden by a numeric score.

If the evidence shows one candidate has better original UI/resource continuity and a smaller startup-critical OEM dependency surface, prefer it even if it is older. If both are equivalent on preservation, prefer the candidate with the more tractable verified dependency contract. Do not choose solely on version age, file size, DEX count, or raw string counts.

## Execution sequence once private APK bytes are available

1. Verify SHA-256, package, version, certificate, and ZIP integrity.
2. Decode both candidates independently with apktool and JADX.
3. Trace `GameSpaceApplication` and the launcher Activity initialization chain.
4. Map manifest components to permissions, process names, intent filters, and call sites.
5. Trace resource ownership for home, game library, dock, floating windows, FPS page, and settings.
6. Trace COSA/Oiface calls and classify each as startup-critical, core UI, optional, or unsupported.
7. Audit native JNI load sites and ELF/linker requirements.
8. Complete the weighted matrix and record the selected base with evidence.
9. Only then create a minimal installability experiment that preserves original UI/resources.

## Guardrails

- Do not create a replacement UI as a substitute for original Oplus screens.
- Do not bundle both candidate APKs.
- Do not publish proprietary APKs, decoded source, or extracted native libraries.
- Do not infer runtime invocation from strings or method declarations.
- Do not guess Binder transaction numbers or invoke undocumented boost, thermal, GPU-clock, or frame-insertion setters.
- Keep measured game FPS distinct from display refresh rate and frame-insertion target FPS.

## Current decision

**No candidate selected.** The next meaningful decision requires the private APK bytes and the resulting decode/call-site evidence. This document defines the review gate; it does not itself increase implementation completion.
