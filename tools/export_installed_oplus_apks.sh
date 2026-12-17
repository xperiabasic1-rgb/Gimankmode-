#!/usr/bin/env bash
# Read-only export of installed Oplus Game Assistant APKs for private analysis.
# Run from Termux on the rooted phone. Does not install, patch, or modify system APKs.
set -euo pipefail

OUT="${1:-/sdcard/Download/GimankMode-private-input}"
PACKAGES=(com.oplus.games com.oplus.cosa com.oplus.colorx)

command -v su >/dev/null 2>&1 || {
  echo "ERROR: su is unavailable. Root access is required to read protected APK paths." >&2
  exit 1
}

mkdir -p "$OUT"
echo "Export directory: $OUT"
echo "Only packages actually installed on this device will be exported."
echo

for package in "${PACKAGES[@]}"; do
  echo "== $package =="
  paths="$(su -c "pm path $package" 2>/dev/null || true)"
  if [[ -z "$paths" ]]; then
    echo "NOT FOUND / NOT VISIBLE: $package"
    echo
    continue
  fi

  destination="$OUT/$package"
  mkdir -p "$destination"
  index=0
  while IFS= read -r line; do
    path="${line#package:}"
    [[ -n "$path" ]] || continue
    if [[ "$index" -eq 0 ]]; then
      filename="base.apk"
    else
      filename="split_${index}.apk"
    fi
    if su -c "test -r '$path'"; then
      if su -c "cat '$path'" > "$destination/$filename"; then
        echo "EXPORTED: $destination/$filename"
        index=$((index + 1))
      else
        echo "FAILED: $path" >&2
      fi
    else
      echo "UNREADABLE: $path" >&2
    fi
  done <<< "$paths"

  if [[ "$index" -gt 0 ]]; then
    su -c "dumpsys package $package" 2>/dev/null |
      grep -m 1 -E 'versionName=|versionCode=' > "$destination/package-version.txt" || true
    echo "Exported APK file count: $index"
  fi
  echo
done

echo "Done. This is a private local copy; do not commit proprietary APKs to the public repository."
echo "If com.oplus.games is absent, the script cannot recover it from this device."
