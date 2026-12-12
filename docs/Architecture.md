# Arsitektur — PX-Ledger

## 1. Diagram Lapisan

```text
+---------------------------------------------------------------+
| Presentation Layer (Jetpack Compose + Material 3)             |
|   PxLedgerApp -> LoginScreen / DebtsScreen / PeopleScreen /   |
|                  SettingsScreen + LedgerSheets + PxCommonUi   |
+-------------------------------+-------------------------------+
                                | State & Coroutine Actions
+-------------------------------v-------------------------------+
| Domain & Utility Layer                                        |
|   Formatters (Rupiah, Tanggal, Badge, WA URL)                 |
|   GitHubUpdater (Cek Rilis, Unduh APK, FileProvider)          |
+-------------------------------+-------------------------------+
                                | Suspend Calls (Dispatchers.IO)
+-------------------------------v-------------------------------+
| Data Layer                                                    |
|   GoBackApiClient (HttpURLConnection + Bearer Token + JSON)   |
|   LedgerPrefsStore (px_ledger_prefs.json, schemaVersion = 1)  |
+-------------------------------+-------------------------------+
                                | HTTPS (TLS)
+-------------------------------v-------------------------------+
| Backend GoBack v2 (https://goback.eu.cc)                      |
|   Rust Axum Single-Binary + PostgreSQL (Server phs)           |
+---------------------------------------------------------------+
```

## 2. Alur Inti

1. **Startup & Validasi Sesi**: `MainActivity` mengaktifkan edge-to-edge, mengunci refresh rate tertinggi (`preferredDisplayModeId`), dan membersihkan sisa APK di `cacheDir/updates/`. `PxLedgerApp` membaca `LedgerPrefsStore`; jika `sessionToken` ada, memanggil `GET /api/auth/me` lalu `GET /api/dashboard`. Jika `401` atau tidak valid, sesi dihapus dan pengguna diarahkan ke `LoginScreen`.
2. **Operasi Tulis (Full Online)**: setiap aksi mutasi (`POST/PUT/DELETE` pada hutang, cicilan, pelanggan, atau pengaturan) langsung dikirim ke `https://goback.eu.cc`. Jika berhasil, `PxLedgerApp` memanggil ulang `GET /api/dashboard` sebagai sumber kebenaran tunggal.
3. **Ekspor CSV**: `GET /api/export.csv` diunduh ke `cacheDir/exports/goback-catatan-hutang.csv` dan dibagikan lewat `FileProvider` (`Intent.ACTION_SEND`).
4. **Auto-Update**: `GitHubUpdater` memeriksa `https://api.github.com/repos/pratamax00/px-ledger/releases/latest` secara senyap saat startup dan manual dari Setelan.

## 3. Peta File `.kt`

| File | Peran |
| :--- | :--- |
| `MainActivity.kt` | Entry point activity, 120Hz senyap, pembersihan cache update |
| `data/LedgerModels.kt` | Definisi DTO respons dan request GoBack v2 |
| `data/GoBackApiClient.kt` | Komunikasi HTTP ke seluruh endpoint GoBack v2 |
| `data/LedgerPrefsStore.kt` | Baca/tulis preferensi lokal JSON berversi |
| `core/Formatters.kt` | Pemformatan nominal, tanggal, status jatuh tempo, dan tautan WA |
| `core/updater/GitHubUpdater.kt` | Mekanisme pembaruan in-app dari GitHub Releases |
| `ui/PxLedgerApp.kt` | State host utama, navigasi 3 tab, snackbar, sheet, dan dialog |
| `ui/theme/Theme.kt` | Palet 4 tema live (`LocalPxColors`) |
| `ui/theme/Strings.kt` | Lokalisasi 3 bahasa live (`LocalPxStrings`) |
| `ui/components/PxIcons.kt` | Ikon vektor inline ringan |
| `ui/components/PxCommonUi.kt` | Logo 1:1 `PX LEDGER`, splash screen, `FloatingUpdateBanner` |
| `ui/components/LedgerSheets.kt` | Bottom sheet detail hutang, form hutang, cicilan, dan pelanggan |
| `ui/screens/LoginScreen.kt` | Layar masuk dengan indikator server tetap |
| `ui/screens/DebtsScreen.kt` | Ringkasan piutang, pencarian, filter, sort, dan daftar hutang |
| `ui/screens/PeopleScreen.kt` | Daftar pelanggan dan ringkasan per pelanggan |
| `ui/screens/SettingsScreen.kt` | Tema, bahasa, `due_soon_days`, ekspor CSV, cek update, logout |
