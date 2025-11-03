// data/remote/tmdb/model/TmdbMovieDetails.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbMovieDetailsResponse(
    val id: Int,
    val title: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val backdrop_path: String? = null,
    val release_date: String? = null,
    val original_title: String? = null,
    val original_language: String? = null,
    val popularity: Double? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
    val adult: Boolean? = null,
    val video: Boolean? = null,
    val genres: List<TmdbGenre>? = null,
    val runtime: Int? = null,
    // ⬇️ append results
    val videos: TmdbVideosResponse? = null
)

@JsonClass(generateAdapter = true)
data class TmdbVideosResponse(
    val results: List<TmdbVideo> = emptyList()
)

@JsonClass(generateAdapter = true)
data class TmdbVideo(
    val key: String? = null,      // YouTube video id
    val site: String? = null,     // "YouTube"
    val type: String? = null      // "Trailer", "Teaser"
)
