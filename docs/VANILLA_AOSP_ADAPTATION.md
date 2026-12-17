# Vanilla AOSP adaptation plan

## Target

GimankMode targets clean AOSP-based ROMs with no ColorOS/OxygenOS framework. KernelSU is an optional privilege provider, not a compatibility layer. The app must remain installable and useful when root is unavailable.

## Architecture

```
Original Game Assistant experience
            |
      GimankMode UI
            |
    Feature capability router
       /             \
AOSP adapters      OEM adapters
       |             |
Public Android APIs  Oplus/COSA Binder + vendor HAL
       |             |
Fallback / unavailable state when capability is absent
```

Each feature adapter returns an explicit state: AVAILABLE, LIMITED, MISSING, BLOCKED, or UNKNOWN. UI must never imply that an OEM feature works merely because a package, class, service name, or root shell exists.

## AOSP-first replacement matrix

| Original experience | Vanilla AOSP route | Limits |
|---|---|---|
| Game session detection | Foreground app / usage visibility, with user-granted access where required | Android background and package-visibility restrictions apply |
| Game mode | Public Android GameManager API on Android 12+ | API presence does not grant permission to change privileged system game policy |
| Floating game panel | Android overlay permission and a normal application overlay | User must explicitly grant access; OEM floating-window behavior is not replicated |
| Game DND | Notification policy access / Do Not Disturb APIs | Requires explicit user authorization; does not reproduce Oplus-specific call filtering |
| Thermal awareness | Public PowerManager thermal status API on supported Android versions | Read-only; no thermal bypass, forced cooling, or throttling override |
| Power state | Public PowerManager state | No forced performance profile or hidden power-mode writes |
| Touch / frame / network acceleration | No generic AOSP API equivalent | Mark unavailable unless target ROM documents a supported interface |
| Oplus Colorx effects | Optional vendor integration only | Disable cleanly if its proprietary HAL and libraries are absent |
| HyperBoost / Oiface | Optional OEM adapter | Never send guessed Binder transactions or vendor commands |

## Root policy

- App runs without root for all ordinary UI and public Android API features.
- KernelSU access is requested only for a narrowly defined, documented feature that cannot be implemented through a public API.
- No boot-time scripts, property overrides, thermal modifications, CPU/GPU frequency forcing, or hidden vendor command execution in the initial port.
- Every privileged action must have explicit user consent, bounded scope, error handling, and a way to disable it.

## Current implementation

- `AospCapabilityProbe` performs read-only checks for GameManager availability, PowerManager, thermal status, overlay permission, and DND policy access.
- Main diagnostic screen displays AOSP capability results alongside Oplus class/service visibility.
- This probe reports API and permission availability; it does not claim that a complete game assistant feature is implemented.

## Next implementation milestones

1. Build and validate the capability probe on the minimum supported Android version and a current AOSP ROM.
2. Add a user-selected game list and a foreground-session state machine using supported Android mechanisms.
3. Implement a basic overlay panel with explicit overlay permission and lifecycle handling.
4. Add opt-in DND integration using the public notification policy APIs.
5. Preserve original Oplus visuals/assets only where use is authorized; route unavailable OEM controls to clear disabled states.
6. Validate on a named target device and ROM before calling the port compatible.
