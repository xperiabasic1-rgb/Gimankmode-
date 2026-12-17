# Native Dependency Analysis

The private APK decode pipeline now includes a read-only ELF audit for native libraries extracted by apktool.

## What it records

- ELF class and machine architecture.
- `DT_NEEDED` direct shared-library dependencies.
- ELF SONAME when present.
- Undefined dynamic symbol names.
- Oplus/Oppo/COSA/ColorX/game-related native library candidates.
- Missing-from-APK dependency names, clearly marked as external candidates rather than confirmed missing runtime libraries.

Outputs per input APK:

- `*-native-elf-audit.json`
- `*-native-elf-audit.md`

The workflow runs the audit for both Game Assistant candidates and, when supplied, COSA.

## Why this matters

A Java-level dependency scan alone cannot explain whether the original APK's native layer expects vendor-only libraries. The ELF report gives us a concrete dependency list to compare with Android system libraries and the target AOSP vendor image. It is an inventory, not proof that a library is unavailable: Android framework libraries and vendor libraries may satisfy dependencies outside the APK.

## Constraints

- No native library is executed.
- `DT_NEEDED` does not reveal libraries loaded later with `dlopen`.
- Undefined symbols need symbol-version and linker-namespace analysis.
- Do not copy proprietary native libraries into the public repository.
- Do not replace native dependencies until their owning feature and startup criticality are known.
