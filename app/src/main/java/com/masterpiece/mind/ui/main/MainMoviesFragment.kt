package com.masterpiece.mind.ui.main

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.GridLayoutManager
import com.masterpiece.mind.R
import com.masterpiece.mind.databinding.FragmentMainMoviesBinding
import com.masterpiece.mind.ui.common.AppendShimmerLoadStateAdapter
import com.masterpiece.mind.ui.common.GridSpacingItemDecoration
import com.masterpiece.mind.ui.main.adapters.DiscoverHeaderAdapter
import com.masterpiece.mind.ui.main.adapters.MoviesGridAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainMoviesFragment : Fragment(R.layout.fragment_main_movies) {

    private val vm: MainMoviesViewModel by viewModels()

    private var _b: FragmentMainMoviesBinding? = null
    private val b get() = _b!!

    private val discoverHeader = DiscoverHeaderAdapter(
        onSeeAll = { /* optional */ },
        onItemClick = { movie ->
            val title = movie.title ?: movie.original_title ?: ""
            findNavController().navigate(
                R.id.movieDetailFragment,
                bundleOf("movieId" to movie.id, "movieTitle" to title)
            )
        }
    )
    private val genresHeader = GenresHeaderAdapter { id -> vm.setGenre(id) }
    private val gridAdapter = MoviesGridAdapter { movie ->
        val title = movie.title ?: movie.original_title ?: ""
        findNavController().navigate(
            R.id.movieDetailFragment,
            bundleOf("movieId" to movie.id, "movieTitle" to title)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentMainMoviesBinding.bind(view)
        vm.pingTmdb()  // sa
        val concat = ConcatAdapter(
            discoverHeader,
            genresHeader,
            gridAdapter.withLoadStateFooter(AppendShimmerLoadStateAdapter { gridAdapter.retry() })
        )

        val spanCount = 3
        val layout = GridLayoutManager(requireContext(), spanCount).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    val wrappedAdapter = concat.getWrappedAdapterAndPosition(position).first
                    return if (wrappedAdapter === discoverHeader || wrappedAdapter === genresHeader) spanCount else 1
                }
            }
        }
        b.recycler.layoutManager = layout
        b.recycler.adapter = concat

        if (b.recycler.itemDecorationCount == 0) {
            val spacing = resources.getDimensionPixelSize(R.dimen.grid_spacing)
            b.recycler.addItemDecoration(
                GridSpacingItemDecoration(
                    spanCount,
                    spacing,
                    includeEdge = true
                )
            )
        }

        // Shimmer overlay for refresh
        gridAdapter.addLoadStateListener { ls ->
            val refreshing = ls.refresh is LoadState.Loading
            b.shimmerContainer.isVisible = refreshing
            if (refreshing) b.shimmerContainer.startShimmer() else b.shimmerContainer.stopShimmer()
        }

        // collect preview discover (horizontal)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.discoverPreview.collect { discoverHeader.submit(it) }
            }
        }
        // collect genres
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.movieGenres.collect { genresHeader.submit(it) }
            }
        }
        // collect grid
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.movies.collect { paging -> gridAdapter.submitData(paging) }
            }
        }
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
