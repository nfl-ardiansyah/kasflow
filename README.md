# Kasflow

Aplikasi **personal finance** berbasis Android (*offline-first*) yang dibangun dengan **Kotlin Multiplatform + Compose Multiplatform**. Dirancang untuk pencatatan arus kas bulanan dalam Rupiah secara cepat, rapi, dan privat sepenuhnya di perangkat tanpa ketergantungan server.

---

## Fitur Utama

- **Dashboard Arus Kas Bulanan**
  - Kartu *Hero Cashflow* menampilkan **Saldo Aktual**, **Perkiraan Sisa Bulan Ini**, **Pemasukan Aktual**, **Pengeluaran Aktual**, dan **Rasio Tabungan** otomatis.
  - Grafik **Donut Distribusi Pengeluaran** interaktif (*tap-to-inspect* tiap potongan kategori) dengan legenda ringkas.
  - Daftar transaksi terbaru lintas pemasukan & pengeluaran.
- **Manajemen Pemasukan & Pengeluaran**
  - Quick-Add Bottom Sheet dengan input nominal berformat Rupiah otomatis (`Rp 1.500.000`), date picker, dan dropdown kategori.
  - Status pengeluaran **`Lunas`** / **`Belum Lunas`** (*1-tap toggle* dengan haptic feedback).
  - Pencarian real-time + **Filter & Sort Drawer** (filter status, kategori, serta urutan berdasarkan Tanggal, Nominal, dan Alfabet A–Z / Z–A).
- **Anggaran (Budget) & Kategori Kustom**
  - Batas budget bulanan per kategori dengan progress bar 3-status (`Aman`, `Mendekati Batas`, `Over Budget`).
  - Pengelola kategori kustom lengkap dengan **HSV + Hex Color Picker** dan 29 pilihan ikon Material Rounded.
- **Laporan Tahunan (Reports)**
  - Ringkasan arus kas tahunan, rasio tabungan tahunan, grafik batang perbandingan bulanan, dan distribusi kategori tahunan.
- **Backup & Restore JSON (Android SAF)**
  - Export dan import seluruh data transaksi, kategori, dan budget dalam format JSON standar melalui Storage Access Framework.
  - Pilihan mode restore: **Gabung (Merge — data terbaru menang)** atau **Timpa Semua (Replace All)**.
- **Personalisasi Tema & Tipografi**
  - Mode tampilan **Light**, **Dark**, dan **Ikuti Sistem** dengan **6 Preset Warna Aksen** (surface & kartu beradaptasi lembut terhadap aksen dengan kontras WCAG AA/AAA).
  - Tipografi **Google Sans Flex** untuk teks UI & navigasi, dipadukan dengan **Geist Mono** (*tabular numbers*) untuk seluruh nominal Rupiah, persentase, dan input angka.
  - **Adaptive Icon + Material You Themed Icon** (Android 13+).

---

## Tech Stack

| Layer | Teknologi |
|---|---|
| Bahasa & UI | Kotlin 2.3, Compose Multiplatform 1.10, Material 3 |
| Database Lokal | Room KMP 2.8 + `sqlite-bundled` |
| Dependency Injection | Koin 4.1 |
| Serialisasi & Waktu | `kotlinx-serialization-json`, `kotlinx-datetime` |
| Build System | Gradle 9.2, Android Gradle Plugin (AGP) 9.0 (`minSdk 26`, `compileSdk 37`) |
| Pengujian | `kotlin.test`, `kotlinx-coroutines-test` |

---

## Struktur Proyek

```text
kasflow/
├── androidApp/                 # Android entry point, Manifest, Adaptive Icon, MainActivity
├── composeApp/                 # Modul KMP bersama (UI, Domain, Room DB, Repository, Tests)
│   ├── schemas/                # Exported Room database schemas (v1)
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/font/   # Google Sans Flex + Geist Mono TTF
│       │   └── kotlin/com/nopalarip/kasflow/
│       │       ├── data/       # Room entities, DAOs, repository, JSON backup
│       │       ├── di/         # Koin modules
│       │       ├── domain/     # Models & pure domain utilities (formatter, aggregator, filter/sort)
│       │       └── ui/         # Theme, components, navigation, screens
│       ├── androidMain/        # Room factory, SAF file picker, SharedPreferences theme, system bars
│       └── commonTest/         # Unit tests domain & backup
├── DESIGN.md                   # Spesifikasi sistem desain & token UI
└── PLAN.md                     # Rencana arsitektur & catatan fase pengembangan
```

---

## Cara Build & Menjalankan Lokal

### Prasyarat
- **JDK 21 / 25** (disarankan menggunakan JBR bawaan Android Studio)
- **Android Studio** terbaru dengan Android SDK (`compileSdk 37`)

### 1. Konfigurasi SDK Lokal
Pastikan file `local.properties` (di-ignore oleh Git) menunjuk ke Android SDK kamu:
```properties
sdk.dir=C\:\\Users\\<USER>\\AppData\\Local\\Android\\Sdk
```

### 2. Jalankan Unit Test
```bash
./gradlew :composeApp:testAndroidHostTest
```

### 3. Build Debug APK
```bash
./gradlew :androidApp:assembleDebug
```
Output APK: `androidApp/build/outputs/apk/debug/androidApp-debug.apk`

### 4. Build Release APK
Untuk instalasi harian tanpa debug overhead, buat keystore lokal terlebih dahulu lalu jalankan:
```bash
./gradlew :androidApp:assembleRelease
```
*(Jangan pernah commit file `.jks` / `.keystore` atau `keystore.properties` ke repository).*

---

## Privasi & Keamanan Data

Seluruh data transaksi, kategori, dan budget disimpan **100% lokal** di database SQLite (Room) pada perangkat pengguna. Tidak ada analitik pihak ketiga, tidak ada pelacakan, dan tidak ada server eksternal — backup dilakukan sepenuhnya atas kendali pengguna melalui file JSON.
