package com.example.tugas12_repository

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.example.tugas12_repository.databinding.ActivityMainBinding
import com.example.tugas12_repository.overview.MarsApiStatus
import com.example.tugas12_repository.overview.OverviewViewModel
import com.example.tugas12_repository.overview.OverviewViewModelFactory
import com.example.tugas12_repository.overview.PhotoGridAdapter
import com.example.tugas12_repository.worker.RefreshDataWorker

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val viewModel: OverviewViewModel by lazy {
        val app = application as MarsPhotosApplication
        ViewModelProvider(
            this,
            OverviewViewModelFactory(app.repository)
        )[OverviewViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adapter = PhotoGridAdapter()
        binding.photosGrid.layoutManager = GridLayoutManager(this, 3)
        binding.photosGrid.adapter = adapter

        // Data berasal dari Room (cache lokal) via Repository -> otomatis update saat
        // Repository.refreshPhotos() dipanggil, baik dari ViewModel maupun dari Worker.
        viewModel.photos.observe(this) { photoList ->
            adapter.submitList(photoList)
        }

        viewModel.status.observe(this) { status ->
            binding.statusLoadingWheel.visibility =
                if (status == MarsApiStatus.LOADING) android.view.View.VISIBLE else android.view.View.GONE
            binding.statusText.text = when (status) {
                MarsApiStatus.LOADING -> getString(R.string.status_loading)
                MarsApiStatus.ERROR -> getString(R.string.status_error)
                MarsApiStatus.DONE -> getString(R.string.status_done)
                else -> ""
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshFromNetwork()
            binding.swipeRefresh.isRefreshing = false
        }

        // Tombol untuk memicu OneTimeWorkRequest secara manual (untuk demo Logcat Result.success()).
        binding.btnSyncWorker.setOnClickListener {
            RefreshDataWorker.triggerOneTimeSync(applicationContext)
        }
    }
}
