package com.mediscope.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val diseaseId: String,
    val addedAt: Long,
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val query: String,
    val timestamp: Long,
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val diseaseId: String,
    val viewedAt: Long,
)

@Entity(tableName = "cached_videos")
data class CachedVideoEntity(
    @PrimaryKey val id: String,
    val diseaseKey: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val publishedAt: String?,
    val cachedAt: Long,
)

@Entity(tableName = "cached_images")
data class CachedImageEntity(
    @PrimaryKey val id: String,
    val diseaseKey: String,
    val url: String,
    val caption: String?,
    val attribution: String?,
    val cachedAt: Long,
)

/** Tracks freshness per logical cache key (e.g. "popular", "search:diabetes"). */
@Entity(tableName = "cache_metadata")
data class CacheMetadataEntity(
    @PrimaryKey val key: String,
    val lastUpdated: Long,
)
