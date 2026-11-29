package com.example.music_libraly.com.example.music_libraly.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "compositions")
data class MusicalCompositionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val author_name: String = "",
    val music_name: String = "",
    val description: String = "",
    val music_genre: String = "",
    val audioUri: String? = null,
    val playlistId: Long? = null
)