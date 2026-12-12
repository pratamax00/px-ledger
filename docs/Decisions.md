# Architecture Decision Records (ADR) — PX-Ledger

## ADR-001 — Memilih Kotlin + Jetpack Compose dibanding Flutter

- **Konteks**: Dibutuhkan aplikasi Android untuk GoBack v2 dengan tema identik keluarga PX (`PX-Clone`, `PX-Player`, `PX-Files`, `PX-Net`).
- **Keputusan**: Menggunakan Kotlin + Jetpack Compose + Material 3 sesuai `px-standards/ANDROID-ENGINEERING.md`.
- **Konsekuensi**: Target dibatasi ke Android (`arm64-v8a`), tetapi ukuran APK tetap ramping, pola komponen tema/updater/CI seragam dengan seluruh PX Suite, dan akses API Android (FileProvider, refresh rate, Intent) berjalan langsung tanpa plugin perantara.

## ADR-002 — Autentikasi Bearer Token Paralel dengan Cookie Web

- **Konteks**: Backend GoBack v2 sebelumnya hanya membaca sesi dari `HttpOnly Cookie` (`goback_session`), sedangkan klien native Android lebih bersih dan deterministik menggunakan header `Authorization: Bearer <token>`.
- **Keputusan**: Menambahkan `extract_bearer()` di `backend/auth.rs` dan mengembalikan field `token`, `expires_at`, serta `username` pada `POST /api/auth/login` sambil tetap mengirim `Set-Cookie`.
- **Konsekuensi**: Aplikasi web `https://goback.eu.cc` tidak memerlukan perubahan apa pun, sementara `PX-Ledger` memakai mekanisme verifikasi HMAC-SHA256 yang sama.

## ADR-003 — Mode Full Online Tanpa Cache Transaksi Lokal (v0.1)

- **Konteks**: GoBack v2 merupakan aplikasi single-user dengan satu database PostgreSQL terpusat di server `phs` yang juga diakses lewat web.
- **Keputusan**: Seluruh operasi baca dan tulis pada v0.1 dilakukan langsung ke server (`full online`) tanpa database SQLite lokal ataupun antrean sinkronisasi offline.
- **Konsekuensi**: Tidak ada risiko konflik data atau duplikasi cicilan antara web dan aplikasi; pengguna memerlukan koneksi internet saat membuka maupun mengubah data.

## ADR-004 — Mengunci URL Server Default ke `https://goback.eu.cc`

- **Konteks**: Pengguna belum memerlukan pergantian endpoint server dari dalam aplikasi.
- **Keputusan**: Menyimpan URL server sebagai konstanta build `BuildConfig.GOBACK_BASE_URL = "https://goback.eu.cc"` dan menampilkannya secara read-only di layar Login dan Setelan.
- **Konsekuensi**: Alur login lebih ringkas dan bebas kesalahan input URL; pergantian domain di masa depan memerlukan pembaruan build atau pembukaan opsi konfigurasi baru.

## ADR-005 — HTTP Client & JSON Parser Tanpa Library Eksternal

- **Konteks**: `ANDROID-ENGINEERING.md` mewajibkan ukuran APK tetap kecil dan minim ketergantungan reflection.
- **Keputusan**: Menggunakan `java.net.HttpURLConnection` dan `org.json.JSONObject` bawaan Android/JDK untuk `GoBackApiClient` dan `GitHubUpdater`.
- **Konsekuensi**: Tidak ada tambahan ukuran APK dari Retrofit/OkHttp/Gson dan tidak diperlukan aturan ProGuard reflection yang rumit.
