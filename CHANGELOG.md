# Changelog — PX-Ledger

Semua perubahan penting pada proyek ini dicatat di berkas ini.

## [v0.17.0] — 2026-12-31

- **Riwayat Berisi Semua Aktivitas:** layar `Riwayat` tidak lagi cuma menampilkan cicilan. Sekarang mengambil feed dari endpoint baru `GET /api/activity` yang memuat tambah hutang, edit, perpanjang tempo, topup, gabung piutang, arsip, hapus, catat cicilan, batal bayar, dan perubahan pelanggan — masing-masing dengan label jenis, nama peminjam, deskripsi, dan waktu (`31 Des 2026 · 15:22`).
- **Filter Kelompok di Riwayat:** chip `Semua`, `Cicilan`, `Hutang`, `Pelanggan` untuk menyaring feed; kartu yang terkait hutang tetap bisa diketuk menuju detail hutangnya.
- **Backend:** endpoint `GET /api/activity` (auth) mengembalikan 200 aktivitas terakhir dengan nama pelanggan hasil join, tanpa event lalu lintas (`login`, `logout`, `reminders`, `notification`).

## [v0.16.0] — 2026-12-31

- **Kartu Ringkasan Jadi Satu Kartu Bersih (mobile-first):** semua angka ringkasan menyatu di satu kartu dengan pemisah garis tipis, bukan tumpukan kartu bersarang — hero `Total Sisa Piutang` (26sp + persen sejajar + progress), baris `Total Dipinjamkan`, blok `Belum Dibayar` & `Sudah Dibayar` (masing-masing dengan sub-baris Pokok dan Bunga di-indent), jadi tidak ada kotak di dalam kotak.
- **Filter Status Satu Baris:** `Aktif`, `Telat`, `Segera`, `Lunas` jadi empat chip ringkas berjajar (angka di atas, label di bawah) dengan lebar sama — hemat tinggi layar dan semuanya bisa diketuk untuk memfilter.
- **Kartu Hutang Diratakan:** blok nominal bersarang & bento tanggal dihapus. Sekarang: header (avatar, nama, badge) → nominal sisa datar dengan persen di kanan → progress → baris Pokok | Bunga → garis → Tempo | Pinjam → footer `Terbayar · Total` → tombol aksi. Jarak dan tinggi konsisten untuk layar 320–412dp.

## [v0.15.3] — 2026-12-31

- **Fix Nominal Terpotong di Kartu "Sudah Dibayar":** baris `Pokok` / `Bunga` di kartu kanan sebelumnya sejajar (label + angka satu baris) sehingga angka terpotong (`Rp 35.550.00…`). Sekarang tiap angka punya barisnya sendiri (label kecil di atas, nominal penuh di bawah), jadi tidak ada yang kepotong.
- **Hero Dirapikan:** persen `15% terbayar` sekarang menempel di ujung progress bar dalam satu baris (tidak lagi menggantung di kolom kanan), nominal hero diturunkan ke 27sp agar aman di layar sempit, dan angka total tidak lagi diulang di kartu Belum Dibayar.
- **Bento Status Dikembalikan ke Dua Baris Seimbang:** `Aktif` (lebar) | `Lunas`, lalu `Telat` | `Segera` — semua tetap bisa diklik untuk filter.

## [v0.15.2] — 2026-12-31

- **Layout Card Total Sisa Piutang Dirombak Lagi (bento berhierarki):** kartu hero terpisah untuk `Total Sisa Piutang` (nominal besar + chip jumlah transaksi + persen lunas + progress), lalu baris bento asimetris **Belum Dibayar** (7fr) | **Sudah Dibayar** (5fr) yang masing-masing memecah Pokok & Bunga, dan di kolom kanan ada dua tile kecil **Telat** & **Segera**. Baris pil status jadi `Aktif` (lebar) + `Lunas` (sempit).
- **Card Hutang Dirapikan:** satu blok hero `Sisa` (angka 22sp + progress + sisa Pokok & Bunga), bento tanggal `Tempo` (lebar, merah saat telat) | `Pinjam` (sempit), dan footer `Terbayar` / `Total`.

## [v0.15.1] — 2026-12-30

