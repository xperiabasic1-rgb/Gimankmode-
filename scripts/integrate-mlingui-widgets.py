#!/usr/bin/env python3
"""Overlay Mlingui_F widget sources onto the extracted app without editing ZIPs."""
from pathlib import Path
import shutil

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "Mlingui_F" / "src" / "main"
TARGET = ROOT / "Mlingui" / "app" / "src" / "main"
MANIFEST = TARGET / "AndroidManifest.xml"
MODULE_MANIFEST = ROOT / "Mlingui_F" / "AndroidManifest.xml"

if not SOURCE.is_dir() or not MANIFEST.is_file() or not MODULE_MANIFEST.is_file():
    raise SystemExit("Source widget, app source, atau manifest tidak ditemukan.")

for folder in ("java", "res"):
    src = SOURCE / folder
    dst = TARGET / folder
    if src.is_dir():
        shutil.copytree(src, dst, dirs_exist_ok=True)

main_text = MANIFEST.read_text(encoding="utf-8")
module_text = MODULE_MANIFEST.read_text(encoding="utf-8")
receiver_start = module_text.find("    <application>")
receiver_end = module_text.rfind("    </application>")
if receiver_start < 0 or receiver_end < 0:
    raise SystemExit("Deklarasi application pada manifest widget tidak valid.")
receivers = module_text[receiver_start + len("    <application>"):receiver_end].strip()

for class_name in (
    "com.mlingui.wallpaper.widget.MlinguiClockWidget",
    "com.mlingui.wallpaper.widget.MlinguiSquareClockWidget",
):
    if class_name not in main_text:
        if "</application>" not in main_text:
            raise SystemExit("Tag </application> tidak ditemukan pada manifest utama.")
        main_text = main_text.replace("</application>", receivers + chr(10) + "    </application>", 1)

MANIFEST.write_text(main_text, encoding="utf-8")
print("Widget Java/resources copied and receiver declarations merged.")
