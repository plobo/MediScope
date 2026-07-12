package com.mediscope.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mediscope.ai.data.local.dao.CacheMetadataDao
import com.mediscope.ai.data.local.dao.CachedImageDao
import com.mediscope.ai.data.local.dao.CachedVideoDao
import com.mediscope.ai.data.local.dao.DiseaseDao
import com.mediscope.ai.data.local.dao.FavoriteDao
import com.mediscope.ai.data.local.dao.RecentSearchDao
import com.mediscope.ai.data.local.dao.RecentlyViewedDao
import com.mediscope.ai.data.local.entity.CacheMetadataEntity
import com.mediscope.ai.data.local.entity.CachedImageEntity
import com.mediscope.ai.data.local.entity.CachedVideoEntity
import com.mediscope.ai.data.local.entity.DiseaseEntity
import com.mediscope.ai.data.local.entity.FavoriteEntity
import com.mediscope.ai.data.local.entity.RecentSearchEntity
import com.mediscope.ai.data.local.entity.RecentlyViewedEntity

@Database(
    entities = [
        DiseaseEntity::class,
        FavoriteEntity::class,
        RecentSearchEntity::class,
        RecentlyViewedEntity::class,
        CachedVideoEntity::class,
        CachedImageEntity::class,
        CacheMetadataEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class MediScopeDatabase : RoomDatabase() {
    abstract fun diseaseDao(): DiseaseDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
    abstract fun cachedVideoDao(): CachedVideoDao
    abstract fun cachedImageDao(): CachedImageDao
    abstract fun cacheMetadataDao(): CacheMetadataDao

    companion object {
        const val NAME = "mediscope.db"
    }
}
