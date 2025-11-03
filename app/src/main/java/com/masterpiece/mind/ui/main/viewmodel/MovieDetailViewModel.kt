package com.masterpiece.mind.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masterpiece.mind.data.remote.tmdb.TmdbMovieApiV3
import com.masterpiece.mind.data.remote.tmdb.model.TmdbMovieDetailsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    private val api: TmdbMovieApiV3
) : ViewModel() {

    private val _state = MutableStateFlow<TmdbMovieDetailsResponse?>(null)
    val state: StateFlow<TmdbMovieDetailsResponse?> = _state.asStateFlow()

    fun load(movieId: Int) {
        viewModelScope.launch {
            try {
                val res = api.movieDetails(
                    id = movieId,
                    language = "en-US",
                    append = "videos"        // ⬅️ ambil trailer
                )
                _state.value = res
            } catch (t: Throwable) {
                Timber.e(t, "detail failed id=$movieId")
                _state.value = null
            }
        }
    }
}
