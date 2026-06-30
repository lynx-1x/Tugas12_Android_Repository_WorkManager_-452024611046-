package com.example.tugas12_repository.worker

import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Test ini membuktikan bahwa RefreshDataWorker.doWork() bisa dijalankan
 * dan mengembalikan ListenableWorker.Result.Success.
 * Jalankan test ini lalu cek tab Logcat (filter tag: RefreshDataWorker)
 * untuk melihat log "Worker berhasil sinkronisasi ... Result.success()".
 */
class RefreshDataWorkerTest {

    @Test
    fun doWork_returnsSuccess() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val worker = TestListenableWorkerBuilder<RefreshDataWorker>(context).build()

        val result = runBlocking { worker.doWork() }

        assertTrue(result is ListenableWorker.Result.Success)
    }
}
