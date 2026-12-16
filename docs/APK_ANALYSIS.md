# APK Analysis Workflow

This repository includes a reproducible first-pass inventory tool. It records package/version metadata, declared permissions, launchable activity, signing-certificate SHA-256 digests, DEX file names, native libraries, and occurrences of selected OEM namespaces in DEX bytecode.

## Input

Place APKs in `input/apks/`. The workflow is triggered by changes to that directory or can be started manually from GitHub Actions.

## Output

The `gimankmode-apk-inventory` Actions artifact contains `apk-inventory.json`.

## Interpretation limits

Namespace occurrence counts are only string-level indicators. They do not prove that an API is invoked at runtime. This report does not decompile code, resolve Binder transactions, identify all dynamically loaded dependencies, or prove that an APK is compatible with AOSP. Follow-up analysis must inspect manifests, call sites, services, native dependencies, and runtime behavior.

## Redistribution

Do not commit or redistribute proprietary APKs unless you have the legal right to do so. Keep source analysis and binary redistribution separate.
