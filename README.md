# DuitKu: Aplikasi Pencatat Keuangan Pribadi

Project Akhir Pengembangan Aplikasi Mobile 2026
Universitas Muhammadiyah Yogyakarta

| | |
|---|---|
| **Nama** | Zaky Ibnu Sofyan |
| **NIM** | 20240140206 |
| **Dosen Pengampu** | Haris Setyawan, S.T., M.Eng. |

## Deskripsi
DuitKu adalah aplikasi Android untuk mencatat pemasukan dan pengeluaran, mengatur budget bulanan per kategori, dan memantau target tabungan. Admin mengelola kategori default dan akun pengguna.

Seluruh data adalah pencatatan manual. Tidak ada koneksi ke rekening, e-wallet, atau pembayaran sungguhan. Setoran pada target tabungan hanya menambah nilai `terkumpul`.

## Teknologi
| Bagian | Teknologi |
|---|---|
| UI | Kotlin, Jetpack Compose (Material Design 3), Material Icons Extended |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM (View, ViewModel, Repository, API Service) |
| Networking | Retrofit, OkHttp (Interceptor & TokenAuthenticator), Gson |
| Penyimpanan Sesi | DataStore Preferences |
| Backend | REST API Node.js (v20+) & Express.js |
| Database | PostgreSQL (v15+) |
| Autentikasi | JWT (Access Token & Refresh Token) + `bcrypt` |
| File lokal | Ekspor, pratinjau, unduh, dan hapus laporan CSV (`context.filesDir`) |

## Role
| Role | Hak akses |
|---|---|
| User | Kelola dompet, kategori kustom, transaksi, anggaran, target tabungan, dan laporan CSV milik sendiri; baca kategori default |
| Admin | Lihat statistik sistem, kelola kategori default global (`user_id = NULL`), dan aktif/nonaktifkan akun pengguna |

## Entitas Data
`users`, `wallets`, `categories`, `transactions`, `budgets`, `savings_goals`

## Status Fitur
Legenda: ✅ selesai, 🚧 dikerjakan, ⬜ belum

| Fitur | Status |
|---|---|
| Autentikasi (register, login, auto-refresh token) | ✅ |
| Dompet (CRUDS) | ✅ |
| Kategori (CRUDS & proteksi kategori default) | ✅ |
| Transaksi atomik (CRUDS & saldo otomatis) | ✅ |
| Anggaran bulanan (CRUDS & indikator warna) | ✅ |
| Target tabungan (CRUDS & setor progres independen) | ✅ |
| Dasbor ringkasan | ✅ |
| Ekspor, pratinjau, unduh, & hapus laporan CSV | ✅ |
| Panel Admin (statistik, kategori default, kelola user) | ✅ |

## Dokumen
| Dokumen | Status |
|---|---|
| SRS Bab 1 sampai 6 dan Appendix A | ✅ |
| Use Case Diagram | ✅ |
| ERD dan Relasi Antar Tabel (RAT) | ✅ |
| Flow Diagram dan Activity Diagram per fitur | ✅ |
| Revisi SRS berdasarkan koreksi | ✅ |

## Progres Mingguan

Berikut adalah linimasa pengembangan proyek DuitKu (aplikasi mobile `DuitKu` dan backend `server`) yang direkonstruksi secara riil berdasarkan riwayat git commit:

### 🗓️ Minggu 1 (4 - 22 November 2026)
- **Inisiasi Proyek & Dokumentasi SRS Awal** (`a4db480`, `39827e0`): Initial commit repositori, penentuan judul **DuitKu** (tema Keuangan), penetapan role (User dan Admin), entitas data, 5 fitur CRUDS, serta penyusunan **SRS Bab 1–3** dan dokumentasi awal `README.md`.

