package com.mediscope.ai.domain.usecase

import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import com.mediscope.ai.domain.repository.DiseaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class GetPopularDiseasesUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    operator fun invoke(): Flow<Resource<List<Disease>>> = repository.getPopularDiseases()
}

class GetDiseasesByCategoryUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    operator fun invoke(category: DiseaseCategory): Flow<Resource<List<Disease>>> =
        repository.getDiseasesByCategory(category)
}

class GetDiseaseDetailsUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    operator fun invoke(id: String): Flow<Resource<Disease>> {
        if (id.isBlank()) return flowOf(Resource.Error(IllegalArgumentException("Disease id is blank")))
        return repository.getDiseaseDetails(id)
    }
}

class GetRecentlyViewedUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    operator fun invoke(): Flow<List<Disease>> = repository.getRecentlyViewed()
}

class MarkDiseaseViewedUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    suspend operator fun invoke(diseaseId: String) = repository.markViewed(diseaseId)
}
