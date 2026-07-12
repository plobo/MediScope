package com.mediscope.ai.data.repository

import com.mediscope.ai.core.common.ActiveProvider
import com.mediscope.ai.core.common.DispatcherProvider
import com.mediscope.ai.core.common.FallbackProvider
import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.data.local.dao.CacheMetadataDao
import com.mediscope.ai.data.local.dao.DiseaseDao
import com.mediscope.ai.data.local.dao.FavoriteDao
import com.mediscope.ai.data.local.dao.RecentlyViewedDao
import com.mediscope.ai.data.local.entity.CacheMetadataEntity
import com.mediscope.ai.data.local.entity.DiseaseEntity
import com.mediscope.ai.data.local.entity.RecentlyViewedEntity
import com.mediscope.ai.data.mapper.toAppError
import com.mediscope.ai.data.mapper.toDomain
import com.mediscope.ai.data.mapper.toEntity
import com.mediscope.ai.data.remote.provider.HealthContentProvider
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.domain.repository.DiseaseRepository
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first implementation. The Room database is the single source of
 * truth; every read observes the DB and triggers a best-effort remote refresh.
 * Network failures never wipe the UI — cached data keeps showing, and errors
 * are surfaced only when there is nothing cached to fall back to.
 */
@Singleton
class DiseaseRepositoryImpl @Inject constructor(
    @param:ActiveProvider private val activeProvider: HealthContentProvider,
    @param:FallbackProvider private val fallbackProvider: HealthContentProvider,
    private val diseaseDao: DiseaseDao,
    private val favoriteDao: FavoriteDao,
    private val recentlyViewedDao: RecentlyViewedDao,
    private val cacheMetadataDao: CacheMetadataDao,
    private val dispatchers: DispatcherProvider,
) : DiseaseRepository {

    override fun getPopularDiseases(): Flow<Resource<List<Disease>>> = channelFlow {
        send(Resource.Loading)
        observeInto(diseaseDao.observePopular())
        refresh(
            cacheKey = "popular",
            hasCache = { diseaseDao.observePopular().first().isNotEmpty() },
            fetch = { activeProvider.getPopular().ifEmpty { fallbackProvider.getPopular() } },
            markPopular = true,
        )
    }.flowOn(dispatchers.io)

    override fun getDiseasesByCategory(category: DiseaseCategory): Flow<Resource<List<Disease>>> =
        channelFlow {
            send(Resource.Loading)
            observeInto(diseaseDao.observeByCategory(category.label))
            refresh(
                cacheKey = "category:${category.label}",
                hasCache = { diseaseDao.observeByCategory(category.label).first().isNotEmpty() },
                fetch = { activeProvider.getPopular().filter { it.category == category } },
            )
        }.flowOn(dispatchers.io)

    override fun getDiseaseDetails(id: String): Flow<Resource<Disease>> = channelFlow {
        send(Resource.Loading)
        val dbJob = launch {
            combine(
                diseaseDao.observeById(id),
                favoriteDao.isFavorite(id),
            ) { entity, isFav -> entity?.toDomain(isFavorite = isFav) }
                .collect { if (it != null) send(Resource.Success(it)) }
        }
        try {
            val cached = diseaseDao.getById(id)
            val lookupName = cached?.name ?: id.replace('-', ' ')
            if (cached == null || isStale("disease:$id")) {
                val fresh = activeProvider.getByName(lookupName)
                    ?: fallbackProvider.getByName(lookupName)
                if (fresh != null) {
                    diseaseDao.upsert(fresh.toEntity(now(), isPopular = cached?.isPopular ?: false))
                    cacheMetadataDao.upsert(CacheMetadataEntity("disease:$id", now()))
                } else if (cached == null) {
                    send(Resource.Error(NoSuchElementException("No content for $id")))
                    dbJob.cancel()
                }
            }
        } catch (e: Exception) {
            if (diseaseDao.getById(id) == null) {
                send(Resource.Error(e.toAppError()))
                dbJob.cancel()
            }
        }
    }.flowOn(dispatchers.io)

    override fun searchDiseases(query: String): Flow<Resource<List<Disease>>> = channelFlow {
        send(Resource.Loading)
        observeInto(diseaseDao.searchByName(query))
        refresh(
            cacheKey = "search:${query.lowercase()}",
            hasCache = { diseaseDao.searchByNameOnce(query).isNotEmpty() },
            fetch = { activeProvider.search(query).ifEmpty { fallbackProvider.search(query) } },
        )
    }.flowOn(dispatchers.io)

    override fun getRecentlyViewed(): Flow<List<Disease>> =
        combine(
            recentlyViewedDao.observeRecentlyViewed(RECENT_LIMIT),
            favoriteDao.observeFavoriteIds(),
        ) { entities, favIds ->
            entities.map { it.toDomain(isFavorite = it.id in favIds) }
        }.flowOn(dispatchers.io)

    override suspend fun markViewed(diseaseId: String) {
        recentlyViewedDao.upsert(RecentlyViewedEntity(diseaseId, now()))
    }

    // --- helpers -----------------------------------------------------------

    /** Streams DB rows (merged with favorite state) into the channel as Success. */
    private fun ProducerScope<Resource<List<Disease>>>.observeInto(source: Flow<List<DiseaseEntity>>) {
        launch {
            combine(source, favoriteDao.observeFavoriteIds()) { entities, favIds ->
                entities.map { it.toDomain(isFavorite = it.id in favIds) }
            }.collect { send(Resource.Success(it)) }
        }
    }

    /** Best-effort remote refresh; surfaces an error only when nothing is cached. */
    private suspend fun ProducerScope<Resource<List<Disease>>>.refresh(
        cacheKey: String,
        hasCache: suspend () -> Boolean,
        fetch: suspend () -> List<Disease>,
        markPopular: Boolean = false,
    ) {
        if (!isStale(cacheKey) && hasCache()) return
        try {
            val remote = fetch()
            if (remote.isNotEmpty()) {
                diseaseDao.upsertAll(remote.map { it.toEntity(now(), isPopular = markPopular) })
                cacheMetadataDao.upsert(CacheMetadataEntity(cacheKey, now()))
            } else if (!hasCache()) {
                send(Resource.Success(emptyList()))
            }
        } catch (e: Exception) {
            if (!hasCache()) send(Resource.Error(e.toAppError()))
        }
    }

    private suspend fun isStale(key: String): Boolean {
        val last = cacheMetadataDao.lastUpdated(key) ?: return true
        return now() - last > CACHE_TTL_MS
    }

    private fun now() = System.currentTimeMillis()

    private companion object {
        const val CACHE_TTL_MS = 6 * 60 * 60 * 1000L // 6 hours
        const val RECENT_LIMIT = 10
    }
}
