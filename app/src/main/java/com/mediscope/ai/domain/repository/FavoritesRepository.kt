package com.mediscope.ai.domain.repository

import com.mediscope.ai.domain.model.Disease
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun getFavorites(): Flow<List<Disease>>
    fun isFavorite(diseaseId: String): Flow<Boolean>
    suspend fun toggleFavorite(disease: Disease)
}
