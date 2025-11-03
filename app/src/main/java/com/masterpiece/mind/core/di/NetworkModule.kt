// core/di/NetworkModule.kt
package com.masterpiece.mind.core.di

import com.masterpiece.mind.core.common.NetworkConsts
import com.masterpiece.mind.data.remote.tmdb.TmdbMovieApiV3
import com.masterpiece.mind.data.remote.tmdb.TmdbAccountApiV4
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun moshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory()) // supaya aman utk data class Kotlin
        .build()

    @Provides @Singleton
    fun logging(): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /** Authorization: Bearer <TMDB v4 read token> */
    @Provides @Singleton @Named("tmdbBearer")
    fun bearer(): Interceptor = Interceptor { chain ->
        val req = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer ${NetworkConsts.TMDB_ACCESS_TOKEN}")
            .addHeader("accept", "application/json")
            .build()
        chain.proceed(req)
    }

    @Provides @Singleton
    fun okHttp(
        @Named("tmdbBearer") bearer: Interceptor,
        logging: HttpLoggingInterceptor
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(bearer)
        .addInterceptor(logging)
        .build()

    // Retrofit untuk /3 (katalog film)
    @Provides @Singleton @Named("retrofitV3")
    fun retrofitV3(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(NetworkConsts.TMDB_BASE_URL)   // "https://api.themoviedb.org/3/"
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    // Retrofit untuk /4 (akun & lists)
    @Provides @Singleton @Named("retrofitV4")
    fun retrofitV4(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(NetworkConsts.TMDB_V4_BASE_URL) // "https://api.themoviedb.org/4/"
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    // API /3
    @Provides @Singleton
    fun tmdbApiV3(@Named("retrofitV3") rf: Retrofit): TmdbMovieApiV3 =
        rf.create(TmdbMovieApiV3::class.java)

    // API /4 (opsional kalau perlu fitur lists/account)
    @Provides @Singleton
    fun tmdbApiV4(@Named("retrofitV4") rf: Retrofit): TmdbAccountApiV4 =
        rf.create(TmdbAccountApiV4::class.java)
}
