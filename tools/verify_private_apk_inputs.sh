#!/usr/bin/env bash
# Verify private APK exports without modifying or installing them.
set -euo pipefail

ROOT="${1:-/sdcard/Download/GimankMode-private-input}"
REPORT="${2:-$ROOT/verification-report.txt}"
failures=0
found=0

for cmd in aapt sha256sum unzip; do
  command -v "$cmd" >/dev/null 2>&1 || {
    echo "ERROR: required command not found: $cmd" >&2
    exit 1
  }
done

mkdir -p "$(dirname "$REPORT")"
{
  echo "GimankMode private APK verification"
  echo "Generated: $(date -Iseconds)"
  echo "Input root: $ROOT"
  echo
  for package in com.oplus.games com.oplus.cosa com.oplus.colorx; do
    dir="$ROOT/$package"
    echo "[$package]"
    if [[ ! -d "$dir" ]]; then
      echo "NOT PRESENT"
      echo
      continue
    fi
    shopt -s nullglob
    files=("$dir"/*.apk)
    shopt -u nullglob
    if [[ ${#files[@]} -eq 0 ]]; then
      echo "NO APK FILES"
      echo
      continue
    fi
    for apk in "${files[@]}"; do
      found=$((found + 1))
      echo "File: $apk"
      if ! unzip -t "$apk" >/dev/null 2>&1; then
        echo "ZIP_INTEGRITY: FAILED"
        failures=$((failures + 1))
        continue
      fi
      echo "ZIP_INTEGRITY: OK"
      echo "SHA256: $(sha256sum "$apk" | awk '{print $1}')"
      badging="$(aapt dump badging "$apk" 2>&1 || true)"
      package_line="$(printf '%s\\n' "$badging" | grep -m1 "^package:" || true)"
      if [[ -z "$package_line" ]]; then
        echo "PACKAGE_METADATA: UNAVAILABLE"
        failures=$((failures + 1))
      else
        echo "$package_line"
        actual_package="$(printf '%s\\n' "$package_line" | sed -n "s/^package: name='\\([^']*\\)'.*/\\1/p")"
        if [[ "$actual_package" != "$package" ]]; then
          echo "PACKAGE_IDENTITY: MISMATCH (expected $package, got ${actual_package:-unknown})"
          failures=$((failures + 1))
        else
          echo "PACKAGE_IDENTITY: MATCH"
        fi
      fi
      printf '%s\\n' "$badging" | grep -m1 "^sdkVersion:" || true
      printf '%s\\n' "$badging" | grep -m1 "^targetSdkVersion:" || true
    done
    if [[ -f "$dir/package-version.txt" ]]; then
      echo "Installed package version note:"
      cat "$dir/package-version.txt"
    fi
    echo
  done
  echo "APK files inspected: $found"
  echo "Validation failures: $failures"
  echo "Do not upload proprietary APKs to the public repository."
} | tee "$REPORT"

echo
echo "Verification report: $REPORT"
if [[ "$found" -eq 0 ]]; then
  echo "ERROR: no APK files found under $ROOT" >&2
  exit 2
fi
if [[ "$failures" -gt 0 ]]; then
  echo "ERROR: one or more APK checks failed" >&2
  exit 1
fi
