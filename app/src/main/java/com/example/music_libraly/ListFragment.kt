package com.example.music_libraly
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.music_libraly.com.example.music_libraly.data.PlaylistEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ListFragment : Fragment() {

    private var recyclerView: RecyclerView? = null
    private var tvEmpty: TextView? = null
    private var adapter: RecordAdapter? = null
    private var observeJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv: RecyclerView = view.findViewById(R.id.RecyclerView1)
        val empty: TextView = view.findViewById(R.id.Output)
        val spinnerFilter: Spinner = view.findViewById(R.id.spinnerFilter)

        recyclerView = rv
        tvEmpty = empty

        val listAdapter = RecordAdapter(
            onItemClick = { composition ->
                openDetails(composition.id)
            },
            onPlayClick = { composition ->
                AudioPlayerManager.togglePlay(requireContext(), composition.audioUri)
            }
        )
        adapter = listAdapter

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = listAdapter

        AudioPlayerManager.onPlayStateChanged = { _, _ ->
            listAdapter.notifyItemRangeChanged(0, listAdapter.itemCount)
        }

        view.findViewById<Button>(R.id.AddValue).setOnClickListener {
            findNavController().navigate(R.id.action_list_to_form)
        }

        view.findViewById<Button>(R.id.AboutProgram).setOnClickListener {
            val theme = getString(R.string.Topic)
            val intent = Intent(requireContext(), AboutActivity::class.java)
            intent.putExtra("Topic", theme)
            startActivity(intent)
        }

        val database = (requireActivity().application as MusicLibraryApp).database

        // Загрузка плейлистов для фильтра
        viewLifecycleOwner.lifecycleScope.launch {
            database.playlistDao().getAllFlow().collect { playlists ->
                val spinnerItems = mutableListOf("Все")
                spinnerItems.addAll(playlists.map { it.title })

                val spinnerAdapter = object : ArrayAdapter<String>(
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

                spinnerFilter.adapter = spinnerAdapter
                spinnerFilter.tag = playlists
            }
        }

        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                observeJob?.cancel()

                val playlists = parent?.tag as? List<PlaylistEntity> ?: emptyList()
                val selectedPlaylistId = if (position == 0) null else playlists.getOrNull(position - 1)?.id

                observeJob = viewLifecycleOwner.lifecycleScope.launch {
                    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        val flow = if (selectedPlaylistId == null) {
                            database.musicalCompositionDao().getAllFlow()
                        } else {
                            database.musicalCompositionDao().getByPlaylistFlow(selectedPlaylistId)
                        }

                        flow.collect { entities ->
                            val items = entities.map { entity ->
                                MusicalComposition(
                                    id = entity.id.toInt(),
                                    author_name = entity.author_name,
                                    music_name = entity.music_name,
                                    description = entity.description,
                                    // duration = entity.duration, <-- УДАЛЕНО
                                    music_genre = entity.music_genre,
                                    audioUri = entity.audioUri
                                )
                            }

                            listAdapter.submitList(items)

                            if (items.isEmpty()) {
                                tvEmpty?.visibility = View.VISIBLE
                                recyclerView?.visibility = View.GONE
                            } else {
                                tvEmpty?.visibility = View.GONE
                                recyclerView?.visibility = View.VISIBLE
                            }
                        }
                    }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun openDetails(id: Int) {
        try {
            findNavController().navigate(
                R.id.detailsFragment,
                bundleOf("recordId" to id)
            )
        } catch (e: Exception) {
            Log.e("NAV_ERROR", "Ошибка навигации: ${e.message}")
        }
    }

    override fun onDestroyView() {
        observeJob?.cancel()
        observeJob = null
        recyclerView = null
        tvEmpty = null
        adapter = null
        super.onDestroyView()
    }
}