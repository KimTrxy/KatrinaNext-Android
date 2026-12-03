# KatrinaNext Toolkit v2.0 (Android 10 - Android 16 Ready)

Aplikasi toolkit Android modern berbasis **Kotlin** dan **Jetpack Compose (Material 3)** dengan arsitektur systemless:

- **Multi-Backend Root & ADB**: Mendukung KernelSU, KernelSU-Next, APatch, Magisk (libsu 6.0), dan Shizuku.
- **Split APK + Zstandard (.tar.zst)**: Pencadangan sesi aplikasi cepat multithread beserta pemulihan UID dan konteks SELinux (restorecon).
- **Device Model Spoofer & Modular Randomizer**: Katalog model klasik (2018-2022) maupun flagship terbaru (2024-2026) dengan pengacak per bagian via resetprop systemless.
- **Ritual Cleaner + Storage fstrim**: Pembersihan residu cache dan pemeliharaan blok flash UFS/NVMe.
- **Mock GPS QA Studio**: Utilitas pengujian lokasi untuk pengembang dan QA.

## Cara Mengunduh File .APK dari GitHub Actions
1. Buka tab **Actions** di bagian atas repositori GitHub ini.
2. Klik workflow paling atas bernama **Build KatrinaNext APK** hingga berstatus centang hijau.
3. Gulir ke bagian bawah **Artifacts**, lalu klik **KatrinaNext-v2.0-debug-apk** untuk mengunduh file APK siap pasang.