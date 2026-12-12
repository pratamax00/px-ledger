# Glosarium — PX-Ledger

| Istilah | Arti | Muncul di mana |
| :--- | :--- | :--- |
| GoBack v2 | Backend pencatatan hutang dan piutang berbasis Rust Axum + PostgreSQL di `https://goback.eu.cc` | `GoBackApiClient.kt`, `docs/Architecture.md` |
| Bearer Token | Token sesi HMAC-SHA256 yang dikirim lewat header `Authorization: Bearer <token>` | `GoBackApiClient.kt`, `backend/auth.rs` |
| `due_soon_days` | Jumlah hari ambang batas sebelum jatuh tempo untuk menandai hutang sebagai mendesak | `SummaryDto`, `SettingsScreen.kt`, `Formatters.kt` |
| `pay_full` | Flag permintaan cicilan untuk melunasi seluruh sisa hutang sekaligus | `CreatePaymentRequest`, `LedgerSheets.kt` |
| `LocalPxColors` | CompositionLocal reaktif penyedia 4 tema live PX Suite (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`) | `ui/theme/Theme.kt` |
| `LocalPxStrings` | CompositionLocal reaktif penyedia 3 bahasa live (`id`, `en`, `zh`) | `ui/theme/Strings.kt` |
| `PxIcons` | Koleksi `ImageVector` inline ringan pengganti `material-icons-extended` | `ui/components/PxIcons.kt` |
| `FloatingUpdateBanner` | Kartu notifikasi pembaruan in-app yang diletakkan di bawah header tanpa tumpang tindih | `ui/components/PxCommonUi.kt`, `PxLedgerApp.kt` |
| `schemaVersion` | Nomor versi skema JSON preferensi lokal untuk keamanan migrasi | `data/LedgerPrefsStore.kt` |