- **Card Total Sisa Piutang Didesain Ulang (Bento Asimetris gaya Nexasoft):** Hero `Total Sisa Piutang` dengan badge jumlah transaksi, lalu dua blok nominal **Belum Dibayar** (lebar) dan **Sudah Dibayar** (sempit) yang masing-masing memecah **Pokok** dan **Bunga**. Pil status jadi baris asimetris (Aktif 1.6 : Telat 1, Segera 1 : Lunas 1.6) — bukan lagi 4 kartu seragam.
- **Card Piutang Ikut Dirapikan:** Nominal Sisa jadi blok hero (dengan sisa Pokok & Bunga), Terbayar jadi blok sempit, tanggal Tempo jadi blok lebar (merah saat telat) dan Pinjam jadi blok sempit.
- **Backend:** `summary` di `/api/dashboard` kini mengirim `principal_lent`, `interest_lent`, `principal_paid`, `interest_paid` (dihitung dari `receivables.paid_principal/paid_interest`, sudah diverifikasi cocok dengan `paid_total` untuk 53/53 baris).

## [v0.15.0] — 2026-12-30

- **Gabung Piutang:** Di detail piutang (jika peminjam punya ≥ 2 piutang aktif), kini ada tombol `Gabung Piutang` untuk menyatukan nominal pokok, bunga, serta riwayat cicilan dari beberapa transaksi menjadi satu piutang.
- **Arsip Piutang:** Tombol `Arsipkan` / `Keluarkan dari Arsip` di detail piutang dan filter `Arsip` di panel `Filter & Urutkan`. Piutang terarsip tidak ikut dihitung ke total aktif/ringkasan.
- **Fix Kunci Saat Putar Layar:** `appUnlocked` kini disimpan lewat `rememberSaveable` agar rotasi layar tidak memicu layar kunci ulang.

## [v0.14.4] — 2026-12-30

- **Bento Ringkasan 2×2 (4 Status):** Kartu ringkasan kini menampilkan 4 pil interaktif dalam grid 2×2: `Aktif` + `Telat` di baris atas, `Segera` + `Lunas` di baris bawah — klik langsung memfilter daftar termasuk hutang lunas.
- **Sort Dua Arah di Semua Pilihan:** Chip `Terbaru`, `Nama`, `Tempo`, dan `Nominal` masing-masing bisa ditekan ulang untuk membalik arah urutan (`↑` naik / `↓` turun, `A-Z` ↔ `Z-A`).

## [v0.14.3] — 2026-12-30

- **Detail Sisa Pokok & Bunga Setelah Bayar:** Di form cicilan, saat mengisi nominal sebagian, rincian kini menampilkan `Sisa Bunga` dan `Sisa Pokok` yang tersisa setelah pembayaran tersebut, tepat di atas `Sisa setelah bayar`.

## [v0.14.2] — 2026-12-30

- **Basis Perpanjangan Tempo:** Jika hutang sebelumnya belum punya jatuh tempo (`due_date` kosong), perpanjangan kini otomatis dihitung dari **tanggal pinjam** (bukan tanggal hari ini). Jika sudah punya jatuh tempo, tetap dihitung dari jatuh tempo sebelumnya. Kartu posisi di sheet perpanjangan juga ikut menampilkan tanggal pinjam.

## [v0.14.1] — 2026-12-30

- **Kartu Per Orang Lebih Jelas:** Menampilkan 2 kotak tanggal (`Pinjam` terbaru & `Tempo` terdekat) di tampilan utama kartu, serta rincian `Pinjam` dan `Tempo` terpisah beserta badge status di setiap item saat dibuka.
- **Filter & Urutkan Expandable (Bisa di-Hide):** Tombol `Filter & Urutkan` bisa dibuka/tutup dengan animasi — memuat seluruh chip status (`Aktif`, `Telat`, `Segera`, `Lunas`, `Semua`) dan chip urutan (`Terbaru`, `Nama A-Z`, `Nama Z-A`, `Jatuh Tempo`, `Nominal`).

## [v0.14.0] — 2026-12-30

