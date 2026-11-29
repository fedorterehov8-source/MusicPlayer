package com.example.music_libraly



import androidx.recyclerview.widget.DiffUtil


class CompositionDiffCallback : DiffUtil.ItemCallback<MusicalComposition>() {
    override fun areItemsTheSame(oldItem: MusicalComposition, newItem: MusicalComposition) =
        oldItem.id == newItem.id

    override fun areContentsTheSame(oldItem: MusicalComposition, newItem: MusicalComposition) =
        oldItem == newItem
}