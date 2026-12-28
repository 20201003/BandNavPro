# BandNav Pro — Navigasi Huawei Band 8 Tanpa GPS

Aplikasi Android pendamping **Huawei Band 8** yang meneruskan arah belokan **Google Maps** (dan Waze) ke layar AMOLED Band 8 menggunakan **panah blok geometris 45° berpresisi tinggi**.

## Fitur Unggulan
- **3 Gaya Panah Profesional**:
  - **Neo-Geometric Pro**: Panah blok bevel 45° (`■ ◢ ◣ ◤ ◥`) tajam & proporsional di layar 1,47" Huawei Band 8.
  - **Cyber Pixel Bold**: Blok solid kontras tinggi, mudah terbaca di bawah terik matahari.
  - **Compact Minimal**: Ikon ringkas + bar indikator jarak HUD (`■■■■□□□`).
- **14 Jenis Manuver Lengkap**: Lurus, Kiri, Kanan, Serong Kiri/Kanan, Tajam Kiri/Kanan, Putar Balik Kiri/Kanan, Bundaran (`EXIT 1/2/3/4`), Tetap Kiri/Kanan (Tol), Gabung Jalur, dan Tiba di Tujuan.
- **Deteksi Ikon Maps (AI Bitmap)**: Tetap mendeteksi arah belokan dari ikon gambar notifikasi Google Maps meski teksnya tidak menyebut arah.
- **Kalibrasi Spasi Font HarmonyOS**: Pilihan spasi `Braille Blank`, `Em Space`, `Full-Width`, atau `Dot Grid` agar bentuk panah tidak geser di Band 8.
- **Getar 2x Dekat Belokan**: Getaran ganda otomatis saat jarak ≤ 100 m.
- **Mode Hemat & Tol**: Mengurangi spam getar di jalur tol lurus panjang (> 1,5 km).
- **Live Preview & Tombol Tes 1-Klik**: Uji langsung tampilan di Huawei Band 8 sebelum berkendara.

## Cara Build APK
### Opsi 1: Otomatis via GitHub Actions (Tanpa Install Android Studio)
1. Upload folder `BandNavPro` ke repository GitHub baru.
2. Buka tab **Actions** → pilih **Build BandNav Pro APK** → klik **Run workflow**.
3. Setelah selesai (~2 menit), download file **`BandNavPro-APK`** di bagian *Artifacts*, lalu install `app-debug.apk` di HP Android kamu.

### Opsi 2: Menggunakan Android Studio
1. Buka folder `BandNavPro` di **Android Studio (Ladybug / terbaru)**.
2. Tunggu Gradle Sync selesai.
3. Klik **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Cara Setting di Huawei Health
1. Install dan buka **BandNav Pro** di HP Android.
2. Aktifkan **Akses Baca Google Maps** dan **Izin Kirim Notifikasi**.
3. Buka aplikasi **Huawei Health** → **Perangkat** → **Huawei Band 8** → **Notifikasi**.
4. **AKTIFKAN** notifikasi untuk **BandNav Pro**, dan **MATIKAN** notifikasi **Google Maps** (agar notifikasi tidak muncul dobel di jam).
5. Tekan tombol **"Kirim Tes ke Huawei Band 8"** di aplikasi untuk memastikan panah tampil rapi di jam!
