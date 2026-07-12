package com.mediscope.ai.domain.repository

import com.mediscope.ai.core.common.Resource
import com.mediscope.ai.domain.model.Disease
import com.mediscope.ai.domain.model.DiseaseCategory
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for disease content. Implementations own the offline-first
 * cache strategy; the domain and UI layers never see Retrofit, Room, or any
 * concrete provider.
 */
interface DiseaseRepository {
    /** Popular / featured diseases for the home screen. */
    fun getPopularDiseases(): Flow<Resource<List<Disease>>>

    fun getDiseasesByCategory(category: DiseaseCategory): Flow<Resource<List<Disease>>>

    /** Full detail for a single disease, merged with local favorite state. */
    fun getDiseaseDetails(id: String): Flow<Resource<Disease>>

    /** Online + offline search. Falls back to cached rows when offline. */
    fun searchDiseases(query: String): Flow<Resource<List<Disease>>>

    fun getRecentlyViewed(): Flow<List<Disease>>

    suspend fun markViewed(diseaseId: String)
}
