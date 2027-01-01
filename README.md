# PortfoBalance
**Aplikasi Manajemen Portofolio Multi-Aset dan Perencanaan Rebalancing**

Proyek Tugas Akhir Mata Kuliah Pengembangan Aplikasi Mobile (2026) — Program Studi Teknologi Informasi, Universitas Muhammadiyah Yogyakarta (UMY).

- **Nama:** Muhammad Daffa Azakki
- **NIM:** 20240140071
- **Tema:** Keuangan
- **API Repository:** [0071_API_PortfoBalance](https://github.com/MuhammadDaffaAzakki/0071_API_PortfoBalance)

---

## 1. Deskripsi Singkat
PortfoBalance adalah aplikasi mobile Android berbasis **100% Jetpack Compose** dan arsitektur **MVVM** yang membantu investor ritel mencatat kepemilikan aset investasi lintas platform sekuritas secara terpusat serta menghitung selisih (*gap*) dan saran *rebalancing* portofolio secara mandiri.

## 2. Teknologi yang Digunakan
- **Bahasa & UI:** Kotlin, 100% Jetpack Compose, Material Design 3
- **Arsitektur & Navigasi:** MVVM (Model-View-ViewModel), Navigation Compose
- **Jaringan & API:** Retrofit, Gson Converter, OkHttp Interceptor & Authenticator (Auto-Refresh Token)
- **Keamanan:** AndroidX Security Crypto (penyimpanan Access Token & Refresh Token JWT terenkripsi)
- **Backend & Database:** REST API (JWT & RBAC) + PostgreSQL (Cloud)
- **External API:** Frankfurter API (kurs nilai tukar USD ke IDR)

## 3. Cara Menjalankan Aplikasi
1. Clone repositori ini:
   ```bash
   git clone https://github.com/MuhammadDaffaAzakki/0071_PortfoBalance.git
   ```
2. Buka folder proyek menggunakan **Android Studio**.
3. Tunggu proses **Gradle Sync** selesai hingga seluruh *dependencies* terunduh.
4. Pastikan server backend **`0071_API_PortfoBalance`** berjalan di port `3000`, lalu jalankan aplikasi pada emulator Android (minimal Android 8.0 / API 26) atau perangkat fisik.

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **PortfoBalance** yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 🗓️ Minggu 1 — Pertemuan 9 (24 November 2026 - 25 November 2026)
- **Inisialisasi & Setup Lingkungan** ( `ae120be`, `944b401`, `32f78c1` ): Initial commit repositori, inisialisasi proyek Android Jetpack Compose, penambahan izin jaringan internet (`INTERNET`), serta registrasi *dependencies* MVVM (`lifecycle-viewmodel-compose`), `navigation-compose`, Retrofit, dan `security-crypto`.

### 🗓️ Minggu 2 — Pertemuan 10 (25 November 2026)
- **Arsitektur MVVM & Navigasi** ( `704aaa2` ): Pembuatan struktur *package* MVVM (`data`, `repository`, `ui`, `viewmodel`) serta kerangka rute navigasi layar menggunakan `Navigation Compose`.
- **Komponen UI Global Reusable** ( `7cace82` ): Pembuatan komponen antarmuka standar yang dapat digunakan ulang di berbagai layar (`AppSearchBar`, `LoadingIndicator`, `EmptyState`, `ErrorView`, dan `ConfirmDeleteDialog`).
- **Layar Autentikasi (Login & Register)** ( `f0a1f5b` ): Pembuatan halaman `LoginScreen` dan `RegisterScreen` beserta validasi input form dasar dan integrasi perpindahan rute navigasi.

### 🗓️ Minggu 3 — Pertemuan 11 (2 Desember 2026)
- **Model Autentikasi, Penyimpanan Token & Klien Retrofit** ( `433e282` ): Pembuatan DTO autentikasi (`AuthModels.kt`), penyimpanan sesi dan token JWT terenkripsi menggunakan `EncryptedSharedPreferences` (`TokenManager.kt`), konfigurasi antarmuka `ApiService` serta klien HTTP `RetrofitClient`, dan izin *cleartext traffic* pada `AndroidManifest.xml`.
- **Repository & ViewModel Autentikasi** ( `686ccab` ): Implementasi `AuthRepository` untuk pemanggilan endpoint `/api/auth/login` dan `/api/auth/register` beserta parsing pesan galat JSON dari server, serta `AuthViewModel` untuk mengelola *state* pemuatan (*loading*) dan status sesi pengguna.
- **Integrasi UI Autentikasi dengan REST API** ( `bf46029` ): Menghubungkan `LoginScreen`, `RegisterScreen`, dan `AppNavigation` dengan `AuthViewModel` sehingga proses registrasi, login, pengalihan rute berdasarkan peran (`INVESTOR`/`ADMIN`), dan *logout* terhubung langsung ke backend PostgreSQL.

### 🗓️ Minggu 4 — Pertemuan 12 (9 Desember 2026)
- **Refresh Token, Logout Server & Auto-Refresh OkHttp** ( `2d16df6` ): Pembaruan `TokenManager` terenkripsi untuk menyimpan pasangan *Access Token* dan *Refresh Token*, pencabutan sesi saat *logout* (`/api/auth/logout`), serta penambahan OkHttp `Authenticator` pada `RetrofitClient` untuk memperbarui *Access Token* otomatis saat menerima respons `401`.
- **Model DTO & Endpoint API Wallets** ( `1df6df2` ): Pembuatan model `WalletDto`, `WalletRequest`, serta pendaftaran *endpoint* CRUDS `/api/wallets` (`GET`, `POST`, `PUT`, `DELETE`) pada `ApiService`.
- **Lapisan Repository & ViewModel Wallets** ( `44a3edc` ): Implementasi `WalletRepository` dan `WalletViewModel` dengan manajemen *state* MVVM, pencarian *debounce* 300 ms (`REQ-22`), serta filter mata uang (`IDR`/`USD`).
- **Antarmuka CRUDS Dompet Sekuritas** ( `c83f934` ): Pembuatan layar 100% Jetpack Compose `WalletsScreen` yang mencakup kartu ringkasan saldo, kolom pencarian, daftar dompet, dialog detail, form tambah/ubah dengan validasi, serta dialog konfirmasi hapus (`REQ-16`–`REQ-23`).
- **Integrasi Navigasi & Dashboard Investor** ( `862daf6` ): Penghubungan rute `Screen.Wallets` ke `WalletsScreen` pada `AppNavigation` beserta pintasan akses dari Dashboard Investor.

### 🗓️ Minggu 5 — Pertemuan 13 (16 Desember 2026)
- **Konfigurasi Koneksi Lokal ADB Reverse** ( `3d910bd` ): Penyesuaian `BASE_URL` pada `RetrofitClient` menjadi `http://localhost:3000/api/` untuk mempermudah pengujian perangkat fisik maupun emulator melalui `adb reverse`.
- **Model DTO & Endpoint API Master Aset dan Transaksi** ( `63554bc` ): Pembuatan model `AssetCategoryDto`, `MasterAssetDto` (mendukung pemisahan aset global dan kustom via `createdBy`), `TransactionDto`, `TransactionRequest`, serta `HoldingDto`, disertai pendaftaran endpoint `/api/asset-categories`, `/api/master-assets`, dan `/api/transactions` pada `ApiService`.
- **Lapisan Repository & ViewModel Aset dan Transaksi** ( `6a5bff2` ): Implementasi `AssetRepository`, `AssetViewModel`, `TransactionRepository`, dan `TransactionViewModel` dengan pencarian *debounce* 300 ms, filter multi-kriteria (mata uang, kategori, jenis transaksi, dompet), serta pembuatan instrumen kustom secara cepat (*quick-add*).
- **Antarmuka Katalog Hybrid Master Aset (`AssetsScreen`)** ( `a55a6fb` ): Pembuatan layar `AssetsScreen` berbasis RBAC—`ADMIN` mengelola kategori dan katalog aset global sistem, sementara `INVESTOR` menelusuri katalog global serta mengelola instrumen kustom pribadinya.
- **Antarmuka Transaksi, Portofolio & Katalog Hybrid Investor (`TransactionsScreen`)** ( `3a62a82`, `de2ca73`, `a6d09d2` ): Pembuatan layar `TransactionsScreen` dengan dua tab (*Riwayat* dan *Kepemilikan*), form pencatatan transaksi (`BUY`, `SELL`, `DIVIDEND`) dilengkapi Material 3 `DatePickerDialog`, pintasan tambah instrumen kustom dengan harga pasar opsional, serta *fallback* valuasi acuan modal pada portofolio kepemilikan.
- **Dokumentasi Progress Minggu 5** ( `e129f34` ): Pembaruan catatan linimasa pengembangan Minggu ke-5 pada `README.md`.

### 🗓️ Minggu 6 — Pertemuan 14 (23 Desember 2026)
- **Model DTO, Repository, ViewModel & Endpoint API Minggu 6** ( `fb26b2f` ): Pembuatan model `RebalancingModels.kt` dan model *Watchlist*, lapisan `RebalancingRepository.kt`, `WatchlistRepository.kt`, `RebalancingViewModel.kt`, serta `WatchlistViewModel.kt`, disertai pembaruan `ApiService.kt` untuk *endpoint* `/api/rebalancing` dan `/api/watchlists`.
- **Rebalancing Engine & Target Alokasi (`RebalancingScreen.kt`)** ( `fb26b2f` ): Implementasi layar yang menampilkan total nilai portofolio (`IDR`), kurs konversi `USD`–`IDR`, serta rekomendasi aksi per kategori (`BELI`, `JUAL`, `TAHAN`), dilengkapi dialog pengaturan target alokasi dengan indikator *live* total persentase (`XX% / 100%`) dan validasi *drift*.
- **Watchlist Aset (`WatchlistScreen.kt`)** ( `fb26b2f` ): Implementasi layar pantauan instrumen dengan pencarian *debounce* 300 ms, kartu daftar pantauan (target harga beli, harga pasar terkini, dan catatan), serta dialog tambah/ubah *watchlist* dengan dropdown instrumen dan penanganan galat duplikat (`409 Conflict`).
- **Integrasi Navigasi & Dashboard Investor** ( `fb26b2f` ): Penambahan rute navigasi `Screen.Rebalancing` dan `Screen.Watchlist` pada `AppNavigation.kt` serta tombol akses cepat pada Dashboard Investor.

### 🗓️ Minggu 7 — Tema Emerald Fintech, Audit SRS v1.0 & Perbaikan Konektivitas (1 Januari 2027)
- **Upgrade Dashboard & Donut Chart Rebalancing** ( `5afcf7f` ): Pembaruan ringkasan *dashboard*, *donut chart* pada layar *rebalancing*, serta *polish UI*.
- **Penyelarasan Kepatuhan SRS v1.0** ( `c2af181` ): Perapihan format input, *null-safety* DTO, RBAC di sisi UI, dan pembaruan teks bantuan v1.0.
- **Error Dialog Aset & Format Mata Uang Watchlist** ( `e97c6e7` ): Peningkatan penanganan *error* dialog aset dan format mata uang `USD`/`IDR` pada *watchlist*.
- **Tema Emerald Fintech & Konektivitas Emulator** ( `25d65ae` ): Penerapan tema **Emerald Fintech**, *redesign* Dashboard Investor, dan perbaikan konektivitas emulator ke backend.
- **Konfigurasi Jaringan `RetrofitClient`** ( `6eb6f83` ): Penyesuaian konfigurasi `localhost` untuk `adb reverse` pada `RetrofitClient`.
