# NOTE.md - Perancangan Fitur Login Session & Database Lokal

Dokumen ini berisi perancangan arsitektur dan rencana implementasi **Sesi Login** serta **Database Lokal (Room Database)** untuk aplikasi Android **Yakult Stock**, disesuaikan secara presisi dengan sistem **Jetpack Compose (Material 3)**.

---

## 1. Tujuan & Ruang Lingkup
- **Sesi Login**: Autentikasi pengguna menggunakan penyimpanan lokal (*SharedPreferences* / *DataStore*).
- **Database Lokal**: Menyimpan data riwayat penerimaan stok secara persisten menggunakan **Room Database** sehingga data yang ditambahkan melalui form *Tambah Penerimaan* tersimpan dan langsung muncul di halaman *Beranda* dan *Riwayat*.

---

## 2. Perancangan Database (Room Database)

### A. Entitas (Entities)
1. **`UserEntity` (Tabel `users`)**:
   - `id` (Long, Primary Key, AutoGenerate)
   - `email` (String)
   - `password` (String)
   - `name` (String)

2. **`ReceiptEntity` (Tabel `receipts`)**:
   - `id` (Long, Primary Key, AutoGenerate)
   - `date` (String) - Contoh: "10 Oktober 2026"
   - `original` (Int) - Jumlah botol Yakult Original
   - `mangga` (Int) - Jumlah botol Yakult Mangga
   - `lessSugar` (Int) - Jumlah botol Yakult Less Sugar
   - `strawberry` (Int) - Jumlah botol Yakult Strawberry
   - `totalBottles` (Int) - Total keseluruhan botol

### B. Data Access Objects (DAOs)
- **`UserDao`**:
  - `getByEmail(email: String): UserEntity?`
  - `insert(user: UserEntity)`
- **`ReceiptDao`**:
  - `getAllReceipts(): Flow<List<ReceiptEntity>>`
  - `insert(receipt: ReceiptEntity)`
  - `getTotalBottlesSum(): Flow<Int?>`
  - `getReceiptCount(): Flow<Int?>`

### C. Repository & ViewModel
- **`YakultRepository`**: Menjembatani Room Database dengan aplikasi.
- **`YakultViewModel`**: Menyediakan `StateFlow` agar UI Compose (`DashboardScreen`, `RiwayatPenerimaanScreen`, `TambahPenerimaanScreen`) dapat bereaksi secara *reaktif* terhadap perubahan data di database.

---

## 3. Perancangan Sesi Login (Authentication)

### A. Komponen UI
- **`LoginScreen.kt`**: Form login dengan warna tema Yakult (`#DC2626`), input email & password, tombol masuk, dan informasi akun demo (`lady@yakult.co.id` / `123456`).
- **`SessionManager.kt`**: Pengelola status login di *SharedPreferences*.

### B. Alur Navigasi
1. **Startup (`SplashActivity.kt`)**: Cek `SessionManager.isLoggedIn()` $\rightarrow$ Jika true ke `MainActivity`, jika false ke `LoginActivity`.
2. **Login Success**: Simpan sesi $\rightarrow$ Buka `MainActivity` $\rightarrow$ `finish()`.
3. **Logout (`BantuanScreen.kt`)**: Hapus sesi $\rightarrow$ Buka `LoginActivity` $\rightarrow$ `finish()`.

---

## 4. Rencana Implementasi Bertahap
- [ ] **Langkah 1**: Tambahkan dependensi Room di `libs.versions.toml` dan `app/build.gradle.kts`.
- [ ] **Langkah 2**: Buat Entitas (`UserEntity`, `ReceiptEntity`), DAO, dan `YakultDatabase`.
- [ ] **Langkah 3**: Buat `SessionManager` untuk sesi login.
- [ ] **Langkah 4**: Buat `LoginScreen` dan `LoginActivity`.
- [ ] **Langkah 5**: Hubungkan `DashboardScreen` dan `RiwayatPenerimaanScreen` dengan Room Database via `ViewModel`.
- [ ] **Langkah 6**: Update `TambahPenerimaanScreen` untuk menyimpan data ke database Room.
- [ ] **Langkah 7**: Tambahkan tombol Logout di `BantuanScreen`.
- [ ] **Langkah 8**: Verifikasi build dan pengujian penuh.
