#!/system/bin/sh
# GimankMode read-only target ROM probe for Redmi Note 10 Pro (sweet).
# Does not change settings, write sysfs, start services, or tune CPU/GPU.
OUT="${1:-/sdcard/Download/gimankmode-device-probe.txt}"
mkdir -p "$(dirname "$OUT")" 2>/dev/null
exec >"$OUT" 2>&1

section() { echo; echo "===== $1 ====="; }
section "IDENTITY"
for key in ro.product.device ro.product.model ro.product.vendor.device ro.build.version.release ro.build.version.sdk ro.build.version.security_patch ro.build.fingerprint ro.build.type ro.build.version.incremental; do
  printf '%s=' "$key"; getprop "$key"
done
echo "kernel=$(uname -a)"

section "ROOT AND ENVIRONMENT"
id
command -v su >/dev/null 2>&1 && echo "su_binary=present" || echo "su_binary=absent"
command -v getprop
command -v service
command -v dumpsys

section "OPLUS PACKAGE PRESENCE"
pm list packages | grep -Ei 'oplus|oppo|coloros|heytap|cosa' || true

section "RELEVANT BINDER SERVICES"
(service list 2>/dev/null || dumpsys -l 2>/dev/null) | grep -Ei 'oplus|oppo|coloros|heytap|cosa|oiface|game|perf|power' || true

section "RELEVANT SYSTEM PROPERTIES"
getprop | grep -Ei 'oplus|oppo|coloros|heytap|oiface|game|gpu|kgsl|vendor' || true

section "GPU READ-ONLY NODES"
for base in /sys/class/kgsl/kgsl-3d0 /sys/class/devfreq; do
  [ -e "$base" ] || continue
  echo "-- $base"
  if [ "$base" = "/sys/class/kgsl/kgsl-3d0" ]; then
    for f in gpu_busy_percentage gpuclk max_gpuclk min_gpuclk devfreq/cur_freq devfreq/available_frequencies; do
      [ -r "$base/$f" ] && { printf '%s: ' "$f"; cat "$base/$f" 2>/dev/null; }
    done
  else
    find "$base" -maxdepth 2 -type f \( -name name -o -name cur_freq -o -name available_frequencies -o -name governor \) 2>/dev/null | while read f; do
      [ -r "$f" ] && { printf '%s: ' "$f"; cat "$f" 2>/dev/null; }
    done
  fi
done

section "CPU READ-ONLY NODES"
for f in /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq /sys/devices/system/cpu/cpu0/cpufreq/scaling_available_frequencies /sys/devices/system/cpu/cpu0/cpufreq/scaling_governor; do
  [ -r "$f" ] && { printf '%s: ' "$f"; cat "$f" 2>/dev/null; }
done

section "DISPLAY AND FPS RELATED SERVICES/PROPERTIES"
(service list 2>/dev/null || true) | grep -Ei 'surfaceflinger|display|composer|game|frame|fps' || true
getprop | grep -Ei 'refresh.rate|fps|frame.rate|display.mode' || true

section "END"
echo "Probe is read-only. Empty sections mean unavailable, inaccessible, or not exposed by this ROM."
echo "Saved: $OUT"
