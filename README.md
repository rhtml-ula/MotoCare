# MotoCare

**MotoCare: Perancangan dan Pengembangan Aplikasi Pencatatan Riwayat Servis dan Pengingat Perawatan Sepeda Motor Berbasis Android**

| | |
|---|---|
| Nama | Rahmatul Ula |
| NIM | 230170108 |
| Mata Kuliah | Mobile Programming (UAS berbasis proyek) |
| Platform | Android (Kotlin, Android Studio) |

Aplikasi untuk mencatat riwayat servis motor, mengelola beberapa motor, dan mengingatkan jadwal perawatan (berdasarkan tanggal dan/atau jarak tempuh) lewat notifikasi.

| Link | URL |
|---|---|
| GitHub | _isi link repository_ |
| Download APK | _isi link GitHub Releases_ |

## Fitur (sesuai checklist soal)

| # | Fitur wajib | Implementasi |
|---|---|---|
| 1 | Autentikasi | Firebase Authentication (email + sandi): registrasi, login, **sesi tersimpan**, logout, lupa sandi, pesan error jelas |
| 2 | CRUD data utama | **Riwayat Servis** (jenis, tanggal, odometer, biaya, bengkel, catatan, foto = 7 atribut) + Motor + Pengingat. Room (SQLite), RecyclerView, hapus dengan dialog konfirmasi |
| 3 | Pencarian/filter | SearchView realtime, filter per motor, 4 opsi urutan, pesan "Data tidak ditemukan" |
| 4 | Detail & navigasi | 5 tab BottomNavigationView + Detail Servis + 3 form (servis, motor, pengingat); data aman saat layar diputar |
| 5 | Integrasi (lebih dari 1) | Notifikasi lokal terjadwal (WorkManager), Kamera/Galeri, API eksternal cuaca (Retrofit, Open-Meteo), Lokasi. Semua izin diminta saat runtime dan app tetap normal jika ditolak |
| 6 | UI/UX | Material 3, ConstraintLayout, dp/sp, loading/empty/error state, semua teks di `strings.xml`, **mode gelap** |
| 7 | Validasi & stabilitas | Semua form tervalidasi, error jaringan ditangani dengan pesan jelas + tombol coba lagi |
| 8 | Deployment | Signed APK, GitHub Actions → GitHub Releases |

Bonus: mode gelap, lebih dari satu integrasi, notifikasi terjadwal, data lokal offline (Room), pengingat berulang otomatis setelah servis dicatat, unit test.

## Arsitektur (MVVM)

```
UI (Fragment/Activity + ViewBinding)
  -> ViewModel (MotoViewModel, AuthViewModel, WeatherViewModel)
     -> Repository (MotoRepository, AuthRepository, WeatherRepository)
        -> Room DAO  |  Firebase Auth  |  Retrofit (Open-Meteo)
```

Struktur paket: `data/local`, `data/remote`, `data/repository`, `viewmodel`, `ui/{auth,home,history,reminder,motor,profile,common}`, `util`, `worker`.

Struktur data (ERD) ada di `docs/LAPORAN.md`.

## Menjalankan di Android Studio

1. Buka folder proyek di **Android Studio** (Koala atau lebih baru, JDK 17), tunggu Gradle sync.
2. **Siapkan Firebase** (wajib untuk login):
   1. Buka <https://console.firebase.google.com> → *Add project*.
   2. *Add app* → Android, package name **`com.rahmatulula.motocare`**.
   3. Unduh `google-services.json`, taruh di folder **`app/`**.
   4. Menu *Build → Authentication → Sign-in method* → aktifkan **Email/Password**.
3. Jalankan di emulator atau HP (Android 8.0 / API 26 ke atas).

`google-services.json` sudah masuk `.gitignore`; jangan di-commit.

## Build signed APK

Buat keystore sekali saja (simpan baik-baik, **jangan di-commit**):

```bash
keytool -genkeypair -v -keystore motocare-release.jks -alias motocare \
  -keyalg RSA -keysize 2048 -validity 10000
```

Buat file `keystore.properties` di root proyek (sudah di-`.gitignore`):

```properties
storeFile=/path/lengkap/motocare-release.jks
storePassword=PASSWORD_ANDA
keyAlias=motocare
keyPassword=PASSWORD_ANDA
```

Lalu: `./gradlew assembleRelease` → hasil di `app/build/outputs/apk/release/app-release.apk`.
(Atau lewat Android Studio: *Build → Generate Signed Bundle / APK*.)

## Distribusi lewat GitHub Releases (otomatis)

Tambahkan **Secrets** di GitHub (*Settings → Secrets and variables → Actions*):

| Secret | Isi |
|---|---|
| `GOOGLE_SERVICES_JSON_BASE64` | `base64 -w0 app/google-services.json` |
| `KEYSTORE_BASE64` | `base64 -w0 motocare-release.jks` |
| `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | sesuai keystore |

Lalu buat rilis:

```bash
git tag v1.0.0
git push origin v1.0.0
```

Workflow `release.yml` akan membangun APK bertanda tangan dan melampirkannya di tab **Releases**. Link APK itulah yang dikumpulkan.

## Upload GitHub bertahap

Soal meminta riwayat commit bertahap. Skrip `git_bertahap.sh` membagi proyek menjadi 17 commit sesuai jadwal 4 minggu:

```bash
./git_bertahap.sh list     # lihat tahap
./git_bertahap.sh 1        # commit tahap 1 (lalu git push)
```

Contoh pelaksanaan: Minggu 1 → tahap 1-3 · Minggu 2 → 4-8 · Minggu 3 → 9-13 · Minggu 4 → 14-17.

Pertama kali:

```bash
git remote add origin https://github.com/USERNAME/MotoCare.git
./git_bertahap.sh 1 && git push -u origin main
```

Lakukan tahap berikutnya secara bertahap di hari yang berbeda agar riwayat commit mencerminkan proses pengerjaan.

## Pengujian

- Unit test: `./gradlew testDebugUnitTest` (logika status pengingat dan format).
- Uji manual: lihat daftar skenario di `docs/LAPORAN.md`.