- **Detail Lengkap di Perpanjangan Tempo:** Sheet `Perpanjang Tempo` kini menampilkan kartu posisi saat ini (pokok, bunga, sisa sekarang, tempo saat ini) serta kartu `Hasil Setelah Perpanjangan` (pokok, tambahan bunga, total bunga baru, sisa tagihan baru, dan tempo baru).
- **Opsi Tanpa Jatuh Tempo:** Tersedia di form tambah/ubah hutang dan perpanjang tempo (`Tanpa tempo`) — backend mengirim `due_date = null`.
- **Tambah Jadwal Bertahap (`+ Tambah Jadwal`):** Bisa menambahkan lebih dari 1 tanggal jadwal (mis. sebulan 2 kali atau lebih) pada form hutang maupun perpanjang tempo; jadwal tambahan ikut tercatat di catatan transaksi.

## [v0.13.0] — 2026-12-30

- **Kartu Hutang Lebih Jelas & Rapi:** Info tanggal dipisah menjadi 2 kotak berlabel tegas (`Pinjam` dan `Tempo`), sejajar dengan 2 kotak nominal (`Sisa` dan `Terbayar`) + progress bar.
- **Aksi Nyamping Bisa Disembunyikan:** Tombol utama di kartu tinggal `Catat Cicilan` + tombol `Aksi`. Saat `Aksi` ditekan, muncul baris tombol nyamping (`Lunasi Semua` berkonfirmasi, `Perpanjang Tempo`, `WA`) dan bisa disembunyikan kembali.
- **Mode Tampilan Per Hutang / Per Orang:** Toggle `Per Hutang` | `Per Orang` di beranda — mode `Per Orang` mengelompokkan semua hutang milik satu peminjam dalam satu kartu ringkas yang bisa di-expand.

## [v0.12.0] — 2026-12-30

- **Standarisasi Periode & Bunga (Tambah Hutang + Perpanjang Tempo):** Keduanya kini memakai pola yang sama: 3 mode periode (`30 Harian`, `Per Hari`, `Per Tanggal`), pilihan jumlah periode (`1`, `2`, `3`, `6`, `Lainnya`), serta metode bunga `Tanpa Tambahan`, `10%`, `20%`, `Nominal (Rp)`, dan `Lainnya` — semua dihitung flat dari pokok dikali jumlah periode lewat endpoint `POST /api/debts/:id/extend` (memperbaiki bug preset 10%/20% sebelumnya).
- **Jarak Aman Status Bar di Semua Pop-up:** Seluruh bottom sheet kini memakai `statusBarsPadding()` dan padding atas `12dp` agar judul tidak terpotong status bar.
- **Kunci Aplikasi (PIN + Biometrik + Lupa PIN via WA):** Opsional tanpa wajib di awal (muncul dialog rekomendasi sekali setelah login, bisa diatur kapan saja di Setelan). Mendukung PIN 4–6 digit, sidik jari/wajah Android (`androidx.biometric`), dan lupa PIN yang mengirim kode reset 6 digit ke WhatsApp.

## [v0.11.0] — 2026-12-30

- **Semua Pop-up Anti-Tutup saat Scroll:** Seluruh bottom sheet (`DebtDetailSheet`, `DebtFormSheet`, `PaySheet`, `CustomerEditSheet`, `ExtendDueSheet`, `AboutAppSheet`, `TopupDebtSheet`) menonaktifkan gesture tarik-tutup saat scroll dan memakai tombol `X` di pojok kanan atas.
- **Urutan Nama A-Z & Z-A:** Tombol urutkan di daftar hutang kini mencakup `Terbaru`, `Nama A-Z`, `Nama Z-A`, `Jatuh Tempo`, dan `Nominal`.
- **Bunga Nominal (Rp):** Selain persentase (`10%`, `20%`, `Lainnya`), bunga pinjaman kini bisa diisi dalam nominal Rupiah tetap per periode (`Nominal (Rp)`), tetap dikalikan jumlah periode di backend maupun app.
- **Label Tanggal Jelas di Kartu:** Tiap kartu hutang menampilkan `Pinjam: <tanggal> · Tempo: <tanggal>`.
- **Chip Peminjam Terurut:** Di form tambah hutang, 2 peminjam terbaru tampil di depan lalu sisanya diurutkan A–Z.

## [v0.10.0] — 2026-12-30

