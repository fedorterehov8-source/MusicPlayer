package com.example.music_libraly

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
// если CompositionDiffCallback лежит в другом пакете — раскомментируйте и поправьте путь:
// import com.example.music_libraly.adapter.CompositionDiffCallback
// если модель в подпакете model — аналогично:
// import com.example.music_libraly.model.MusicalComposition

class RecordAdapter(
    private val onItemClick: ((MusicalComposition) -> Unit)? = null,
    private val onPlayClick: ((MusicalComposition) -> Unit)? = null // Новая лямбда для кнопки Play
) : ListAdapter<MusicalComposition, RecordAdapter.CompositionViewHolder>(CompositionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompositionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return CompositionViewHolder(view, onItemClick, onPlayClick)
    }

    override fun onBindViewHolder(holder: CompositionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CompositionViewHolder(
        itemView: View,
        private val onItemClick: ((MusicalComposition) -> Unit)?,
        private val onPlayClick: ((MusicalComposition) -> Unit)?
    ) : RecyclerView.ViewHolder(itemView) {

        private val tvMusicName: TextView = itemView.findViewById(R.id.NameTopic)
        private val tvAuthorName: TextView = itemView.findViewById(R.id.tvArtist)

        private val btnPlay: Button = itemView.findViewById(R.id.btnPlayList) // Наша новая кнопка

        private var current: MusicalComposition? = null

        init {
            // Клик по всей строке (переход в детали)
            itemView.setOnClickListener {
                current?.let { onItemClick?.invoke(it) }
            }

            // Клик по кнопке Play (воспроизведение)
            btnPlay.setOnClickListener {
                current?.let { onPlayClick?.invoke(it) }
            }
        }

        fun bind(item: MusicalComposition) {
            current = item
            tvMusicName.text = item.music_name
            tvAuthorName.text = item.author_name



            val isPlaying = AudioPlayerManager.isPlaying(item.audioUri)
            btnPlay.text = if (isPlaying) "⏸" else "▶"
        }
    }
}