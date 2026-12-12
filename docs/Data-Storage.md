# Penyimpanan Data (Data Storage) — PX-Ledger

## 1. Sumber Kebenaran Data Transaksi

Seluruh data hutang, cicilan, pelanggan, dan pengaturan `due_soon_days` disimpan di PostgreSQL pada server `phs` melalui backend GoBack v2 (`https://goback.eu.cc`). Cadangan database harian dikelola di sisi server (`/home/pratamax/backups/goback`).

## 2. Penyimpanan Lokal di Perangkat Android

| Lokasi | Format | Isi | Siklus Hidup |
| :--- | :--- | :--- | :--- |
| `filesDir/px_ledger_prefs.json` | JSON UTF-8 (`schemaVersion = 1`) | `themeMode`, `language`, `sessionToken`, `username` | Menetap sampai logout atau hapus data aplikasi |
| `cacheDir/updates/px-ledger-update.apk` | APK biner | Berkas unduhan pembaruan GitHub | Dihapus otomatis di background thread setiap `MainActivity.onCreate()` |
| `cacheDir/exports/goback-catatan-hutang.csv` | CSV UTF-8 BOM | Berkas sementara untuk `Intent.ACTION_SEND` | Ditimpa saat ekspor berikutnya dan dapat dibersihkan OS |

## 3. Skema `px_ledger_prefs.json`

```json
{
  "schemaVersion": 1,
  "themeMode": "AMOLED",
  "language": "id",
  "sessionToken": "<hmac-session-token>",
  "username": "<username>"
}
```

Pembacaan dilakukan secara defensif menggunakan `optInt` dan `optString` dengan nilai default aman (`AMOLED`, `id`, string kosong). Penulisan dilakukan secara atomik melalui berkas sementara `px_ledger_prefs.json.tmp` sebelum `renameTo`.

## 4. Data yang Tidak Disimpan Lokal

- Kata sandi pengguna (`password`) tidak pernah disimpan ke disk.
- Daftar hutang, cicilan, dan pelanggan tidak disimpan secara persisten di perangkat pada mode full online v0.1 (`android:allowBackup="false"`).