- **Histori Aktivitas & Tambah Pinjaman (Top-up):** Di sheet detail hutang kini ada bagian `Histori Aktivitas` yang menampilkan log pembuatan, tambah pinjaman, edit, dan pembayaran langsung dari `activity_logs` GoBack. Tombol `Tambah Pinjaman` memungkinkan menambah pokok ke hutang lama dengan opsi bunga tambahan.
- **Pilihan Periode (30 Hari / Periode):** Form tambah/ubah hutang punya pemilih jumlah periode (`1`, `2`, `3`, `6`, `Lainnya`); jatuh tempo otomatis dihitung `N × 30 hari` (tetap bisa diedit manual) dan bunga dikali jumlah periode.
- **Detail Sheet Anti-Tutup saat Scroll:** Gesture tarik-tutup dimatikan di `DebtDetailSheet` dan diganti tombol `X` di pojok kanan atas.

## [v0.9.1] — 2026-12-30

- **Opsi Bunga Perpanjangan Tempo:** Pilihan preset di sheet `Perpanjang Tempo` kini `+10%` dan `+20%` (sebelumnya `+5%` dan `+10%`), tetap dihitung flat dari pokok.

## [v0.9.0] — 2026-12-30

- **Tab Riwayat Transaksi di Navbar:** Tab baru `Riwayat` menampilkan seluruh cicilan dari semua hutang urut terbaru (tanggal bayar + nominal + porsi bunga/pokok + catatan); klik item langsung buka detail hutangnya.
- **Konfirmasi Simpan & Lunasi Semua:** Klik `Simpan` (hutang baru/ubah), `Simpan` (cicilan), atau `Lunasi Semua` kini memunculkan dialog konfirmasi berisi nama & nominal sebelum dikirim ke server.
- **Tombol Pakai Komponen Button Asli:** `Tambah Hutang`, `WA`, `Catat Cicilan`, dan `Perpanjang Tempo` memakai `Button`/`OutlinedButton` Material 3 lengkap dengan ripple dan elevasi; tombol refresh di header kanan atas diberi kotak tombol berborder.
- **Logo Header Disempurnakan:** `PxCompactLogo` dirapikan ukurannya (`44dp`, radius `12dp`, garis teks pas).

## [v0.8.0] — 2026-12-30

- **Perpanjangan Tempo + Opsi Tambah Bunga (Flat Pokok):** Di sheet `Perpanjang Tempo`, tersedia chip `+5%`, `+10%`, atau `Lainnya` yang dihitung flat dari nominal pokok saja (bukan berbunga majemuk).
- **Tombol Tambah Hutang & Perpanjang Tempo di Halaman Utama:** Tombol `Tambah Hutang` kini ada langsung di bawah pil `Aktif / Telat / Segera`; tiap kartu hutang punya tombol `Perpanjang Tempo` tepat di bawah `Catat Cicilan`.
- **Menu Cepat Floating (+) Beranimasi:** Tombol `+` memutar 45° dan membuka menu aksi cepat (`Tambah Hutang`, `Catat Cicilan`, `Perpanjang Tempo`).
- **Logo Header Selaras + Info Aplikasi:** `PxCompactLogo` diselaraskan proporsinya dengan ikon launcher dan dapat diklik untuk membuka sheet versi & riwayat pembaruan.
- **Tanggal Bayar & Hari Ini Seimbang:** Proporsi dan tinggi kotak `Tanggal Bayar` dan tombol `Hari ini` di form cicilan dibuat sejajar.

## [v0.7.0] — 2026-12-30

- **Kartu Hutang Bento 2-Kolom:** Nomor transaksi dipindahkan ke sheet detail saja agar kartu lebih bersih; sisa dan terbayar tampil dalam 2 kotak bento sejajar, tombol `WA` dan `Catat Cicilan` selebar kartu.
- **Kontras Sheet & Form Diperjelas:** `sheetBg`, kartu seksi (`Surface`), serta input dan chip (`SurfaceElevated`) diberi pemisahan warna yang tegas agar judul, seksi, dan form tidak lagi menyatu.
- **Tombol Bayar Bunga Saja:** Di form cicilan, saat masih ada sisa bunga muncul tombol cepat `Bayar Bunga Saja` beserta nominalnya.
- **Perpanjangan Jatuh Tempo:** Di sheet detail hutang ada tombol `Perpanjang Tempo` lengkap dengan chip cepat `+7h`, `+14h`, `+30h`, DatePicker, dan alasan opsional (tercatat di catatan hutang).

