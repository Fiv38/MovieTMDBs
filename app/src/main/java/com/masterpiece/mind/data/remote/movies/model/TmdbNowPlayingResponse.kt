// TmdbNowPlayingResponse.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbDates(
    val maximum: String? = null,
    val minimum: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbNowPlayingResponse(
    val dates: TmdbDates? = null,
    val page: Int,
    val results: List<TmdbMovieSummaryResponse>,
    val total_pages: Int,
    val total_results: Int
)
