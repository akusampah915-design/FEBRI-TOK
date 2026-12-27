# FEBRI TOK (Android)

Aplikasi Android pemutar video pendek vertikal bergaya TikTok yang ringan untuk **vivo Y18**, dibangun dengan **Kotlin + Jetpack Compose + Media3/ExoPlayer** dengan dukungan **Server API (JSON) fleksibel**, **Video Lokal HP**, **Auto-Cache Offline (`SimpleCache`)**, **Login Google**, **Chat gaya TikTok**, dan watermark **"KING FEBRI"**.

## Identitas Aplikasi
- **Nama Aplikasi**: FEBRI TOK (`android:label` / `app_name`)
- **Application ID**: `com.kingfebri.febritok.minivids`
- **Min SDK**: 24 (Android 7.0) | **Target / Compile SDK**: 35 (Android 15)
- **Ikon Launcher**: Logo FEBRI TOK (adaptive icon + mipmap semua densitas dengan padding aman)

## Fitur Utama
1. **Feed Vertikal Gaya TikTok (`VerticalPager`)**: swipe atas/bawah, auto-play, loop otomatis, tap sekali untuk pause/play, watermark **`KING FEBRI`**, dan hanya **1 instance `ExoPlayer` aktif** agar hemat RAM & baterai di vivo Y18.
2. **Sumber Video Fleksibel + Video Lokal HP**:
   - Mendukung URL JSON array maupun objek terbungkus (`videos`, `data`, `items`, `results`, `feed`, dll.) dengan variasi field URL (`video_url`, `url`, `src`, `stream_url`, `media_url`, `link`, `file`, `mp4`).
   - Tombol **Pilih Video dari HP** (via `OpenMultipleDocuments`) untuk memutar video langsung dari penyimpanan lokal tanpa internet.
   - `Media3 SimpleCache` (maks. 250 MB LRU di penyimpanan internal) tetap aktif untuk auto-cache offline video streaming.
3. **Login / Daftar dengan Google (`Credential Manager` + `Firebase Auth`)**:
   - Aman dan tidak crash walau belum dikonfigurasi.
   - Menampilkan status koneksi akun dengan jelas di tab **Setelan**.
4. **Chat Gaya TikTok (Daftar Obrolan + Ruang Chat)**:
   - Terhubung real-time ke **Cloud Firestore** bila Firebase dikonfigurasi.
   - Menampilkan status jelas ketika layanan chat belum dikonfigurasi atau sedang offline.
5. **Navigasi 5 Tab**: `Beranda`, `Offline`, `Chat`, `Favorit`, dan `Setelan`.

## Cara Mengaktifkan Login Google & Chat (Firebase)
1. Buat proyek di **Firebase Console** lalu daftarkan aplikasi Android dengan package name **`com.kingfebri.febritok.minivids`**.
2. Unduh file **`google-services.json`** dan letakkan di folder **`app/google-services.json`** (plugin Gradle `google-services` otomatis aktif jika file ini ada).
3. Aktifkan **Authentication → Sign-in method → Google** dan **Cloud Firestore**.
4. Tambahkan **SHA-1** keystore ke pengaturan aplikasi Android di Firebase. *(Opsional: kamu juga bisa memasukkan **Web Client ID** OAuth langsung di menu Setelan.)*

## Format JSON API (Contoh)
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

## Build APK via GitHub Actions
Push/sync proyek ini ke GitHub. Workflow `.github/workflows/android.yml` otomatis menjalankan:
```bash
./gradlew :app:assembleDebug
```
dan mengunggah file APK debug sebagai artifact **`FEBRI-TOK-debug-apk`** di tab **Actions**.