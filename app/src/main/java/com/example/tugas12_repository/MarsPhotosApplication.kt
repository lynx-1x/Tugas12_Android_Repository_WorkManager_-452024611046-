package com.example.tugas12_repository

import android.app.Application
import com.example.tugas12_repository.data.MarsDatabase
import com.example.tugas12_repository.data.MarsPhotosRepository

/**
 * Application class -> menyediakan instance Database & Repository
 * yang dipakai bersama oleh MainActivity/ViewModel dan oleh Worker.
 * (Manual dependency injection sederhana, tanpa Hilt, agar mudah dipahami.)
 */
class MarsPhotosApplication : Application() {

    // Database dibuat lazy supaya hanya dibuat sekali dibutuhkan.
    val database: MarsDatabase by lazy { MarsDatabase.getDatabase(this) }

    // Repository tunggal untuk seluruh aplikasi.
    val repository: MarsPhotosRepository by lazy {
        MarsPhotosRepository(database.marsPhotoDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Jadwalkan WorkManager sinkronisasi periodik saat aplikasi pertama kali dibuat.
        com.example.tugas12_repository.worker.RefreshDataWorker.schedulePeriodicSync(this)
    }
}