### 🗓️ Minggu 2 (23 - 27 November 2026)
- **Penyelesaian SRS & Revisi Kebutuhan** (`d91ffa8`): Penyusunan **SRS Bab 4–6**, **Appendix A**, dan **Appendix B** (Use Case Diagram, ERD, RAT, Flow Diagram, dan Activity Diagram), serta revisi SRS terkait penambahan REQ refresh token, auto-login, dan penyesuaian database.

### 🗓️ Minggu 3 (28 November - 4 Desember 2026)
- **Revisi Diagram Pemodelan Sistem** (`312e201`, `a8e5c32`): Revisi ERD dan diagram pada **SRS Appendix B** sesuai masukan asisten, serta pembaruan status dokumen SRS menjadi selesai.

### 🗓️ Minggu 4 (10 Desember 2026) — Backend REST API (`server`)
- **Inisialisasi Server & Database PostgreSQL** (`3c46af6`, `adc12f3`, `0d4961b`, `fb3806c`): Setup awal Express.js, koneksi PostgreSQL, skema database, serta utilitas validasi UUID dan format tanggal (`YYYY-MM-DD`).
- **Autentikasi & Middleware JWT** (`ae44fcf`, `a693e50`, `25b171e`): Implementasi endpoint registrasi, login, refresh token, serta middleware verifikasi JWT dan otorisasi role `admin`.
- **Modul Dompet & Kategori** (`d4b59e2`, `54758ad`, `1cba03e`, `9b1f01b`, `48435ed`): Implementasi API CRUD dan validasi untuk `wallets` dan `categories` beserta proteksi token.
- **Modul Transaksi Atomik** (`3c23594`, `eeb530a`, `c980bf9`): Implementasi API CRUD `transactions` dengan validasi dan pembaruan saldo dompet otomatis.
- **Modul Anggaran & Target Tabungan** (`0bbea30`, `7705b87`, `ab6ccc3`, `2beff27`): Implementasi API CRUD dan rute untuk `budgets` dan `savings_goals`.
- **Modul Panel Admin & Integrasi Rute** (`bf56be5`, `89f4eb2`, `2f5b8a6`): Implementasi API CRUD kategori default global, pengelolaan status pengguna, dan penggabungan seluruh rute pada server.

### 🗓️ Minggu 5 (23 - 25 Desember 2026) — Fondasi Android, Autentikasi & Dasbor (`DuitKu`)
- **Inisialisasi Proyek & Konfigurasi Dependensi** (`6b50c80`, `50d0c31`, `c3011f2`, `f91e13a`, `9c78e8d`, `495d2c0`, `688f2b7`, `e31a456`): Initial commit Android, penambahan dependensi Retrofit/OkHttp/DataStore/Navigation Compose, resource string & dimensi inti, izin `INTERNET` dan `ACCESS_LOCAL_NETWORK`, serta konfigurasi tampilan transparan `MainActivity`.
- **Infrastruktur Sesi, Navigasi & Refaktorisasi** (`17281ef`, `a69536d`, `8f47605`, `6b3650f`, `8c7a3cb`): Implementasi pengelolaan sesi dan `DuitKuNavHost`, integrasi `SessionViewModel`, refaktorisasi struktur package MVVM, serta unit test untuk `TokenAuthenticator`.
- **Sistem Autentikasi & Tema DuitKu** (`19b97e9`, `8b76009`, `ce0c786`, `854c3cc`, `4eac29e`, `afe7f3d`): Pembuatan layar Login dan Register, `AuthViewModel`, routing berbasis role, palet warna tema DuitKu, dan resource autentikasi.
- **Dasbor Keuangan & Bottom Navigation Kustom** (`251c558`, `6efbbfb`, `eb1ab86`, `8c4cf90`, `90ed3c3`, `6116908`, `01c5822`, `e640f9d`): Implementasi `DashboardApiService`, `DashboardRepository`, `DashboardViewModel`, `DashboardScreen`, dan `UserBottomBar` kustom dengan tombol tambah di tengah.

