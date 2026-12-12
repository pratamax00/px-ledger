# Daftar Tugas & Fase — PX-Ledger

## Fase 1 — Backend Auth & Fondasi Aplikasi (Selesai)

- Tambah dukungan `Authorization: Bearer <token>` dan response `token` pada `/api/auth/login` di backend GoBack v2 (`phs`) tanpa memutus autentikasi cookie web.
- Inisialisasi proyek Kotlin + Jetpack Compose + Material 3 (`com.pratamax.pxledger`, `arm64-v8a`, R8).
- Implementasi `GoBackApiClient`, `LedgerModels`, `LedgerPrefsStore`, `Formatters`, dan `GitHubUpdater`.
- Implementasi UI lengkap: `LoginScreen`, `DebtsScreen`, `PeopleScreen`, `SettingsScreen`, `LedgerSheets`, `Theme.kt`, `Strings.kt`, `PxIcons.kt`, dan `PxCommonUi.kt`.
- Susun dokumentasi baku PX Suite (`README`, `CHANGELOG`, `AGENTS`, `docs/*`) dan CI `.github/workflows/build.yml`.

## Fase 2 — Verifikasi Build, Keystore & Desain FigCraft (Berjalan)

- Inisialisasi repositori GitHub `pratamax00/px-ledger` dan pasang secret `KEYSTORE_BASE64`, `KEYSTORE_PASS`, `KEY_ALIAS`, `KEY_PASS`.
- Jalankan workflow CI `.github/workflows/build.yml` untuk verifikasi unit test dan rilis APK `v0.1.0`.
- Buat berkas master desain `design/px-ledger.figcraft` dan ekspor `design/preview.png`.

## Fase 3 — Peningkatan Native Mobile (Rencana)

- Kunci biometrik / PIN lokal saat membuka aplikasi.
- Pemilih kontak Android (*Contact Picker*) pada formulir tambah hutang dan ubah pelanggan.
- Pengingat jatuh tempo lokal harian berbasis `WorkManager`.
- Evaluasi kebutuhan mode offline-read atau antrean mutasi lokal jika diperlukan.
