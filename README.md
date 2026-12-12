# PX-Ledger

Aplikasi Android keluarga **PX Product** untuk pengelolaan catatan hutang, piutang, dan cicilan harian yang terhubung langsung ke backend GoBack v2 (`https://goback.eu.cc`).

## Fitur Utama

- **Sinkronisasi Penuh Online**: seluruh operasi baca dan tulis langsung terhubung ke satu database PostgreSQL GoBack v2 melalui REST API + autentikasi Bearer token.
- **Manajemen Hutang & Cicilan**: ringkasan sisa piutang, filter status (`Aktif`, `Mendesak`, `Lunas`, `Semua`), pengurutan (`Jatuh Tempo`, `Nominal`, `Terbaru`), pencarian cepat, tambah/ubah/hapus hutang, serta catat/hapus cicilan (parsial maupun pelunasan penuh).
- **Manajemen Pelanggan & Tagih WhatsApp**: daftar pelanggan dengan agregat aktif/lunas, ubah kontak, dan tombol pengingat langsung ke `wa.me`.
- **Ekspor CSV**: unduh dan bagikan laporan `goback-catatan-hutang.csv` langsung dari server.
- **Standar PX Suite**: 4 tema live (`AMOLED` default `#000000`, `DARK`, `LIGHT`, `SYSTEM`), 3 bahasa live (`id`, `en`, `zh`), refresh rate 120Hz/144Hz senyap, logo 1:1 `PX LEDGER`, dan In-App GitHub Updater.

## Cara Pasang & Build

- **Pengguna**: unduh berkas `PX-Ledger-v*.apk` (`arm64-v8a`) dari halaman GitHub Releases `pratamax00/px-ledger` atau gunakan fitur **Cek Pembaruan** di dalam aplikasi.
- **Pengembang**:
  - Jalankan unit test: `gradle :app:testReleaseUnitTest`
  - Rakit release APK: `gradle :app:assembleRelease`

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [CHANGELOG.md](./CHANGELOG.md) | Riwayat perubahan per rilis |
| [AGENTS.md](./AGENTS.md) | Aturan kerja, invarian, dan peta kode untuk agent |
| [docs/PRD.md](./docs/PRD.md) | Tujuan produk, ruang lingkup, batasan, dan kriteria v1.0 |
| [docs/Tasks.md](./docs/Tasks.md) | Daftar fase dan rencana pengembangan |
| [docs/Architecture.md](./docs/Architecture.md) | Arsitektur lapisan, alur inti, dan peta file `.kt` |
| [docs/Decisions.md](./docs/Decisions.md) | Catatan keputusan arsitektur (ADR) |
| [docs/Domain-Rules.md](./docs/Domain-Rules.md) | Aturan bisnis terverifikasi dari kode sumber |
| [docs/Data-Storage.md](./docs/Data-Storage.md) | Penyimpanan lokal, skema berversi, dan batasan data |
| [docs/Glossary.md](./docs/Glossary.md) | Daftar istilah proyek |
