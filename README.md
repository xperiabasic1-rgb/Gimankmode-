# GimankMode

**GimankMode** adalah proyek riset kompatibilitas dan porting Oplus Game Assistant agar fitur-fiturnya dapat digunakan pada perangkat Android berbasis AOSP.

## Tujuan

Mengupayakan pengalaman Oplus Game Assistant yang autentik pada ROM non-ColorOS/OxygenOS, bukan sekadar membuat aplikasi baru dengan tampilan serupa.

## Arah Pengembangan

- Menganalisis APK Oplus Game Assistant dan dependensinya.
- Mengidentifikasi fitur yang dapat berjalan tanpa framework Oplus.
- Mengembangkan lapisan kompatibilitas untuk lingkungan AOSP.
- Memisahkan fitur mandiri dari fitur yang membutuhkan layanan atau framework vendor.
- Menguji kompatibilitas pada perangkat dan ROM target.

## Lingkungan Pengujian Awal

- Platform: Android berbasis AOSP.
- Akses root: KernelSU.
- Build: direncanakan melalui GitHub Actions.

## Status Proyek

**Tahap awal — dokumentasi dan analisis teknis.**

Belum ada klaim bahwa Oplus Game Assistant sudah berhasil berjalan di AOSP. Fitur, dependensi, dan batas kompatibilitas akan ditentukan berdasarkan analisis APK serta pengujian nyata.

## Prinsip Pengembangan

1. Prioritaskan kompatibilitas dan fungsi yang benar-benar berjalan.
2. Jangan menganggap API atau layanan Oplus tersedia di AOSP.
3. Pertahankan atribusi dan lisensi komponen pihak ketiga.
4. Dokumentasikan kebutuhan root, dependensi vendor, dan batasan setiap fitur.

## Disclaimer

GimankMode adalah proyek komunitas/eksperimental dan tidak berafiliasi secara resmi dengan OPPO atau Oplus.
