# 0077_StudioBeats

## 1. Deskripsi Proyek
**StudioBeats** adalah aplikasi mobile Android untuk layanan penyewaan alat musik dan pemesanan (*booking*) studio musik berbasis Kotlin, 100% Jetpack Compose, dan arsitektur MVVM.

## 2. Teknologi & Arsitektur
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **Arsitektur & Navigasi:** MVVM, Navigation Compose
- **Networking & Storage:** Retrofit2, Gson, Jetpack DataStore, Internal Storage (`filesDir`), Coil

## 3. Fitur Utama
- Login & Register dengan JWT (Access Token & Refresh Token)
- Role-Based UI untuk **Admin** dan **Customer**
- 5 Modul CRUDS (Kategori, Alat Musik, Studio, Penyewaan Alat, Booking Studio)
- Manajemen Profil & Penyimpanan Foto Lokal (*Internal Storage*)

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi mobile StudioBeats yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 📅 Week 9 (30 November 2026)
- **Inisialisasi & Pondasi Arsitektur MVVM** ( `846610c` , `52d1966` ): Initial commit proyek Jetpack Compose, konfigurasi izin jaringan (`AndroidManifest.xml`), registrasi library (`Navigation Compose`, `Retrofit`, `DataStore`, `Coil`), serta pembuatan struktur paket MVVM (`data`, `viewmodel`, `navigation`, `ui`).

### 📅 Week 10 (15 Desember 2026)
- **Sistem Autentikasi & Penyimpanan Token Lokal** ( `65ccc95` , `75907a9` , `e33b856` ): Registrasi dependensi `Navigation Compose`, `Retrofit2`, `DataStore`, dan `Coil`, pembuatan `TokenManager` berbasis Jetpack DataStore, konfigurasi `RetrofitClient`, `AuthRepository`, `AuthViewModel`, serta tampilan `LoginScreen`, `RegisterScreen`, dan navigasi awal *Role-Based*.

### 📅 Week 11 (16 Desember 2026)
- **Navigasi Role-Based & Modul CRUDS Master Data** ( `a05709b` , `3719799` ): Implementasi `MasterModels`, endpoint master data pada `ApiService`, `MasterRepository`, `MasterViewModel` dengan 6 kategori standar beserta pemetaan jenis/merek alat dan validasi numerik ketat, `AdminDashboardScreen` (CRUDS Kategori, Alat Musik, dan Studio), `CustomerMainScreen` (katalog, pencarian multi-kriteria, *FilterChip* kategori, dan dialog detail), serta integrasi penuh pada `AppNavigation`.

### 📅 Week 12
- **Modul CRUDS Transaksi Sewa Alat & Booking Studio** *(Planned)*: Pembuatan halaman detail, form pemesanan dengan kalkulasi harga otomatis, riwayat transaksi Customer, serta kelola status pesanan Admin.

### 📅 Week 13
- **Integrasi Penuh Retrofit & Auto-Refresh Token** *(Planned)*: Penambahan OkHttp Interceptor/Authenticator untuk pembaruan Access Token otomatis dan penanganan state Loading/Error pada ViewModel.

### 📅 Week 14
- **Manajemen Profil & Local File Storage** *(Planned)*: Implementasi pemilihan foto profil dari galeri, penyimpanan salinan gambar ke *Internal Storage* (`filesDir`), dan pembacaan ulang gambar lokal.

### 📅 Week 15
- **Validasi Form & Dialog Konfirmasi** *(Planned)*: Penambahan validasi input lengkap serta dialog konfirmasi sebelum penghapusan data atau pembatalan pesanan.

### 📅 Week 16
- **Pengujian End-to-End, Audit SRS & Finalisasi** *(Planned)*: Pengujian menyeluruh di emulator, pengecekan kesesuaian terhadap dokumen SRS, dan finalisasi `README.md`.
