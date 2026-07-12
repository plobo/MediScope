package com.mediscope.ai.domain.usecase

import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(): Flow<List<Disease>> = repository.getFavorites()
}

class ObserveFavoriteStateUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    operator fun invoke(diseaseId: String): Flow<Boolean> = repository.isFavorite(diseaseId)
}

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository,
) {
    suspend operator fun invoke(disease: Disease) = repository.toggleFavorite(disease)
}
