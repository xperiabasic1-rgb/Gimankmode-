#!/usr/bin/env python3
"""Read-only ELF dependency audit for native libraries extracted from decoded APKs."""
from __future__ import annotations
import argparse, json, pathlib, re, subprocess

def run_readelf(args, path):
    p=subprocess.run(["readelf",*args,str(path)],text=True,stdout=subprocess.PIPE,stderr=subprocess.PIPE)
    if p.returncode:
        raise RuntimeError(p.stderr.strip() or f"readelf failed for {path}")
    return p.stdout

def inspect(path, root):
    header=run_readelf(["-h"],path)
    dynamic=run_readelf(["-d"],path)
    symbols=run_readelf(["-Ws"],path)
    machine=re.search(r"Machine:\s*(.+)",header)
    elf_class=re.search(r"Class:\s*(.+)",header)
    needed=re.findall(r"Shared library: \[(.*?)\]",dynamic)
    soname=re.search(r"Library soname: \[(.*?)\]",dynamic)
    undefined=[]
    for line in symbols.splitlines():
        if " UND " in line:
            fields=line.split()
            if fields: undefined.append(fields[-1].split("@")[0])
    return {
        "path":str(path.relative_to(root)),
        "elf_class":elf_class.group(1).strip() if elf_class else "unknown",
        "machine":machine.group(1).strip() if machine else "unknown",
        "soname":soname.group(1) if soname else None,
        "needed":sorted(set(needed)),
        "undefined_symbol_count":len(set(undefined)),
        "undefined_symbols":sorted(set(undefined)),
    }

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--root",required=True,help="Decoded APK root containing lib/")
    ap.add_argument("--out",required=True)
    a=ap.parse_args()
    root=pathlib.Path(a.root)
    libs=sorted((root/"lib").rglob("*.so")) if (root/"lib").exists() else []
    records=[]; errors=[]
    for lib in libs:
        try: records.append(inspect(lib,root))
        except Exception as exc: errors.append({"path":str(lib.relative_to(root)),"error":str(exc)})
    names={x["path"]:x for x in records}
    bundled={pathlib.PurePosixPath(x["path"]).name for x in records}
    external=sorted({n for x in records for n in x["needed"] if n not in bundled and not n.startswith("ld-")})
    oplus=[x for x in records if re.search(r"oplus|oppo|cosa|colorx|center|hyper|game",x["path"]+" "+str(x["soname"]),re.I)]
    result={"library_count":len(records),"libraries":records,"bundled_sonames":sorted(bundled),
            "external_needed_libraries":external,"oplus_named_libraries":oplus,"errors":errors,
            "limitations":["DT_NEEDED lists direct ELF dependencies, not all runtime dlopen dependencies.",
             "A dependency absent from this APK may be provided by Android or the vendor image; this report does not prove availability.",
             "Undefined symbols require symbol-version and linker-namespace analysis before drawing compatibility conclusions.",
             "No native code is executed by this tool."]}
    out=pathlib.Path(a.out); out.parent.mkdir(parents=True,exist_ok=True)
    out.write_text(json.dumps(result,indent=2)+"\n",encoding="utf-8")
    md=["# Native ELF dependency audit","","",
        f"- Libraries inspected: {len(records)}",f"- Libraries with readelf errors: {len(errors)}","","## External DT_NEEDED names",""]
    md += [f"- `{x}`" for x in external] or ["- None."]
    md += ["","## Oplus/Oppo-named native libraries",""]
    md += [f"- `{x['path']}` — {x['machine']}; needs: {', '.join(x['needed']) or 'none'}" for x in oplus] or ["- None."]
    md += ["","## Per-library dependency list",""]
    md += [f"- `{x['path']}` ({x['elf_class']}, {x['machine']}) → {', '.join(x['needed']) or 'no DT_NEEDED entries'}; undefined symbols: {x['undefined_symbol_count']}" for x in records]
    md += ["","## Limitations",""]+[f"- {x}" for x in result["limitations"]]
    out.with_suffix(".md").write_text("\n".join(md)+"\n",encoding="utf-8")
    print(f"Wrote {out} and {out.with_suffix('.md')}")

if __name__=="__main__": main()
