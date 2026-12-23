# Mlingui F — Widget

Modul sumber widget Mlingui baru. Folder ini sengaja dipisahkan dari lima arsip Claude agar implementasi widget baru tidak mencampur atau menghapus sumber lama.

## Widget
Satu widget jam digital bergaya dark glass:
- Jam dan menit mengikuti waktu perangkat.
- Tanggal lokal mengikuti locale Android.
- Ukuran fleksibel mulai 2×2.
- Tap widget membuka aplikasi Mlingui.
- Tidak memakai service atau permission khusus.

## Integrasi
Salin isi `src/main` ke project Android Mlingui dengan package dasar `com.mlingui.wallpaper`. Gabungkan deklarasi receiver dari `AndroidManifest.xml` ke manifest utama. Pastikan resource ID tidak bentrok.

Catatan: folder ini belum dimasukkan ke workflow build utama. Arsip Claude di root repo tetap tidak berubah.
