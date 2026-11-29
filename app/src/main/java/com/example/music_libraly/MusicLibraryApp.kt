package com.example.music_libraly

import android.app.Application
import androidx.room.Room
import com.example.music_libraly.com.example.music_libraly.data.AppDatabase



import com.example.music_libraly.com.example.music_libraly.data.MIGRATION_4_5


class MusicLibraryApp : Application() {


    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "music_library.db"
        ).addMigrations(MIGRATION_4_5).build()
    }
}