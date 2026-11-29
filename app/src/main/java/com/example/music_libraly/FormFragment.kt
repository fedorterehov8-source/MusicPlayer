package com.example.music_libraly

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.room.withTransaction
import com.example.music_libraly.com.example.music_libraly.data.MusicalCompositionEntity
import com.example.music_libraly.com.example.music_libraly.data.PlaylistEntity

import kotlinx.coroutines.launch

import kotlinx.coroutines.launch

class FormFragment : Fragment() {

    private lateinit var inputNumber: EditText
    private lateinit var inputAuthor: EditText
    private lateinit var inputName: EditText
    private lateinit var result: TextView
    private lateinit var showButton: Button
    private lateinit var clearButton: Button
    private lateinit var spinnerPlaylist: Spinner
    private lateinit var btnCreatePlaylistWithSong: Button
    private lateinit var tvSelectedAudio: TextView

    private var playlists: List<PlaylistEntity> = emptyList()
    private var selectedPlaylistId: Long? = null
    private var selectedAudioUri: Uri? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_form, container, false)
    }

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAudioUri = uri
            try {
                requireContext().contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                Log.e("PICK_FILE", "Не удалось сохранить права: ${e.message}")
            }
            tvSelectedAudio.text = "Выбран: ${uri.lastPathSegment}"
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        inputNumber = view.findViewById(R.id.number_music)
        inputAuthor = view.findViewById(R.id.author)
        inputName = view.findViewById(R.id.music)
        result = view.findViewById(R.id.resultText)
        showButton = view.findViewById(R.id.showButton)
        clearButton = view.findViewById(R.id.Clean)
        spinnerPlaylist = view.findViewById(R.id.spinnerPlaylist)
        tvSelectedAudio = view.findViewById(R.id.tvSelectedAudio)
        btnCreatePlaylistWithSong = view.findViewById(R.id.btnCreatePlaylistWithSong)

        val btnSelectAudio = view.findViewById<Button>(R.id.btnSelectAudio)
        btnSelectAudio.setOnClickListener {
            pickAudioLauncher.launch(arrayOf("audio/*"))
        }

        val btnBack = view.findViewById<Button>(R.id.btnBackForm)
        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        savedInstanceState?.let {
            inputNumber.setText(it.getString("inputNumber", ""))
            inputAuthor.setText(it.getString("inputAuthor", ""))
            inputName.setText(it.getString("inputName", ""))
            result.text = it.getString("resultText", "")
        }

        val database = (requireActivity().application as MusicLibraryApp).database

        // Загрузка плейлистов (тёмный адаптер)
        viewLifecycleOwner.lifecycleScope.launch {
            database.playlistDao().getAllFlow().collect { list ->
                playlists = list
                val spinnerItems = mutableListOf("Без связи")
                spinnerItems.addAll(list.map { it.title })

                val adapter = object : ArrayAdapter<String>(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    spinnerItems
                ) {
                    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                        val view = super.getView(position, convertView, parent)
                        val text = view as TextView
                        text.setTextColor(Color.WHITE)
                        text.textSize = 16f
                        text.setPadding(16, 16, 16, 16)
                        text.setBackgroundColor(Color.parseColor("#121212"))
                        return view
                    }
                    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                        val view = super.getDropDownView(position, convertView, parent)
                        val text = view as TextView
                        text.setTextColor(Color.WHITE)
                        text.textSize = 16f
                        text.setPadding(16, 16, 16, 16)
                        text.setBackgroundColor(Color.parseColor("#1E1E1E"))
                        return view
                    }
                }
                spinnerPlaylist.adapter = adapter
            }
        }

        spinnerPlaylist.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedPlaylistId = if (position == 0) null else playlists.getOrNull(position - 1)?.id
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        clearButton.setOnClickListener {
            inputNumber.text.clear()
            inputAuthor.text.clear()
            inputName.text.clear()

            inputNumber.error = null
            inputAuthor.error = null
            inputName.error = null

            result.text = ""
            spinnerPlaylist.setSelection(0)
            selectedAudioUri = null
            tvSelectedAudio.text = "Файл не выбран"
        }

        btnCreatePlaylistWithSong.setOnClickListener {
            val author = inputAuthor.text.toString().trim()
            val name = inputName.text.toString().trim()

            if (author.isEmpty() || name.isEmpty()) {
                Toast.makeText(requireContext(), "Сначала заполните название и автора", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Создаем EditText с темным текстом для диалога
            val input = EditText(requireContext()).apply {
                hint = "Название плейлиста"
                setPadding(40, 40, 40, 40)
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
                setHintTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.accent_purple)
            }

            // Создаем диалог
            val dialog = AlertDialog.Builder(requireContext(), R.style.DarkDialog)
                .setTitle("Новый плейлист")
                .setView(input)
                .setPositiveButton("Создать") { _, _ ->
                    val playlistTitle = input.text.toString().trim()
                    if (playlistTitle.isEmpty()) return@setPositiveButton

                    viewLifecycleOwner.lifecycleScope.launch {
                        try {
                            database.withTransaction {
                                val newPlaylistId = database.playlistDao().insert(PlaylistEntity(title = playlistTitle))
                                val entity = MusicalCompositionEntity(
                                    author_name = author,
                                    music_name = name,
                                    description = "Создано с плейлистом",
                                    music_genre = "—",
                                    playlistId = newPlaylistId,
                                    audioUri = selectedAudioUri?.toString()
                                )
                                database.musicalCompositionDao().insert(entity)
                            }
                            Toast.makeText(requireContext(), "Плейлист и песня созданы!", Toast.LENGTH_SHORT).show()
                            findNavController().popBackStack()
                        } catch (e: Exception) {
                            Toast.makeText(requireContext(), "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
                .setNegativeButton("Отмена", null)
                .create()

            // ПРИНУДИТЕЛЬНО КРАСИМ ФОН ДИАЛОГА В ТЕМНЫЙ ЦВЕТ
            dialog.window?.setBackgroundDrawableResource(R.color.surface_dark)

            dialog.show()
        }

        showButton.setOnClickListener {
            var isValid = true
            val numberText = inputNumber.text.toString().trim()
            val author = inputAuthor.text.toString().trim()
            val name = inputName.text.toString().trim()

            if (!checkRequired(inputNumber, "Введите номер")) isValid = false
            if (!checkRequired(inputAuthor, "Введите автора")) isValid = false
            if (!checkRequired(inputName, "Введите название")) isValid = false

            val number = numberText.toIntOrNull()
            if (number == null || number <= 0) {
                inputNumber.error = "Введите положительное число"
                isValid = false
            }

            if (!isValid) return@setOnClickListener

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val entity = MusicalCompositionEntity(
                        author_name = author,
                        music_name = name,
                        description = "Какое-то описание",
                        music_genre = "—",
                        playlistId = selectedPlaylistId,
                        audioUri = selectedAudioUri?.toString()
                    )
                    database.musicalCompositionDao().insert(entity)
                    Log.d("LAB3", "Добавлено в Room: $name — $author")
                    findNavController().popBackStack()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Ошибка сохранения: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun checkRequired(editText: EditText, errorMessage: String): Boolean {
        val value = editText.text.toString().trim()
        return if (value.isEmpty()) {
            editText.error = errorMessage
            false
        } else {
            editText.error = null
            true
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::inputNumber.isInitialized) {
            outState.putString("inputNumber", inputNumber.text.toString())
            outState.putString("inputAuthor", inputAuthor.text.toString())
            outState.putString("inputName", inputName.text.toString())
            outState.putString("resultText", result.text.toString())
        }
    }
}