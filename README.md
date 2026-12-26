# MiniVids — FEBRI TOK (Android)

Aplikasi Android pemutar video pendek vertikal bergaya TikTok yang ringan untuk **vivo Y18**, dibangun dengan **Kotlin + Jetpack Compose + Media3/ExoPlayer** dengan dukungan **Server API (JSON)**, **Auto-Cache Offline (`SimpleCache`)**, dan watermark **"KING FEBRI"**.

## Identitas Aplikasi
- **Nama Aplikasi**: MiniVids
- **Application ID**: `com.kingfebri.febritok.minivids`
- **Min SDK**: 24 (Android 7.0) | **Target / Compile SDK**: 35 (Android 15)
- **Ikon Launcher**: Logo FEBRI TOK (adaptive icon + mipmap semua densitas dengan padding aman)

## Fitur Utama
1. **Feed Vertikal Gaya TikTok (`VerticalPager`)**: swipe atas/bawah, auto-play, loop otomatis, tap sekali untuk pause/play dengan indikator singkat, dan hanya **1 instance `ExoPlayer` aktif** agar hemat RAM & baterai di vivo Y18.
2. **Watermark `KING FEBRI`**: tampil rapi, semi-transparan di sudut kiri atas area aman pemutar video.
3. **Navigasi 4 Tab**: `Beranda`, `Offline`, `Favorit`, dan `API / Setelan`.
4. **Server API (JSON)**: URL dapat diubah langsung di menu `API / Setelan`, dengan tombol `Simpan & Muat` dan `Refresh`.
5. **Auto-Cache Offline (`Media3 SimpleCache`)**: penyimpanan internal aplikasi (maks. 250 MB LRU). Otomatis melakukan pre-cache saat online, mendukung tombol **Simpan Offline**, dan otomatis beralih ke video cache/riwayat lokal saat offline atau API gagal.
6. **Tombol Aksi**: Suka/Favorit lokal, Simpan Offline/Cache (dengan progres `%`), Mute/Unmute, dan Info/Bagikan link video.

## Format JSON API
```json
[
  {
    "id": "1",
    "title": "Judul Video",
    "author": "kingfebri",
    "video_url": "https://example.com/video.mp4",
    "tag": "hiburan"
  }
]
```
*(Mendukung juga format objek pembungkus `{"videos": [...]}`, `{"data": [...]}`, atau `{"items": [...]}`.)*

## Build APK via GitHub Actions
Push/sync proyek ini ke GitHub. Workflow `.github/workflows/android.yml` akan otomatis menjalankan:
```bash
./gradlew :app:assembleDebug
```
dan mengunggah file APK debug sebagai artifact **`MiniVids-FEBRI-TOK-debug-apk`** di tab **Actions**.