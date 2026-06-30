package com.example.tugas12_repository.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MarsPhoto::class], version = 1, exportSchema = false)
abstract class MarsDatabase : RoomDatabase() {

    abstract fun marsPhotoDao(): MarsPhotoDao

    companion object {
        @Volatile
        private var INSTANCE: MarsDatabase? = null

        fun getDatabase(context: Context): MarsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MarsDatabase::class.java,
                    "mars_photos_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
