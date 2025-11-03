// ui/main/DiscoverHeaderAdapter.kt
package com.masterpiece.mind.ui.main.adapters

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.masterpiece.mind.data.remote.tmdb.model.TmdbMovieSummaryResponse
import com.masterpiece.mind.databinding.ItemHeaderDiscoverBinding
import com.masterpiece.mind.databinding.ItemPosterSmallBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.target.Target
import com.masterpiece.mind.R
import timber.log.Timber

class DiscoverHeaderAdapter(
    private val onSeeAll: () -> Unit,
    private val onItemClick: (TmdbMovieSummaryResponse) -> Unit
) : RecyclerView.Adapter<DiscoverHeaderAdapter.VH>() {

    private val items = mutableListOf<TmdbMovieSummaryResponse>()

    fun submit(list: List<TmdbMovieSummaryResponse>) {
        Timber.tag("DiscoverHeader").d("submit() size=%d", list.size)
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(
            ItemHeaderDiscoverBinding.inflate(LayoutInflater.from(p.context), p, false),
            onSeeAll,
            onItemClick
        )

    override fun onBindViewHolder(h: VH, pos: Int) = h.bind(items)
    override fun getItemCount() = 1

    class VH(
        private val b: ItemHeaderDiscoverBinding,
        onSeeAll: () -> Unit,
        onItemClick: (TmdbMovieSummaryResponse) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {

        private val hAdapter = PosterSmallAdapter(onItemClick)

        init {
            b.hList.layoutManager = LinearLayoutManager(b.root.context, RecyclerView.HORIZONTAL, false)
            b.hList.setHasFixedSize(true)
            b.hList.itemAnimator = null
            b.hList.adapter = hAdapter
            b.seeAll.setOnClickListener { onSeeAll() }
        }

        fun bind(list: List<TmdbMovieSummaryResponse>) {
            Timber.tag("DiscoverHeader").d("bind() forward to inner adapter, size=%d", list.size)
            b.hList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            hAdapter.submitList(list)
        }
    }
}

class PosterSmallAdapter(
    private val onClick: (TmdbMovieSummaryResponse) -> Unit
) : ListAdapter<TmdbMovieSummaryResponse, PosterSmallAdapter.VH>(
    object : DiffUtil.ItemCallback<TmdbMovieSummaryResponse>() {
        override fun areItemsTheSame(a: TmdbMovieSummaryResponse, b: TmdbMovieSummaryResponse) = a.id == b.id
        override fun areContentsTheSame(a: TmdbMovieSummaryResponse, b: TmdbMovieSummaryResponse) = a == b
    }
) {
    override fun onCreateViewHolder(p: ViewGroup, v: Int) =
        VH(ItemPosterSmallBinding.inflate(LayoutInflater.from(p.context), p, false), onClick)

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = getItem(pos)
        Timber.tag("DiscoverPoster").d("onBind pos=%d id=%d title=%s", pos, item.id, item.title)
        h.bind(item)
    }

    class VH(
        private val b: ItemPosterSmallBinding,
        val onClick: (TmdbMovieSummaryResponse) -> Unit
    ) : RecyclerView.ViewHolder(b.root) {

        fun bind(item: TmdbMovieSummaryResponse) {
            val url = item.poster_path?.let { "https://image.tmdb.org/t/p/w185$it" }
            Timber.tag("DiscoverPoster").d("load image url=%s", url ?: "null")

            Glide.with(b.poster)
                .load(url)
                .placeholder(R.drawable.placeholder_poster_small)
                .error(R.drawable.placeholder_poster_small)
                .centerCrop()
                .listener(object : RequestListener<Drawable> {

                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<Drawable?>,
                        isFirstResource: Boolean
                    ): Boolean {
                        Timber.tag("DiscoverPoster").e(e, "Glide failed for url=%s id=%d", model, item.id)
                        return false // let Glide set the error drawable
                    }

                    override fun onResourceReady(
                        resource: Drawable,
                        model: Any,
                        target: Target<Drawable?>?,
                        dataSource: DataSource,
                        isFirstResource: Boolean
                    ): Boolean {
                        Timber.tag("DiscoverPoster").d("Glide success id=%d", item.id)
                        return false
                    }
                })
                .into(b.poster)

            b.root.setOnClickListener { onClick(item) }
        }
    }
}
