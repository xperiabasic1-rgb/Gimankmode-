#!/usr/bin/env python3
"""Extract a reproducible manifest/component report from APKs with Android aapt."""
from __future__ import annotations
import argparse
import json
import pathlib
import re
import subprocess
import sys
import zipfile

COMPONENT_TAGS = {"activity", "activity-alias", "service", "receiver", "provider"}

def run(command: list[str]) -> str:
    proc = subprocess.run(command, text=True, stdout=subprocess.PIPE,
                           stderr=subprocess.STDOUT)
    if proc.returncode:
        raise RuntimeError(f"Command failed ({proc.returncode}): {' '.join(command)}\n{proc.stdout}")
    return proc.stdout

def parse_manifest_tree(dump: str) -> dict:
    components: list[dict] = []
    current = None
    permissions: set[str] = set()
    features: set[str] = set()
    for line in dump.splitlines():
        tag = re.match(r"\s*E: ([A-Za-z0-9_.-]+)", line)
        if tag:
            name = tag.group(1)
            if name in COMPONENT_TAGS:
                current = {"type": name, "name": None, "exported": None,
                           "permission": None, "process": None}
                components.append(current)
            elif name not in {"intent-filter", "action", "category"}:
                current = None
        attr = re.search(r"android:name[^=]*=\(type 0x[^)]+\)\(Raw: \"([^\"]+)\"", line)
        if attr:
            value = attr.group(1)
            if current is not None and current["name"] is None:
                current["name"] = value
            if "permission" in line:
                permissions.add(value)
            if "uses-feature" in dump[max(0, dump.find(line)-100):dump.find(line)+len(line)]:
                features.add(value)
        if current is not None:
            exp = re.search(r"android:exported[^=]*=\([^)]*\)(?:\(Raw: \"([^\"]+)\"\))?", line)
            if exp:
                current["exported"] = exp.group(1) if exp.group(1) else line.strip().split("=")[-1]
            perm = re.search(r"android:permission[^=]*=\(type 0x[^)]+\)\(Raw: \"([^\"]+)\"", line)
            if perm:
                current["permission"] = perm.group(1)
            proc = re.search(r"android:process[^=]*=\(type 0x[^)]+\)\(Raw: \"([^\"]+)\"", line)
            if proc:
                current["process"] = proc.group(1)
    counts = {kind: sum(1 for c in components if c["type"] == kind)
              for kind in sorted(COMPONENT_TAGS)}
    return {"component_counts": counts, "components": components,
            "manifest_tree_lines": len(dump.splitlines())}

def inspect(path: pathlib.Path, aapt: str) -> dict:
    badging = run([aapt, "dump", "badging", str(path)])
    manifest = run([aapt, "dump", "xmltree", str(path), "AndroidManifest.xml"])
    package = re.search(r"^package: name='([^']+)' versionCode='([^']*)' versionName='([^']*)'", badging, re.M)
    sdk = re.search(r"^sdkVersion:'([^']+)'", badging, re.M)
    target = re.search(r"^targetSdkVersion:'([^']+)'", badging, re.M)
    component_data = parse_manifest_tree(manifest)
    return {
        "file": path.name,
        "package": package.group(1) if package else None,
        "version_code": package.group(2) if package else None,
        "version_name": package.group(3) if package else None,
        "min_sdk": sdk.group(1) if sdk else None,
        "target_sdk": target.group(1) if target else None,
        "permissions": sorted(set(re.findall(r"uses-permission(?:-sdk-\\d+)?: name='([^']+)'", badging))),
        **component_data,
        "manifest_tree": manifest,
    }

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--input", default="input/apks")
    parser.add_argument("--output", default="reports/apk-manifests.json")
    parser.add_argument("--aapt", default="aapt")
    args = parser.parse_args()
    root = pathlib.Path(args.input)
    apks = sorted(root.glob("*.apk")) if root.exists() else []
    if not apks:
        print(f"No APK files found in {root}; skipping manifest report.", file=sys.stderr)
        return 0
    reports = []
    for apk in apks:
        print(f"Reading manifest: {apk.name}")
        reports.append(inspect(apk, args.aapt))
    out = pathlib.Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps({"schema_version": 1, "apk_count": len(reports),
                               "apks": reports}, indent=2) + "\n", encoding="utf-8")
    print(f"Wrote {out}")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
