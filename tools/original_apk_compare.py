#!/usr/bin/env python3
"""Compare two original Game Assistant APKs; never modifies the inputs."""
from __future__ import annotations
import argparse, hashlib, json, pathlib, re, subprocess, sys, zipfile
from collections import Counter

DESC = re.compile(rb"L[\w$/]+;")
HINT = re.compile(r"(game|dock|float|fps|assistant|home|main|panel|sidebar|space|setting|boost|overlay|window|feature)", re.I)
GROUPS = {
    "layout": re.compile(r"^res/layout[^/]*/"),
    "drawable": re.compile(r"^res/drawable[^/]*/"),
    "mipmap": re.compile(r"^res/mipmap[^/]*/"),
    "anim": re.compile(r"^res/anim[^/]*/"),
    "animator": re.compile(r"^res/animator[^/]*/"),
    "font": re.compile(r"^res/font[^/]*/"),
    "xml": re.compile(r"^res/xml[^/]*/"),
    "menu": re.compile(r"^res/menu[^/]*/"),
    "values": re.compile(r"^res/values[^/]*/"),
}
TOKENS = (b"com.oplus.", b"com.coloros.", b"com.heytap.", b"com.oppo.",
          b"android.os.ServiceManager", b"IOplus", b"IOIface", b"HyperBoost", b"COSA")

