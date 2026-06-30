package com.example.tugas12_repository.data

import androidx.lifecycle.LiveData

/**
 * REPOSITORY PATTERN
 * ------------------
 * Kelas ini adalah satu-satunya "pintu masuk" data bagi ViewModel.
 * ViewModel TIDAK PERNAH mengakses MarsApiService atau MarsPhotoDao secara langsung,
 * melainkan selalu lewat MarsPhotosRepository.
 *
 * Keuntungan:
 * 1. ViewModel tidak perlu tahu apakah data berasal dari jaringan (Retrofit)
 *    atau dari cache lokal (Room) -> single source of truth.
 * 2. Mudah diuji (testable) karena Repository bisa di-mock di unit test.
 * 3. Memudahkan penambahan WorkManager: Worker juga memanggil method Repository
 *    yang sama persis dengan yang dipanggil ViewModel, sehingga logika sinkronisasi
 *    tidak terduplikasi.
 */
class MarsPhotosRepository(
    private val marsPhotoDao: MarsPhotoDao
) {

    // Local data source (Room) selalu menjadi "single source of truth" untuk UI.
    val photos: LiveData<List<MarsPhoto>> = marsPhotoDao.getAllPhotos()

    /**
     * Mengambil data terbaru dari jaringan (Retrofit), lalu menyimpannya ke Room.
     * Dipanggil baik dari ViewModel (refresh manual) maupun dari Worker (sinkronisasi background).
     */
    suspend fun refreshPhotos() {
        val networkPhotos = MarsApi.retrofitService.getPhotos()
        marsPhotoDao.insertAll(networkPhotos)
    }
}
