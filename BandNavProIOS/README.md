# BandNav Pro iOS — Navigasi Huawei Band 8 Tanpa GPS (iPhone)

Aplikasi iOS mandiri (**SwiftUI + Apple MapKit**) yang menghitung rute turn-by-turn menggunakan GPS iPhone di saku, lalu mengirim notifikasi **panah blok geometris 45° + nama jalan + ETA** ke **Huawei Band 8** melalui **Huawei Health iOS (ANCS)**.

## Kenapa Pakai Apple MapKit Mandiri?
Di iOS, Apple melarang aplikasi pihak ketiga membaca notifikasi Google Maps di background. Dengan menjalankan navigasi langsung di **BandNav Pro iOS** (berbasis Apple MapKit gratis), aplikasi bisa tetap melacak GPS di background saat layar iPhone mati dan mengirim notifikasi lokal `timeSensitive` ke Huawei Band 8 secara resmi.

## Fitur Utama
- **Navigasi Turn-by-Turn Real-Time (Background GPS)**: Cari tujuan langsung di tab **Navigasi**, mulai rute, lalu masukkan iPhone ke saku.
- **Panah Blok 45° + ETA Otomatis**: 3 gaya panah (*Neo-Geometric Pro*, *Cyber Pixel Bold*, *Compact Minimal*), 14 jenis manuver, kalibrasi spasi HarmonyOS, dan baris ETA (`⏱ 12 mnt · 08.05`).
- **Getar 2x Dekat Belokan**: Kirim getaran ganda otomatis saat jarak ≤ 100 m.
- **Mode Hemat & Tol**: Mengurangi spam notifikasi di jalur tol lurus panjang.
- **Live Preview & Tombol Tes 1-Klik**: Uji tampilan notifikasi langsung ke Huawei Band 8 sebelum berkendara.

## Cara Build & Install ke iPhone

### Opsi 1: Tanpa Mac (GitHub Actions + Sideloadly / AltStore)
1. Upload folder `BandNavProIOS` ke repository GitHub baru.
2. Buka tab **Actions** → pilih **Build BandNav Pro iOS (.ipa)** → klik **Run workflow**.
3. Setelah selesai (~3 menit), download file **`BandNavPro-iOS-IPA`** di bagian *Artifacts*.
4. Install `BandNavPro-iOS.ipa` ke iPhone kamu menggunakan **Sideloadly** (Windows/Mac) atau **AltStore** (gratis pakai Apple ID biasa).
5. Di iPhone, buka **Pengaturan → Umum → VPN & Manajemen Perangkat** → percayai profil Apple ID kamu.

### Opsi 2: Menggunakan Mac + Xcode
1. Install XcodeGen (`brew install xcodegen`), lalu jalankan `xcodegen generate` di dalam folder `BandNavProIOS`.
2. Buka `BandNavPro.xcodeproj` di **Xcode 16+**.
3. Pilih Team / Apple ID kamu di **Signing & Capabilities**, colokkan iPhone, lalu tekan **Run (⌘R)**.

## Cara Setting di Huawei Health iOS
1. Di iPhone: **Pengaturan → Bluetooth → ikon (i) Huawei Band 8 → aktifkan "Bagikan Pemberitahuan Sistem"**.
2. Di **Huawei Health**: **Perangkat → Huawei Band 8 → Pemberitahuan → AKTIFKAN "BandNav Pro"** (atau aktifkan **"Lainnya"**).
3. Izinkan Lokasi **Selalu (Always)** untuk BandNav Pro agar GPS tetap berjalan saat layar iPhone mati di saku.
