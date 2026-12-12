# AGENTS.md — Panduan Kerja PX-Ledger

Dokumen ini mengatur aturan kerja, invarian teknis, dan batas arsitektur saat memodifikasi repositori `px-ledger`.

## Invarian Wajib

1. **Stack Baku**: Kotlin + Jetpack Compose + Material 3 + Coroutines (`JDK 21`, `Gradle 8.11.1`, `arm64-v8a`, `isMinifyEnabled = true`, `isShrinkResources = true`).
2. **Tanpa `material-icons-extended`**: gunakan `material-icons-core` dan tambahkan ikon kustom sebagai `ImageVector` inline di `ui/components/PxIcons.kt`.
3. **Server Tetap**: `BuildConfig.GOBACK_BASE_URL` dikunci ke `https://goback.eu.cc` sampai ada keputusan resmi untuk membuka konfigurasi URL server.
4. **Full Online**: seluruh data transaksi dibaca dan ditulis langsung ke API GoBack v2. Jangan menyimpan cache transaksi hutang secara lokal tanpa persetujuan ADR baru.
5. **Tema & Branding PX**: default tema adalah `AMOLED` (`#000000`), mendukung 4 mode (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) via `LocalPxColors`, 3 bahasa (`id`, `en`, `zh`) via `LocalPxStrings`, dan 120Hz/144Hz senyap di `MainActivity.kt`.
6. **Snackbar Instan**: selalu panggil `snackbarHostState.currentSnackbarData?.dismiss()` sebelum `showSnackbar()`.
7. **Keystore Permanen**: jangan pernah commit `*.jks`, `*.keystore`, `*.p12`, atau `keystore.properties` ke Git.

## Peta Kode Utama

| Jalur | Tanggung Jawab |
| :--- | :--- |
| `MainActivity.kt` | Edge-to-edge, kunci refresh rate tertinggi, pembersihan cache APK update |
| `data/LedgerModels.kt` | DTO immutable untuk payload dan request GoBack v2 |
| `data/GoBackApiClient.kt` | Klien HTTP `HttpURLConnection` + Bearer token + parser JSON |
| `data/LedgerPrefsStore.kt` | Penyimpanan JSON berversi (`schemaVersion = 1`) untuk tema, bahasa, dan sesi |
| `core/Formatters.kt` | Format Rupiah, tanggal Indonesia, badge jatuh tempo, tautan `wa.me` |
| `core/updater/GitHubUpdater.kt` | Cek rilis `pratamax00/px-ledger`, unduh APK, luncurkan `FileProvider` |
| `ui/PxLedgerApp.kt` | Navigasi root, state sesi, dialog konfirmasi, bottom sheet |
| `ui/screens/*` | Layar `LoginScreen`, `DebtsScreen`, `PeopleScreen`, `SettingsScreen` |
| `ui/components/*` | `PxIcons`, `PxCommonUi`, `LedgerSheets` |
| `ui/theme/*` | `Theme.kt` (`LocalPxColors`) dan `Strings.kt` (`LocalPxStrings`) |

## Larangan Agent

- Jangan mengubah kontrak endpoint backend GoBack v2 tanpa memperbarui `GoBackApiClient.kt` dan `docs/Domain-Rules.md`.
- Jangan menambahkan library jaringan atau JSON berat (Retrofit, OkHttp, Gson, Moshi) selama `HttpURLConnection` dan `org.json` mencukupi.
- Jangan menulis emoji atau basa-basi di berkas dokumentasi.
