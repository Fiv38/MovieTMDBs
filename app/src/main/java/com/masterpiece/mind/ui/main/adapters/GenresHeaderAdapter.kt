// ui/main/GenresHeaderAdapter.kt
package com.masterpiece.mind.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.masterpiece.mind.data.remote.tmdb.model.TmdbGenre
import com.masterpiece.mind.databinding.ItemHeadersGenreBinding

class GenresHeaderAdapter(
    private val onGenreSelected: (Int?) -> Unit
) : RecyclerView.Adapter<GenresHeaderAdapter.VH>() {

    private var genres: List<TmdbGenre> = emptyList()
    private var selectedId: Int? = null

    fun submit(list: List<TmdbGenre>, selected: Int? = selectedId) {
        genres = list
        selectedId = selected
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(ItemHeadersGenreBinding.inflate(LayoutInflater.from(p.context), p, false), onGenreSelected)

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(genres, selectedId)
    override fun getItemCount() = 1

    class VH(
        private val b: ItemHeadersGenreBinding,
        private val onSelect: (Int?) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {

        fun bind(genres: List<TmdbGenre>, selectedId: Int?) {
            b.chips.removeAllViews()

            fun chip(text: String, id: Int?): Chip =
                Chip(b.root.context, null, com.google.android.material.R.style.Widget_Material3_Chip_Filter).apply {
                    this.text = text
                    isCheckable = true
                    isCheckedIconVisible = false
                    setEnsureMinTouchTargetSize(false)
                    isChecked = (id == selectedId)
                    setOnCheckedChangeListener { _, checked -> if (checked) onSelect(id) }
                }

            // "All"
            b.chips.addView(chip("All", null))

            // Dynamic genres
            genres.forEach { g -> b.chips.addView(chip(g.name, g.id)) }
        }
    }
}
