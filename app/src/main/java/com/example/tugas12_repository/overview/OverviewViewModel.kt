package com.example.tugas12_repository.overview

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tugas12_repository.data.MarsPhoto
import com.example.tugas12_repository.data.MarsPhotosRepository
import kotlinx.coroutines.launch

/**
 * PENTING: ViewModel ini HANYA mengenal MarsPhotosRepository.
 * Tidak ada referensi ke MarsApiService (Retrofit) ataupun MarsPhotoDao (Room) di sini.
 * Itulah esensi dari Repository Pattern.
 */
class OverviewViewModel(
    private val repository: MarsPhotosRepository
) : ViewModel() {

    // Data yang ditampilkan ke UI selalu berasal dari cache lokal (Room) via Repository.
    val photos: LiveData<List<MarsPhoto>> = repository.photos

    private val _status = MutableLiveData<MarsApiStatus>()
    val status: LiveData<MarsApiStatus> = _status

    init {
        refreshFromNetwork()
    }

    /**
     * Memicu pengambilan data terbaru dari jaringan (lewat Repository),
     * yang hasilnya otomatis disimpan ke Room dan ter-update di LiveData `photos`.
     */
    fun refreshFromNetwork() {
        viewModelScope.launch {
            _status.value = MarsApiStatus.LOADING
            try {
                repository.refreshPhotos()
                _status.value = MarsApiStatus.DONE
            } catch (e: Exception) {
                _status.value = MarsApiStatus.ERROR
            }
        }
    }
}
