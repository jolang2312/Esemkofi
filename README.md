# Esemkofi (EsemCofee)

Aplikasi Android katalog dan pemesanan kopi berbasis Kotlin & XML dengan fitur pencarian menu, top picks, serta layar detail produk interaktif.

## Fitur Utama
- **Katalog Kopi & Top Picks:** Menampilkan daftar menu kopi unggulan pada layar utama.
- **Pencarian Menu Real-time:** Memfilter daftar minuman kopi secara instan melalui ActivitySearch.
- **Detail Produk & Animasi:** Menampilkan rincian menu dengan transisi dan animasi interaktif.

## Tech Stack
- **Bahasa & Framework:** Kotlin, Android SDK (XML Layouts, ViewBinding)
- **Database / Backend:** Local Data / Asset Resources
- **Autentikasi & Tools:** AndroidX AppCompat, Material Components, RecyclerView

## Struktur Projek
```text
Esemkofi/
└── esemcofee/
    ├── app/src/main/java/com/example/esemcofee/
    │   ├── MainActivity.kt
    │   ├── ActivityMainScreen.kt
    │   ├── ActivitySearch.kt
    │   └── DetailScreenActivity.kt
    ├── app/src/main/res/       # Layout XML & aset gambar
    └── build.gradle.kts        # Konfigurasi build Gradle
```

## Cara Menjalankan / Build
1. Buka folder projek menggunakan **Android Studio**.
2. Tunggu hingga proses **Gradle Sync** selesai mengunduh seluruh dependensi.
3. Pilih emulator Android atau perangkat fisik (USB Debugging aktif), lalu klik **Run (`Shift + F10`)** atau jalankan:
   ```bash
   ./gradlew assembleDebug
   ```
