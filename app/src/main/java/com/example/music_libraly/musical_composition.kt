package com.example.music_libraly


data class MusicalComposition(
    val id: Int = 0,
    val author_name: String = "",
    val music_name: String = "",
    val description: String = "",

    val music_genre: String = "",
    val audioUri: String? = null
)