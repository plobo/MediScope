package com.mediscope.ai.data.repository

import com.mediscope.ai.core.common.DispatcherProvider
import com.mediscope.ai.data.local.dao.RecentSearchDao
import com.mediscope.ai.data.local.entity.RecentSearchEntity
import com.mediscope.ai.domain.model.RecentSearch
import com.mediscope.ai.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val dao: RecentSearchDao,
    private val dispatchers: DispatcherProvider,
) : SearchHistoryRepository {

    override fun getRecentSearches(limit: Int): Flow<List<RecentSearch>> =
        dao.observe(limit)
            .map { rows -> rows.map { RecentSearch(it.query, it.timestamp) } }
            .flowOn(dispatchers.io)

    override suspend fun addSearch(query: String) {
        dao.upsert(RecentSearchEntity(query = query, timestamp = System.currentTimeMillis()))
    }

    override suspend fun clearHistory() = dao.clear()
}
