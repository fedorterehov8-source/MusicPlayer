package com.example.music_libraly

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri

object AudioPlayerManager {
    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingUri: String? = null

    // Слушатели для обновления UI (чтобы кнопки в списке знали, когда музыка остановилась)
    var onPlayStateChanged: ((isPlaying: Boolean, uri: String?) -> Unit)? = null

    fun togglePlay(context: Context, uriString: String?) {
        if (uriString.isNullOrEmpty()) return

        // Если нажали на ту же песню, которая играет — ставим на паузу
        if (currentPlayingUri == uriString) {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                onPlayStateChanged?.invoke(false, currentPlayingUri)
            } else {
                mediaPlayer?.start()
                onPlayStateChanged?.invoke(true, currentPlayingUri)
            }
            return
        }

        // Если нажали на другую песню — останавливаем старую и включаем новую
        stop()
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, Uri.parse(uriString))
                prepare()
                start()
                setOnCompletionListener {
                    onPlayStateChanged?.invoke(false, currentPlayingUri)
                }
            }
            currentPlayingUri = uriString
            onPlayStateChanged?.invoke(true, currentPlayingUri)
        } catch (e: Exception) {
            e.printStackTrace()
            stop()
        }
    }

    fun stop() {
        mediaPlayer?.release()
        mediaPlayer = null
        currentPlayingUri = null
        onPlayStateChanged?.invoke(false, null)
    }

    fun isPlaying(uriString: String?): Boolean {
        return currentPlayingUri == uriString && mediaPlayer?.isPlaying == true
    }

    fun getCurrentPosition(): Int = mediaPlayer?.currentPosition ?: 0

    // Получить общую длительность трека (в миллисекундах)
    fun getDuration(): Int = mediaPlayer?.duration ?: 0

    // Перемотать на определенную позицию
    fun seekTo(positionMs: Int) {
        mediaPlayer?.seekTo(positionMs)
    }
}