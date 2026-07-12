package com.mediscope.ai.domain.repository

import com.mediscope.ai.domain.model.RecentSearch
import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun getRecentSearches(limit: Int = 10): Flow<List<RecentSearch>>
    suspend fun addSearch(query: String)
    suspend fun clearHistory()
}
