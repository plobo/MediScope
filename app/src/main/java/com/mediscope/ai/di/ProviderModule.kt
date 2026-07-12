package com.mediscope.ai.di

import com.mediscope.ai.BuildConfig
import com.mediscope.ai.core.common.ActiveProvider
import com.mediscope.ai.core.common.FallbackProvider
import com.mediscope.ai.data.remote.api.ApiNinjasService
import com.mediscope.ai.data.remote.api.YouTubeService
import com.mediscope.ai.data.remote.provider.ApiNinjasDiseaseProvider
import com.mediscope.ai.data.remote.provider.HealthContentProvider
import com.mediscope.ai.data.remote.provider.ImageProvider
import com.mediscope.ai.data.remote.provider.MockImageProvider
import com.mediscope.ai.data.remote.provider.MockProvider
import com.mediscope.ai.data.remote.provider.MockSummaryProvider
import com.mediscope.ai.data.remote.provider.MockVideoProvider
import com.mediscope.ai.data.remote.provider.SummaryProvider
import com.mediscope.ai.data.remote.provider.VideoProvider
import com.mediscope.ai.data.remote.provider.WikipediaDiseaseProvider
import com.mediscope.ai.data.remote.provider.YouTubeVideoProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * The single place where the active data source is chosen. Swapping API Ninjas
 * for OpenFDA/WHO/NIH means changing only the [ActiveProvider] binding below —
 * nothing in the domain, repository, or UI layers changes.
 *
 * When an API key is absent the app degrades gracefully to [MockProvider] so it
 * always renders content out of the box.
 */
@Module
@InstallIn(SingletonComponent::class)
object ProviderModule {

    @Provides
    @Singleton
    fun provideApiNinjasProvider(service: ApiNinjasService): ApiNinjasDiseaseProvider =
        ApiNinjasDiseaseProvider(service, BuildConfig.API_NINJAS_KEY)

    /**
     * Wikipedia is the active source: it's free, needs no key, and actually
     * has disease content (API Ninjas has no disease endpoint). Swapping to a
     * different provider is a one-line change here — nothing else moves.
     */
    @Provides
    @Singleton
    @ActiveProvider
    fun provideActiveProvider(wikipedia: WikipediaDiseaseProvider): HealthContentProvider = wikipedia

    @Provides
    @Singleton
    @FallbackProvider
    fun provideFallbackProvider(mock: MockProvider): HealthContentProvider = mock

    @Provides
    @Singleton
    fun provideVideoProvider(service: YouTubeService): VideoProvider =
        if (BuildConfig.YOUTUBE_API_KEY.isNotBlank()) {
            YouTubeVideoProvider(service, BuildConfig.YOUTUBE_API_KEY)
        } else {
            MockVideoProvider()
        }

    @Provides
    @Singleton
    fun provideImageProvider(): ImageProvider = MockImageProvider()

    @Provides
    @Singleton
    fun provideSummaryProvider(): SummaryProvider = MockSummaryProvider()
}