### 🗓️ Minggu 6 (27 - 30 Desember 2026) — Fitur Lengkap Mobile, CSV & Penyempurnaan Backend
- **Logging & Validasi Saldo Backend (`server`)** (`2bc04ff`, `781eff6`): Penambahan middleware request logging (durasi dan status HTTP) serta penanganan kondisi saldo dompet tidak mencukupi saat pembaruan saldo transaksi.
- **Pengelolaan Transaksi** (`8435874`, `428578f`): Implementasi CRUD transaksi dengan integrasi API, repositori, navigasi layar, dan resource UI.
- **Anggaran & Target Tabungan** (`65f33e5`, `dc849c3`): Implementasi pengelolaan `budgets` dan `savings_goals` (API, repositori, ViewModel, navigasi, dan UI).
- **Dompet, Kategori & Profil Pengguna** (`ee7cada`, `1f113a9`): Implementasi pengelolaan `wallets`, `categories`, serta `ProfileScreen` dengan integrasi API dan navigasi.
- **Ekspor, Pratinjau & Hapus Laporan CSV** (`1fa4107`, `74c44f6`, `cbd7d85`): Implementasi `ReportFileRepository`, `ReportViewModel`, dan `ReportScreen` untuk ekspor, pratinjau tabel, dan penghapusan file CSV lokal.
- **Panel Admin Mobile** (`1356e42`, `d30746b`): Implementasi modul admin lengkap (API, repositori, `AdminViewModel`, navigasi, dan UI statistik, kategori default, kelola pengguna, serta profil admin).
- **Komponen Input Mata Uang & Tanggal** (`9b06749`): Penambahan `RupiahAmountField` dan `DatePickerField` serta integrasi format input rupiah dan pemilihan tanggal di seluruh form.
- **Sistem Desain & Refaktorisasi UI** (`9b06c98`): Penambahan `material-icons-extended`, komponen *design system* bersama (`DuitKuComponents.kt`), pembaruan tema warna & tipografi, serta penyelarasan antarmuka pada seluruh layar User dan Admin dengan prototipe.
- **Dokumentasi & Perapihan Akhir** (`c7763d1`, `e179cff`): Pembaruan `README.md` (progres mingguan, teknologi, status fitur, panduan menjalankan), penghapusan checkbox **Ingat saya** dan tombol **Lupa sandi?** pada `LoginScreen`, serta pembaruan `BASE_URL` API.

## Struktur Folder
```
DuitKu/app/src/main/java/com/example/duitku/
├── apiservice/          # Retrofit API services, ApiClient, AuthInterceptor, TokenAuthenticator
├── modeldata/           # Data class DTO request/response dan model sesi
├── repositori/          # Repository API, ReportFileRepository, dan SessionManager (DataStore)
├── ui/theme/            # Konfigurasi Material Design 3 (Color.kt, Theme.kt, Type.kt)
├── uicontroller/
│   ├── DuitKuNavHost.kt # Konfigurasi navigasi, UserBottomBar, dan AdminPanel
│   └── route/           # Definisi rute layar (Screen.kt)
├── view/                # Composable screens dan komponen UI reusable (DuitKuComponents.kt)
├── viewmodel/           # ViewModel dengan StateFlow<UiState>
├── DuitKuApplication.kt
└── MainActivity.kt
```

## Cara Menjalankan
1. **Backend (`server`):**
   - Siapkan database PostgreSQL dan jalankan skema database yang tersedia di folder `server`.
   - Atur environment variable (koneksi PostgreSQL, secret JWT, dan port).
   - Jalankan `npm install`, lalu jalankan server Express.js.
2. **Mobile (`DuitKu`):**
   - Sesuaikan `BASE_URL` pada `DuitKu/app/build.gradle.kts` dengan alamat IP/host backend yang aktif.
   - Buka folder `DuitKu` di Android Studio, lakukan **Sync Gradle**, lalu jalankan (**Run**) di emulator atau perangkat fisik.
