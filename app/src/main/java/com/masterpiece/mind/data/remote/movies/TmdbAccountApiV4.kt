// data/remote/tmdb/TmdbAccountApiV4.kt
package com.masterpiece.mind.data.remote.tmdb

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbAccountApiV4 {
    @GET("account")
    suspend fun accountDetails(): ResponseBody

    @GET("account/{account_id}/lists")
    suspend fun accountLists(
        @Path("account_id") accountId: String,
        @Query("page") page: Int = 1
    ): ResponseBody // nanti bikin model sesuai kebutuhan
}
