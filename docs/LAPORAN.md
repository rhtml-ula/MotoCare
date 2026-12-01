# Laporan UAS Mobile Programming

**MotoCare: Perancangan dan Pengembangan Aplikasi Pencatatan Riwayat Servis dan Pengingat Perawatan Sepeda Motor Berbasis Android**

Rahmatul Ula (230170108)

## 1. Deskripsi Aplikasi

MotoCare membantu pemilik sepeda motor mencatat riwayat servis, menyimpan data lebih dari satu motor, dan menerima pengingat perawatan berdasarkan tanggal dan/atau odometer. Setiap pengguna memiliki data sendiri (dipisahkan berdasarkan UID Firebase).

**Data utama:** Riwayat Servis (`ServiceRecord`).

## 2. Desain UI (alur layar)

```
Login <-> Registrasi
  |
MainActivity (BottomNavigationView)
  |- Beranda   : cuaca (API), ringkasan, pengingat terdekat
  |- Riwayat   : daftar + cari/filter/urut -> Detail Servis -> Form Servis
  |- Pengingat : daftar -> Form Pengingat
  |- Motor     : daftar -> Form Motor
  `- Profil    : tema, tes notifikasi, logout
```

_Tambahkan wireframe dan screenshot di bagian ini._

## 3. Struktur Data (ERD)

```mermaid
erDiagram
    USER ||--o{ MOTOR : memiliki
    MOTOR ||--o{ SERVICE_RECORD : memiliki
    MOTOR ||--o{ REMINDER : memiliki
    MOTOR {
        long id PK
        string userId
        string nama
        string plat
        int tahun
        int odometer
        string fotoPath
    }
    SERVICE_RECORD {
        long id PK
        string userId
        long motorId FK
        string jenis
        long tanggal
        int odometer
        long biaya
        string bengkel
        string catatan
        string fotoPath
    }
    REMINDER {
        long id PK
        string userId
        long motorId FK
        string jenis
        int intervalBulan
        int intervalKm
        long jatuhTempoTanggal
        int jatuhTempoKm
        boolean aktif
    }
```

Menghapus motor ikut menghapus servis dan pengingatnya (`ON DELETE CASCADE`).

## 4. Skenario Pengujian Manual

| # | Skenario | Hasil yang diharapkan |
|---|---|---|
| 1 | Daftar dengan email salah format | Pesan "Format email tidak valid" |
| 2 | Login dengan sandi salah | Snackbar "Email atau kata sandi salah" |
| 3 | Tutup lalu buka aplikasi setelah login | Langsung masuk ke Beranda |
| 4 | Tambah motor tanpa plat | Error validasi di kolom plat |
| 5 | Catat servis, putar layar saat mengisi | Isian tetap ada |
| 6 | Cari kata yang tidak ada | Tampil "Data tidak ditemukan" |
| 7 | Hapus servis | Dialog konfirmasi, lalu data hilang |
| 8 | Matikan internet, buka Beranda | Kartu cuaca error + tombol "Coba lagi", app tidak crash |
| 9 | Tolak izin notifikasi / lokasi | Aplikasi tetap berjalan, tampil info |
| 10 | Buat pengingat jatuh tempo kemarin, tekan "Tes notifikasi" | Notifikasi "Perawatan terlambat" |
| 11 | Catat servis jenis sama dengan pengingat berinterval | Jatuh tempo pengingat maju otomatis |
| 12 | Ganti tema Gelap di Profil | Seluruh tampilan berubah |

## 5. Checklist Fitur

Lihat tabel fitur pada `README.md`.

## 6. Link

- GitHub: _…_
- APK: _…_
- Video demo (3-5 menit): _…_
