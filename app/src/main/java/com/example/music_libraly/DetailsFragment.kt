package com.example.music_libraly

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.music_libraly.com.example.music_libraly.data.MusicalCompositionEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

import kotlinx.coroutines.launch

class DetailsFragment : Fragment() {

    private var currentEntity: MusicalCompositionEntity? = null
    private var allCompositions: List<MusicalCompositionEntity> = emptyList()
    private var currentIndex = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = requireArguments().getInt("recordId", -1).toLong()

        if (id == -1L) {
            Toast.makeText(requireContext(), "Ошибка ID", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etAuthor = view.findViewById<EditText>(R.id.etAuthor)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)
        val btnPlay = view.findViewById<Button>(R.id.btnPlay)
        val btnPrev = view.findViewById<Button>(R.id.btnPrev)
        val btnNext = view.findViewById<Button>(R.id.btnNext)
        val seekBar = view.findViewById<SeekBar>(R.id.seekBar)
        val tvTime = view.findViewById<TextView>(R.id.tvTime)
        val ivVinyl = view.findViewById<ImageView>(R.id.ivVinyl)

        var isUserSeeking = false
        val database = (requireActivity().application as MusicLibraryApp).database

        // Настраиваем анимацию вращения
        val rotateAnimation = AnimationUtils.loadAnimation(requireContext(), R.anim.rotate)

        val btnBack = view.findViewById<Button>(R.id.btnBackDetails)
        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Подписываемся на изменение состояния плеера
        AudioPlayerManager.onPlayStateChanged = { isPlaying, _ ->
            if (isPlaying) {
                if (ivVinyl.animation == null) {
                    ivVinyl.startAnimation(rotateAnimation)
                }
            } else {
                ivVinyl.clearAnimation()
            }
        }

        // Загружаем весь список песен
        viewLifecycleOwner.lifecycleScope.launch {
            allCompositions = database.musicalCompositionDao().getAllOnce()
            currentIndex = allCompositions.indexOfFirst { it.id == id }

            if (currentIndex != -1) {
                loadTrack(currentIndex, etTitle, etAuthor, btnPlay)
                // Проверяем, играет ли уже эта песня
                if (AudioPlayerManager.isPlaying(currentEntity?.audioUri)) {
                    ivVinyl.startAnimation(rotateAnimation)
                }
            } else {
                Toast.makeText(requireContext(), "Запись не найдена", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        // Кнопка «Вперед» (⏭)
        btnNext.setOnClickListener {
            if (currentIndex < allCompositions.size - 1) {
                currentIndex++
                loadTrack(currentIndex, etTitle, etAuthor, btnPlay)
                AudioPlayerManager.togglePlay(requireContext(), currentEntity?.audioUri)
            } else {
                Toast.makeText(requireContext(), "Это последняя песня", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка «Назад» (⏮)
        btnPrev.setOnClickListener {
            if (currentIndex > 0) {
                currentIndex--
                loadTrack(currentIndex, etTitle, etAuthor, btnPlay)
                AudioPlayerManager.togglePlay(requireContext(), currentEntity?.audioUri)
            } else {
                Toast.makeText(requireContext(), "Это первая песня", Toast.LENGTH_SHORT).show()
            }
        }

        // Кнопка Play/Pause
        btnPlay.setOnClickListener {
            val audioUriStr = currentEntity?.audioUri
            if (audioUriStr.isNullOrEmpty()) {
                Toast.makeText(requireContext(), "Для этой песни нет аудиофайла", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            AudioPlayerManager.togglePlay(requireContext(), audioUriStr)
            btnPlay.text = if (AudioPlayerManager.isPlaying(audioUriStr)) "⏸ Пауза" else "▶ Воспроизвести"
        }

        // Логика перемотки (SeekBar)
        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) AudioPlayerManager.seekTo(progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) { isUserSeeking = true }
            override fun onStopTrackingTouch(seekBar: SeekBar?) { isUserSeeking = false }
        })

        // Цикл обновления ползунка
        viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                if (AudioPlayerManager.isPlaying(currentEntity?.audioUri) && !isUserSeeking) {
                    val currentPos = AudioPlayerManager.getCurrentPosition()
                    val totalDuration = AudioPlayerManager.getDuration()
                    if (totalDuration > 0) {
                        seekBar.max = totalDuration
                        seekBar.progress = currentPos
                        tvTime.text = "${formatTime(currentPos)} / ${formatTime(totalDuration)}"
                    }
                }
                delay(500)
            }
        }

        // Сохранение изменений
        btnSave.setOnClickListener {
            val newTitle = etTitle.text.toString().trim()
            val newAuthor = etAuthor.text.toString().trim()
            // val newDuration = etDuration.text.toString().trim() <-- УДАЛЕНО

            if (newTitle.isEmpty() || newAuthor.isEmpty()) {
                Toast.makeText(requireContext(), "Поля не могут быть пустыми", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val entityToUpdate = currentEntity?.copy(
                music_name = newTitle,
                author_name = newAuthor
                // duration = newDuration <-- УДАЛЕНО
            ) ?: return@setOnClickListener

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    database.musicalCompositionDao().update(entityToUpdate)
                    Toast.makeText(requireContext(), "Изменения сохранены", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }

        // Удаление
        btnDelete.setOnClickListener {
            val entityToDelete = currentEntity ?: return@setOnClickListener

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    database.musicalCompositionDao().delete(entityToDelete)
                    Toast.makeText(requireContext(), "Запись удалена", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Ошибка удаления: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Вспомогательная функция (БЕЗ duration)
    private fun loadTrack(
        index: Int,
        etTitle: EditText,
        etAuthor: EditText,
        btnPlay: Button
    ) {
        currentEntity = allCompositions[index]
        etTitle.setText(currentEntity?.music_name)
        etAuthor.setText(currentEntity?.author_name)
        btnPlay.text = if (AudioPlayerManager.isPlaying(currentEntity?.audioUri)) "⏸ Пауза" else "▶ Воспроизвести"
    }

    private fun formatTime(ms: Int): String {
        val seconds = (ms / 1000) % 60
        val minutes = (ms / (1000 * 60)) % 60
        return String.format("%d:%02d", minutes, seconds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        AudioPlayerManager.onPlayStateChanged = null
    }
}
