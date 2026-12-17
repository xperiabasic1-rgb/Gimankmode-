#!/usr/bin/env bash
set -euo pipefail
ROOT="\${1:-/sdcard/Download/GimankMode-private-input}"
REPORTS="\${2:-$ROOT/reports}"
for cmd in python3 aapt apksigner; do
  command -v "$cmd" >/dev/null 2>&1 || { echo "ERROR: missing $cmd" >&2; exit 1; }
done
SCRIPT_DIR="$(cd "$(dirname "\${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
bash "$SCRIPT_DIR/verify_private_apk_inputs.sh" "$ROOT" "$ROOT/verification-report.txt"
mkdir -p "$REPORTS"
processed=0
for package in com.oplus.games com.oplus.cosa com.oplus.colorx; do
  dir="$ROOT/$package"
  [[ -d "$dir" ]] || continue
  shopt -s nullglob
  apks=("$dir"/*.apk)
  shopt -u nullglob
  [[ \${#apks[@]} -gt 0 ]] || continue
  echo "Analyzing $package (\${#apks[@]} APK file(s))"
  python3 "$REPO_ROOT/tools/apk_inventory.py" --input "$dir" --output "$REPORTS/$package-inventory.json"
  python3 "$REPO_ROOT/tools/apk_manifest_report.py" --input "$dir" --output "$REPORTS/$package-manifests.json"
  processed=$((processed + 1))
done
if [[ "$processed" -eq 0 ]]; then
  echo "ERROR: no exported Oplus APK package directories contain APK files." >&2
  exit 2
fi
echo "Private static reports written to: $REPORTS"
echo "Reports describe installed versions only; they do not prove AOSP compatibility."
echo "Keep APK binaries and reports private unless redistribution rights are established."
