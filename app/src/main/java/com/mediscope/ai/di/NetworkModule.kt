package com.mediscope.ai.di

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.mediscope.ai.BuildConfig
import com.mediscope.ai.data.remote.api.ApiNinjasService
import com.mediscope.ai.data.remote.api.WikipediaService
import com.mediscope.ai.data.remote.api.YouTubeService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier @Retention(AnnotationRetention.BINARY) annotation class ApiNinjasRetrofit
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class YouTubeRetrofit
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class WikipediaRetrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        // Wikipedia (and good API etiquette) requires a descriptive User-Agent;
        // OkHttp's default "okhttp/x.y" is rejected with HTTP 403.
        val userAgent = Interceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "MediScopeAI/1.0 (Android; educational demo)")
                    .build()
            )
        }
        return OkHttpClient.Builder()
            .addInterceptor(userAgent)
            .addInterceptor(logging)
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @ApiNinjasRetrofit
    fun provideApiNinjasRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_NINJAS_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @YouTubeRetrofit
    fun provideYouTubeRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.YOUTUBE_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @WikipediaRetrofit
    fun provideWikipediaRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://en.wikipedia.org/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideApiNinjasService(@ApiNinjasRetrofit retrofit: Retrofit): ApiNinjasService =
        retrofit.create(ApiNinjasService::class.java)

    @Provides
    @Singleton
    fun provideWikipediaService(@WikipediaRetrofit retrofit: Retrofit): WikipediaService =
        retrofit.create(WikipediaService::class.java)

    @Provides
    @Singleton
    fun provideYouTubeService(@YouTubeRetrofit retrofit: Retrofit): YouTubeService =
        retrofit.create(YouTubeService::class.java)
}
