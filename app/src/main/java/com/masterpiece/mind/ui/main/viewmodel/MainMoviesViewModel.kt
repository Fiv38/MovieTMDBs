// ui/main/MainMoviesViewModel.kt
package com.masterpiece.mind.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.*
import com.masterpiece.mind.data.remote.tmdb.TmdbMovieApiV3
import com.masterpiece.mind.data.remote.tmdb.model.TmdbGenre
import com.masterpiece.mind.data.remote.tmdb.model.TmdbDiscoverMoviesResponse
import com.masterpiece.mind.data.remote.tmdb.model.TmdbMovieSummaryResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MainMoviesViewModel @Inject constructor(
    private val api: TmdbMovieApiV3
) : ViewModel() {

    private val language = "en-US"
    private val region: String? = null

    // State yang dipakai: hanya genre (optional)
    private val _selectedGenreId = MutableStateFlow<Int?>(null)
    fun setGenre(id: Int?) { _selectedGenreId.value = id }

    private val _sortBy = MutableStateFlow("popularity.desc")
    fun setSort(sort: String) { _sortBy.value = sort }

    fun pingTmdb() {
        viewModelScope.launch {
            try {
                val res = api.discoverMovies(page = 1)
                Timber.i("TMDB PING OK → results=${res.results.size}")
            } catch (e: Exception) {
                Timber.e(e, "TMDB PING FAILED")
            }
        }
    }

    // Genres
    val movieGenres: StateFlow<List<TmdbGenre>> =
        flow { emit(api.movieGenres(language).genres) }
            .catch { Timber.e(it, "genres failed"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Discover preview (header horizontal) → page 1, take 12
    val discoverPreview: StateFlow<List<TmdbMovieSummaryResponse>> =
        flow {
            val res = api.discoverMovies(
                page = 1,
                sortBy = _sortBy.value,
                language = language,
                includeAdult = false,
                includeVideo = false,
                region = region
            )
            emit(res.results.take(12))
        }
            .catch { Timber.e(it, "discover preview failed"); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Grid paging → pure discover (with_genres optional)
    val movies: Flow<PagingData<TmdbMovieSummaryResponse>> =
        combine(_selectedGenreId, _sortBy) { gid, sort -> gid to sort }
            .flatMapLatest { (gid, sort) ->
                discoverPager { page ->
                    api.discoverMovies(
                        page = page,
                        withGenres = gid?.toString(),
                        sortBy = sort,
                        language = language,
                        includeAdult = false,
                        includeVideo = false,
                        region = region
                    )
                }
            }
            .cachedIn(viewModelScope)

    private fun discoverPager(
        loader: suspend (Int) -> TmdbDiscoverMoviesResponse
    ): Flow<PagingData<TmdbMovieSummaryResponse>> =
        Pager(PagingConfig(pageSize = 20)) {
            object : PagingSource<Int, TmdbMovieSummaryResponse>() {
                override fun getRefreshKey(state: PagingState<Int, TmdbMovieSummaryResponse>) = null
                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, TmdbMovieSummaryResponse> = try {
                    val page = params.key ?: 1
                    val res = loader(page)
                    LoadResult.Page(
                        data = res.results,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (page >= res.total_pages) null else page + 1
                    )
                } catch (t: Throwable) {
                    Timber.e(t, "paging failed page=${params.key ?: 1}")
                    LoadResult.Error(t)
                }
            }
        }.flow
}
