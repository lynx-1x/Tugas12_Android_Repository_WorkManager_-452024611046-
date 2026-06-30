package com.example.tugas12_repository.worker

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.tugas12_repository.MarsPhotosApplication
import java.util.concurrent.TimeUnit

/**
 * Worker kustom yang mengekstensi CoroutineWorker.
 * Tugasnya: memanggil Repository.refreshPhotos() untuk sinkronisasi data
 * jaringan -> Room, dijalankan oleh sistem di background lewat WorkManager.
 */
class RefreshDataWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val application = applicationContext as MarsPhotosApplication
        val repository = application.repository

        return try {
            repository.refreshPhotos()
            Log.i(TAG, "Worker berhasil sinkronisasi data Mars Photos. Result.success()")
            Result.success()
        } catch (throwable: Throwable) {
            Log.e(TAG, "Worker GAGAL sinkronisasi data: ${throwable.message}")
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "RefreshDataWorker"
        private const val WORK_NAME = "com.example.tugas12_repository.worker.RefreshDataWorker"

        /**
         * Constraints: mempermudah batasan agar sinkronisasi berjalan di jaringan apa pun.
         */
        private fun buildConstraints(): Constraints {
            return Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED) // Bisa Wi-Fi atau Data Seluler
                .setRequiresCharging(false)                    // Tidak harus sedang diisi daya
                .build()
        }

        /**
         * Dijadwalkan otomatis setiap kali aplikasi dibuka (lihat MarsPhotosApplication).
         * Menggunakan PeriodicWorkRequest -> berulang setiap minimal 15 menit (batas minimum WorkManager).
         */
        fun schedulePeriodicSync(context: Context) {
            val constraints = buildConstraints()

            val periodicSyncRequest = PeriodicWorkRequestBuilder<RefreshDataWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicSyncRequest
            )
        }

        /**
         * Dipanggil manual, misalnya saat pengguna menekan tombol "Sync Sekarang" di UI.
         * Menggunakan OneTimeWorkRequest agar bisa langsung dipantau hasilnya lewat WorkInfo/Logcat.
         */
        fun triggerOneTimeSync(context: Context) {
            val constraints = buildConstraints()

            val oneTimeRequest = OneTimeWorkRequestBuilder<RefreshDataWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueue(oneTimeRequest)
        }
    }
}
