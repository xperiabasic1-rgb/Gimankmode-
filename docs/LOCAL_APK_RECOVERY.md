# Recover installed Oplus APKs locally

This route avoids uploading the original archive to ChatGPT again. It exports APK files already installed on the rooted Android device; it does not download apps, install packages, patch binaries, or change system settings.

## Run on the phone

1. Open Termux.
2. Save or run `tools/export_installed_oplus_apks.sh` from the repository.
3. Run:

```sh
bash tools/export_installed_oplus_apks.sh
```

4. Approve the KernelSU root prompt if it appears.
5. Look in:

```
/sdcard/Download/GimankMode-private-input/
```

The script checks these package IDs independently:

- `com.oplus.games`
- `com.oplus.cosa`
- `com.oplus.colorx`

It exports the base APK and any installed split APKs, plus a small version note. A package that is not installed will be reported as not found; the script does not assume that a ColorOS-spoofed device contains Oplus Game Assistant.

## Important distinction

The exported `com.oplus.games` is the version installed on the phone. It is **not automatically** either archived candidate (10.41.21 or 11.0.9). Compare its package version and resources before treating it as a replacement candidate.

The APK analysis workflow currently expects the two archived candidates under `input/apks/OplusGames.apk` and `input/apks/base.apk`. Keep proprietary APKs private; do not push them into this public repository without redistribution rights. The exported files can be inspected locally or supplied to a private analysis workflow later.

## Safety and scope

- Read-only export; no APK modification or installation.
- Root access is used only to read protected package paths.
- No Binder calls, performance tuning, thermal changes, or GPU controls are performed.
- If KernelSU denies access, stop; do not change system permissions just to force the export.
