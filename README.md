# 0077_StudioBeats

## 1. Deskripsi Proyek
StudioBeats adalah aplikasi mobile Android untuk layanan penyewaan alat musik dan pemesanan (booking) studio musik berbasis Kotlin, 100% Jetpack Compose, dan arsitektur MVVM.

## 2. Teknologi & Arsitektur
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Arsitektur & Navigasi:** MVVM, Navigation Compose
- **Networking & Storage:** Retrofit2, Gson, Jetpack DataStore, Internal Storage (`filesDir`), Coil

## 3. Fitur Utama
- Login & Register dengan JWT (Access Token & Refresh Token)
- Role-Based UI untuk Admin dan Customer
- 5 Modul CRUDS (Kategori, Alat Musik, Studio, Penyewaan Alat, Booking Studio)
- Manajemen Profil, Ringkasan Transaksi & Penyimpanan Foto Lokal (Internal Storage)

## 4. Progress Mingguan (Weekly Progress)
Berikut adalah linimasa pengembangan aplikasi mobile StudioBeats yang direkonstruksi secara riil berdasarkan riwayat git commit:

- **📅 Week 9 (30 November 2026)**
  - **Inisialisasi & Pondasi Arsitektur MVVM** (`846610c`, `52d1966`): Initial commit proyek Jetpack Compose, konfigurasi izin jaringan (`AndroidManifest.xml`), registrasi library (Navigation Compose, Retrofit, DataStore, Coil), serta pembuatan struktur paket MVVM (`data`, `viewmodel`, `navigation`, `ui`).
- **📅 Week 10 (15 Desember 2026)**
  - **Sistem Autentikasi & Penyimpanan Token Lokal** (`65ccc95`, `75907a9`, `e33b856`): Registrasi dependensi Navigation Compose, Retrofit2, DataStore, dan Coil, pembuatan `TokenManager` berbasis Jetpack DataStore, konfigurasi `RetrofitClient`, `AuthRepository`, `AuthViewModel`, serta tampilan `LoginScreen`, `RegisterScreen`, dan navigasi awal Role-Based.
- **📅 Week 11 (16 Desember 2026)**
  - **Navigasi Role-Based & Modul CRUDS Master Data** (`a05709b`, `3719799`, `eeb4379`, `39e051d`): Implementasi `MasterModels`, endpoint master data pada `ApiService`, `MasterRepository`, `MasterViewModel` dengan 6 kategori standar beserta pemetaan jenis/merek alat dan validasi numerik ketat, `AdminDashboardScreen` (CRUDS Kategori, Alat Musik, dan Studio), `CustomerMainScreen` (katalog, pencarian multi-kriteria, FilterChip kategori, dan dialog detail), pembaruan preset 6 kategori dan model merek alat musik, pembaruan dokumentasi Week 11, serta integrasi penuh pada `AppNavigation`.
- **📅 Week 12 (20 Desember 2026)**
  - **Modul CRUDS Transaksi Sewa Alat & Booking Studio** (`e472632`, `ea4bc3b`, `5979900`, `b3c38d6`, `c3b3022`, `8c4f9b7`, `4a066f1`): Penambahan DTO dan request model transaksi penyewaan alat serta booking studio (`TransactionModels`), implementasi `TransactionViewModel` dan UI state untuk sewa alat dan booking studio, pembuatan `TransactionRepository`, implementasi fitur sewa alat, booking studio, dan riwayat transaksi pada `CustomerMainScreen`, integrasi `TransactionViewModel` pada `AppNavigation` beserta pembersihan data transaksi saat logout, penambahan endpoint `/api/rentals` dan `/api/bookings` pada `ApiService` serta pembaruan tipe response `ApiResponse`, dan penambahan pengelolaan transaksi sewa alat serta booking studio pada `AdminDashboardScreen`.
- **📅 Week 13 (20 Desember 2026)**
  - **Integrasi Penuh Retrofit & Auto-Refresh Token** (`ee679bd`, `a81524e`, `6c24f7a`, `045a8d5`, `bbe705b`, `4d7f181`, `6b8200d`, `fd232bc`, `e669473`): Penambahan method `updateTokens` pada `TokenManager`, penggunaan `NetworkErrorParser` pada `TransactionRepository`, refaktor `TransactionViewModel` dengan pembatalan job dan state submission, implementasi `AuthInterceptor` untuk autentikasi bearer token, penambahan `NetworkErrorParser`, penambahan model `RefreshTokenRequest` dan `RefreshTokenData`, pembuatan `SessionManager` untuk event kedaluwarsa sesi, implementasi `TokenAuthenticator` untuk pembaruan Access Token otomatis, serta revisi dokumentasi Week 13.
- **📅 Week 14 (21 Desember 2026)**
  - **Manajemen Profil, Ringkasan Transaksi & Local File Storage** (`a60f848`): Pembaruan `TokenManager`, penambahan `ProfilePhotoStorage` (pemilihan foto lewat Photo Picker, kompresi JPEG, serta penyimpanan/pembacaan/penghapusan foto lokal per akun di `filesDir`), penambahan `ProfileModels`, endpoint profil pada `ApiService`, `ProfileRepository`, `ProfileViewModel`, layar `ProfileScreen` (edit nama/email, ubah password, ringkasan transaksi, dan 5 riwayat terbaru), serta integrasi rute `"profile"` pada `AppNavigation`, `AdminDashboardScreen`, dan `CustomerMainScreen`.
- **📅 Week 15**
  - **Validasi Form & Dialog Konfirmasi (Planned):** Penambahan validasi input lengkap serta dialog konfirmasi sebelum penghapusan data atau pembatalan pesanan.
- **📅 Week 16**
  - **Pengujian End-to-End, Audit SRS & Finalisasi (Planned):** Pengujian menyeluruh di emulator, pengecekan kesesuaian terhadap dokumen SRS, dan finalisasi `README.md`.
