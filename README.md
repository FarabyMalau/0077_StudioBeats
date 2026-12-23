# 0077_StudioBeats

## 1. Deskripsi Proyek
StudioBeats adalah aplikasi mobile Android untuk layanan penyewaan alat musik dan pemesanan (booking) studio musik berbasis Kotlin, 100% Jetpack Compose, dan arsitektur MVVM.

## 2. Teknologi & Arsitektur
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Arsitektur & Navigasi:** MVVM, Navigation Compose
- **Networking & Storage:** Retrofit2, Gson, Jetpack DataStore, Internal Storage (`filesDir`), Coil
- **SDK:** `minSdk = 26` (Android 8.0 Oreo), `targetSdk = 35`

## 3. Fitur Utama
- Login & Register dengan JWT (Access Token & Refresh Token) dan validasi form *inline*
- Role-Based UI untuk Admin (Dashboard 5 tab) dan Customer (Bottom Navigation 5 menu: `Home`, `Alat Musik`, `Studio`, `Riwayat`, `Profil`)
- 5 Modul CRUDS (Kategori bebas, Alat Musik, Studio, Penyewaan Alat, Booking Studio)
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
  - **Manajemen Profil, Ringkasan Transaksi & Local File Storage** (`a60f848`, `fbf76a1`): Pembaruan `TokenManager`, penambahan `ProfilePhotoStorage` (pemilihan foto lewat Photo Picker, kompresi JPEG, serta penyimpanan/pembacaan/penghapusan foto lokal per akun di `filesDir`), penambahan `ProfileModels`, endpoint profil pada `ApiService`, `ProfileRepository`, `ProfileViewModel`, layar `ProfileScreen` (edit nama/email, ubah password, ringkasan transaksi, dan 5 riwayat terbaru), integrasi rute `"profile"` pada `AppNavigation`, `AdminDashboardScreen`, dan `CustomerMainScreen`, serta penyempurnaan detail pengelolaan profil dan penyimpanan lokal pada `README.md`.
- **📅 Week 15 (23 Desember 2026)**
  - **Validasi Form Inline, Dialog Konfirmasi & Stabilitas UX** (`4c38857`, `add3a1f`, `0126067`): Penambahan validasi inline (`isError` dan `supportingText`), pembatasan pencarian 100 karakter, dialog konfirmasi kedua untuk status akhir permanen (`Selesai`/`Dibatalkan`) serta penguncian status, dan dialog konfirmasi Logout pada `AdminDashboardScreen`; penambahan validasi inline form sewa alat, penahanan error server di dalam dialog sewa & booking, penyelarasan jam operasional studio (`08:00–22:00`), serta dialog konfirmasi Logout pada `CustomerMainScreen`; penambahan validasi inline pada dialog ubah profil & ubah password, tampilan error server di dalam dialog, guard penutupan dialog saat proses simpan, dan dialog konfirmasi hapus foto/Logout pada `ProfileScreen`.
- **📅 Week 16 (23 Desember 2026)**
  - **Audit SRS v1.1 & Finalisasi** (`904195e`, `34e37cf`, `0b1ee4e`, `fbdd618`, `944c3fe`): Penyesuaian `targetSdk = 35` dan pembersihan dependensi duplikat pada `app/build.gradle.kts`; penambahan validasi form *inline*, toggle tampil/sembunyikan password, dan `verticalScroll` pada `LoginScreen.kt` serta `RegisterScreen.kt` (`REQ-01`, `REQ-02`); pembukaan input kategori bebas `1–100` karakter dengan preset cepat dan validasi duplikat pada `MasterViewModel.kt` serta `AdminDashboardScreen.kt` (`REQ-08`, `REQ-10`); penambahan validasi jam mulai booking `08:00–22:00` pada `TransactionViewModel.kt`, penambahan tab `Home` (total 5 menu Bottom Navigation sesuai SRS 4.1) serta tombol `Hapus` berdialog konfirmasi untuk pesanan `Pending` pada `CustomerMainScreen.kt` (`REQ-26`, `REQ-31`); penyelarasan label tombol `"Pilih Foto Profil"` dan *cache-busting* Coil pada `ProfileScreen.kt` (`REQ-34`, `REQ-35`, Activity Diagram `B.3.5`); serta finalisasi `README.md`.
