#!/usr/bin/env python3
"""Extract Binder/AIDL clues from JADX output or text dumps; static evidence only."""
from __future__ import annotations
import argparse
import json
import pathlib
import re
import sys

SERVICE_CALL = re.compile(r'(?:ServiceManager|ServiceManagerNative)\.(?:getService|checkService|waitForService)\s*\(\s*"([^"]+)"')
INTERFACE = re.compile(r'\binterface\s+(I[A-Z][A-Za-z0-9_]*)\b')
DESCRIPTOR = re.compile(r'(?:DESCRIPTOR|descriptor)\s*=\s*"([A-Za-z0-9_.$]+)"')
TRANSACTION = re.compile(r'(?:TRANSACTION_[A-Z0-9_]+|const\s+int\s+TRANSACTION_[A-Z0-9_]+)\s*(?:=\s*(\d+))?')

def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--input", default="input/decompiled")
    ap.add_argument("--output", default="reports/binder-aidl-map.json")
    args = ap.parse_args()
    root = pathlib.Path(args.input)
    if not root.exists():
        print(f"No decompiled source/text directory at {root}; skipping Binder scan.", file=sys.stderr)
        return 0
    files = [p for p in root.rglob("*") if p.is_file() and p.suffix.lower() in {".java", ".kt", ".aidl", ".txt", ".smali"}]
    if not files:
        print(f"No supported source/text files in {root}; skipping Binder scan.", file=sys.stderr)
        return 0
    services, interfaces, descriptors, transactions = set(), set(), set(), set()
    for path in files:
        try:
            data = path.read_text(encoding="utf-8", errors="ignore")
        except OSError:
            continue
        services.update(SERVICE_CALL.findall(data))
        interfaces.update(INTERFACE.findall(data))
        descriptors.update(DESCRIPTOR.findall(data))
        for match in TRANSACTION.findall(data):
            if match:
                transactions.add(int(match))
    report = {
        "schema_version": 1,
        "input_files_scanned": len(files),
        "evidence_type": "static text/source matches; not proof of runtime registration or callable Binder APIs",
        "service_manager_names": sorted(services),
        "aidl_interface_names": sorted(interfaces),
        "interface_descriptors": sorted(descriptors),
        "transaction_codes_numeric": sorted(transactions),
        "next_step": "Trace each descriptor to its Stub/Proxy and verify the matching service contract on the target ROM."
    }
    out = pathlib.Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(report, indent=2) + "\\n", encoding="utf-8")
    print(f"Scanned {len(files)} files; wrote {out}")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
