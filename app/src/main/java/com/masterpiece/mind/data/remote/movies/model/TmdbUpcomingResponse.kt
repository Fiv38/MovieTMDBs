// TmdbUpcomingResponse.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbUpcomingResponse(
    val dates: TmdbDates? = null,
    val page: Int,
    val results: List<TmdbMovieSummaryResponse>,
    val total_pages: Int,
    val total_results: Int
)
