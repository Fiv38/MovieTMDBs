// ui/main/adapters/MoviesGridAdapter.kt
package com.masterpiece.mind.ui.main.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.masterpiece.mind.R
import com.masterpiece.mind.data.remote.tmdb.model.TmdbMovieSummaryResponse
import com.masterpiece.mind.databinding.ItemPosterGridBinding

class MoviesGridAdapter(
    private val onClick: (TmdbMovieSummaryResponse) -> Unit
) : PagingDataAdapter<TmdbMovieSummaryResponse, MoviesGridAdapter.VH>(
    object : DiffUtil.ItemCallback<TmdbMovieSummaryResponse>() {
        override fun areItemsTheSame(a: TmdbMovieSummaryResponse, b: TmdbMovieSummaryResponse) = a.id == b.id
        override fun areContentsTheSame(a: TmdbMovieSummaryResponse, b: TmdbMovieSummaryResponse) = a == b
    }
) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPosterGridBinding.inflate(LayoutInflater.from(parent.context), parent, false), onClick)

    override fun onBindViewHolder(holder: VH, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    class VH(
        private val b: ItemPosterGridBinding,
        private val onClick: (TmdbMovieSummaryResponse) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {

        fun bind(item: TmdbMovieSummaryResponse) {
            val url = item.poster_path?.let { "https://image.tmdb.org/t/p/w342$it" }

            // judul opsional
            b.title?.text = item.title ?: item.original_title ?: ""

            // Glide
            Glide.with(b.poster)
                .load(url)
                .placeholder(R.drawable.placeholder_poster)
                .error(R.drawable.placeholder_poster)
                .into(b.poster)

            b.root.setOnClickListener { onClick(item) }
        }
    }
}