## [v0.6.1] — 2026-12-30

- **Daftar Bank Dirampingkan:** Default bank untuk metode transfer kini hanya `SeaBank` dan `DANA` (bank lain tetap bisa ditambah lewat `+ Tambah Bank`).
- **Layout Form Bayar & Tambah Hutang Dirapikan:** Input dikelompokkan dalam kartu per seksi (`Peminjam`, `Pinjaman & Bunga`, `Jadwal`, `Metode Pembayaran`, `Tanggal & Catatan`), tombol chip dibuat rata penuh selebar layar, kartu ringkasan sisa lebih rapi dengan angka besar.

## [v0.6.0] — 2026-12-30

- **Nominal Cicilan Mulai Kosong:** Form cicilan tidak lagi terisi otomatis sebesar sisa hutang — pengguna mengetik sendiri atau pakai chip `25%` / `50%` / `75%` / `100%`.
- **Pilih Bank untuk Transfer:** Metode transfer kini punya daftar bank/e-wallet (BCA, BRI, BNI, Mandiri, BSI, BJB, DANA, OVO, GoPay, ShopeePay) plus tombol `Tambah Bank` untuk menambah yang belum ada; daftar disimpan di preferensi lokal dan nama bank ikut masuk catatan cicilan.
- **Bukti Pembayaran:** Bisa memilih screenshot bukti transfer, melihat pratinjaunya, dan menyimpannya lokal di `filesDir/proofs/pay-<id>.jpg` setelah cicilan tersimpan.
- **Urutan Awal:** Daftar hutang dibuka dengan urutan `Terbaru`.
- **Filter Tidak Ganda:** Chip `Aktif` / `Telat` / `Segera` di bawah pencarian dihapus — status itu sudah diwakili pil ringkasan di atas; chip tinggal `Lunas` dan `Semua`.
- **Kartu Hutang Dirapikan:** Nominal sisa dan terbayar dipisah kolom, progress bar dengan persentase, tombol aksi turun ke baris sendiri.

## [v0.5.0] — 2026-12-30

- **Tombol Dipisah:** `Lunasi Semua` tidak lagi berdampingan dengan `Simpan` — Simpan jadi tombol utama selebar kartu, Lunasi Semua turun ke bawah garis pemisah dan menampilkan nominal sisa.
- **Rincian Sisa di Form Cicilan:** Sebelum mengisi nominal, form menampilkan `Sisa Bunga` dan `Sisa Pokok`; setelah nominal diisi muncul porsi `Ke Bunga` / `Ke Pokok` dan `Sisa setelah bayar`.
- **Rincian di Form Pinjaman Baru:** Kartu ringkasan menampilkan bunga (persen + nominal), `Total Kembali`, dan `Jatuh Tempo` lengkap dengan hitungan hari (`7 hari lagi` / `telat 2 hari`).
- **Tanggal Cicilan Benar:** Field tanggal di form cicilan berlabel `Tanggal Bayar`, bukan lagi `Tanggal Pinjam`.

## [v0.4.0] — 2026-12-30

- **Font Web di App:** Plus Jakarta Sans (teks) + JetBrains Mono (angka) dibundel di `res/font`, sama dengan web GoBack — tidak lagi pakai font sistem.
- **Ikon Seragam:** Semua ikon satu gaya stroke 24x24 di `PxIcons` (Plus, Edit, Trash, Search, Close, Refresh, Settings baru); `Icons.Filled.*` dihapus dari layar.
- **FAB Lebih Menonjol:** Tombol tambah dibesarkan ke 64dp dengan elevasi, cincin pemisah, dan animasi tekan; muncul/hilang dengan skala.
- **Animasi:** Kartu hutang pakai `animateItem()`, progress bar & chip beranimasi, transisi antar tab pakai `Crossfade`.
- **Ringkasan Interaktif:** Pil `Aktif` / `Telat` / `Segera` bisa ditekan untuk memfilter daftar.
- **Filter Baru:** `Telat` (lewat jatuh tempo) dan `Segera` (dalam rentang `due_soon_days`) dipisah.
- **Bahasa Mandarin Dihapus:** Tinggal `id` dan `en`.

