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
| UI | Jetpack Compose (Material 3) |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM (Screen, ViewModel, Repository, API Service) |
| Networking | Retrofit, JSON |
| Backend | REST API: [framework TBD] |
| Database | MySQL |
| Autentikasi | JWT (access token dan refresh token) |
| File lokal | Ekspor CSV dan foto struk |

## Role
| Role | Hak akses |
|---|---|
| User | Kelola dompet, kategori, transaksi, budget, dan target tabungan milik sendiri |
| Admin | Kelola kategori default, lihat daftar user, nonaktifkan user |

## Entitas Data
User, Wallet, Category, Transaction, Budget, SavingGoal

## Status Fitur
Legenda: ✅ selesai, 🚧 dikerjakan, ⬜ belum

| Fitur | Status |
|---|---|
| Autentikasi (register, login, refresh token) | ⬜ |
| Dompet (CRUDS) | ⬜ |
| Kategori (CRUDS) | ⬜ |
| Transaksi (CRUDS) | ⬜ |
| Budget (CRUDS) | ⬜ |
| Target Tabungan (CRUDS) | ⬜ |
| Dashboard ringkasan | ⬜ |
| Ekspor laporan CSV | ⬜ |
| Foto struk (file lokal) | ⬜ |
| Fitur admin | ⬜ |

## Dokumen
| Dokumen | Status |
|---|---|
| SRS Bab 1: Introduction | ✅ |
| SRS Bab 2: Overall Description | ⬜ |
| SRS Bab 3: System Features | ⬜ |
| SRS Bab 4 sampai 6 dan Appendix | ⬜ |
| ERD dan skema database | ⬜ |

## Progres Mingguan

### Minggu 1 (4 - 25 november)
- Mencari dan menentukan judul project: **DuitKu**, aplikasi pencatat keuangan pribadi (tema Keuangan).
- Menentukan role (User dan Admin), entitas data, dan 5 fitur CRUDS.
- Menentukan ruang lingkup: pencatatan manual, setoran tabungan hanya menambah nilai `terkumpul`.
- Menyusun SRS Bab 1 (Introduction): tujuan, konvensi dokumen, target pembaca, ruang lingkup, referensi, dan singkatan.

### Minggu 2
- *(belum diisi)*

## Struktur Folder
```
com.nama.duitku
├── data
│   ├── remote
│   ├── local
│   └── repository
├── domain/model
├── ui
├── navigation
└── MainActivity.kt
```

## Cara Menjalankan
1. Jalankan backend dan import database MySQL. *(TBD)*
2. Atur `BASE_URL` pada aplikasi Android. *(TBD)*
3. Buka project di Android Studio, lalu Run.
