package com.example.tugas12_repository.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MarsPhotoDao {

    @Query("SELECT * FROM mars_photos ORDER BY id ASC")
    fun getAllPhotos(): LiveData<List<MarsPhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(photos: List<MarsPhoto>)

    @Query("DELETE FROM mars_photos")
    suspend fun clearAll()
}
