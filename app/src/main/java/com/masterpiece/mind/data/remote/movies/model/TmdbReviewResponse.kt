// TmdbReviewModels.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbReview(
    val id: String,
    val author: String? = null,
    val content: String? = null,
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class TmdbMovieReviewsResponse(
    val id: Int? = null,                // movie id (kadang dikirim TMDB)
    val page: Int,
    val results: List<TmdbReview>,
    val total_pages: Int,
    val total_results: Int
)
