package com.mediscope.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mediscope.ai.data.local.entity.CacheMetadataEntity
import com.mediscope.ai.data.local.entity.CachedImageEntity
import com.mediscope.ai.data.local.entity.CachedVideoEntity
import com.mediscope.ai.data.local.entity.FavoriteEntity
import com.mediscope.ai.data.local.entity.RecentSearchEntity
import com.mediscope.ai.data.local.entity.RecentlyViewedEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT diseaseId FROM favorites ORDER BY addedAt DESC")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE diseaseId = :id)")
    fun isFavorite(id: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE diseaseId = :id)")
    suspend fun isFavoriteOnce(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE diseaseId = :id")
    suspend fun remove(id: String)
}

@Dao
interface RecentSearchDao {
    @Query("SELECT * FROM recent_searches ORDER BY timestamp DESC LIMIT :limit")
    fun observe(limit: Int): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentSearchEntity)

    @Query("DELETE FROM recent_searches")
    suspend fun clear()
}

@Dao
interface RecentlyViewedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentlyViewedEntity)

    @Query(
        """
        SELECT d.* FROM diseases d
        INNER JOIN recently_viewed rv ON rv.diseaseId = d.id
        ORDER BY rv.viewedAt DESC LIMIT :limit
        """
    )
    fun observeRecentlyViewed(limit: Int): Flow<List<com.mediscope.ai.data.local.entity.DiseaseEntity>>
}

@Dao
interface CachedVideoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(videos: List<CachedVideoEntity>)

    @Query("SELECT * FROM cached_videos WHERE diseaseKey = :key ORDER BY cachedAt DESC")
    suspend fun getForDisease(key: String): List<CachedVideoEntity>
}

@Dao
interface CachedImageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(images: List<CachedImageEntity>)

    @Query("SELECT * FROM cached_images WHERE diseaseKey = :key ORDER BY cachedAt DESC")
    suspend fun getForDisease(key: String): List<CachedImageEntity>
}

@Dao
interface CacheMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CacheMetadataEntity)

    @Query("SELECT lastUpdated FROM cache_metadata WHERE key = :key LIMIT 1")
    suspend fun lastUpdated(key: String): Long?
}
