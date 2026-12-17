#!/usr/bin/env python3
"""Audit decoded Oplus APK trees for startup, UI, OEM service and permission dependencies.

Inputs are private decoded directories (apktool output) and optional JADX source directories.
This is static triage only: it never invokes APK code or guesses Binder transaction IDs.
"""
from __future__ import annotations
import argparse, collections, json, pathlib, re, xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
PATTERNS = {
    "application_startup": re.compile(r"GameSpaceApplication|attachBaseContext|onCreate\s*\(", re.I),
    "launcher_activity": re.compile(r"JumpSpaceActivity|StartActivity", re.I),
    "cosa_binding": re.compile(r"com\.oplus\.cosa|COSAService|ICOSASDKManager|bindService\s*\(", re.I),
    "oiface": re.compile(r"Oiface|IOIface|android\.os\.ServiceManager", re.I),
    "game_dock": re.compile(r"GameDockService|GameSpaceInterfaceService|GameDock", re.I),
    "floating_window": re.compile(r"FloatWindowManagerService|WindowManager\.LayoutParams|TYPE_APPLICATION_OVERLAY", re.I),
    "fps_gpu": re.compile(r"FpsAssistant|FpsAssist|getCurGpuFreq|getGpuFreqCtrlInfo|getFrameInsertFps|getGpuLoad|readGpuLoad", re.I),
    "native_loading": re.compile(r"System\.loadLibrary|System\.load\s*\(", re.I),
    "reflection_dynamic": re.compile(r"Class\.forName|DexClassLoader|PathClassLoader|loadClass\s*\(", re.I),
    "layout_inflation": re.compile(r"R\.layout\.([A-Za-z0-9_]+)"),
}
UI_NAME = re.compile(r"(home|game|dock|float|fps|assistant|panel|sidebar|space|setting)", re.I)
OEM_PERMISSION = re.compile(r"(oppo|oplus|coloros|heytap)", re.I)

def read_manifest(path):
    root = ET.parse(path).getroot()
    app = root.find("application")
    out = {"package": root.get("package"), "permissions": [], "application": {}, "components": []}
    for node in root:
        if node.tag.startswith("uses-permission"):
            out["permissions"].append(node.get(ANDROID+"name"))
    if app is None: return out
    out["application"] = {
        "name": app.get(ANDROID+"name"), "process": app.get(ANDROID+"process"),
        "permission": app.get(ANDROID+"permission"), "enabled": app.get(ANDROID+"enabled"),
    }
    for tag in ("activity","activity-alias","service","receiver","provider"):
        for node in app.findall(tag):
            item = {"type": tag, "name": node.get(ANDROID+"name"),
                    "targetActivity": node.get(ANDROID+"targetActivity"),
                    "permission": node.get(ANDROID+"permission"),
                    "exported": node.get(ANDROID+"exported"),
                    "enabled": node.get(ANDROID+"enabled"),
                    "process": node.get(ANDROID+"process"),
                    "authorities": node.get(ANDROID+"authorities"),
                    "intent_actions": [], "intent_categories": []}
            for f in node.findall("intent-filter"):
                item["intent_actions"] += [x.get(ANDROID+"name") for x in f.findall("action")]
                item["intent_categories"] += [x.get(ANDROID+"name") for x in f.findall("category")]
            out["components"].append(item)
    return out

