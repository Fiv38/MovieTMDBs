package com.masterpiece.mind.core.network

import com.masterpiece.mind.core.common.NetworkConsts
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds API auth to outbound requests using hardcoded keys in [NetworkConsts].
 *
 * - NewsAPI: sends `X-Api-Key` header
 * - TMDB v3: appends `api_key` query parameter
 */
class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        val host = url.host

        val newRequest = when {
            host.contains("themoviedb.org") -> {
                val newUrl: HttpUrl = url.newBuilder()
                    .addQueryParameter("api_key", NetworkConsts.TMDB_API_KEY)
                    .build()
                request.newBuilder().url(newUrl).build()
            }
            else -> request
        }

        return chain.proceed(newRequest)
    }
}
