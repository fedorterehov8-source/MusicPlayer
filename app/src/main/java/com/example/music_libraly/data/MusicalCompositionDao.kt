package com.example.music_libraly.com.example.music_libraly.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicalCompositionDao {


    @Insert
    suspend fun insert(item: MusicalCompositionEntity): Long

    @Update
    suspend fun update(item: MusicalCompositionEntity)

    @Delete
    suspend fun delete(item: MusicalCompositionEntity)


    @Query("SELECT * FROM compositions WHERE id = :id")
    suspend fun getById(id: Long): MusicalCompositionEntity?

    @Query("SELECT * FROM compositions WHERE playlistId = :playlistId ORDER BY id ASC")
    fun getByPlaylistFlow(playlistId: Long): Flow<List<MusicalCompositionEntity>>
    @Query("SELECT * FROM compositions ORDER BY id ASC")
    fun getAllFlow(): Flow<List<MusicalCompositionEntity>>
    @Query("SELECT * FROM compositions ORDER BY id ASC")
    suspend fun getAllOnce(): List<MusicalCompositionEntity>
}