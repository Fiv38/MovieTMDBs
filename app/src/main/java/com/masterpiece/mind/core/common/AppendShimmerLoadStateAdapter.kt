package com.masterpiece.mind.ui.common

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.masterpiece.mind.databinding.ItemAppendShimmerBinding

class AppendShimmerLoadStateAdapter(
    private val retry: () -> Unit
) : LoadStateAdapter<AppendShimmerLoadStateAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): VH {
        val b = ItemAppendShimmerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b, retry)
    }
    override fun onBindViewHolder(holder: VH, loadState: LoadState) = holder.bind(loadState)

    class VH(private val b: ItemAppendShimmerBinding, retry: () -> Unit) :
        RecyclerView.ViewHolder(b.root) {
        init { b.btnRetry.setOnClickListener { retry() } }

        fun bind(state: LoadState) {
            when (state) {
                is LoadState.Loading -> {
                    b.errorGroup.isVisible = false
                    b.shimmer.isVisible = true
                    if (!b.shimmer.isShimmerStarted) b.shimmer.startShimmer()
                }
                is LoadState.Error -> {
                    if (b.shimmer.isShimmerStarted) b.shimmer.stopShimmer()
                    b.shimmer.isVisible = false
                    b.errorGroup.isVisible = true
                    b.msg.text = state.error.localizedMessage ?: "Failed to load more"
                }
                is LoadState.NotLoading -> {
                    if (b.shimmer.isShimmerStarted) b.shimmer.stopShimmer()
                    b.shimmer.isVisible = false
                    b.errorGroup.isVisible = false
                }
            }
        }
    }
}
