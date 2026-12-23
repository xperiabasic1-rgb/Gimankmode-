# Mlingui F — Glass Clock Widgets

Dua widget jam digital untuk launcher Android:

- **Horizontal 2×4:** satu baris, contoh `12:30`.
- **Square 2×2:** dua baris, contoh `12` di atas dan `30` di bawah, tanpa titik dua.
- Latar dark translucent glass dengan border dan highlight tipis.
- Menggunakan Android `TextClock` supaya pembaruan menit ditangani framework, tanpa service atau alarm aplikasi yang terus berjalan.
- Tap widget membuka aplikasi Mlingui.

## Transparansi dan blur
Background memakai warna semi-transparan agar wallpaper tetap terlihat. Widget pihak ketiga tidak bisa meminta blur wallpaper di belakang dirinya secara konsisten pada semua launcher/ROM; karena itu desain memakai translucent glass statis sebagai fallback ringan.

## Integrasi
Salin isi `src/main` ke project Android Mlingui dengan package dasar `com.mlingui.wallpaper`. Gabungkan dua deklarasi receiver dari `AndroidManifest.xml` ke manifest utama. Pastikan `MainActivity` tersedia dan resource tidak bentrok.

Folder ini tetap terpisah dari arsip ZIP lain dan belum dimasukkan ke workflow build utama. Belum ada klaim bahwa APK utama sudah memuat kedua widget.
