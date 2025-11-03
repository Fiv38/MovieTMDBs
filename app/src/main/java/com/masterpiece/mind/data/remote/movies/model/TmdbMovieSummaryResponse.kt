// TmdbMovieSummary.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbMovieSummaryResponse(
    val id: Int,
    val title: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val genre_ids: List<Int>? = null,
    val original_title: String? = null,
    val original_language: String? = null,
    val popularity: Double? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
    val adult: Boolean? = null,
    val video: Boolean? = null
)