## [v0.3.1] — 2026-12-30

- **Paritas dengan Web GoBack:** Form cicilan kini punya chip cepat `25%` · `50%` · `75%` · `Lunasi Semua`, plus baris `Sisa setelah bayar` — atau penanda `Hutang ini akan langsung ditandai LUNAS` kalau nominal menutup seluruh sisa.
- **Kartu Hutang Lebih Rapi:** Nominal dan tombol aksi dipisah baris supaya tidak berdesakan di layar sempit; tombol aksi rata kanan.
- **Ringkasan Persentase:** Progress bar di kartu ringkasan menampilkan persentase terbayar di sisi kanan.

## [v0.3.0] — 2026-12-30

- **Pemilih Tanggal:** Tanggal pinjam, jatuh tempo, dan tanggal cicilan kini dipilih lewat DatePicker Material 3 — tidak lagi diketik manual `YYYY-MM-DD`. Ada chip cepat `Hari ini`, `7 hari`, `14 hari`, `30 hari` untuk jatuh tempo.
- **Bunga Satu Baris:** Pilihan bunga disederhanakan jadi satu baris chip `Tanpa bunga` · `10%` · `20%` · `Lainnya` — dropdown dan toggle ganda dihapus. Istilah "Tulis sendiri" diganti "Lainnya".
- **Pilih Pelanggan:** Form tambah hutang menampilkan chip pelanggan yang sudah ada (mengirim `customer_id`), plus opsi `Pelanggan Baru`.
- **Ringkasan Total:** Baris `Total Kembali` (pokok + bunga) muncul otomatis sebelum tombol Simpan.
- **Alasan Tombol Mati:** Tombol Simpan kini menjelaskan kenapa belum aktif ("Nama peminjam belum diisi." / "Nominal pokok belum diisi.").
- **Sort Selalu Terlihat:** Tombol sort dipisah dari baris chip yang bisa di-scroll dan menampilkan arah urutan (`↑`/`↓`). Ukuran font kartu dinaikkan ke 12sp.

## [v0.2.0] — 2026-12-30

- **Rincian Alokasi Pembayaran:** Form cicilan kini menampilkan pembagian otomatis — bunga dilunasi lebih dulu, sisanya baru mengurangi pokok, sesuai aturan waterfall backend GoBack.
- **Sisa Bunga & Sisa Pokok:** Detail hutang menampilkan sisa bunga dan sisa pokok secara terpisah, dihitung dari rincian tiap cicilan.
- **Rincian per Cicilan:** Riwayat cicilan menampilkan porsi bunga dan porsi pokok untuk setiap pembayaran.

## [v0.1.1] — 2026-12-29

- **Dropdown Pilihan Bunga:** Tambah dropdown persentase bunga (`10%`, `20%`, dan `Tulis sendiri`) pada form tambah/ubah hutang.
- **Pemisah Ribuan Otomatis:** Input nominal pokok hutang dan nominal cicilan serta format Rupiah kini konsisten memakai pemisah titik (`.`) setiap 3 digit.

## [v0.1.0] — 2026-12-12

- **Inisialisasi Proyek PX-Ledger:** Fondasi aplikasi Android Kotlin + Jetpack Compose + Material 3 (`com.pratamax.pxledger`, `arm64-v8a`, R8 minify + shrink).
- **Integrasi GoBack v2 Full Online:** Klien REST API terhubung ke `https://goback.eu.cc` dengan autentikasi `Authorization: Bearer <token>` untuk login, dashboard, CRUD hutang, CRUD cicilan, pelanggan, pengaturan `due_soon_days`, dan ekspor CSV.
- **Identitas Visual PX Suite:** Logo 1:1 `PX LEDGER`, 4 tema live (`AMOLED`, `DARK`, `LIGHT`, `SYSTEM`), 3 bahasa live (`id`, `en`, `zh`), 120Hz/144Hz senyap, `PxIcons` inline, dan In-App GitHub Updater.
- **Dokumentasi & CI/CD:** Struktur `docs/` sesuai `px-standards` dan workflow tunggal `.github/workflows/build.yml`.