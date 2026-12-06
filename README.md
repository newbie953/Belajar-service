# ServisLab — Aplikasi Pembelajaran Service Handphone Android

**ServisLab** adalah aplikasi Android native berbasis **Kotlin** dan **Jetpack Compose (Material 3)** untuk mempelajari teknik diagnosa hardware handphone, alur sistem kerja & suplai tegangan Android, kamus kode/simbol skema PCB, simulasi perbaikan virtual, kuis interaktif, dashboard analitik & lencana, pengingat belajar harian, mode offline, serta forum catatan kasus lapangan yang seluruhnya tersimpan langsung di perangkat tanpa perlu login.

---

## Fitur Utama

- **Langsung Masuk Tanpa Login**: Buka aplikasi dan langsung mulai belajar—profil teknisi lokal, progres modul, skor kuis, lencana, dan catatan forum tersimpan aman di perangkat (`Room Database` + `DataStore Preferences`).
- **Kurikulum Bertingkat (Pemula, Menengah, Mahir)**:
  - **Tahap 1 — Pemula**: Dasar multimeter, inspeksi visual, mode dioda, kamus 10 komponen skema (`R, C, L, D, U, Q, F, J, Y, TP`), alur suplai tegangan Android (`VBUS/VBAT -> VPH_PWR/VSYS -> PWR_KEY & Kristal -> PMIC Buck/LDO -> SoC/RAM/UFS -> Display/Audio/RF`), serta sistem pengisian (`USB-C`, `OVP`, `IC Charger`).
  - **Tahap 2 — Menengah**: Diagnosa layar `LCD IPS / AMOLED`, rangkaian boost backlight, thermistor `NTC`, dan regulator `Buck / LDO` pada PMIC.
  - **Tahap 3 — Mahir**: Analisa Audio, Mic, dan Baseband/RF (`Transceiver`, `PA RF`), serta teknik solder SMD, hot air blower, dan reballing BGA.
- **Video Tutorial Interaktif**: Pemutar simulasi interaktif dengan hotspot PCB yang dapat disentuh, timeline scrubber, dan pengaturan kecepatan (`1x`, `1.5x`, `2x`).
- **Simulasi Lab Perbaikan Virtual**: 6 skenario kerusakan nyata (2 Pemula, 2 Menengah, 2 Mahir) dengan alat ukur virtual (Multimeter DC, Mode Dioda, Cairan IPA, Solder Mikro, Hot Air Blower, DC Power Supply).
- **Kuis Akhir Modul & Analitik**: Evaluasi pemahaman di setiap akhir modul dengan grafik tren skor, penguasaan kategori hardware, progres tingkat, dan sistem lencana penghargaan.
- **Forum Catatan Kasus & Mode Offline**: Simpan studi kasus servis langsung secara lokal beserta pengingat belajar harian (`AlarmManager`).

---

## Struktur Folder Project

```text
.
├── .github/
│   └── workflows/
│       ├── android-ci.yml       # Validasi struktur, unit test, dan Android Lint
│       └── android-apk.yml      # Build APK Debug (& Release opsional) + upload artifact
├── app/
│   ├── build.gradle.kts         # Konfigurasi modul Android, Compose, Room, dan dependencies
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/
│       │   │   ├── data/            # Katalog kurikulum, simulasi, Room DAO/Database & DataStore
│       │   │   ├── model/           # Model domain & status UI
│       │   │   ├── notifications/   # Pengingat belajar harian
│       │   │   ├── ui/              # Theme, komponen Canvas, layar Compose & navigasi
│       │   │   └── viewmodel/       # ServisLabViewModel & state analitik
│       │   └── res/                 # Font lokal, ikon adaptif, ilustrasi, & strings
│       └── test/java/com/example/   # Unit test & Robolectric test
├── gradle/
│   ├── libs.versions.toml           # Version catalog dependencies
│   └── wrapper/                     # Gradle Wrapper 9.3.1
├── .env.example                     # Template environment variable (tanpa secret asli)
├── .gitignore                       # Proteksi secret, keystore, .env, dan build outputs
├── build.gradle.kts                 # Konfigurasi Gradle root
├── gradle.properties                # Optimasi daemon, R8/nonTransitiveRClass, memory
├── LICENSE                          # Lisensi MIT
└── settings.gradle.kts              # Nama project (ServisLab) dan modul (:app)
```

---

## Stack Teknologi & Konfigurasi Build

| Komponen | Versi / Konfigurasi |
| :--- | :--- |
| Bahasa | Kotlin (`2.4.21`) |
| UI Framework | Jetpack Compose + Material Design 3 |
| Android Gradle Plugin (AGP) | `9.1.1` |
| Gradle Wrapper | `9.3.1` |
| Java Toolchain / Bytecode | JDK `21` (CI & Robolectric SDK 36) / `JavaVersion.VERSION_11` |
| SDK Android | `minSdk = 24`, `compileSdk = 36.1`, `targetSdk = 36` |
| Application ID | `com.aistudio.servislab.mkrtxp` |
| Penyimpanan Lokal | Room Database (`servislab_local.db`) + DataStore Preferences |

---

## Cara Instalasi & Build Lokal

### Prasyarat
- JDK 21+ (wajib untuk AGP 9.1.1 & Robolectric SDK 36)
- Android SDK Platform 36 & Build Tools terbaru
- Koneksi internet untuk mengunduh dependencies Gradle saat build pertama

### Langkah Build
1. **Salin file environment contoh (opsional)**:
   ```bash
   cp .env.example .env
   ```
2. **Siapkan `debug.keystore` lokal dari `debug.keystore.base64`** (jika belum ada):
   ```bash
   base64 -d debug.keystore.base64 > debug.keystore
   ```
3. **Jalankan Unit Test & Robolectric Test**:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
4. **Jalankan Android Lint**:
   ```bash
   ./gradlew :app:lintDebug
   ```
5. **Build APK Debug**:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   Output APK tersedia di: `app/build/outputs/apk/debug/app-debug.apk`.

---

## Workflow GitHub & CI/CD

### Konfigurasi GitHub Secrets (Opsional untuk Release APK)
Build Debug APK di GitHub Actions berjalan langsung tanpa memerlukan `google-services.json` atau secret Firebase. Untuk build Release APK bertanda tangan, tambahkan secrets pada **Settings → Secrets and variables → Actions**:
- `DEBUG_KEYSTORE_BASE64` *(opsional)*: Isi `debug.keystore.base64`.
- `UPLOAD_KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD` *(opsional untuk Release APK)*: Keystore upload `.jks` Base64 beserta password-nya.

> **Catatan Keamanan**: Jangan pernah melakukan commit file `.env`, `local.properties`, `*.jks`, atau token pribadi ke GitHub.

### GitHub Actions Workflows
- `.github/workflows/android-ci.yml`: Otomatis menjalankan validasi struktur, pemeriksaan secret hygiene, unit test (`testDebugUnitTest`), dan Android Lint (`lintDebug`) pada branch `main` dan `development`.
- `.github/workflows/android-apk.yml`: Otomatis membangun `app-debug.apk` (dan `app-release.apk` jika signing secrets tersedia), lalu mengunggah APK sebagai **GitHub Actions Artifact**.
