package com.example.music_libraly.com.example.music_libraly.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow


data class PlaylistWithCompositions(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "playlistId"
    )
    val compositions: List<MusicalCompositionEntity>
)

@Dao
interface PlaylistDao {
    @Insert
    suspend fun insert(playlist: PlaylistEntity): Long

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: Long): PlaylistEntity?

    @Query("SELECT * FROM playlists")
    fun getAllFlow(): Flow<List<PlaylistEntity>>

    // Чтение связи с @Transaction
    @Transaction
    @Query("SELECT * FROM playlists WHERE id = :id")
    fun getPlaylistWithCompositions(id: Long): Flow<PlaylistWithCompositions>
}