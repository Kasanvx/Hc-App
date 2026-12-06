# HOCI Housekeeping (Android native, Kotlin + Jetpack Compose)

Inventaris housekeeping Hotel Cianjur. Tema: Teal Peacock (terang + gelap otomatis).

## Cara build (tanpa Android Studio)
1. Hapus isi repo GitHub lama (Capacitor), lalu upload semua isi folder ini ke branch `main`.
2. Buka tab Actions, tunggu workflow "Build APK" selesai (atau Run workflow manual).
3. Unduh artifact `hoci-housekeeping-apk` -> `app-debug.apk`.

## Catatan
- Server: `https://khasan.site/api/hk` (ubah di `data/Api.kt` bila perlu).
- Akun dibedain per orang: tiap petugas login sendiri, riwayat menampilkan nama petugas + filter/rekap per petugas. Akun dibuat di sisi server.
- `debug.keystore` dipakai tetap supaya update APK bisa menimpa versi sebelumnya. Versi lama (Capacitor) beda tanda tangan, jadi uninstall dulu sekali.
- Kode ini belum sempat dikompilasi di sini; kalau build gagal, kirim log error Actions-nya.
