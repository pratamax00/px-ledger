# Product Requirements Document (PRD) — PX-Ledger

## 1. Latar Belakang

GoBack v2 menyediakan sistem pencatatan hutang dan piutang personal berbasis web (Rust Axum + PostgreSQL) yang berjalan di `https://goback.eu.cc`. Untuk penggunaan harian yang lebih cepat di perangkat Android dengan identitas visual seragam keluarga **PX Suite**, dibangun aplikasi native **PX-Ledger**.

## 2. Target Pengguna

Pengguna tunggal (*single-user*) pemilik server GoBack v2 yang mencatat pinjaman, memantau jatuh tempo, mencatat cicilan, dan mengirim pengingat pembayaran melalui WhatsApp dari perangkat Android.

## 3. Ruang Lingkup v0.1 / v1.0

- Autentikasi ke server tetap `https://goback.eu.cc` menggunakan username dan password (Bearer token).
- Ringkasan piutang: total sisa piutang, total terbayar, total dipinjamkan, jumlah aktif, telat, dan segera jatuh tempo.
- Pengelolaan hutang: daftar dengan pencarian, filter (`Aktif`, `Mendesak`, `Lunas`, `Semua`), pengurutan (`Jatuh Tempo`, `Nominal`, `Terbaru`), detail, tambah, ubah, dan hapus.
- Pengelolaan cicilan: catat cicilan parsial atau lunasi penuh (`pay_full`), pilih metode (`cash` / `bank_transfer`), dan hapus cicilan.
- Pengelolaan pelanggan: daftar pelanggan, agregat piutang, dan ubah nama/nomor HP/catatan.
- Pengingat WhatsApp: tautan `wa.me` otomatis berisi nomor hutang, sisa tagihan, dan jatuh tempo.
- Utilitas: ubah `due_soon_days`, ekspor dan bagikan `goback-catatan-hutang.csv`, 4 tema live, 3 bahasa live, dan In-App GitHub Updater.

## 4. Batasan (Non-Goals v1.0)

- Tidak mendukung mode offline maupun antrean sinkronisasi lokal (full online read/write).
- Alamat server `https://goback.eu.cc` dikunci pada build (`BuildConfig.GOBACK_BASE_URL`) dan tidak dapat diubah dari antarmuka.
- Tidak mendukung multi-user atau registrasi akun baru.
- Tidak mendukung iOS atau desktop.

## 5. Kriteria Rilis v1.0

1. Seluruh 11 endpoint aktif GoBack v2 berfungsi stabil dari aplikasi Android.
2. Unit test (`gradle :app:testReleaseUnitTest`) dan release build (`gradle :app:assembleRelease`) lulus di CI GitHub Actions.
3. Identitas visual sesuai `px-standards/BRAND-GUIDELINES.md` (logo 1:1 `PX LEDGER`, 4 tema live, 120Hz senyap).
4. Sinkronisasi desain FigCraft (`design/px-ledger.figcraft` dan `design/preview.png`) selesai.
