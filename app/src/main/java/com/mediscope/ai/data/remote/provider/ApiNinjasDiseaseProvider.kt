package com.mediscope.ai.data.remote.provider

import com.mediscope.ai.data.remote.api.ApiNinjasService
import com.mediscope.ai.data.mapper.toDomain
import com.mediscope.ai.domain.model.Disease
import javax.inject.Inject

/**
 * Primary provider backed by the API Ninjas Disease API.
 *
 * The API only supports lookup by name, so [getPopular] fans out over a curated
 * seed list, and [search] performs a best-effort name lookup.
 */
class ApiNinjasDiseaseProvider @Inject constructor(
    private val service: ApiNinjasService,
    private val apiKey: String,
) : HealthContentProvider {

    override val id: String = "api-ninjas"

    override suspend fun getPopular(): List<Disease> =
        SEED_CONDITIONS.mapNotNull { runCatching { getByName(it) }.getOrNull() }

    override suspend fun search(query: String): List<Disease> =
        service.getDisease(name = query, apiKey = apiKey).map { it.toDomain() }

    override suspend fun getByName(name: String): Disease? =
        service.getDisease(name = name, apiKey = apiKey).firstOrNull()?.toDomain()

    private companion object {
        val SEED_CONDITIONS = listOf(
            "diabetes", "asthma", "hypertension", "influenza",
            "migraine", "anemia", "pneumonia", "arthritis",
        )
    }
}
