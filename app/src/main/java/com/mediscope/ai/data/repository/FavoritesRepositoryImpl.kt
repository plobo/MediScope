package com.mediscope.ai.data.repository

import com.mediscope.ai.core.common.DispatcherProvider
import com.mediscope.ai.data.local.dao.DiseaseDao
import com.mediscope.ai.data.local.dao.FavoriteDao
import com.mediscope.ai.data.local.entity.FavoriteEntity
import com.mediscope.ai.data.mapper.toDomain
import com.mediscope.ai.data.mapper.toEntity
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val diseaseDao: DiseaseDao,
    private val dispatchers: DispatcherProvider,
) : FavoritesRepository {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun getFavorites(): Flow<List<Disease>> =
        favoriteDao.observeFavoriteIds()
            .flatMapLatest { ids ->
                diseaseDao.observeByIds(ids).map { entities ->
                    // Preserve favorite ordering (most recently added first).
                    val byId = entities.associateBy { it.id }
                    ids.mapNotNull { byId[it]?.toDomain(isFavorite = true) }
                }
            }
            .flowOn(dispatchers.io)

    override fun isFavorite(diseaseId: String): Flow<Boolean> =
        favoriteDao.isFavorite(diseaseId).flowOn(dispatchers.io)

    override suspend fun toggleFavorite(disease: Disease) {
        if (favoriteDao.isFavoriteOnce(disease.id)) {
            favoriteDao.remove(disease.id)
        } else {
            // Ensure the disease is cached so it survives offline in Favorites.
            if (diseaseDao.getById(disease.id) == null) {
                diseaseDao.upsert(disease.toEntity(System.currentTimeMillis()))
            }
            favoriteDao.add(FavoriteEntity(disease.id, System.currentTimeMillis()))
        }
    }
}
