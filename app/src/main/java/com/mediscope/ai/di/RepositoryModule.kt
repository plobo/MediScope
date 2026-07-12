package com.mediscope.ai.di

import com.mediscope.ai.core.network.ConnectivityNetworkMonitor
import com.mediscope.ai.core.network.NetworkMonitor
import com.mediscope.ai.data.repository.DiseaseRepositoryImpl
import com.mediscope.ai.data.repository.FavoritesRepositoryImpl
import com.mediscope.ai.data.repository.MediaRepositoryImpl
import com.mediscope.ai.data.repository.SearchHistoryRepositoryImpl
import com.mediscope.ai.domain.repository.DiseaseRepository
import com.mediscope.ai.domain.repository.FavoritesRepository
import com.mediscope.ai.domain.repository.MediaRepository
import com.mediscope.ai.domain.repository.SearchHistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDiseaseRepository(impl: DiseaseRepositoryImpl): DiseaseRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindSearchHistoryRepository(impl: SearchHistoryRepositoryImpl): SearchHistoryRepository

    @Binds
    @Singleton
    abstract fun bindMediaRepository(impl: MediaRepositoryImpl): MediaRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityNetworkMonitor): NetworkMonitor
}
