// data/remote/tmdb/model/TmdbPagedResponse.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbPagedResponse<T>(
    val page: Int,
    val results: List<T>,       // ✅ BUKAN List<Page<…>>
    val total_pages: Int,
    val total_results: Int
)
