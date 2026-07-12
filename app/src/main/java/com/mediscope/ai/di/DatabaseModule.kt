package com.mediscope.ai.di

import android.content.Context
import androidx.room.Room
import com.mediscope.ai.data.local.MediScopeDatabase
import com.mediscope.ai.data.local.dao.CacheMetadataDao
import com.mediscope.ai.data.local.dao.CachedImageDao
import com.mediscope.ai.data.local.dao.CachedVideoDao
import com.mediscope.ai.data.local.dao.DiseaseDao
import com.mediscope.ai.data.local.dao.FavoriteDao
import com.mediscope.ai.data.local.dao.RecentSearchDao
import com.mediscope.ai.data.local.dao.RecentlyViewedDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MediScopeDatabase =
        Room.databaseBuilder(context, MediScopeDatabase::class.java, MediScopeDatabase.NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideDiseaseDao(db: MediScopeDatabase): DiseaseDao = db.diseaseDao()
    @Provides fun provideFavoriteDao(db: MediScopeDatabase): FavoriteDao = db.favoriteDao()
    @Provides fun provideRecentSearchDao(db: MediScopeDatabase): RecentSearchDao = db.recentSearchDao()
    @Provides fun provideRecentlyViewedDao(db: MediScopeDatabase): RecentlyViewedDao = db.recentlyViewedDao()
    @Provides fun provideCachedVideoDao(db: MediScopeDatabase): CachedVideoDao = db.cachedVideoDao()
    @Provides fun provideCachedImageDao(db: MediScopeDatabase): CachedImageDao = db.cachedImageDao()
    @Provides fun provideCacheMetadataDao(db: MediScopeDatabase): CacheMetadataDao = db.cacheMetadataDao()
}
