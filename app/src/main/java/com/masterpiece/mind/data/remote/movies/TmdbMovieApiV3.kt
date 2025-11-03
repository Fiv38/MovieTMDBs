// data/remote/tmdb/TmdbMovieApiV3.kt
package com.masterpiece.mind.data.remote.tmdb

import com.masterpiece.mind.data.remote.tmdb.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** TMDB v3 (discover + genres + detail + reviews) */
interface TmdbMovieApiV3 {

    /** GET /discover/movie (filter by genre, sort, dll) */
    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("page") page: Int,
        @Query("with_genres") withGenres: String? = null,          // "28,12"
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("include_video") includeVideo: Boolean = false,
        @Query("region") region: String? = null
    ): TmdbDiscoverMoviesResponse

    /** GET /genre/movie/list */
    @GET("genre/movie/list")
    suspend fun movieGenres(
        @Query("language") language: String = "en-US"
    ): TmdbGenreListResponse

    @GET("movie/{id}")
    suspend fun movieDetails(
        @Path("id") id: Int,
        @Query("language") language: String = "en-US",
        @Query("append_to_response") append: String? = null // "videos"
    ): TmdbMovieDetailsResponse

    /** GET /movie/{id}/reviews */
    @GET("movie/{id}/reviews")
    suspend fun movieReviews(
        @Path("id") id: Int,
        @Query("page") page: Int,
        @Query("language") language: String = "en-US"
    ): TmdbMovieReviewsResponse
}
