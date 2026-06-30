Tugas 12 — Repository Pattern & WorkManager (Android Kotlin)

1. Identitas
- Nama: Andika Kurniawan Yulianto
- NIM: 452024611046

## 2. Deskripsi Aplikasi
Aplikasi Mars Photos yang menampilkan grid foto permukaan Mars. Data diambil dari API
(Retrofit) lalu di-cache ke database lokal (Room). Tampilan UI selalu membaca dari cache lokal
(single source of truth), sehingga foto tetap muncul walau sedang offline. Sinkronisasi data
terbaru dijalankan otomatis di background menggunakan WorkManager.

3. Implementasi Sesuai Ketentuan

a. Repository Pattern
- `data/MarsPhotosRepository.kt` memegang referensi ke `MarsPhotoDao` (Room) dan
  `MarsApiService` (Retrofit, lewat object `MarsApi`).
- `OverviewViewModel` **hanya** memanggil method milik `MarsPhotosRepository`
  (`repository.photos` dan `repository.refreshPhotos()`) — tidak ada akses langsung ke
  DAO atau Retrofit dari ViewModel.
 b. WorkManager Setup
- Dependency `androidx.work:work-runtime-ktx:2.9.0` ditambahkan di `app/build.gradle`.
- Kelas kustom `worker/RefreshDataWorker.kt` mengekstensi `CoroutineWorker` dan
  meng-override `doWork()` untuk memanggil `repository.refreshPhotos()`.

c. Constraints & Request
- `Constraints.Builder()` mewajibkan `NetworkType.UNMETERED` (Wi-Fi) **dan**
  `setRequiresCharging(true)`.
- `PeriodicWorkRequest` dijadwalkan otomatis setiap aplikasi dibuka
  (`MarsPhotosApplication.onCreate()` → `RefreshDataWorker.schedulePeriodicSync()`),
  diulang setiap 15 menit (batas minimum WorkManager).
- `OneTimeWorkRequest` bisa dipicu manual lewat tombol **"Sync Sekarang (WorkManager)"**
  di `MainActivity` → `RefreshDataWorker.triggerOneTimeSync()`.


 5. Screenshot
https://drive.google.com/file/d/1DmHblck2uM22ojpquRlxVmOK4Nczhggx/view?usp=sharing

 6. Logcat Capture (Bukti Worker Berhasil Dieksekusi)
_(Tempel screenshot Logcat di sini yang menampilkan baris log dari `RefreshDataWorker`
dengan status `Result.success()`. Contoh log yang akan muncul:)_

```
I/RefreshDataWorker: Worker berhasil sinkronisasi data Mars Photos. Result.success()
```

> Tips: Anda juga bisa menjalankan unit test instrumented yang sudah disediakan di
> `app/src/androidTest/java/.../worker/RefreshDataWorkerTest.kt` untuk memicu `doWork()`
> secara terkontrol dan melihat hasilnya langsung di Logcat.

7. Ulasan: Keuntungan Repository Pattern dengan Lebih dari Satu Sumber Data

Ketika aplikasi memiliki lebih dari satu sumber data — dalam kasus ini Room (lokal) dan
Retrofit (jaringan) — Repository Pattern memberi satu titik akses tunggal sehingga
ViewModel dan UI tidak perlu tahu dari mana data sebenarnya berasal. Logika "ambil dari
jaringan kalau ada koneksi, simpan ke database, lalu baca selalu dari database" cukup
ditulis sekali di dalam Repository, dan dipakai ulang baik oleh ViewModel saat pengguna
membuka aplikasi maupun oleh Worker saat sinkronisasi berjalan di background. Ini mencegah
duplikasi kode dan membuat aplikasi tetap bisa menampilkan data (dari cache) meski sedang
offline.

Selain itu, pemisahan ini membuat aplikasi lebih mudah diuji dan dikembangkan lebih jauh.
Repository bisa di-mock saat unit test ViewModel tanpa perlu memanggil API sungguhan atau
menyentuh database asli. Jika suatu saat sumber data berubah — misalnya API diganti, atau
ditambahkan sumber data ketiga seperti DataStore/SharedPreferences — perubahan hanya perlu
dilakukan di dalam kelas Repository, sementara ViewModel, Worker, dan UI tidak perlu disentuh
sama sekali.

8. Struktur Folder Penting
```
app/src/main/java/com/example/tugas12_repository/
├── MainActivity.kt
├── MarsPhotosApplication.kt
├── data/
│   ├── MarsPhoto.kt              (Entity Room + model JSON)
│   ├── MarsPhotoDao.kt           (DAO Room)
│   ├── MarsDatabase.kt           (Room Database)
│   ├── MarsApiService.kt         (Retrofit service)
│   └── MarsPhotosRepository.kt   (Repository Pattern)
├── worker/
│   └── RefreshDataWorker.kt      (CoroutineWorker + Constraints)
└── overview/
    ├── OverviewViewModel.kt
    ├── OverviewViewModelFactory.kt
    ├── PhotoGridAdapter.kt
    └── MarsApiStatus.kt
```
