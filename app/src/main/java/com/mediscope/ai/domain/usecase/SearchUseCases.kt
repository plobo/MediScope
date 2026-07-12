package com.mediscope.ai.domain.usecase

import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.RecentSearch
import com.mediscope.ai.domain.repository.DiseaseRepository
import com.mediscope.ai.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SearchDiseasesUseCase @Inject constructor(
    private val repository: DiseaseRepository,
) {
    /** Empty/short queries short-circuit to an empty success rather than hitting the network. */
    operator fun invoke(query: String): Flow<Resource<List<Disease>>> {
        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) return flowOf(Resource.Success(emptyList()))
        return repository.searchDiseases(trimmed)
    }

    companion object {
        const val MIN_QUERY_LENGTH = 2
    }
}

class GetRecentSearchesUseCase @Inject constructor(
    private val repository: SearchHistoryRepository,
) {
    operator fun invoke(): Flow<List<RecentSearch>> = repository.getRecentSearches()
}

class AddRecentSearchUseCase @Inject constructor(
    private val repository: SearchHistoryRepository,
) {
    suspend operator fun invoke(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) repository.addSearch(trimmed)
    }
}

class ClearSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository,
) {
    suspend operator fun invoke() = repository.clearHistory()
}