def cmd(args):
    p = subprocess.run(args, text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    return p.stdout if p.returncode == 0 else ""

def digest(path):
    h = hashlib.sha256()
    with path.open("rb") as f:
        for block in iter(lambda: f.read(1024 * 1024), b""):
            h.update(block)
    return h.hexdigest()

def inspect(path, aapt, apksigner):
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        dex = sorted(n for n in names if re.fullmatch(r"classes(?:\d+)?\.dex", n))
        desc, token_counts = set(), Counter()
        for name in dex:
            blob = z.read(name)
            desc.update(x.decode("ascii", "ignore") for x in DESC.findall(blob))
            for token in TOKENS:
                token_counts[token.decode()] += blob.count(token)
        resources = sorted(n for n in names if n.startswith("res/") and HINT.search(pathlib.PurePosixPath(n).name))
        native = sorted(n for n in names if n.startswith("lib/") and n.endswith(".so"))
        assets = sorted(n for n in names if n.startswith("assets/"))
        counts = {k: sum(bool(rx.match(n)) for n in names) for k, rx in GROUPS.items()}
    badging = cmd([aapt, "dump", "badging", str(path)])
    m = re.search(r"package: name='([^']+)' versionCode='([^']*)' versionName='([^']*)'", badging)
    min_sdk = re.search(r"sdkVersion:'([^']+)'", badging)
    target_sdk = re.search(r"targetSdkVersion:'([^']+)'", badging)
    launch = re.search(r"launchable-activity: name='([^']+)'", badging)
    perm_out = cmd([aapt, "dump", "permissions", str(path)])
    perms = sorted(set(re.findall(r"uses-permission(?:-sdk-\d+)?: name='([^']+)'", perm_out)))
    cert_out = cmd([apksigner, "verify", "--print-certs", str(path)])
    certs = re.findall(r"Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]+)", cert_out)
    ui_classes = sorted(x for x in desc if HINT.search(x))
    return {
        "file": path.name, "size_bytes": path.stat().st_size, "sha256": digest(path),
        "package": {"name": m.group(1) if m else None, "version_code": m.group(2) if m else None,
                    "version_name": m.group(3) if m else None,
                    "min_sdk": min_sdk.group(1) if min_sdk else None,
                    "target_sdk": target_sdk.group(1) if target_sdk else None,
                    "launchable_activity": launch.group(1) if launch else None},
        "permissions": perms, "dex_files": dex, "class_descriptors": sorted(desc),
        "ui_game_class_candidates": ui_classes, "oem_reference_occurrences": dict(token_counts),
        "resource_counts": counts, "ui_named_resource_candidates": resources,
        "asset_names": assets, "native_libraries": native, "signing_cert_sha256": certs,
    }

def markdown(a, b):
    da, db = set(a["class_descriptors"]), set(b["class_descriptors"])
    ra, rb = set(a["ui_named_resource_candidates"]), set(b["ui_named_resource_candidates"])
    na, nb = set(a["native_libraries"]), set(b["native_libraries"])
    pa, pb = set(a["permissions"]), set(b["permissions"])
    def version(x):
        p=x["package"]
        return f'{p["name"] or "unknown"} {p["version_name"] or "unknown"} (code {p["version_code"] or "?"})'
    lines = [
        "# Original Game Assistant APK comparison", "",
        "> Static evidence only. This report does not automatically select a base or prove runtime compatibility.", "",
        "| Metric | Candidate A | Candidate B |",
        "|---|---:|---:|",
        f'| APK | {a["file"]} | {b["file"]} |',
        f'| Package/version | {version(a)} | {version(b)} |',
        f'| Min / target SDK | {a["package"]["min_sdk"]} / {a["package"]["target_sdk"]} | {b["package"]["min_sdk"]} / {b["package"]["target_sdk"]} |',
        f'| Size | {a["size_bytes"]:,} | {b["size_bytes"]:,} bytes |',
        f'| DEX files | {len(a["dex_files"])} | {len(b["dex_files"])} |',
        f'| Unique class descriptors | {len(da):,} | {len(db):,} |',
        f'| UI-named resource candidates | {len(ra):,} | {len(rb):,} |',
        f'| Native libraries | {len(na)} | {len(nb)} |',
        f'| Permissions | {len(pa)} | {len(pb)} |', "",
        "## DEX overlap", "",
        f"- Shared: {len(da & db):,}",
        f"- Only A: {len(da - db):,}",
        f"- Only B: {len(db - da):,}", "",
        "## Resource/native overlap", "",
        f"- UI-named resources shared: {len(ra & rb):,}",
        f"- UI-named resources only A/B: {len(ra-rb):,} / {len(rb-ra):,}",
        f"- Native libraries shared: {len(na & nb)}",
        f"- Native libraries only A/B: {len(na-nb)} / {len(nb-na)}", "",
        "## Manifest/signing", "",
        f"- Permissions only A/B: {len(pa-pb)} / {len(pb-pa)}",
        f'- Signing certificate equal: {"yes" if a["signing_cert_sha256"] == b["signing_cert_sha256"] else "no or unknown"}', "",
        "## Base-selection rule", "",
        "Do not choose by version number, APK size, or raw class count. Review original home/game-side UI resource coverage, component ownership, COSA/Oiface call sites, native linker dependencies, signature permissions, and install/launch behavior on the ColorOS reference build. The decision remains manual until those checks are complete.", "",
    ]
    for label, x in (("Candidate A", a), ("Candidate B", b)):
        lines += [f"## {label} class candidates", ""]
        lines += [f"- {v}" for v in x["ui_game_class_candidates"][:200]] or ["- No name matches."]
        if len(x["ui_game_class_candidates"]) > 200:
            lines.append(f'- {len(x["ui_game_class_candidates"])-200} more in JSON.')
        lines.append("")
    return "\n".join(lines)

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--candidate-a", required=True)
    ap.add_argument("--candidate-b", required=True)
    ap.add_argument("--output-json", default="reports/game-assistant-base-comparison.json")
    ap.add_argument("--output-md", default="reports/game-assistant-base-comparison.md")
    ap.add_argument("--aapt", default="aapt")
    ap.add_argument("--apksigner", default="apksigner")
    args=ap.parse_args()
    paths=[pathlib.Path(args.candidate_a),pathlib.Path(args.candidate_b)]
    missing=[str(p) for p in paths if not p.is_file()]
    if missing:
        print("Missing APK input(s): "+", ".join(missing),file=sys.stderr)
        return 2
    a,b=(inspect(p,args.aapt,args.apksigner) for p in paths)
    jo,mo=pathlib.Path(args.output_json),pathlib.Path(args.output_md)
    jo.parent.mkdir(parents=True,exist_ok=True); mo.parent.mkdir(parents=True,exist_ok=True)
    jo.write_text(json.dumps({"schema_version":1,"candidate_a":a,"candidate_b":b},indent=2)+"\n",encoding="utf-8")
    mo.write_text(markdown(a,b)+"\n",encoding="utf-8")
    print(f"Wrote {jo} and {mo}")
    return 0

if __name__=="__main__":
    raise SystemExit(main())
