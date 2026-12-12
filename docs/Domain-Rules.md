# Aturan Domain (Domain Rules) — PX-Ledger

Seluruh aturan di bawah ini diverifikasi langsung terhadap backend GoBack v2 (`backend/models.rs`, `backend/handlers.rs`) dan kode klien `PX-Ledger`.

## 1. Autentikasi & Sesi

- Login memanggil `POST /api/auth/login` dengan `username` dan `password`.
- Backend menerapkan rate limit login per IP (`10` percobaan dalam jendela `300` detik).
- Token sesi ditandatangani HMAC-SHA256 (`<username>.<exp>.<hex_sig>`).
- Jika respons API mana pun mengembalikan HTTP `401`, `PX-Ledger` menghapus `sessionToken` lokal dan mengembalikan pengguna ke `LoginScreen`.

## 2. Hutang & Perhitungan Status Jatuh Tempo

- Jenis tambahan (`interest_type`) yang didukung backend: `"none"` atau `"flat_percentage"` dengan `interest_rate` (desimal persen).
- Nominal pokok (`principal_amount`) wajib bilangan bulat positif (`> 0`).
- Status hutang dari server adalah `"active"` atau `"paid"`.
- Klasifikasi badge jatuh tempo di `Formatters.dueBadge`:
  - `status == "paid"` → `PAID` (`Lunas`).
  - `due_date == null` → `NONE` (`Tanpa tempo`).
  - `diff < 0` → `OVERDUE` (`Telat N hr`).
  - `diff == 0` → `OVERDUE` (`Hari ini`).
  - `1 <= diff <= due_soon_days` → `SOON` (`N hr lagi`).
  - `diff > due_soon_days` → `NORMAL` (tanggal terformat).
- Filter `Mendesak` (`DebtFilter.URGENT`) hanya menampilkan hutang berstatus aktif yang memiliki `due_date` dengan selisih `<= due_soon_days`.

## 3. Cicilan (Pembayaran)

- Metode pembayaran (`payment_method`): `"cash"` atau `"bank_transfer"`.
- Pelunasan penuh mengirim `pay_full = true` tanpa mengisi `amount`; pembayaran sebagian mengirim `amount > 0` dengan `pay_full = false`.
- Menghapus cicilan (`DELETE /api/payments/:id`) atau menghapus hutang (`DELETE /api/debts/:id`) wajib melalui dialog konfirmasi.

## 4. Normalisasi Nomor & Tautan WhatsApp

- `Formatters.normalizeIdPhone` membuang seluruh karakter non-digit, mengubah awalan `0` menjadi `62`, dan menambahkan awalan `62` jika dimulai dengan `8`.
- Tombol tagih WhatsApp hanya tampil jika `customer_phone` tidak kosong dan membuka `https://wa.me/<phone>?text=<encoded_message>`.

## 5. Pengaturan & Ekspor

- Ambang `due_soon_days` dibatasi pada rentang `1..90` hari saat dikirim ke `PUT /api/settings`.
- Ekspor CSV memanggil `GET /api/export.csv` (UTF-8 dengan BOM) dan menyimpannya sementara di `cacheDir/exports/goback-catatan-hutang.csv`.