def files_under(root, suffixes):
    if not root or not root.exists(): return []
    return [p for p in root.rglob("*") if p.is_file() and p.suffix.lower() in suffixes]

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--apktool-dir", required=True, help="Decoded APK directory")
    ap.add_argument("--jadx-dir", help="Optional JADX source directory")
    ap.add_argument("--name", default="candidate")
    ap.add_argument("--out", required=True)
    a=ap.parse_args()
    root=pathlib.Path(a.apktool_dir); manifest=root/"AndroidManifest.xml"
    if not manifest.is_file(): raise SystemExit(f"Missing decoded manifest: {manifest}")
    m=read_manifest(manifest)
    res=root/"res"
    ui_resources=[]
    if res.exists():
        for p in res.rglob("*"):
            if p.is_file() and UI_NAME.search(p.name):
                ui_resources.append(str(p.relative_to(root)))
    src=pathlib.Path(a.jadx_dir) if a.jadx_dir else None
    source_files=files_under(src,{".java",".kt"}) if src else []
    hits=collections.defaultdict(list)
    for p in source_files:
        try: data=p.read_text(encoding="utf-8",errors="ignore")
        except OSError: continue
        for key,rx in PATTERNS.items():
            for match in rx.finditer(data):
                line=data.count("\n",0,match.start())+1
                hits[key].append({"file":str(p.relative_to(src)),"line":line,"match":match.group(0)[:120]})
    oem_perms=sorted(x for x in m["permissions"] if x and OEM_PERMISSION.search(x))
    core=[c for c in m["components"] if any(UI_NAME.search(c.get(k) or "") for k in ("name","targetActivity"))]
    layout_refs=[]
    if src:
        for p in source_files:
            try: data=p.read_text(encoding="utf-8",errors="ignore")
            except OSError: continue
            for match in PATTERNS["layout_inflation"].finditer(data):
                layout_refs.append({"file":str(p.relative_to(src)),"line":data.count("\n",0,match.start())+1,"layout":match.group(1)})
    report={"name":a.name,"manifest":m,"oem_permissions":oem_perms,"layout_references":layout_refs,
            "ui_named_resources":sorted(ui_resources),"ui_related_components":core,
            "source_file_count":len(source_files),"source_hits":dict(hits),
            "limitations":["Static text/code matches are leads, not proof of runtime calls.",
             "A bindService match does not identify the actual resolved service or Binder transaction.",
             "Manifest permission declarations do not grant signature/privileged permissions on AOSP.",
             "No feature is marked functional without runtime validation."]}
    out=pathlib.Path(a.out); out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(report,indent=2)+"\n",encoding="utf-8")
    md=[f"# Decoded dependency audit — {a.name}","","## Manifest / application",
        f"- Package: `{m['package']}`",f"- Application: `{m['application'].get('name')}`",
        f"- Components: {len(m['components'])}",f"- OEM permissions: {len(oem_perms)}",
        "","## OEM permissions",""]
    md += [f"- `{p}`" for p in oem_perms] or ["- None found."]
    md += ["","## UI-related manifest components",""]
    md += [f"- {c['type']}: `{c.get('name')}` → `{c.get('targetActivity') or ''}`; permission=`{c.get('permission') or ''}`; exported=`{c.get('exported') or ''}`" for c in core] or ["- None matched."]
    md += ["","## Layout references from decompiled code",f"- {len(layout_refs)} references",""]
    md += [f"- `{v['file']}:{v['line']}` → `res/layout/{v['layout']}.xml`" for v in layout_refs[:300]]
    if len(layout_refs)>300: md += [f"- … {len(layout_refs)-300} more in JSON."]
    md += ["","## UI-named resource candidates",f"- {len(ui_resources)} files",""]
    md += [f"- `{x}`" for x in sorted(ui_resources)[:250]]
    if len(ui_resources)>250: md += [f"- … {len(ui_resources)-250} more; full list is in JSON."]
    md += ["","## Decompiled source leads",""]
    for key, vals in hits.items():
        md += [f"### {key} ({len(vals)} matches)",""]
        md += [f"- `{v['file']}:{v['line']}` — `{v['match']}`" for v in vals[:80]]
        if len(vals)>80: md += [f"- … {len(vals)-80} more in JSON."]
        md.append("")
    md += ["## Interpretation limits",""]+[f"- {x}" for x in report["limitations"]]
    out.with_suffix(".md").write_text("\n".join(md)+"\n",encoding="utf-8")
    print(f"Wrote {out} and {out.with_suffix('.md')}")

if __name__=="__main__": main()
