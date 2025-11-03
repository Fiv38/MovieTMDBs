// ui/detail/MovieDetailFragment.kt
package com.masterpiece.mind.ui.detail

import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.browser.customtabs.CustomTabsIntent
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.masterpiece.mind.R
import com.masterpiece.mind.databinding.FragmentMovieDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest

@AndroidEntryPoint
class MoviesDetailFragment : Fragment(R.layout.fragment_movie_detail) {

    private val vm: MovieDetailViewModel by viewModels()
    private var _b: FragmentMovieDetailBinding? = null
    private val b get() = _b!!

    private val movieId by lazy { requireArguments().getInt("movieId") }
    private val movieTitle by lazy { requireArguments().getString("movieTitle").orEmpty() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _b = FragmentMovieDetailBinding.bind(view)

        // tampilkan icon back
        // Toolbar lokal (tanpa setSupportActionBar)
        b.detailToolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        // (opsional) set title awal
        b.detailToolbar.title = getString(R.string.detail_title)

        vm.load(movieId)

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            vm.state.collectLatest { d ->
                if (d == null) return@collectLatest

                // UI render
                b.title.text = d.title ?: d.original_title ?: movieTitle
                val metaText = listOfNotNull(
                    d.release_date?.takeIf { it.isNotBlank() },
                    d.runtime?.let { "$it min" },
                    d.genres?.takeIf { it.isNotEmpty() }?.joinToString { it.name }
                ).joinToString(" • ")
                b.meta.text = metaText
                b.overview.text = d.overview.orEmpty()

                Glide.with(b.backdrop)
                    .load(d.backdrop_path?.let { "https://image.tmdb.org/t/p/w780$it" }
                        ?: d.poster_path?.let { "https://image.tmdb.org/t/p/w500$it" })
                    .placeholder(R.drawable.placeholder_backdrop)
                    .error(R.drawable.placeholder_backdrop)
                    .into(b.backdrop)

                // Trailer button
                b.btnTrailer.setOnClickListener {
                    // cari YouTube Trailer dari append videos
                    val key = d.videos?.results
                        ?.firstOrNull { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }
                        ?.key
                    val url = if (!key.isNullOrBlank()) {
                        "https://www.youtube.com/watch?v=$key"
                    } else {
                        // fallback: search trailer di YouTube
                        "https://www.youtube.com/results?search_query=${Uri.encode((d.title ?: movieTitle) + " trailer")}"
                    }
                    CustomTabsIntent.Builder().build().launchUrl(requireContext(), Uri.parse(url))
                }
            }
        }
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
