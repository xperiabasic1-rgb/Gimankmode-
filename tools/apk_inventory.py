#!/usr/bin/env python3
"""Create a reproducible static inventory of APKs using Android SDK tools."""
from __future__ import annotations
import argparse
import json
import pathlib
import re
import subprocess
import sys
import zipfile

PREFIXES = (b"com.oplus.", b"com.coloros.", b"com.heytap.", b"com.oppo.", b"vendor.")

def run(args: list[str]) -> str:
    p = subprocess.run(args, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    return p.stdout.strip()

def inspect_apk(path: pathlib.Path, aapt: str, apksigner: str) -> dict:
    data = {"file": path.name, "size_bytes": path.stat().st_size}
    badging = run([aapt, "dump", "badging", str(path)])
    m = re.search(r"package: name='([^']+)' versionCode='([^']*)' versionName='([^']*)'", badging)
    if m:
        data["package"] = {"name": m.group(1), "version_code": m.group(2), "version_name": m.group(3)}
    data["permissions"] = re.findall(r"uses-permission(?:-sdk-\d+)?: name='([^']+)'", badging)
    data["launchable_activity"] = re.search(r"launchable-activity: name='([^']+)'", badging).group(1) if "launchable-activity: name='" in badging else None
    cert = run([apksigner, "verify", "--print-certs", str(path)])
    data["signing_certificate"] = re.findall(r"Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)", cert)
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        data["dex_files"] = sorted(n for n in names if re.fullmatch(r"classes(?:\d+)?\.dex", n))
        data["native_libraries"] = sorted(n for n in names if n.startswith("lib/") and n.endswith(".so"))
        data["assets_count"] = sum(n.startswith("assets/") for n in names)
        counts = {p.decode(): 0 for p in PREFIXES}
        for dex in data["dex_files"]:
            blob = z.read(dex)
            for prefix in PREFIXES:
                counts[prefix.decode()] += blob.count(prefix)
        data["dex_namespace_string_occurrences"] = counts
    return data

def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--input", default="input/apks")
    ap.add_argument("--output", default="reports/apk-inventory.json")
    ap.add_argument("--aapt", default="aapt")
    ap.add_argument("--apksigner", default="apksigner")
    args = ap.parse_args()
    root = pathlib.Path(args.input)
    apks = sorted(root.glob("*.apk")) if root.exists() else []
    if not apks:
        print(f"No APK files found in {root}; skipping inventory.", file=sys.stderr)
        return 0
    results = []
    for apk in apks:
        print(f"Inspecting {apk.name} ...")
        results.append(inspect_apk(apk, args.aapt, args.apksigner))
    out = pathlib.Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps({"schema_version": 1, "apk_count": len(results), "apks": results}, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {out}")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
