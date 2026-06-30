package com.example.tugas12_repository.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.Json

/**
 * Entity sekaligus model data.
 * Disimpan di Room (cache lokal) DAN dipakai sebagai hasil parsing JSON dari Retrofit.
 */
@Entity(tableName = "mars_photos")
data class MarsPhoto(
    @PrimaryKey
    val id: String,
    @Json(name = "img_src")
    val imgSrcUrl: String
)
