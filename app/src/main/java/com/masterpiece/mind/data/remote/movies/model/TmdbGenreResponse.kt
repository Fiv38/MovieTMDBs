// TmdbGenreModels.kt
package com.masterpiece.mind.data.remote.tmdb.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TmdbGenre(val id: Int, val name: String)

@JsonClass(generateAdapter = true)
data class TmdbGenreListResponse(val genres: List<TmdbGenre>)
