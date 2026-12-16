# Compatibility Architecture

## Objective

Make the original Oplus Game Assistant stack usable on AOSP where feasible. Keep the original application and its dependencies as the reference implementation; do not substitute a visually similar but unrelated app.

## Compatibility layers

| Layer | What must be verified | Expected treatment |
|---|---|---|
| UI / Android app layer | Activities, services, receivers, providers, resources, permissions | Reuse where compatible; adapt Android-version and package assumptions |
| Oplus framework API | Referenced classes, methods, feature flags, hidden APIs | Detect at runtime; add narrowly scoped adapters only where semantics are understood |
| Binder services | Service names, AIDL interfaces, transaction contracts, permissions | Check service presence and access; absence cannot be fixed by root alone |
| Native dependencies | ABI, ELF dependencies, linker namespaces, vendor symbols | Validate ARM64 compatibility and runtime linkage |
| Vendor / HAL integration | Game mode, thermal, performance, display and touch vendor interfaces | Treat as device/vendor-specific; no generic implementation claim |
| Privileged operations | Required UID, SELinux domain, capabilities, policy and service permissions | Use only after documenting exact requirement and safe behavior |

## Runtime capability model

The app should report capabilities individually rather than showing one misleading “compatible” status:

- AVAILABLE: required API/service is present and an actual safe probe succeeded.
- MISSING: required package, class, service, or native dependency was not found.
- BLOCKED: component exists but access is denied.
- UNKNOWN: evidence is insufficient or the probe is unsupported.
- NOT_APPLICABLE: feature does not apply to this device/build.

A package-name match or successful root identity check is not proof that a feature works.

## Feature classification

1. **Portable** — standard Android API; should work without Oplus framework.
2. **Adaptable** — OEM-specific behavior can be implemented through a documented Android-compatible adapter.
3. **OEM-dependent** — requires an Oplus/ColorOS service, vendor implementation, or HAL.
4. **Unverified** — static references exist, but runtime requirements are not yet established.
5. **Out of scope** — unsafe, legally unavailable, or not necessary for the first compatibility milestone.

## Analysis sequence

1. Inventory each supplied APK: package name, version, SDK, permissions, components, certificate, DEX and native libraries.
2. Compare overlapping APKs by manifest, class/resource sets, and signing identity.
3. Resolve DEX references into actual call sites and identify reflection/dynamic loading.
4. Map Binder service names, AIDL contracts, permissions, and caller identity requirements.
5. Inspect native ELF dependencies and required vendor symbols.
6. Build a feature-to-dependency matrix.
7. Implement only adapters supported by evidence, then test on a specified AOSP ROM/device.

## Safety and scope

The current diagnostic application is read-only apart from requesting a root identity check when the user explicitly presses the check button. It does not alter thermal settings, CPU/GPU frequencies, touch configuration, SELinux policy, or vendor properties. Future system-level features require a separate design and device-specific validation.
